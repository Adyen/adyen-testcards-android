package com.adyen.testcards.autofill

import android.service.autofill.Dataset
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adyen.testcards.data.FavoriteRepository
import com.adyen.testcards.domain.AutofillFieldMapping
import com.adyen.testcards.domain.CombinedPaymentMethods
import com.adyen.testcards.domain.CreateDatasetUseCase
import com.adyen.testcards.domain.GetPaymentMethodsUseCase
import com.adyen.testcards.domain.PaymentMethodEntry
import com.adyen.testcards.domain.PaymentMethodType
import com.adyen.testcards.domain.SearchUseCase
import com.adyen.testcards.domain.TestDataItem
import com.adyen.testcards.ui.PaymentMethodBrowser
import com.adyen.testcards.ui.PaymentMethodsUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class AutofillViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getPaymentMethodsUseCase: GetPaymentMethodsUseCase,
    searchUseCase: SearchUseCase,
    favoriteRepository: FavoriteRepository,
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

    private val browser = PaymentMethodBrowser(
        getPaymentMethodsUseCase,
        searchUseCase,
        favoriteRepository,
        viewModelScope,
        filter = ::fillableItems,
    )

    val uiState: StateFlow<PaymentMethodsUIState> = browser.uiState

    fun onQueryChange(query: String) = browser.onQueryChange(query)

    fun onFavoriteClick(item: TestDataItem, isFavorite: Boolean) = browser.onFavoriteClick(item, isFavorite)

    fun onPaymentMethodClick(item: TestDataItem) {
        val dataset = createDatasetUseCase.createDataset(item, parsedStructure)
        viewModelScope.launch {
            _dataset.emit(dataset)
        }
    }

    /**
     * Only keeps the items of the detected payment method that can fill the form.
     */
    private fun fillableItems(paymentMethods: CombinedPaymentMethods): CombinedPaymentMethods =
        when (detectedPaymentMethod) {
            PaymentMethodType.CREDIT_CARD -> CombinedPaymentMethods(
                favoriteCreditCards = paymentMethods.favoriteCreditCards,
                creditCards = paymentMethods.creditCards,
            )

            PaymentMethodType.UNKNOWN -> paymentMethods

            else -> {
                val targets = detectedPaymentMethod.autofillTargets
                fun PaymentMethodEntry.canFill() = AutofillFieldMapping.values(this, targets).isNotEmpty()
                CombinedPaymentMethods(
                    favoriteEntries = paymentMethods.favoriteEntries.filter { it.canFill() },
                    paymentMethods = paymentMethods.paymentMethods.mapNotNull { method ->
                        val entries = method.entries.filter { it.canFill() }
                        method.copy(entries = entries).takeIf { entries.isNotEmpty() }
                    },
                )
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
