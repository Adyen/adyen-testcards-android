package com.adyen.testcards.sync

import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/**
 * Parses https://docs.adyen.com/development-resources/test-cards-and-credentials/alternative-payment-method-credentials.
 *
 * Every `h2`, and every `h3` with an ID, starts a payment method. Other `h3` and `h4` headings become the context of
 * the entries below them. Every table row becomes an entry; sections without tables are skipped.
 */
internal object PaymentMethodPageParser {

    private val IGNORED_SECTIONS = setOf("requirements")

    fun parse(document: Document): List<PaymentMethod> {
        val methods = linkedMapOf<String, PaymentMethodBuilder>()
        var current: PaymentMethodBuilder? = null
        var context: String? = null

        document.contentElements().forEach { element ->
            val tag = element.tagName()
            when {
                tag == "h2" || (tag == "h3" && element.id().isNotEmpty()) -> {
                    val name = element.cleanText()
                    val id = element.id().ifEmpty { slugify(name) }
                    current = methods.getOrPut(id) { PaymentMethodBuilder(id, name) }
                    context = null
                }

                tag == "h3" || tag == "h4" -> context = element.cleanText()

                tag == "table" -> {
                    val method = current ?: return@forEach
                    if (method.id in IGNORED_SECTIONS) return@forEach
                    method.addTable(element, context)
                }
            }
        }

        return methods.values.mapNotNull { it.build() }
    }

    private class PaymentMethodBuilder(val id: String, val name: String) {

        private val entries = linkedMapOf<String, Entry>()

        fun addTable(element: Element, context: String?) {
            val table = element.toHtmlTable(listOfNotNull(name, context).joinToString(" / "))
            val keys = uniqueKeys(table.headers)
            table.rows.forEach { row ->
                val fields = table.headers.indices.mapNotNull { index ->
                    val value = row.getOrNull(index)?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    Field(key = keys[index], label = table.headers[index], value = value)
                }
                if (fields.isEmpty()) return@forEach
                val entryId = entryId(id, context, fields)
                entries.putIfAbsent(entryId, Entry(id = entryId, context = context, fields = fields))
            }
        }

        fun build(): PaymentMethod? = entries.values.toList()
            .takeIf { it.isNotEmpty() }
            ?.let { PaymentMethod(id = id, name = name, entries = it) }

        private fun uniqueKeys(headers: List<String>): List<String> {
            val seen = mutableMapOf<String, Int>()
            return headers.map { header ->
                val key = slugify(header)
                val count = seen.merge(key, 1, Int::plus)!!
                if (count == 1) key else "$key-$count"
            }
        }
    }
}
