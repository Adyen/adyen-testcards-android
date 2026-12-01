package com.adyen.testcards.sync

internal object Validator {

    private val CARD_NUMBER_REGEX = Regex("^\\d{12,19}$")

    /**
     * Returns a list of problems. An empty list means [current] is safe to write.
     *
     * @param previous The currently bundled data, if any. Card groups and payment methods that disappear are reported
     * unless [allowRemovals] is set.
     */
    fun validate(current: TestData, previous: TestData?, allowRemovals: Boolean): List<String> = buildList {
        if (current.cardGroups.isEmpty()) add("No card groups found.")
        if (current.paymentMethods.isEmpty()) add("No payment methods found.")
        current.cardGroups.forEach { addAll(validateCardGroup(it)) }
        current.paymentMethods.forEach { addAll(validatePaymentMethod(it)) }
        if (previous != null && !allowRemovals) addAll(findRemovals(current, previous))
    }

    private fun validateCardGroup(group: CardGroup): List<String> = buildList {
        if (group.items.isEmpty()) add("Card group '${group.group}' has no cards.")
        group.items
            .filterNot { CARD_NUMBER_REGEX.matches(it.number.replace(" ", "")) }
            .forEach { add("Card group '${group.group}' has an invalid card number: '${it.number}'.") }
    }

    private fun validatePaymentMethod(method: PaymentMethod): List<String> = buildList {
        if (method.entries.isEmpty()) add("Payment method '${method.id}' has no entries.")
        val hasEntryWithoutFields = method.entries.any { it.fields.isEmpty() }
        if (hasEntryWithoutFields) add("Payment method '${method.id}' has an entry without fields.")
        method.entries.groupBy { it.id }.filterValues { it.size > 1 }.keys.forEach {
            add("Payment method '${method.id}' has a duplicate entry ID: '$it'.")
        }
    }

    private fun findRemovals(current: TestData, previous: TestData): List<String> {
        val removedGroups = previous.cardGroups.map { it.group } - current.cardGroups.map { it.group }.toSet()
        val removedMethods = previous.paymentMethods.map { it.id } - current.paymentMethods.map { it.id }.toSet()
        return removedGroups.map { "Card group '$it' disappeared. Pass -PallowRemovals if this is expected." } +
            removedMethods.map { "Payment method '$it' disappeared. Pass -PallowRemovals if this is expected." }
    }

    fun summarize(current: TestData, previous: TestData?): String = buildString {
        val previousCards = previous?.cardGroups.orEmpty().flatMap { it.items }.map { it.number }.toSet()
        val currentCards = current.cardGroups.flatMap { it.items }.map { it.number }.toSet()
        val previousEntries = previous?.paymentMethods.orEmpty().flatMap { it.entries }.map { it.id }.toSet()
        val currentEntries = current.paymentMethods.flatMap { it.entries }.map { it.id }.toSet()
        val previousMethods = previous?.paymentMethods.orEmpty().map { it.id }.toSet()
        val currentMethods = current.paymentMethods.map { it.id }.toSet()

        appendLine(
            "Cards: ${currentCards.size} (+${(currentCards - previousCards).size} / -${(previousCards - currentCards).size})"
        )
        appendLine(
            "Payment method entries: ${currentEntries.size} " +
                "(+${(currentEntries - previousEntries).size} / -${(previousEntries - currentEntries).size})",
        )
        (currentMethods - previousMethods).forEach { appendLine("Added payment method: $it") }
        (previousMethods - currentMethods).forEach { appendLine("Removed payment method: $it") }
    }
}
