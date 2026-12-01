package com.adyen.testcards.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultPaymentMethodRepositoryTest {

    private val repository = DefaultPaymentMethodRepository(BundledTestData)

    @Test
    fun `bundled test data parses and contains cards and payment methods`() = runBlocking {
        val testData = BundledTestData.getTestData()
        assertTrue(testData.cardGroups.isNotEmpty())
        assertTrue(testData.paymentMethods.isNotEmpty())
        assertTrue(testData.cardGroups.all { it.items.isNotEmpty() })
        assertTrue(testData.paymentMethods.all { it.entries.isNotEmpty() })
    }

    @Test
    fun `maps credit cards`() = runBlocking {
        val visa = repository.getCreditCards().single { it.group == "Visa" }.toDomain()
        assertTrue(visa.items.any { it.number == "4111 1111 4555 1142" })
    }

    @Test
    fun `maps payment methods`() = runBlocking {
        val bacs = repository.getPaymentMethods().single { it.id == "bacs" }.toDomain()
        val entry = bacs.entries.single()
        assertEquals("BACS", entry.methodName)
        assertEquals("bacs", entry.methodId)
        assertEquals(listOf("David Archer", "40308669", "560036"), entry.fields.map { it.value })
    }

    @Test
    fun `entry IDs are unique across payment methods`() = runBlocking {
        val ids = repository.getPaymentMethods().flatMap { it.entries }.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }
}
