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
    }

    @Test
    fun `maps credit cards`() = runBlocking {
        val visa = repository.getCreditCards().single { it.group == "Visa" }.toDomain()
        assertTrue(visa.items.any { it.number == "4111 1111 4555 1142" })
    }

    @Test
    fun `maps gift cards from both gift card tables`() = runBlocking {
        val giftCards = repository.getGiftCards()
        assertTrue(giftCards.any { it.number == "6036280000000000000" && it.type == "Givex gift card" })
        assertTrue(giftCards.any { it.number == "6064365010000000000" && it.securityCode == "73737" })
    }

    @Test
    fun `maps IBANs`() = runBlocking {
        val iban = repository.getIBANs().first { it.iban == "NL13TEST0123456789" }
        assertEquals("A. Klaassen", iban.holderName)
        assertEquals("NL", iban.issuingCountry)
    }

    @Test
    fun `maps UPIs from the manual overrides`() = runBlocking {
        assertEquals(
            listOf("testvpa@icici", "billdesk@upi"),
            repository.getUPIs().map { it.virtualPaymentAddress },
        )
    }

    @Test
    fun `maps username passwords that the app shipped before`() = runBlocking {
        val usernamePasswords = repository.getUsernamePasswords()
        val alipay = usernamePasswords.single { it.username == "forex_1698906295803@alitest.com" }
        assertEquals("111111", alipay.password)
        assertEquals("a111111", usernamePasswords.single { it.username == "hkbuyer_9709@alitest.com" }.password)
        listOf("u83646180", "u83188312", "u92721594", "u91902655").forEach { username ->
            assertTrue(username, usernamePasswords.any { it.username == username })
        }
    }

    @Test
    fun `username password list keys are unique`() = runBlocking {
        val keys = repository.getUsernamePasswords().map { it.username + it.type }
        assertEquals(keys.size, keys.toSet().size)
    }
}
