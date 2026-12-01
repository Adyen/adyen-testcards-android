package com.adyen.testcards.domain

import com.adyen.testcards.data.BundledTestData
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AutofillFieldMappingTest {

    private val paymentMethods = runBlocking { BundledTestData.getTestData().paymentMethods.map { it.toDomain() } }

    private fun entryWithValue(value: String) =
        paymentMethods.flatMap { it.entries }.first { entry -> entry.fields.any { it.value == value } }

    @Test
    fun `every mapped field exists in the bundled test data`() {
        val existing = paymentMethods.flatMap { method ->
            method.entries.flatMap { it.fields }.map { method.id to it.key }
        }
        val missing = AutofillFieldMapping.mapping.keys - existing.toSet()
        assertTrue("Mapped fields missing from test-data.json (renamed in the docs?): $missing", missing.isEmpty())
    }

    @Test
    fun `fills gift card number and PIN`() {
        val values = AutofillFieldMapping.values(entryWithValue("6064365010000000000"), AutofillTarget.entries.toSet())

        assertEquals(
            mapOf(
                AutofillTarget.GIFT_CARD_NUMBER to "6064365010000000000",
                AutofillTarget.GIFT_CARD_PIN to "73737",
            ),
            values,
        )
    }

    @Test
    fun `fills a number for gift card security codes that accept any value`() {
        val values = AutofillFieldMapping.values(entryWithValue("6036280000000000000"), AutofillTarget.entries.toSet())

        assertEquals(
            mapOf(
                AutofillTarget.GIFT_CARD_NUMBER to "6036280000000000000",
                AutofillTarget.GIFT_CARD_PIN to "100",
            ),
            values,
        )
    }

    @Test
    fun `fills UPI virtual payment address`() {
        val values = AutofillFieldMapping.values(entryWithValue("testvpa@icici"), AutofillTarget.entries.toSet())

        assertEquals(mapOf(AutofillTarget.UPI_VPA to "testvpa@icici"), values)
    }

    @Test
    fun `fills username and password`() {
        val alipay = AutofillFieldMapping.values(
            entryWithValue("hkbuyer_9709@alitest.com"),
            AutofillTarget.entries.toSet()
        )
        val payByBank = AutofillFieldMapping.values(entryWithValue("u83646180"), AutofillTarget.entries.toSet())

        assertEquals(
            mapOf(AutofillTarget.USERNAME to "hkbuyer_9709@alitest.com", AutofillTarget.PASSWORD to "a111111"),
            alipay,
        )
        assertEquals(mapOf(AutofillTarget.USERNAME to "u83646180", AutofillTarget.PASSWORD to "rlf446"), payByBank)
    }

    @Test
    fun `only returns requested targets`() {
        val values = AutofillFieldMapping.values(entryWithValue("u83646180"), setOf(AutofillTarget.UPI_VPA))

        assertTrue(values.isEmpty())
    }

    @Test
    fun `does not fill unmapped payment methods`() {
        val values = AutofillFieldMapping.values(entryWithValue("40308669"), AutofillTarget.entries.toSet())

        assertTrue(values.isEmpty())
    }

    private val card = CreditCard("4111 1111 4555 1142", "03/30", "737", "NL", is3DS = false)

    @Test
    fun `fills card number without spaces, expiry date and security code`() {
        val values = AutofillFieldMapping.values(card, AutofillTarget.entries.toSet())

        assertEquals(
            mapOf(
                AutofillTarget.CREDIT_CARD_NUMBER to "4111111145551142",
                AutofillTarget.CREDIT_CARD_EXPIRY_DATE to "03/30",
                AutofillTarget.CREDIT_CARD_SECURITY_CODE to "737",
            ),
            values,
        )
    }

    @Test
    fun `does not fill the security code of cards without one`() {
        val values = AutofillFieldMapping.values(card.copy(securityCode = null), AutofillTarget.entries.toSet())

        assertEquals(setOf(AutofillTarget.CREDIT_CARD_NUMBER, AutofillTarget.CREDIT_CARD_EXPIRY_DATE), values.keys)
    }

    @Test
    fun `only returns requested card targets`() {
        val values = AutofillFieldMapping.values(card, setOf(AutofillTarget.CREDIT_CARD_SECURITY_CODE))

        assertEquals(mapOf(AutofillTarget.CREDIT_CARD_SECURITY_CODE to "737"), values)
    }
}
