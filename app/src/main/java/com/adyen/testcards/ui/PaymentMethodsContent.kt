package com.adyen.testcards.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.adyen.testcards.domain.TestDataItem

/**
 * Shows the payment method list, or the empty or error state, for a [PaymentMethodsUIState].
 *
 * @param contentPadding Padding around the content, for example for the system bars. The list scrolls within it, so it
 * can be drawn behind the system bars.
 * @param footer Shown below the list, and at the bottom of the empty and error states.
 */
@Composable
internal fun PaymentMethodsContent(
    uiState: PaymentMethodsUIState,
    onFavoriteClick: (TestDataItem, Boolean) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onItemClick: ((TestDataItem) -> Unit)? = null,
    footer: (@Composable (Modifier) -> Unit)? = null,
) {
    // Keyed on the kind of state, so the list only fades when it appears or switches to the empty or error state.
    AnimatedContent(
        targetState = uiState,
        modifier = modifier,
        contentKey = { it::class },
        transitionSpec = { fadeThrough() },
        label = "paymentMethods",
    ) { state ->
        when (state) {
            is PaymentMethodsUIState.Loading -> Unit

            is PaymentMethodsUIState.Content -> PaymentMethodsListContent(
                state = state,
                onFavoriteClick = onFavoriteClick,
                onItemClick = onItemClick,
                contentPadding = contentPadding,
                footer = footer,
            )

            is PaymentMethodsUIState.Empty -> StatusContent(contentPadding, footer) { EmptyState(state.query) }

            is PaymentMethodsUIState.Error -> StatusContent(contentPadding, footer) { ErrorState() }
        }
    }
}

@Composable
private fun PaymentMethodsListContent(
    state: PaymentMethodsUIState.Content,
    onFavoriteClick: (TestDataItem, Boolean) -> Unit,
    onItemClick: ((TestDataItem) -> Unit)?,
    contentPadding: PaddingValues,
    footer: (@Composable (Modifier) -> Unit)?,
) {
    // The insets go into the content padding, so the list scrolls behind the system bars instead of being clipped.
    val layoutDirection = LocalLayoutDirection.current
    PaymentMethodList(
        paymentMethods = state.paymentMethods,
        query = state.query,
        onFavoriteClick = onFavoriteClick,
        onItemClick = onItemClick,
        contentPadding = PaddingValues(
            start = contentPadding.calculateStartPadding(layoutDirection) + 16.dp,
            top = contentPadding.calculateTopPadding(),
            end = contentPadding.calculateEndPadding(layoutDirection) + 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp,
        ),
        modifier = Modifier.consumeWindowInsets(contentPadding),
    ) {
        if (footer != null) {
            item(contentType = "Footer") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    footer(Modifier)
                }
            }
        }
    }
}

@Composable
private fun StatusContent(
    contentPadding: PaddingValues,
    footer: (@Composable (Modifier) -> Unit)?,
    status: @Composable () -> Unit,
) {
    Box(Modifier.padding(contentPadding)) {
        status()
        footer?.invoke(
            Modifier
                .padding(16.dp)
                .align(Alignment.BottomCenter),
        )
    }
}
