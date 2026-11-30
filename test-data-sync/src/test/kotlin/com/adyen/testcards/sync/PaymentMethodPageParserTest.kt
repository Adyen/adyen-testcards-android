package com.adyen.testcards.sync

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentMethodPageParserTest {

    private val methods = PaymentMethodPageParser.parse(Fixtures.paymentMethodPage)

    private fun method(id: String) = methods.single { it.id == id }

    @Test
    fun `creates payment methods from h2 sections and h3 sections with an ID`() {
        val ids = methods.map { it.id }
        assertTrue(
            ids.containsAll(listOf("ach", "alipay", "alipay-hong-kong", "bacs", "doku-wallet", "sepa-direct-debit"))
        )
        assertTrue("Sections without an ID get a slug of their heading", "blik" in ids)
    }

    @Test
    fun `skips the requirements section and sections without tables`() {
        val ids = methods.map { it.id }
        assertFalse("requirements" in ids)
        assertFalse("apple-pay" in ids)
        assertFalse("doku" in ids)
    }

    @Test
    fun `creates an entry per row with keyed fields`() {
        val bacs = method("bacs").entries.single()
        assertEquals(listOf("account-name", "account-number", "sort-code"), bacs.fields.map { it.key })
        assertEquals(listOf("Account name", "Account Number", "Sort Code"), bacs.fields.map { it.label })
        assertEquals(listOf("David Archer", "40308669", "560036"), bacs.fields.map { it.value })
        assertEquals(31, method("sepa-direct-debit").entries.size)
    }

    @Test
    fun `uses lower headings as entry context`() {
        val payByBank = method("paybybank").entries
        assertEquals(listOf("UK", "Germany", "France", "Finland"), payByBank.mapNotNull { it.context }.distinct())
        assertTrue(method("gift-cards").entries.any { it.context == "Intersolve test gift cards" })
        assertTrue(method("bacs").entries.all { it.context == null })
    }

    @Test
    fun `keeps credentials that are shared between contexts in every context`() {
        val sharedLogin = method("paybybank").entries.filter { entry -> entry.fields.any { it.value == "u92721594" } }
        assertEquals(listOf("UK", "Germany", "France", "Finland"), sharedLogin.map { it.context })
    }

    @Test
    fun `cleans header labels and emoji cells`() {
        val giftCard = method("gift-cards").entries.first()
        assertEquals("expiry-month-and-year", giftCard.fields.last().key)
        val billDesk = method("billdesk").entries.first()
        assertEquals("Yes", billDesk.fields.single { it.key == "3ds-enrolled" }.value)
    }

    @Test
    fun `generates stable and unique entry IDs`() {
        val again = PaymentMethodPageParser.parse(Fixtures.paymentMethodPage)
        assertEquals(methods.flatMap { it.entries }.map { it.id }, again.flatMap { it.entries }.map { it.id })
        methods.forEach { method ->
            assertEquals(method.entries.size, method.entries.map { it.id }.toSet().size)
            method.entries.forEach { assertTrue(it.id.matches(Regex("^${method.id}:[0-9a-f]{8}$"))) }
        }
    }
}
