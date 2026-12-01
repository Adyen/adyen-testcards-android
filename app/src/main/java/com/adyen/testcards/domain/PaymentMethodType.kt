package com.adyen.testcards.domain

/**
 * The kinds of forms that can be autofilled, in order of priority: a card form with an email field, for example, only
 * shows cards.
 */
internal enum class PaymentMethodType(val autofillTargets: Set<AutofillTarget>) {
    CREDIT_CARD(
        setOf(
            AutofillTarget.CREDIT_CARD_NUMBER,
            AutofillTarget.CREDIT_CARD_EXPIRY_DATE,
            AutofillTarget.CREDIT_CARD_SECURITY_CODE,
        ),
    ),
    GIFT_CARD(setOf(AutofillTarget.GIFT_CARD_NUMBER, AutofillTarget.GIFT_CARD_PIN)),
    UPI(setOf(AutofillTarget.UPI_VPA)),
    USERNAME_PASSWORD(setOf(AutofillTarget.USERNAME, AutofillTarget.PASSWORD)),
}
