package com.adyen.testcards.data

import androidx.datastore.core.DataStoreFactory
import com.adyen.testcards.domain.CreditCard
import com.adyen.testcards.domain.PaymentMethodEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DefaultFavoriteRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val repository by lazy {
        DefaultFavoriteRepository(
            DataStoreFactory.create(serializer = StoredFavoritesSerializer, scope = scope) {
                File(folder.root, "favorites.pb")
            },
        )
    }

    private val card = CreditCard("4111 1111 4555 1142", "03/30", "737", "NL", is3DS = false)
    private val entry = PaymentMethodEntry("bacs:1", "bacs", "BACS", null, emptyList(), icon = 0)

    @After
    fun tearDown() = scope.cancel()

    @Test
    fun `stores favorite cards by number and entries by ID`() = runBlocking {
        repository.setFavorite(card, true)
        repository.setFavorite(entry, true)

        assertEquals(FavoriteData(setOf(card.number), setOf(entry.id)), repository.getFavorites().first())
    }

    @Test
    fun `removes favorites`() = runBlocking {
        repository.setFavorite(card, true)
        repository.setFavorite(entry, true)
        repository.setFavorite(card, false)

        assertEquals(FavoriteData(emptySet(), setOf(entry.id)), repository.getFavorites().first())
    }

    @Test
    fun `stores a favorite once`() = runBlocking {
        repository.setFavorite(card, true)
        repository.setFavorite(card, true)
        repository.setFavorite(card, false)

        assertEquals(FavoriteData(emptySet(), emptySet()), repository.getFavorites().first())
    }
}
