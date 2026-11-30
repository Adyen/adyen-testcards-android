package com.adyen.testcards.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LegacyFavoritesMigrationTest {

    private val migration = LegacyFavoritesMigration(BundledTestData)

    private suspend fun entryIdsWithValue(value: String): List<String> = BundledTestData.getTestData().paymentMethods
        .flatMap { it.entries }
        .filter { entry -> entry.fields.any { it.value == value } }
        .map { it.id }

    @Test
    fun `does not migrate when there are no legacy favorites`() = runBlocking {
        val favorites = StoredFavorites.newBuilder().addCreditCards("4111 1111 4555 1142").build()
        assertFalse(migration.shouldMigrate(favorites))
    }

    @Test
    fun `moves legacy favorites to payment method entry IDs`() = runBlocking {
        val legacy = StoredFavorites.newBuilder()
            .addCreditCards("4111 1111 4555 1142")
            .addGiftCards("6036280000000000000")
            .addIbans("NL13TEST0123456789")
            .addUpis("testvpa@icici")
            .addUsernamePasswords("forex_1698906295803@alitest.com")
            .build()
        assertTrue(migration.shouldMigrate(legacy))

        val migrated = migration.migrate(legacy)

        val expected = listOf(
            "6036280000000000000",
            "NL13TEST0123456789",
            "testvpa@icici",
            "forex_1698906295803@alitest.com",
        ).flatMap { entryIdsWithValue(it) }
        assertEquals(4, expected.size)
        assertEquals(expected.toSet(), migrated.paymentMethodEntriesList.toSet())
        assertEquals(listOf("4111 1111 4555 1142"), migrated.creditCardsList)
        assertTrue(migrated.giftCardsList.isEmpty())
        assertTrue(migrated.ibansList.isEmpty())
        assertTrue(migrated.upisList.isEmpty())
        assertTrue(migrated.usernamePasswordsList.isEmpty())
        assertFalse(migration.shouldMigrate(migrated))
    }

    @Test
    fun `favorites every entry that lists a shared login`() = runBlocking {
        val legacy = StoredFavorites.newBuilder().addUsernamePasswords("u92721594").build()

        val migrated = migration.migrate(legacy)

        assertEquals(4, migrated.paymentMethodEntriesList.size)
    }

    @Test
    fun `drops legacy favorites that no longer exist and keeps existing entries`() = runBlocking {
        val legacy = StoredFavorites.newBuilder()
            .addPaymentMethodEntries("bacs:existing")
            .addGiftCards("0000000000000000")
            .build()

        val migrated = migration.migrate(legacy)

        assertEquals(listOf("bacs:existing"), migrated.paymentMethodEntriesList)
        assertTrue(migrated.giftCardsList.isEmpty())
    }
}
