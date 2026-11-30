package com.adyen.testcards.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchUseCaseTest {

    private val searchUseCase = SearchUseCase()

    private fun entry(id: String, context: String?, vararg values: String) = PaymentMethodEntry(
        id = id,
        methodId = id.substringBefore(":"),
        methodName = "",
        context = context,
        fields = values.map { CredentialField(key = it, label = it, value = it) },
        icon = 0,
    )

    private val payByBank = PaymentMethod(
        id = "paybybank",
        name = "Pay by Bank (Europe)",
        icon = 0,
        entries = listOf(
            entry("paybybank:1", "UK", "Approved", "u83646180"),
            entry("paybybank:2", "Germany", "Approved", "u83188312"),
        ),
    )
    private val bacs = PaymentMethod(
        id = "bacs",
        name = "BACS",
        icon = 0,
        entries = listOf(entry("bacs:1", null, "David Archer", "40308669")),
    )

    @Test
    fun `returns the whole payment method when its name matches`() = runBlocking {
        assertEquals(listOf(payByBank), searchUseCase.searchPaymentMethods("pay by", listOf(payByBank, bacs)))
    }

    @Test
    fun `filters entries by field values`() = runBlocking {
        val result = searchUseCase.searchPaymentMethods("u8318", listOf(payByBank, bacs))

        assertEquals(listOf("paybybank:2"), result.single().entries.map { it.id })
    }

    @Test
    fun `filters entries by context case-insensitively`() = runBlocking {
        val result = searchUseCase.searchPaymentMethods("germany", listOf(payByBank, bacs))

        assertEquals(listOf("paybybank:2"), result.single().entries.map { it.id })
    }

    @Test
    fun `drops payment methods without matches`() = runBlocking {
        assertEquals(emptyList<PaymentMethod>(), searchUseCase.searchPaymentMethods("nothing", listOf(payByBank, bacs)))
    }
}
