package com.adyen.testcards.ui

import com.adyen.testcards.data.BundledTestData
import com.adyen.testcards.data.DefaultPaymentMethodRepository
import com.adyen.testcards.data.FakeFavoriteRepository
import com.adyen.testcards.data.TestDataSource
import com.adyen.testcards.domain.CombinedPaymentMethods
import com.adyen.testcards.domain.GetPaymentMethodsUseCase
import com.adyen.testcards.domain.SearchUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration.Companion.seconds

class PaymentMethodBrowserTest {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val favoriteRepository = FakeFavoriteRepository()

    // Called from the browser's scope, so it needs to be thread-safe.
    private val errors = CopyOnWriteArrayList<Throwable>()

    private fun browser(
        testDataSource: TestDataSource = BundledTestData,
        filter: (CombinedPaymentMethods) -> CombinedPaymentMethods = { it },
    ) = PaymentMethodBrowser(
        getPaymentMethodsUseCase = GetPaymentMethodsUseCase(
            DefaultPaymentMethodRepository(testDataSource),
            favoriteRepository,
        ),
        searchUseCase = SearchUseCase(),
        favoriteRepository = favoriteRepository,
        scope = scope,
        filter = filter,
        onError = { errors += it },
    )

    private suspend fun PaymentMethodBrowser.awaitContent(query: String = ""): PaymentMethodsUIState.Content =
        awaitState { it is PaymentMethodsUIState.Content && it.query == query } as PaymentMethodsUIState.Content

    private suspend fun PaymentMethodBrowser.awaitState(predicate: (PaymentMethodsUIState) -> Boolean) =
        withTimeout(5.seconds) { uiState.first(predicate) }

    @After
    fun tearDown() = scope.cancel()

    @Test
    fun `lists the payment methods`() = runBlocking {
        val content = browser().awaitContent()

        assertTrue(content.paymentMethods.creditCards.isNotEmpty())
        assertTrue(content.paymentMethods.paymentMethods.isNotEmpty())
    }

    @Test
    fun `shows an error when the test data can't be loaded`() = runBlocking {
        val browser = browser(testDataSource = { error("Broken test data") })

        browser.awaitState { it is PaymentMethodsUIState.Error }

        assertEquals("Broken test data", errors.single().message)
    }

    @Test
    fun `searches the payment methods`() = runBlocking {
        val browser = browser()
        browser.onQueryChange("bacs")

        val paymentMethods = browser.awaitContent("bacs").paymentMethods

        assertEquals(listOf("bacs"), paymentMethods.paymentMethods.map { it.id })
        assertTrue(paymentMethods.creditCards.isEmpty())
    }

    @Test
    fun `shows the empty state when nothing matches`() = runBlocking {
        val browser = browser()
        browser.onQueryChange("nothing matches this")

        browser.awaitState { it == PaymentMethodsUIState.Empty("nothing matches this") }
        Unit
    }

    @Test
    fun `shows the results of the latest query`() = runBlocking {
        val browser = browser()
        browser.onQueryChange("visa")
        browser.onQueryChange("bacs")

        val paymentMethods = browser.awaitContent("bacs").paymentMethods

        assertEquals(listOf("bacs"), paymentMethods.paymentMethods.map { it.id })
    }

    @Test
    fun `updates the search results when a favorite changes`() = runBlocking {
        val browser = browser()
        browser.onQueryChange("bacs")
        val entry = browser.awaitContent("bacs").paymentMethods.paymentMethods.single().entries.single()
        assertFalse(entry.isFavorite)

        browser.onFavoriteClick(entry, true)

        browser.awaitState { state ->
            state is PaymentMethodsUIState.Content &&
                state.paymentMethods.paymentMethods.single().entries.single().isFavorite
        }
        Unit
    }

    @Test
    fun `searches the filtered payment methods`() = runBlocking {
        val browser = browser(filter = { it.copy(favoriteCreditCards = emptyList(), creditCards = emptyList()) })
        browser.onQueryChange("4111 1111 4555 1142")

        val state = browser.awaitState { it !is PaymentMethodsUIState.Loading && it.query == "4111 1111 4555 1142" }

        assertTrue((state as? PaymentMethodsUIState.Content)?.paymentMethods?.creditCards.isNullOrEmpty())
    }
}
