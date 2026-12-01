package com.adyen.testcards.main

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adyen.testcards.domain.CombinedPaymentMethods
import com.adyen.testcards.domain.FavoriteItemUseCase
import com.adyen.testcards.domain.GetPaymentMethodsUseCase
import com.adyen.testcards.domain.SearchUseCase
import com.adyen.testcards.domain.TestDataItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class MainViewModel @Inject constructor(
    private val searchUseCase: SearchUseCase,
    private val getPaymentMethodsUseCase: GetPaymentMethodsUseCase,
    private val favoriteItemUseCase: FavoriteItemUseCase,
) : ViewModel() {

    private val viewModelState = MutableStateFlow(
        MainViewModelState(
            isLoading = true,
        ),
    )

    private val searchResults: MutableStateFlow<CombinedPaymentMethods?> = MutableStateFlow(null)

    private val paymentMethodFlow = getPaymentMethodsUseCase.getPaymentMethods()
        .onEach { viewModelState.update { it.copy(isLoading = false) } }

    val uiState: StateFlow<MainUIState> = combine(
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
                    Log.e("MainViewModel", "Failed to load payment methods.", it)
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
}

private data class MainViewModelState(
    val isLoading: Boolean = false,
    val query: String = "",
    val hasError: Boolean = false,
    val paymentMethods: CombinedPaymentMethods = CombinedPaymentMethods(),
) {

    fun toUIState() = when {
        hasError -> MainUIState.Error(
            isLoading = isLoading,
            query = query,
        )

        paymentMethods.isEmpty() -> MainUIState.Empty(
            isLoading = isLoading,
            query = query,
        )

        else -> MainUIState.Content(
            isLoading = isLoading,
            query = query,
            paymentMethods = paymentMethods,
        )
    }
}
