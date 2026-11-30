package com.adyen.testcards.domain

import com.adyen.testcards.data.BundledTestData
import com.adyen.testcards.data.DefaultPaymentMethodRepository
import com.adyen.testcards.data.FakeFavoriteRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

class GetPaymentMethodsUseCaseTest {

    private suspend fun load(favoriteRepository: FakeFavoriteRepository): CombinedPaymentMethods {
        val useCase = GetPaymentMethodsUseCase(DefaultPaymentMethodRepository(BundledTestData), favoriteRepository)
        useCase.load()
        return withTimeout(5.seconds) { useCase.getPaymentMethods().first() }.getOrThrow()
    }

    @Test
    fun `loads cards and payment methods without favorites`() = runBlocking {
        val paymentMethods = load(FakeFavoriteRepository())

        assertTrue(paymentMethods.creditCards.isNotEmpty())
        assertTrue(paymentMethods.paymentMethods.isNotEmpty())
        assertFalse(paymentMethods.hasFavorites())
    }

    @Test
    fun `marks favorites and lists them with their icon`() = runBlocking {
        val bacsEntryId = BundledTestData.getTestData().paymentMethods.single { it.id == "bacs" }.entries.single().id

        val paymentMethods = load(
            FakeFavoriteRepository(
                creditCards = setOf("4111 1111 4555 1142"),
                paymentMethodEntries = setOf(bacsEntryId)
            ),
        )

        val favoriteCard = paymentMethods.favoriteCreditCards.single()
        assertEquals("4111 1111 4555 1142", favoriteCard.number)
        assertTrue(favoriteCard.isFavorite)
        assertTrue(favoriteCard.icon != null)

        val favoriteEntry = paymentMethods.favoriteEntries.single()
        assertEquals(bacsEntryId, favoriteEntry.id)
        assertTrue(favoriteEntry.isFavorite && favoriteEntry.showIcon)
        assertTrue(paymentMethods.paymentMethods.single { it.id == "bacs" }.entries.single().isFavorite)
    }
}
