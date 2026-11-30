package com.adyen.testcards.sync

import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.nodes.TextNode
import java.security.MessageDigest
import java.text.Normalizer

internal class HtmlTable(
    val headers: List<String>,
    val rows: List<List<String>>,
)

private val SMILEY_TEXT = mapOf(
    "-white_check_mark-" to "Yes",
    "-x-" to "No",
)

/**
 * Returns the headings and tables of the article in document order, between the page title and "See also".
 */
internal fun Document.contentElements(): List<Element> = select("h1, h2, h3, h4, table")
    .dropWhile { it.tagName() != "h1" }
    .drop(1)
    .takeWhile { !(it.tagName() == "h2" && it.id() == "see-also") }

/**
 * Text of an element without footnote markers and inline labels (such as "Optional"), with emoji images replaced
 * by their meaning.
 */
internal fun Element.cleanText(): String {
    val copy = clone()
    copy.select("sup, [data-component-wrapper]").remove()
    copy.select("img.smileys").forEach { it.replaceWith(TextNode(SMILEY_TEXT[it.attr("alt")].orEmpty())) }
    return copy.text().replace('\u00a0', ' ').replace(Regex("\\s+"), " ").trim()
}

internal fun Element.toHtmlTable(context: String): HtmlTable {
    val headers = select("thead th").map { it.cleanText() }
    check(headers.isNotEmpty()) { "Table without header row in '$context'." }
    val rows = select("tbody tr").map { row -> row.select("td").map { it.cleanText() } }
    check(rows.isNotEmpty()) { "Table without rows in '$context'." }
    return HtmlTable(headers, rows)
}

internal fun slugify(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFD)
    .replace(Regex("\\p{M}"), "")
    .lowercase()
    .replace(Regex("['’]"), "")
    .replace(Regex("[^a-z0-9]+"), "-")
    .trim('-')

/**
 * Stable entry ID: `<methodId>:<hash>`. The hash covers the context and field values, so label or key renames keep
 * the ID, while a different credential (or the same one listed under another context) gets a new one.
 */
internal fun entryId(methodId: String, context: String?, fields: List<Field>): String =
    "$methodId:${shortHash((listOf(context.orEmpty()) + fields.map { it.value }).joinToString("\u0000"))}"

internal fun shortHash(value: String): String = MessageDigest.getInstance("SHA-256")
    .digest(value.toByteArray())
    .take(4)
    .joinToString("") { "%02x".format(it) }
