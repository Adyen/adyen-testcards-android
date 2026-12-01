package com.adyen.testcards.autofill

import android.service.autofill.Dataset
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adyen.testcards.domain.AutofillFieldMapping
import com.adyen.testcards.domain.CombinedPaymentMethods
import com.adyen.testcards.domain.CreateDatasetUseCase
import com.adyen.testcards.domain.FavoriteItemUseCase
import com.adyen.testcards.domain.GetPaymentMethodsUseCase
import com.adyen.testcards.domain.PaymentMethodEntry
import com.adyen.testcards.domain.PaymentMethodType
import com.adyen.testcards.domain.SearchUseCase
import com.adyen.testcards.domain.TestDataItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class AutofillViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val searchUseCase: SearchUseCase,
    private val getPaymentMethodsUseCase: GetPaymentMethodsUseCase,
    private val favoriteItemUseCase: FavoriteItemUseCase,
    private val createDatasetUseCase: CreateDatasetUseCase,
) : ViewModel() {

    // AutofillActivity closes before creating this view model when the parsed structure is missing.
    private val parsedStructure: ParsedStructure =
        requireNotNull(AutofillActivity.getParsedStructure(savedStateHandle[AutofillActivity.EXTRA_BUNDLE])) {
            "AutofillActivity was started without a parsed structure"
        }
    private val detectedPaymentMethod = detectPaymentMethod()

    private val _dataset = MutableSharedFlow<Dataset>()
    val dataset = _dataset.asSharedFlow()

    private val viewModelState = MutableStateFlow(
        AutofillViewModelState(
            isLoading = true,
        ),
    )

    private val searchResults: MutableStateFlow<CombinedPaymentMethods?> = MutableStateFlow(null)

    private val paymentMethodFlow = getPaymentMethodsUseCase.getPaymentMethods()
        // Filter payment methods to only show the detected payment method
        .map { result ->
            result.map { combinedPaymentMethods ->
                when (detectedPaymentMethod) {
                    PaymentMethodType.CREDIT_CARD -> CombinedPaymentMethods(
                        favoriteCreditCards = combinedPaymentMethods.favoriteCreditCards,
                        creditCards = combinedPaymentMethods.creditCards,
                    )

                    PaymentMethodType.UNKNOWN -> combinedPaymentMethods

                    else -> {
                        val targets = detectedPaymentMethod.autofillTargets
                        fun PaymentMethodEntry.canFill() = AutofillFieldMapping.values(this, targets).isNotEmpty()
                        CombinedPaymentMethods(
                            favoriteEntries = combinedPaymentMethods.favoriteEntries.filter { it.canFill() },
                            paymentMethods = combinedPaymentMethods.paymentMethods.mapNotNull { method ->
                                val entries = method.entries.filter { it.canFill() }
                                method.copy(entries = entries).takeIf { entries.isNotEmpty() }
                            },
                        )
                    }
                }
            }
        }
        .onEach { viewModelState.update { it.copy(isLoading = false) } }

    val uiState: StateFlow<AutofillUIState> = combine(
        viewModelState,
        paymentMethodFlow,
        searchResults,
    ) { viewModelState, paymentMethods, searchResults ->
        if (searchResults != null) {
            viewModelState.copy(paymentMethods = searchResults)
        } else {
            paymentMethods.fold(
                onSuccess = {
                    backupPaymentMethods = it
                    viewModelState.copy(paymentMethods = it)
                },
                onFailure = {
                    Log.e("MainViewModel", "Failed to fetch payment methods.", it)
                    viewModelState.copy(hasError = true)
                },
            )
        }
    }
        .map { it.toUIState() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, viewModelState.value.toUIState())

    private var backupPaymentMethods = viewModelState.value.paymentMethods

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            getPaymentMethodsUseCase.load()
        }
    }

    fun onQueryChange(query: String) {
        viewModelState.update { it.copy(query = query) }
        // Otherwise a slower search for an older query could finish last and overwrite the results.
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            searchResults.update {
                if (query.isNotBlank()) {
                    CombinedPaymentMethods(
                        creditCards = searchUseCase.searchCreditCards(query, backupPaymentMethods.creditCards),
                        paymentMethods = searchUseCase.searchPaymentMethods(query, backupPaymentMethods.paymentMethods),
                    )
                } else {
                    null
                }
            }
        }
    }

    fun onFavoriteClick(item: TestDataItem, isFavorite: Boolean) {
        viewModelScope.launch {
            if (isFavorite) {
                favoriteItemUseCase.favorite(item)
            } else {
                favoriteItemUseCase.unfavorite(item)
            }
        }
    }

    fun onPaymentMethodClick(item: TestDataItem) {
        val dataset = createDatasetUseCase.createDataset(item, parsedStructure)
        viewModelScope.launch {
            _dataset.emit(dataset)
        }
    }

    private fun detectPaymentMethod(): PaymentMethodType {
        return with(parsedStructure) {
            when {
                creditCardNumberId != null ||
                    creditCardExpiryDateId != null ||
                    creditCardSecurityCodeId != null -> PaymentMethodType.CREDIT_CARD

                giftCardNumberId != null ||
                    giftCardPinId != null -> PaymentMethodType.GIFT_CARD

                upiVpaId != null -> PaymentMethodType.UPI

                usernameId != null ||
                    passwordId != null -> PaymentMethodType.USERNAME_PASSWORD

                else -> PaymentMethodType.UNKNOWN
            }
        }
    }
}

private data class AutofillViewModelState(
    val isLoading: Boolean = false,
    val query: String = "",
    val paymentMethods: CombinedPaymentMethods = CombinedPaymentMethods(),
    val hasError: Boolean = false,
) {

    fun toUIState() = when {
        hasError -> AutofillUIState.Error(
            isLoading = isLoading,
            query = query,
        )

        paymentMethods.isEmpty() -> AutofillUIState.Empty(
            isLoading = isLoading,
            query = query,
        )

        else -> AutofillUIState.Content(
            isLoading = isLoading,
            query = query,
            paymentMethods = paymentMethods,
        )
    }
}
