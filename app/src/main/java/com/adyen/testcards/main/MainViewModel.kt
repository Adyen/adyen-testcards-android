package com.adyen.testcards.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adyen.testcards.data.FavoriteRepository
import com.adyen.testcards.domain.GetPaymentMethodsUseCase
import com.adyen.testcards.domain.SearchUseCase
import com.adyen.testcards.domain.TestDataItem
import com.adyen.testcards.ui.PaymentMethodBrowser
import com.adyen.testcards.ui.PaymentMethodsUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
internal class MainViewModel @Inject constructor(
    getPaymentMethodsUseCase: GetPaymentMethodsUseCase,
    searchUseCase: SearchUseCase,
    favoriteRepository: FavoriteRepository,
) : ViewModel() {

    private val browser = PaymentMethodBrowser(
        getPaymentMethodsUseCase,
        searchUseCase,
        favoriteRepository,
        viewModelScope,
    )

    val uiState: StateFlow<PaymentMethodsUIState> = browser.uiState

    fun onQueryChange(query: String) = browser.onQueryChange(query)

    fun onFavoriteClick(item: TestDataItem, isFavorite: Boolean) = browser.onFavoriteClick(item, isFavorite)
}
