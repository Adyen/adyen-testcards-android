package com.adyen.testcards.sync

import org.junit.Assert.assertEquals
import org.junit.Test

class ManualOverridesTest {

    private val field = Field(key = "username", label = "Username", value = "user")

    @Test
    fun `adds new payment methods and generates entry IDs`() {
        val manual =
            TestData(paymentMethods = listOf(PaymentMethod("upi", "UPI", listOf(Entry(fields = listOf(field))))))

        val merged = ManualOverrides.merge(TestData(), manual)

        val entry = merged.paymentMethods.single().entries.single()
        assertEquals(entryId("upi", null, listOf(field)), entry.id)
    }

    @Test
    fun `appends entries to existing payment methods without duplicates`() {
        val existing = Entry(id = "alipay:1", fields = listOf(field))
        val scraped = TestData(paymentMethods = listOf(PaymentMethod("alipay", "Alipay", listOf(existing))))
        val extra = Entry(id = "alipay:2", fields = listOf(field.copy(value = "other")))
        val manual = TestData(paymentMethods = listOf(PaymentMethod("alipay", "Alipay", listOf(existing, extra))))

        val merged = ManualOverrides.merge(scraped, manual)

        assertEquals(listOf("alipay:1", "alipay:2"), merged.paymentMethods.single().entries.map { it.id })
    }

    @Test
    fun `appends cards to existing groups without duplicates`() {
        val card = Card(number = "4111 1111 1111 1111", expiry = "03/30", securityCode = "737", country = "NL")
        val scraped = TestData(cardGroups = listOf(CardGroup("Visa", "visa", listOf(card))))
        val extra = card.copy(number = "4000 0000 0000 0002")
        val manual = TestData(cardGroups = listOf(CardGroup("Visa", "visa", listOf(card, extra))))

        val merged = ManualOverrides.merge(scraped, manual)

        assertEquals(listOf(card, extra), merged.cardGroups.single().items)
    }
}
