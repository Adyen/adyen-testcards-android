package com.adyen.testcards.data

import com.adyen.testcards.domain.CreditCard
import com.adyen.testcards.domain.PaymentMethodEntry
import com.adyen.testcards.domain.TestDataItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class FakeFavoriteRepository(
    creditCards: Set<String> = emptySet(),
    paymentMethodEntries: Set<String> = emptySet(),
) : FavoriteRepository {

    private val favorites = MutableStateFlow(FavoriteData(creditCards, paymentMethodEntries))

    override fun getFavorites(): Flow<FavoriteData> = favorites

    override suspend fun setFavorite(item: TestDataItem, isFavorite: Boolean) = favorites.update {
        when (item) {
            is CreditCard -> it.copy(creditCards = it.creditCards.with(item.number, isFavorite))
            is PaymentMethodEntry -> it.copy(paymentMethodEntries = it.paymentMethodEntries.with(item.id, isFavorite))
        }
    }

    private fun Set<String>.with(id: String, isFavorite: Boolean) = if (isFavorite) this + id else this - id
}
