package com.adyen.testcards.domain

internal enum class AutofillTarget {
    GIFT_CARD_NUMBER,
    GIFT_CARD_PIN,
    UPI_VPA,
    USERNAME,
    PASSWORD,
}

/**
 * Maps fields of the bundled test data, identified by payment method ID and field key, to the form fields they can
 * fill. Fields without a mapping can only be copied.
 */
internal object AutofillFieldMapping {

    val mapping: Map<Pair<String, String>, AutofillTarget> = mapOf(
        ("gift-cards" to "number") to AutofillTarget.GIFT_CARD_NUMBER,
        ("gift-cards" to "card-number") to AutofillTarget.GIFT_CARD_NUMBER,
        ("gift-cards" to "security-code") to AutofillTarget.GIFT_CARD_PIN,
        ("gift-cards" to "pin") to AutofillTarget.GIFT_CARD_PIN,
        ("upi" to "virtual-payment-address") to AutofillTarget.UPI_VPA,
        ("alipay" to "username") to AutofillTarget.USERNAME,
        ("alipay" to "pin") to AutofillTarget.PASSWORD,
        ("alipay-hong-kong" to "username") to AutofillTarget.USERNAME,
        ("alipay-hong-kong" to "pin") to AutofillTarget.PASSWORD,
        ("doku-wallet" to "doku-id") to AutofillTarget.USERNAME,
        ("doku-wallet" to "password") to AutofillTarget.PASSWORD,
        ("paybybank" to "username") to AutofillTarget.USERNAME,
        ("paybybank" to "password") to AutofillTarget.PASSWORD,
    )

    /**
     * The docs list "ANY" for gift card security codes that accept any value. Filling that text literally fails
     * validation on numeric PIN fields, so a number is filled instead.
     */
    private const val ANY_VALUE = "ANY"
    private const val ANY_GIFT_CARD_PIN = "100"

    /**
     * Returns the values of [entry] that can fill one of [targets].
     */
    fun values(entry: PaymentMethodEntry, targets: Set<AutofillTarget>): Map<AutofillTarget, String> =
        entry.fields
            .mapNotNull { field ->
                val target = mapping[entry.methodId to field.key]?.takeIf { it in targets } ?: return@mapNotNull null
                target to autofillValue(target, field.value)
            }
            .distinctBy { it.first }
            .toMap()

    private fun autofillValue(target: AutofillTarget, value: String): String =
        if (target == AutofillTarget.GIFT_CARD_PIN && value.equals(ANY_VALUE, ignoreCase = true)) {
            ANY_GIFT_CARD_PIN
        } else {
            value
        }
}
