package com.adyen.testcards.sync

import org.jsoup.nodes.Document

/**
 * Parses https://docs.adyen.com/development-resources/test-cards-and-credentials/test-card-numbers.
 *
 * Every `h2` with an ID becomes a card group. Cards from the "3D Secure 2" table are flagged as 3DS in the groups that
 * already list them, or added to the group whose name prefixes their card type.
 */
internal object CardPageParser {

    private val IGNORED_SECTIONS = setOf("test-encrypted-card-details")

    private val LOGOS = mapOf(
        "american-express-amex" to "amex",
        "cartes-bancaires" to "cartebancaire",
        "china-unionpay" to "cup",
        "dankort" to "dankort",
        "diners" to "diners",
        "discover" to "discover",
        "jcb" to "jcb",
        "maestro" to "maestro",
        "mastercard" to "mc",
        "visa" to "visa",
        "visa-electron" to "visa",
        "v-pay" to "vpay",
    )
    private const val DEFAULT_LOGO = "card"
    private const val NOT_APPLICABLE = "n/a"
    private const val SECURE_3DS_GROUP = "3D Secure 2"

    fun parse(document: Document): List<CardGroup> {
        val groups = linkedMapOf<String, MutableList<Card>>()
        val logos = mutableMapOf<String, String>()
        val secure3DSCards = mutableListOf<Pair<String, Card>>()

        var sectionId: String? = null
        var sectionName: String? = null
        document.contentElements().forEach { element ->
            when (element.tagName()) {
                "h2" -> {
                    sectionName = element.cleanText()
                    sectionId = element.id().ifEmpty { slugify(sectionName) }
                }

                "table" -> {
                    val id = sectionId ?: return@forEach
                    val name = sectionName ?: return@forEach
                    if (id in IGNORED_SECTIONS) return@forEach
                    val table = element.toHtmlTable(name)
                    val columns = CardColumns.find(table.headers) ?: return@forEach

                    if (id.startsWith("3d-secure")) {
                        val typeColumn = table.headers.indexOfFirst { it.contains("card type", ignoreCase = true) }
                        table.rows.forEach { row ->
                            secure3DSCards += row.getOrElse(typeColumn) { "" } to columns.toCard(row, secure3DS = true)
                        }
                    } else {
                        groups.getOrPut(name) { mutableListOf() } += table.rows.map { columns.toCard(it) }
                        logos[name] = LOGOS[id] ?: DEFAULT_LOGO
                    }
                }
            }
        }

        secure3DSCards.forEach { (cardType, card) -> addSecure3DSCard(groups, logos, cardType, card) }

        return groups.map { (name, cards) -> CardGroup(group = name, logo = logos.getValue(name), items = cards) }
    }

    private fun addSecure3DSCard(
        groups: MutableMap<String, MutableList<Card>>,
        logos: MutableMap<String, String>,
        cardType: String,
        card: Card,
    ) {
        var isListed = false
        groups.values.forEach { cards ->
            cards.replaceAll { existing ->
                if (existing.number == card.number) {
                    isListed = true
                    existing.copy(secure3DS = true)
                } else {
                    existing
                }
            }
        }
        if (isListed) return

        val groupName = groups.keys
            .filter { cardType.startsWith(it.substringBefore("(").trim(), ignoreCase = true) }
            .maxByOrNull { it.length }
            ?: SECURE_3DS_GROUP
        groups.getOrPut(groupName) { mutableListOf() } += card
        logos.putIfAbsent(groupName, DEFAULT_LOGO)
    }

    private class CardColumns(
        private val number: Int,
        private val expiry: Int,
        private val securityCode: Int,
        private val country: Int,
    ) {

        fun toCard(row: List<String>, secure3DS: Boolean = false) = Card(
            number = row[number],
            expiry = normalizeExpiry(row.getOrElse(expiry) { "" }),
            securityCode = normalizeSecurityCode(row.getOrElse(securityCode) { "" }),
            country = row.getOrNull(country)?.ifBlank { null } ?: NOT_APPLICABLE,
            secure3DS = secure3DS,
        )

        companion object {

            private val SECURITY_CODE_HEADERS = listOf("cvc", "cvv", "cid", "cvd", "cve", "security code")

            fun find(headers: List<String>): CardColumns? {
                fun indexOf(predicate: (String) -> Boolean) = headers.indexOfFirst { predicate(it.lowercase()) }

                val number = indexOf { it.contains("card number") }
                if (number < 0) return null
                return CardColumns(
                    number = number,
                    expiry = indexOf { it.contains("expiry") },
                    securityCode = indexOf { header -> SECURITY_CODE_HEADERS.any { header.contains(it) } },
                    country = indexOf { it.contains("country") },
                )
            }
        }
    }

    private val EXPIRY_REGEX = Regex("^(\\d{2})/(?:\\d{2})?(\\d{2})$")
    private val SECURITY_CODE_REGEX = Regex("\\b\\d{3,4}\\b")

    internal fun normalizeExpiry(value: String): String =
        EXPIRY_REGEX.find(value)?.let { "${it.groupValues[1]}/${it.groupValues[2]}" } ?: value

    internal fun normalizeSecurityCode(value: String): String =
        SECURITY_CODE_REGEX.findAll(value).lastOrNull()?.value ?: NOT_APPLICABLE
}
