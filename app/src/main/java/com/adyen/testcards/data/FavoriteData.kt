package com.adyen.testcards.data

internal data class FavoriteData(
    val creditCards: Set<String>,
    val paymentMethodEntries: Set<String>,
)
