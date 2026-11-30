package com.adyen.testcards.domain

import com.adyen.testcards.data.FavoriteData
import com.adyen.testcards.data.FavoriteRepository
import com.adyen.testcards.data.PaymentMethodRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

internal class GetPaymentMethodsUseCase @Inject constructor(
    private val paymentMethodRepository: PaymentMethodRepository,
    favoriteRepository: FavoriteRepository,
) {

    private val paymentMethods = MutableSharedFlow<Result<PaymentMethods>>(replay = 1)

    private val combined: Flow<Result<CombinedPaymentMethods>> = combine(
        paymentMethods,
        favoriteRepository.getFavorites(),
    ) { paymentMethods, favoriteData ->
        paymentMethods.map { combinePaymentMethods(it, favoriteData) }
    }

    fun getPaymentMethods(): Flow<Result<CombinedPaymentMethods>> = combined

    suspend fun load() {
        paymentMethods.emit(fetchPaymentMethods())
    }

    private suspend fun fetchPaymentMethods(): Result<PaymentMethods> = try {
        Result.success(
            PaymentMethods(
                creditCards = paymentMethodRepository.getCreditCards().map { it.toDomain() },
                paymentMethods = paymentMethodRepository.getPaymentMethods().map { it.toDomain() },
            ),
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e)
    }

    private fun combinePaymentMethods(paymentMethods: PaymentMethods, favorites: FavoriteData): CombinedPaymentMethods {
        val favoriteCreditCards = mutableListOf<CreditCard>()
        val creditCards = paymentMethods.creditCards.map { group ->
            val items = group.items.map {
                val isFavorite = favorites.creditCards.contains(it.number)
                it.copy(isFavorite = isFavorite).also { mapped ->
                    if (isFavorite) favoriteCreditCards.add(mapped.copy(icon = group.icon))
                }
            }
            group.copy(items = items)
        }

        val favoriteEntries = mutableListOf<PaymentMethodEntry>()
        val methods = paymentMethods.paymentMethods.map { method ->
            val entries = method.entries.map {
                val isFavorite = favorites.paymentMethodEntries.contains(it.id)
                it.copy(isFavorite = isFavorite).also { mapped ->
                    if (isFavorite) favoriteEntries.add(mapped.copy(showIcon = true))
                }
            }
            method.copy(entries = entries)
        }

        return CombinedPaymentMethods(
            favoriteCreditCards = favoriteCreditCards,
            favoriteEntries = favoriteEntries,
            creditCards = creditCards,
            paymentMethods = methods,
        )
    }
}
