package com.adyen.testcards.sync

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class HtmlTest {

    @Test
    fun `slugifies headers`() {
        assertEquals("account-owners-name", slugify("Account Owner's Name"))
        assertEquals("cvv2-cvc2", slugify("CVV2/CVC2"))
        assertEquals("boleto-bancario", slugify("Boleto Bancário"))
        assertEquals("3d-secure-2", slugify("3D Secure 2"))
    }

    @Test
    fun `entry IDs ignore labels and keys but not context or values`() {
        val fields = listOf(Field("username", "Username", "user"))
        val renamed = listOf(Field("login", "Login", "user"))

        assertEquals(entryId("alipay", null, fields), entryId("alipay", null, renamed))
        assertNotEquals(entryId("alipay", null, fields), entryId("alipay", "UK", fields))
        assertNotEquals(
            entryId("alipay", null, fields),
            entryId("alipay", null, listOf(fields[0].copy(value = "other")))
        )
    }
}
