package com.adyen.testcards.data

import com.adyen.testcards.domain.CredentialField
import com.adyen.testcards.domain.PaymentMethod
import com.adyen.testcards.domain.PaymentMethodEntry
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
) {

    fun toDomain(): PaymentMethod {
        val icon = LogoMapping.getPaymentMethodIcon(id)
        return PaymentMethod(
            id = id,
            name = name,
            icon = icon,
            entries = entries.map { entry ->
                PaymentMethodEntry(
                    id = entry.id,
                    methodId = id,
                    methodName = name,
                    context = entry.context,
                    fields = entry.fields.map { CredentialField(key = it.key, label = it.label, value = it.value) },
                    icon = icon,
                )
            },
        )
    }
}

@JsonClass(generateAdapter = true)
internal data class PaymentMethodEntryData(
    val id: String,
    val context: String? = null,
    val fields: List<PaymentMethodFieldData>,
)

@JsonClass(generateAdapter = true)
internal data class PaymentMethodFieldData(
    val key: String,
    val label: String,
    val value: String,
)
