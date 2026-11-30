package com.adyen.testcards.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
internal data class TestDataData(
    val cardGroups: List<CreditCardGroupData>,
    val paymentMethods: List<PaymentMethodData>,
)

@JsonClass(generateAdapter = true)
internal data class PaymentMethodData(
    val id: String,
    val name: String,
    val entries: List<PaymentMethodEntryData>,
)

@JsonClass(generateAdapter = true)
internal data class PaymentMethodEntryData(
    val id: String,
    val context: String? = null,
    val fields: List<PaymentMethodFieldData>,
) {

    operator fun get(key: String): String? = fields.firstOrNull { it.key == key }?.value
}

@JsonClass(generateAdapter = true)
internal data class PaymentMethodFieldData(
    val key: String,
    val label: String,
    val value: String,
)
