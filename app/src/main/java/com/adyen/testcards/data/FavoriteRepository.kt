package com.adyen.testcards.data

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

internal interface FavoriteRepository {

    fun getFavorites(): Flow<FavoriteData>

    suspend fun storeCreditCard(id: String)

    suspend fun removeCreditCard(id: String)

    suspend fun storePaymentMethodEntry(id: String)

    suspend fun removePaymentMethodEntry(id: String)
}

@Singleton
internal class DefaultFavoriteRepository @Inject constructor(
    private val favoritesDataStore: DataStore<StoredFavorites>,
) : FavoriteRepository {

    override fun getFavorites(): Flow<FavoriteData> = favoritesDataStore.data
        .map {
            FavoriteData(
                creditCards = it.creditCardsList.toSet(),
                paymentMethodEntries = it.paymentMethodEntriesList.toSet(),
            )
        }

    override suspend fun storeCreditCard(id: String) {
        favoritesDataStore.updateData { preferences ->
            preferences.toBuilder()
                .addCreditCards(id)
                .build()
        }
    }

    override suspend fun removeCreditCard(id: String) {
        favoritesDataStore.updateData { preferences ->
            val filtered = preferences.creditCardsList.filterNot { it == id }
            preferences.toBuilder()
                .clearCreditCards()
                .addAllCreditCards(filtered)
                .build()
        }
    }

    override suspend fun storePaymentMethodEntry(id: String) {
        favoritesDataStore.updateData { preferences ->
            preferences.toBuilder()
                .addPaymentMethodEntries(id)
                .build()
        }
    }

    override suspend fun removePaymentMethodEntry(id: String) {
        favoritesDataStore.updateData { preferences ->
            val filtered = preferences.paymentMethodEntriesList.filterNot { it == id }
            preferences.toBuilder()
                .clearPaymentMethodEntries()
                .addAllPaymentMethodEntries(filtered)
                .build()
        }
    }
}
