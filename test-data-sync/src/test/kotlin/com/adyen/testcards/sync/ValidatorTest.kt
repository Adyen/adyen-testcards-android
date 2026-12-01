package com.adyen.testcards.sync

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorTest {

    private val card = Card(number = "4111 1111 1111 1111", expiry = "03/30", securityCode = "737", country = "NL")
    private val entry = Entry(id = "bacs:1", fields = listOf(Field("sort-code", "Sort Code", "560036")))
    private val valid = TestData(
        cardGroups = listOf(CardGroup("Visa", "visa", listOf(card))),
        paymentMethods = listOf(PaymentMethod("bacs", "BACS", listOf(entry))),
    )

    @Test
    fun `accepts valid data`() {
        assertEquals(emptyList<String>(), Validator.validate(valid, previous = valid, allowRemovals = false))
    }

    @Test
    fun `rejects empty data`() {
        assertEquals(2, Validator.validate(TestData(), previous = null, allowRemovals = false).size)
    }

    @Test
    fun `rejects invalid card numbers`() {
        val data = valid.copy(cardGroups = listOf(CardGroup("Visa", "visa", listOf(card.copy(number = "Any")))))

        val problems = Validator.validate(data, previous = null, allowRemovals = false)

        assertTrue(problems.single().contains("invalid card number"))
    }

    @Test
    fun `rejects duplicate entry IDs`() {
        val data = valid.copy(paymentMethods = listOf(PaymentMethod("bacs", "BACS", listOf(entry, entry))))

        val problems = Validator.validate(data, previous = null, allowRemovals = false)

        assertTrue(problems.single().contains("duplicate entry ID"))
    }

    @Test
    fun `rejects removed groups and payment methods unless allowed`() {
        val previous = valid.copy(
            cardGroups = valid.cardGroups + CardGroup("JCB", "jcb", listOf(card)),
            paymentMethods = valid.paymentMethods + PaymentMethod("ach", "ACH", listOf(entry)),
        )

        assertEquals(2, Validator.validate(valid, previous, allowRemovals = false).size)
        assertEquals(emptyList<String>(), Validator.validate(valid, previous, allowRemovals = true))
    }

    @Test
    fun `summarizes changes`() {
        val previous = valid.copy(paymentMethods = emptyList())

        val summary = Validator.summarize(valid, previous)

        assertTrue(summary.contains("Cards: 1 (+0 / -0)"))
        assertTrue(summary.contains("Added payment method: bacs"))
    }
}
