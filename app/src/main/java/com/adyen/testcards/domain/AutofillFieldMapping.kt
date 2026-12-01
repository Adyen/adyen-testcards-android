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

    private val fieldsPerPaymentMethod: Map<String, Map<String, AutofillTarget>> = mapOf(
        "gift-cards" to mapOf(
            "number" to AutofillTarget.GIFT_CARD_NUMBER,
            "card-number" to AutofillTarget.GIFT_CARD_NUMBER,
            "security-code" to AutofillTarget.GIFT_CARD_PIN,
            "pin" to AutofillTarget.GIFT_CARD_PIN,
        ),
        "upi" to mapOf("virtual-payment-address" to AutofillTarget.UPI_VPA),
        "alipay" to mapOf("username" to AutofillTarget.USERNAME, "pin" to AutofillTarget.PASSWORD),
        "alipay-hong-kong" to mapOf("username" to AutofillTarget.USERNAME, "pin" to AutofillTarget.PASSWORD),
        "doku-wallet" to mapOf("doku-id" to AutofillTarget.USERNAME, "password" to AutofillTarget.PASSWORD),
        "paybybank" to mapOf("username" to AutofillTarget.USERNAME, "password" to AutofillTarget.PASSWORD),
    )

    /**
     * Autofill target per payment method ID and field key.
     */
    val mapping: Map<Pair<String, String>, AutofillTarget> = fieldsPerPaymentMethod
        .flatMap { (methodId, fields) -> fields.map { (key, target) -> (methodId to key) to target } }
        .toMap()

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
