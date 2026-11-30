package com.adyen.testcards.sync

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CardPageParserTest {

    private val groups = CardPageParser.parse(Fixtures.cardPage)
    private val cards = groups.flatMap { group -> group.items.map { group.group to it } }

    private fun card(number: String) = cards.single { it.second.number == number }

    @Test
    fun `creates a group per card brand section`() {
        val names = groups.map { it.group }
        assertTrue("Visa" in names)
        assertTrue("Mastercard" in names)
        assertTrue("American Express (Amex)" in names)
        assertFalse("Encrypted card details" in names)
        assertFalse("3D Secure 2" in names)
    }

    @Test
    fun `maps sections to logos known by the app`() {
        assertEquals("mc", groups.single { it.group == "Mastercard" }.logo)
        assertEquals("cup", groups.single { it.group == "China UnionPay" }.logo)
        assertEquals("card", groups.single { it.group == "Eftpos" }.logo)
    }

    @Test
    fun `parses card fields`() {
        val (_, amex) = card("3700 0000 0000 002")
        assertEquals("03/30", amex.expiry)
        assertEquals("7373", amex.securityCode)
        assertEquals("NL", amex.country)
        assertFalse(amex.secure3DS)
    }

    @Test
    fun `strips footnotes and inline labels from card numbers`() {
        card("4871 0499 9999 9910")
        card("4111 1111 4555 1142")
    }

    @Test
    fun `skips tables without card numbers`() {
        assertTrue(cards.none { it.second.number == "123456" || it.second.number == "Mobile" })
    }

    @Test
    fun `flags 3DS cards that are already listed`() {
        assertTrue(card("4871 0499 9999 9910").second.secure3DS)
    }

    @Test
    fun `adds 3DS-only cards to the matching brand group`() {
        val (group, amex3DS) = card("3714 4963 5398 431")
        assertEquals("American Express (Amex)", group)
        assertTrue(amex3DS.secure3DS)
        assertEquals("JCB", card("3566 1111 1111 1113").first)
        assertEquals("China UnionPay", card("6250 9470 0000 0014").first)
    }

    @Test
    fun `uses n-a when the card has no country or security code`() {
        val (_, uatp) = card("1354 1001 4004 955")
        assertEquals("n/a", uatp.country)
        assertEquals("n/a", uatp.securityCode)
    }

    @Test
    fun `normalizes expiry dates`() {
        assertEquals("03/30", CardPageParser.normalizeExpiry("03/2030"))
        assertEquals("03/30", CardPageParser.normalizeExpiry("03/30"))
        assertEquals("Any", CardPageParser.normalizeExpiry("Any"))
    }

    @Test
    fun `normalizes security codes`() {
        assertEquals("737", CardPageParser.normalizeSecurityCode("737"))
        assertEquals("737", CardPageParser.normalizeSecurityCode("BCMC: None Mastercard: 737"))
        assertEquals("n/a", CardPageParser.normalizeSecurityCode("None"))
        assertEquals("n/a", CardPageParser.normalizeSecurityCode("Not applicable"))
    }
}
