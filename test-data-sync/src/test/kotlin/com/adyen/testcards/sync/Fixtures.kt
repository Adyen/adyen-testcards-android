package com.adyen.testcards.sync

import org.jsoup.Jsoup
import org.jsoup.nodes.Document

internal object Fixtures {

    val cardPage: Document by lazy { load("test-card-numbers.html") }

    val paymentMethodPage: Document by lazy { load("alternative-payment-method-credentials.html") }

    private fun load(name: String): Document {
        val stream = requireNotNull(Fixtures::class.java.classLoader.getResourceAsStream(name)) { "Missing $name" }
        return stream.use { Jsoup.parse(it, Charsets.UTF_8.name(), "https://docs.adyen.com/") }
    }
}
