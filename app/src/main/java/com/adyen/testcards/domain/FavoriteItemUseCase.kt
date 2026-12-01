package com.adyen.testcards.domain

import com.adyen.testcards.data.FavoriteRepository
import javax.inject.Inject

internal class FavoriteItemUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository,
) {

    suspend fun favorite(item: Any) {
        when (item) {
            is CreditCard -> favoriteRepository.storeCreditCard(item.number)
            is PaymentMethodEntry -> favoriteRepository.storePaymentMethodEntry(item.id)
        }
    }

    suspend fun unfavorite(item: Any) {
        when (item) {
            is CreditCard -> favoriteRepository.removeCreditCard(item.number)
            is PaymentMethodEntry -> favoriteRepository.removePaymentMethodEntry(item.id)
        }
    }
}
