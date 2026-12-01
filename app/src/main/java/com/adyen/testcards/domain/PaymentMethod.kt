package com.adyen.testcards.domain

import androidx.annotation.DrawableRes

data class PaymentMethod(
    val id: String,
    val name: String,
    @DrawableRes val icon: Int,
    val entries: List<PaymentMethodEntry>,
)

data class PaymentMethodEntry(
    val id: String,
    val methodId: String,
    val methodName: String,
    val context: String?,
    val fields: List<CredentialField>,
    @DrawableRes val icon: Int,
    val isFavorite: Boolean = false,
    val showIcon: Boolean = false,
) : TestDataItem {

    fun toSearchString(): String = (listOfNotNull(context) + fields.map { it.value }).joinToString(" ")
}

data class CredentialField(
    val key: String,
    val label: String,
    val value: String,
)
