package com.adyen.testcards.domain

internal enum class AutofillTarget {
    CREDIT_CARD_NUMBER,
    CREDIT_CARD_EXPIRY_DATE,
    CREDIT_CARD_SECURITY_CODE,
    GIFT_CARD_NUMBER,
    GIFT_CARD_PIN,
    UPI_VPA,
    USERNAME,
    PASSWORD,
}

/**
 * Maps the values of the bundled test data to the form fields they can fill. Payment method entry fields are identified
 * by payment method ID and field key; fields without a mapping can only be copied.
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
     * Returns the values of [item] that can fill one of [targets].
     */
    fun values(item: TestDataItem, targets: Set<AutofillTarget>): Map<AutofillTarget, String> = when (item) {
        is CreditCard -> creditCardValues(item)
        is PaymentMethodEntry -> entryValues(item)
    }.filterKeys { it in targets }

    private fun creditCardValues(card: CreditCard): Map<AutofillTarget, String> = buildMap {
        put(AutofillTarget.CREDIT_CARD_NUMBER, card.number.withoutSpaces())
        put(AutofillTarget.CREDIT_CARD_EXPIRY_DATE, card.expiryDate)
        card.securityCode?.let { put(AutofillTarget.CREDIT_CARD_SECURITY_CODE, it) }
    }

    private fun entryValues(entry: PaymentMethodEntry): Map<AutofillTarget, String> =
        entry.fields
            .mapNotNull { field ->
                val target = mapping[entry.methodId to field.key] ?: return@mapNotNull null
                target to autofillValue(target, field.value)
            }
            .distinctBy { it.first }
            .toMap()

    private fun autofillValue(target: AutofillTarget, value: String): String = when {
        target == AutofillTarget.GIFT_CARD_NUMBER -> value.withoutSpaces()
        target == AutofillTarget.GIFT_CARD_PIN && value.equals(ANY_VALUE, ignoreCase = true) -> ANY_GIFT_CARD_PIN
        else -> value
    }

    private fun String.withoutSpaces() = replace(" ", "")
}
