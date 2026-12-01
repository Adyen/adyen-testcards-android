package com.adyen.testcards.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.adyen.testcards.domain.CombinedPaymentMethods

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
    onFavoriteClick: (Any, Boolean) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onItemClick: ((Any) -> Unit)? = null,
    footer: LazyListScope.() -> Unit = {},
) {
    val listState = rememberLazyListState()
    LaunchedEffect(query) { listState.scrollToItem(0) }

    LazyColumn(state = listState, contentPadding = contentPadding, modifier = modifier.fillMaxSize()) {
        if (paymentMethods.hasFavorites()) {
            favoritesSection(
                paymentMethods.favoriteCreditCards,
                paymentMethods.favoriteEntries,
                onFavoriteClick,
                onItemClick
            )
        }

        if (paymentMethods.creditCards.isNotEmpty()) {
            creditCardSection(paymentMethods.creditCards, onFavoriteClick, onItemClick)
        }

        paymentMethods.paymentMethods.forEach { paymentMethod ->
            paymentMethodSection(paymentMethod, onFavoriteClick, onItemClick)
        }

        footer()
    }
}
