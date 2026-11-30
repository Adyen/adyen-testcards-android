package com.adyen.testcards.domain

internal enum class PaymentMethodType(val autofillTargets: Set<AutofillTarget>) {
    CREDIT_CARD(emptySet()),
    GIFT_CARD(setOf(AutofillTarget.GIFT_CARD_NUMBER, AutofillTarget.GIFT_CARD_PIN)),
    UPI(setOf(AutofillTarget.UPI_VPA)),
    USERNAME_PASSWORD(setOf(AutofillTarget.USERNAME, AutofillTarget.PASSWORD)),
    UNKNOWN(emptySet()),
}
