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

    private val visa = CreditCardGroup(
        group = "Visa",
        icon = 0,
        items = listOf(
            CreditCard("4111 1111 4555 1142", "03/30", "737", "NL", is3DS = false),
            CreditCard("4988 4388 4388 4305", "03/30", "737", "ES", is3DS = false),
        ),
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

    @Test
    fun `filters cards by issuing country case-insensitively`() = runBlocking {
        val result = searchUseCase.searchCreditCards("nl", listOf(visa))

        assertEquals(listOf("4111 1111 4555 1142"), result.single().items.map { it.number })
    }

    @Test
    fun `ignores spaces around the query`() = runBlocking {
        assertEquals(listOf(visa), searchUseCase.searchCreditCards(" visa ", listOf(visa)))
        assertEquals(listOf(bacs), searchUseCase.searchPaymentMethods("bacs ", listOf(payByBank, bacs)))
    }
}
