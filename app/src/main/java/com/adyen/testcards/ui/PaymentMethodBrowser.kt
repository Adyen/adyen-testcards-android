package com.adyen.testcards.ui

import android.util.Log
import com.adyen.testcards.data.FavoriteRepository
import com.adyen.testcards.domain.CombinedPaymentMethods
import com.adyen.testcards.domain.GetPaymentMethodsUseCase
import com.adyen.testcards.domain.SearchUseCase
import com.adyen.testcards.domain.TestDataItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Lists the payment methods with their favorites, and searches them, for the screens that show the list.
 *
 * @param scope The scope the state is kept in, usually the view model's scope.
 * @param filter Applied to the payment methods before they are searched, for example to only show what can fill a
 * form.
 * @param onError Called when the payment methods can't be loaded.
 */
internal class PaymentMethodBrowser(
    getPaymentMethodsUseCase: GetPaymentMethodsUseCase,
    private val searchUseCase: SearchUseCase,
    private val favoriteRepository: FavoriteRepository,
    private val scope: CoroutineScope,
    filter: (CombinedPaymentMethods) -> CombinedPaymentMethods = { it },
    onError: (Throwable) -> Unit = { Log.e(TAG, "Failed to load payment methods.", it) },
) {

    private val query = MutableStateFlow("")

    // The search runs on the latest payment methods, so changes to the favorites show up in the results. A new query
    // or change cancels the search that is still running.
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<PaymentMethodsUIState> =
        combine(getPaymentMethodsUseCase.getPaymentMethods(), query, ::Pair)
            .mapLatest { (result, query) ->
                result.fold(
                    onSuccess = { toUIState(query, search(filter(it), query)) },
                    onFailure = {
                        onError(it)
                        PaymentMethodsUIState.Error(query)
                    },
                )
            }
            .stateIn(scope, SharingStarted.Eagerly, PaymentMethodsUIState.Loading(query.value))

    fun onQueryChange(query: String) {
        this.query.value = query
    }

    fun onFavoriteClick(item: TestDataItem, isFavorite: Boolean) {
        scope.launch { favoriteRepository.setFavorite(item, isFavorite) }
    }

    // Search results don't include the favorites section.
    private suspend fun search(paymentMethods: CombinedPaymentMethods, query: String): CombinedPaymentMethods =
        if (query.isBlank()) {
            paymentMethods
        } else {
            CombinedPaymentMethods(
                creditCards = searchUseCase.searchCreditCards(query, paymentMethods.creditCards),
                paymentMethods = searchUseCase.searchPaymentMethods(query, paymentMethods.paymentMethods),
            )
        }

    private fun toUIState(query: String, paymentMethods: CombinedPaymentMethods): PaymentMethodsUIState =
        if (paymentMethods.isEmpty()) {
            PaymentMethodsUIState.Empty(query)
        } else {
            PaymentMethodsUIState.Content(query, paymentMethods)
        }

    companion object {
        private const val TAG = "PaymentMethodBrowser"
    }
}
