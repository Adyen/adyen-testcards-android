package com.adyen.testcards.sync

import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.io.File
import kotlin.system.exitProcess

private const val CARDS_URL =
    "https://docs.adyen.com/development-resources/test-cards-and-credentials/test-card-numbers"
private const val PAYMENT_METHODS_URL =
    "https://docs.adyen.com/development-resources/test-cards-and-credentials/alternative-payment-method-credentials"
private const val TIMEOUT_MILLIS = 30_000

fun main(args: Array<String>) {
    val options = args.toList()
    fun option(name: String): String = options.indexOf(name).takeIf { it >= 0 }
        ?.let { options.getOrNull(it + 1) }
        ?: error("Missing required option $name")

    val outputFile = File(option("--output"))
    val manualFile = File(option("--manual"))
    val allowRemovals = "--allow-removals" in options

    val adapter: JsonAdapter<TestData> = Moshi.Builder().build().adapter(TestData::class.java).indent("  ")

    val scraped = TestData(
        cardGroups = CardPageParser.parse(fetch(CARDS_URL)),
        paymentMethods = PaymentMethodPageParser.parse(fetch(PAYMENT_METHODS_URL)),
    )
    val manual = manualFile.takeIf { it.exists() }?.let { adapter.fromJson(it.readText()) } ?: TestData()
    val current = ManualOverrides.merge(scraped, manual)
    val previous = outputFile.takeIf { it.exists() }?.let { adapter.fromJson(it.readText()) }

    val problems = Validator.validate(current, previous, allowRemovals)
    if (problems.isNotEmpty()) {
        System.err.println("Test data was not updated:")
        problems.forEach { System.err.println("- $it") }
        exitProcess(1)
    }

    outputFile.parentFile?.mkdirs()
    outputFile.writeText(adapter.toJson(current) + "\n")
    println(Validator.summarize(current, previous))
}

private fun fetch(url: String): Document = Jsoup.connect(url)
    .userAgent("adyen-testcards-android test-data-sync")
    .timeout(TIMEOUT_MILLIS)
    .get()
