package com.adyen.testcards.autofill

import android.service.autofill.Dataset
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adyen.testcards.data.FavoriteRepository
import com.adyen.testcards.domain.AutofillFieldMapping
import com.adyen.testcards.domain.AutofillTarget
import com.adyen.testcards.domain.CombinedPaymentMethods
import com.adyen.testcards.domain.CreateDatasetUseCase
import com.adyen.testcards.domain.GetPaymentMethodsUseCase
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

    // The form's fields of the first payment method type that the form has fields for.
    private val fillTargets: Set<AutofillTarget> = parsedStructure.targets().let { formTargets ->
        PaymentMethodType.entries
            .firstNotNullOfOrNull { type -> type.autofillTargets.intersect(formTargets).takeIf { it.isNotEmpty() } }
            .orEmpty()
    }

    private val _dataset = MutableSharedFlow<Dataset>()
    val dataset = _dataset.asSharedFlow()

    private val browser = PaymentMethodBrowser(
        getPaymentMethodsUseCase,
        searchUseCase,
        favoriteRepository,
        viewModelScope,
        // The browser starts right away, so fillTargets is passed in here: the compiler then checks that it's
        // initialized first, instead of the filter reading it later.
        filter = fillableItems(fillTargets),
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
     * Returns a filter that only keeps the items that can fill at least one of the [targets].
     */
    private fun fillableItems(targets: Set<AutofillTarget>) = { paymentMethods: CombinedPaymentMethods ->
        fun TestDataItem.canFill() = AutofillFieldMapping.values(this, targets).isNotEmpty()
        CombinedPaymentMethods(
            favoriteCreditCards = paymentMethods.favoriteCreditCards.filter { it.canFill() },
            favoriteEntries = paymentMethods.favoriteEntries.filter { it.canFill() },
            creditCards = paymentMethods.creditCards.mapNotNull { group ->
                val items = group.items.filter { it.canFill() }
                group.copy(items = items).takeIf { items.isNotEmpty() }
            },
            paymentMethods = paymentMethods.paymentMethods.mapNotNull { method ->
                val entries = method.entries.filter { it.canFill() }
                method.copy(entries = entries).takeIf { entries.isNotEmpty() }
            },
        )
    }
}
