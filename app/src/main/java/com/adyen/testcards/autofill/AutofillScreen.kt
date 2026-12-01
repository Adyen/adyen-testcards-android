package com.adyen.testcards.autofill

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.adyen.testcards.domain.TestDataItem
import com.adyen.testcards.ui.AdyenSearchBar
import com.adyen.testcards.ui.EmptyState
import com.adyen.testcards.ui.ErrorState
import com.adyen.testcards.ui.PaymentMethodList
import com.adyen.testcards.ui.PaymentMethodsUIState
import com.adyen.testcards.ui.fadeThrough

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
    uiState: PaymentMethodsUIState,
    onDismiss: () -> Unit,
    onQueryChange: (String) -> Unit,
    onFavoriteClick: (TestDataItem, Boolean) -> Unit,
    onPaymentMethodClick: (TestDataItem) -> Unit,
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

            // Keyed on the kind of state, so the list only fades when it appears or switches to the empty or error state.
            AnimatedContent(
                targetState = uiState,
                contentKey = { it::class },
                transitionSpec = { fadeThrough() },
                label = "autofill",
            ) { state ->
                when (state) {
                    is PaymentMethodsUIState.Loading -> Unit
                    is PaymentMethodsUIState.Content -> AutofillContent(state, onFavoriteClick, onPaymentMethodClick)
                    is PaymentMethodsUIState.Empty -> EmptyState(state.query)
                    is PaymentMethodsUIState.Error -> ErrorState()
                }
            }
        }
    }
}

@Composable
private fun AutofillContent(
    uiState: PaymentMethodsUIState.Content,
    onFavoriteClick: (TestDataItem, Boolean) -> Unit,
    onPaymentMethodClick: (TestDataItem) -> Unit,
) {
    PaymentMethodList(
        paymentMethods = uiState.paymentMethods,
        query = uiState.query,
        onFavoriteClick = onFavoriteClick,
        onItemClick = onPaymentMethodClick,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
    )
}
