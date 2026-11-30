package com.adyen.testcards.sync

/**
 * Merges hand-maintained test data (for credentials that are not on the docs pages) into the scraped data.
 */
internal object ManualOverrides {

    fun merge(scraped: TestData, manual: TestData): TestData {
        val cardGroups = scraped.cardGroups.associateByTo(linkedMapOf()) { it.group }
        manual.cardGroups.forEach { group ->
            cardGroups.merge(group.group, group) { existing, extra ->
                existing.copy(items = (existing.items + extra.items).distinctBy { it.number })
            }
        }

        val paymentMethods = scraped.paymentMethods.associateByTo(linkedMapOf()) { it.id }
        manual.paymentMethods.forEach { method ->
            val withIds = method.copy(entries = method.entries.map { it.withId(method.id) })
            paymentMethods.merge(method.id, withIds) { existing, extra ->
                existing.copy(entries = (existing.entries + extra.entries).distinctBy { it.id })
            }
        }

        return TestData(cardGroups = cardGroups.values.toList(), paymentMethods = paymentMethods.values.toList())
    }

    private fun Entry.withId(methodId: String): Entry =
        if (id.isNotEmpty()) this else copy(id = entryId(methodId, context, fields))
}
