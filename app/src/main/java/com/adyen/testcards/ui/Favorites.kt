package com.adyen.testcards.ui

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.adyen.testcards.domain.CreditCard
import com.adyen.testcards.domain.PaymentMethodEntry
import com.adyen.testcards.domain.TestDataItem

internal fun LazyListScope.favoritesSection(
    title: String,
    creditCards: List<CreditCard>,
    entries: List<PaymentMethodEntry>,
    onFavoriteClick: (TestDataItem, Boolean) -> Unit,
    onItemClick: ((TestDataItem) -> Unit)? = null,
) {
    sectionHeader(key = "Favorites", title = title) {
        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(36.dp, 24.dp),
        )
    }

    segmentedItems<TestDataItem>(
        items = creditCards + entries,
        key = { item ->
            when (item) {
                is CreditCard -> "fav" + item.number
                is PaymentMethodEntry -> "fav" + item.id
            }
        },
        contentType = { item ->
            when (item) {
                is CreditCard -> CREDIT_CARD_CONTENT_TYPE
                is PaymentMethodEntry -> PAYMENT_METHOD_ENTRY_CONTENT_TYPE
            }
        },
    ) { item, shapes, modifier ->
        when (item) {
            is CreditCard -> CreditCard(
                card = item,
                shapes = shapes,
                onFavoriteClick = onFavoriteClick,
                onClick = onItemClick,
                modifier = modifier,
            )

            is PaymentMethodEntry -> PaymentMethodEntry(
                entry = item,
                shapes = shapes,
                onFavoriteClick = onFavoriteClick,
                onClick = onItemClick,
                modifier = modifier,
            )
        }
    }
}
