package com.adyen.testcards.sync

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TestData(
    val cardGroups: List<CardGroup> = emptyList(),
    val paymentMethods: List<PaymentMethod> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class CardGroup(
    val group: String,
    val logo: String,
    val items: List<Card>,
)

@JsonClass(generateAdapter = true)
data class Card(
    @Json(name = "cardnumber") val number: String,
    val expiry: String,
    @Json(name = "CVC") val securityCode: String,
    val country: String,
    val secure3DS: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class PaymentMethod(
    val id: String,
    val name: String,
    val entries: List<Entry>,
)

@JsonClass(generateAdapter = true)
data class Entry(
    val id: String = "",
    val context: String? = null,
    val fields: List<Field>,
)

@JsonClass(generateAdapter = true)
data class Field(
    val key: String,
    val label: String,
    val value: String,
)
