package com.adyen.testcards.data

import com.squareup.moshi.Moshi
import java.io.File

/**
 * Reads the bundled `test-data.json` straight from the source set, so tests run against the data that ships.
 */
internal object BundledTestData : TestDataSource {

    private val testData: TestDataData by lazy {
        val json = File("src/main/assets/test-data.json").readText()
        requireNotNull(Moshi.Builder().build().adapter(TestDataData::class.java).fromJson(json))
    }

    override suspend fun getTestData(): TestDataData = testData
}
