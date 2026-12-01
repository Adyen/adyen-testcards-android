package com.adyen.testcards.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class FakeFavoriteRepository(
    creditCards: Set<String> = emptySet(),
    paymentMethodEntries: Set<String> = emptySet(),
) : FavoriteRepository {

    private val favorites = MutableStateFlow(FavoriteData(creditCards, paymentMethodEntries))

    override fun getFavorites(): Flow<FavoriteData> = favorites

    override suspend fun storeCreditCard(id: String) =
        favorites.update { it.copy(creditCards = it.creditCards + id) }

    override suspend fun removeCreditCard(id: String) =
        favorites.update { it.copy(creditCards = it.creditCards - id) }

    override suspend fun storePaymentMethodEntry(id: String) =
        favorites.update { it.copy(paymentMethodEntries = it.paymentMethodEntries + id) }

    override suspend fun removePaymentMethodEntry(id: String) =
        favorites.update { it.copy(paymentMethodEntries = it.paymentMethodEntries - id) }
}
