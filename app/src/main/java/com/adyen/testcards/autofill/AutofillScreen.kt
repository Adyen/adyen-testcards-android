package com.adyen.testcards.autofill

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
import com.adyen.testcards.ui.PaymentMethodsContent
import com.adyen.testcards.ui.PaymentMethodsUIState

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

            PaymentMethodsContent(
                uiState = uiState,
                onFavoriteClick = onFavoriteClick,
                contentPadding = PaddingValues(),
                onItemClick = onPaymentMethodClick,
            )
        }
    }
}
