package com.adyen.testcards.data

import androidx.datastore.core.DataStore
import com.adyen.testcards.domain.CreditCard
import com.adyen.testcards.domain.PaymentMethodEntry
import com.adyen.testcards.domain.TestDataItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

internal interface FavoriteRepository {

    fun getFavorites(): Flow<FavoriteData>

    suspend fun setFavorite(item: TestDataItem, isFavorite: Boolean)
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

    // Cards are stored by number and payment method entries by ID.
    override suspend fun setFavorite(item: TestDataItem, isFavorite: Boolean) {
        favoritesDataStore.updateData { stored ->
            when (item) {
                is CreditCard -> stored.toBuilder()
                    .clearCreditCards()
                    .addAllCreditCards(stored.creditCardsList.withFavorite(item.number, isFavorite))
                    .build()

                is PaymentMethodEntry -> stored.toBuilder()
                    .clearPaymentMethodEntries()
                    .addAllPaymentMethodEntries(stored.paymentMethodEntriesList.withFavorite(item.id, isFavorite))
                    .build()
            }
        }
    }

    private fun List<String>.withFavorite(id: String, isFavorite: Boolean): List<String> =
        filterNot { it == id } + listOfNotNull(id.takeIf { isFavorite })
}
