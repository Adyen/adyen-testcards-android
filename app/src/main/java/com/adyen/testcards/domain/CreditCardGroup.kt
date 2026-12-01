package com.adyen.testcards.domain

import androidx.annotation.DrawableRes

internal data class CreditCardGroup(
    val group: String,
    @DrawableRes val icon: Int,
    val items: List<CreditCard>,
)

internal data class CreditCard(
    val number: String,
    val expiryDate: String,
    val securityCode: String?,
    val issuingCountry: String?,
    val is3DS: Boolean,
    val isFavorite: Boolean = false,
    @DrawableRes val icon: Int? = null,
) : TestDataItem {

    fun toSearchString(): String = "$number $expiryDate ${securityCode.orEmpty()} ${issuingCountry.orEmpty()}"
}
