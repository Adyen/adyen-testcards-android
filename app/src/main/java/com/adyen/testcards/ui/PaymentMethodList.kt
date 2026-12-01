package com.adyen.testcards.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import com.adyen.testcards.R
import com.adyen.testcards.domain.CombinedPaymentMethods
import com.adyen.testcards.domain.TestDataItem

/**
 * The list of favorites, credit cards and other payment methods.
 *
 * @param query The current search query. The list scrolls back to the top when it changes, so the first results are
 * visible.
 * @param footer Items added after all payment methods.
 */
@Composable
internal fun PaymentMethodList(
    paymentMethods: CombinedPaymentMethods,
    query: String,
    onFavoriteClick: (TestDataItem, Boolean) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onItemClick: ((TestDataItem) -> Unit)? = null,
    footer: LazyListScope.() -> Unit = {},
) {
    val listState = rememberLazyListState()
    LaunchedEffect(query) { listState.scrollToItem(0) }

    // Read once for the whole list instead of in the favorite button of every row.
    val hapticFeedback = LocalHapticFeedback.current
    val onFavoriteToggle: (TestDataItem, Boolean) -> Unit = { item, isFavorite ->
        hapticFeedback.performHapticFeedback(
            if (isFavorite) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff,
        )
        onFavoriteClick(item, isFavorite)
    }

    // Resolved here, because the list content below isn't composable.
    val favoritesTitle = stringResource(R.string.favorites)
    val creditCardsTitle = stringResource(R.string.credit_cards)

    LazyColumn(state = listState, contentPadding = contentPadding, modifier = modifier.fillMaxSize()) {
        if (paymentMethods.hasFavorites()) {
            favoritesSection(
                favoritesTitle,
                paymentMethods.favoriteCreditCards,
                paymentMethods.favoriteEntries,
                onFavoriteToggle,
                onItemClick
            )
        }

        if (paymentMethods.creditCards.isNotEmpty()) {
            creditCardSection(creditCardsTitle, paymentMethods.creditCards, onFavoriteToggle, onItemClick)
        }

        paymentMethods.paymentMethods.forEach { paymentMethod ->
            paymentMethodSection(paymentMethod, onFavoriteToggle, onItemClick)
        }

        footer()
    }
}
