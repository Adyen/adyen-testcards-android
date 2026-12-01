package com.adyen.testcards.autofill

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adyen.testcards.ui.AdyenSearchBar
import com.adyen.testcards.ui.EmptyState
import com.adyen.testcards.ui.ErrorState
import com.adyen.testcards.ui.creditCardSection
import com.adyen.testcards.ui.fadeThrough
import com.adyen.testcards.ui.favoritesSection
import com.adyen.testcards.ui.paymentMethodSection

@Composable
internal fun AutofillScreen(
    viewModel: AutofillViewModel,
    onDismiss: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AutofillScreen(
        uiState,
        onDismiss,
        viewModel::onQueryChange,
        viewModel::onFavoriteClick,
        viewModel::onPaymentMethodClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AutofillScreen(
    uiState: AutofillUIState,
    onDismiss: () -> Unit,
    onQueryChange: (String) -> Unit,
    onFavoriteClick: (Any, Boolean) -> Unit,
    onPaymentMethodClick: (Any) -> Unit,
) {
    val modalBottomSheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)

    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        sheetState = modalBottomSheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AdyenSearchBar(
                query = uiState.query,
                onQueryChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            )

            // Keyed on the kind of state, so the list only fades when switching to or from the empty or error state.
            AnimatedContent(
                targetState = uiState,
                contentKey = { it::class to it.isLoading },
                transitionSpec = { fadeThrough() },
                label = "autofill",
            ) { state ->
                when (state) {
                    is AutofillUIState.Content -> AutofillContent(state, onFavoriteClick, onPaymentMethodClick)
                    is AutofillUIState.Empty -> if (!state.isLoading) EmptyState(state.query)
                    is AutofillUIState.Error -> ErrorState()
                }
            }
        }
    }
}

@Composable
private fun AutofillContent(
    uiState: AutofillUIState.Content,
    onFavoriteClick: (Any, Boolean) -> Unit,
    onPaymentMethodClick: (Any) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        val paymentMethods = uiState.paymentMethods

        if (paymentMethods.hasFavorites()) {
            favoritesSection(
                paymentMethods.favoriteCreditCards,
                paymentMethods.favoriteEntries,
                onFavoriteClick,
                onPaymentMethodClick,
            )
        }

        if (paymentMethods.creditCards.isNotEmpty()) {
            creditCardSection(paymentMethods.creditCards, onFavoriteClick, onPaymentMethodClick)
        }

        paymentMethods.paymentMethods.forEach { paymentMethod ->
            paymentMethodSection(paymentMethod, onFavoriteClick, onPaymentMethodClick)
        }
    }
}
