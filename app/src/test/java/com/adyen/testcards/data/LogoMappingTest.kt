package com.adyen.testcards.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class LogoMappingTest {

    @Test
    fun `every payment method with an icon exists in the bundled test data`() = runBlocking {
        val ids = BundledTestData.getTestData().paymentMethods.map { it.id }.toSet()
        val missing = LogoMapping.paymentMethodIcons.keys - ids
        assertTrue(
            "Payment methods with an icon missing from test-data.json (renamed in the docs?): $missing",
            missing.isEmpty()
        )
    }

    @Test
    fun `every card group logo has an icon or is the generic card logo`() = runBlocking {
        val unknown = BundledTestData.getTestData().cardGroups
            .map { it.logo }
            .filter { it != "card" && LogoMapping.getResourceId(it) == null }
        assertTrue("Card logos without an icon: $unknown", unknown.isEmpty())
    }
}
