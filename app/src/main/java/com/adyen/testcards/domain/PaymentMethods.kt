package com.adyen.testcards.domain

internal data class PaymentMethods(
    val creditCards: List<CreditCardGroup> = emptyList(),
    val paymentMethods: List<PaymentMethod> = emptyList(),
)

internal data class CombinedPaymentMethods(
    val favoriteCreditCards: List<CreditCard> = emptyList(),
    val favoriteEntries: List<PaymentMethodEntry> = emptyList(),
    val creditCards: List<CreditCardGroup> = emptyList(),
    val paymentMethods: List<PaymentMethod> = emptyList(),
) {

    fun isEmpty(): Boolean = !hasFavorites() && creditCards.isEmpty() && paymentMethods.isEmpty()

    fun hasFavorites() = favoriteCreditCards.isNotEmpty() || favoriteEntries.isNotEmpty()
}
