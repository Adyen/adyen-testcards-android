package com.adyen.testcards.domain

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class SearchUseCase @Inject constructor() {

    suspend fun searchCreditCards(
        query: String,
        creditCardGroups: List<CreditCardGroup>
    ): List<CreditCardGroup> = withContext(Dispatchers.Default) {
        // Search based on group name first
        val groupHits = creditCardGroups.filter { it.group.contains(query, ignoreCase = true) }

        if (groupHits.isNotEmpty()) {
            return@withContext groupHits
        }

        val itemHits = mutableListOf<CreditCardGroup>()
        creditCardGroups.forEach { group ->
            val filteredItems = group.items.filter { it.toSearchString().contains(query, ignoreCase = true) }
            if (filteredItems.isNotEmpty()) {
                itemHits.add(group.copy(items = filteredItems))
            }
        }
        return@withContext itemHits
    }

    suspend fun searchPaymentMethods(
        query: String,
        paymentMethods: List<PaymentMethod>,
    ): List<PaymentMethod> = withContext(Dispatchers.Default) {
        paymentMethods.mapNotNull { method ->
            if (method.name.contains(query, ignoreCase = true)) return@mapNotNull method
            val entries = method.entries.filter { it.toSearchString().contains(query, ignoreCase = true) }
            method.copy(entries = entries).takeIf { entries.isNotEmpty() }
        }
    }
}
