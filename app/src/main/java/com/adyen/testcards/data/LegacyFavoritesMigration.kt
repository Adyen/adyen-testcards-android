package com.adyen.testcards.data

import androidx.datastore.core.DataMigration

/**
 * Moves favorites stored per payment method type (gift card number, IBAN, UPI address, username) to payment method
 * entry IDs. Every entry that has a field with a favorited value becomes a favorite; values that no longer match any
 * entry are dropped.
 */
internal class LegacyFavoritesMigration(
    private val testDataSource: TestDataSource,
) : DataMigration<StoredFavorites> {

    override suspend fun shouldMigrate(currentData: StoredFavorites): Boolean = currentData.legacyValues().isNotEmpty()

    override suspend fun migrate(currentData: StoredFavorites): StoredFavorites {
        val legacyValues = currentData.legacyValues()
        val migratedIds = testDataSource.getTestData().paymentMethods
            .flatMap { it.entries }
            .filter { entry -> entry.fields.any { it.value in legacyValues } }
            .map { it.id }
        val ids = (currentData.paymentMethodEntriesList + migratedIds).distinct()

        return currentData.toBuilder()
            .clearGiftCards()
            .clearIbans()
            .clearUpis()
            .clearUsernamePasswords()
            .clearPaymentMethodEntries()
            .addAllPaymentMethodEntries(ids)
            .build()
    }

    override suspend fun cleanUp() = Unit

    private fun StoredFavorites.legacyValues(): Set<String> =
        (giftCardsList + ibansList + upisList + usernamePasswordsList).toSet()
}
