package com.adyen.testcards.ui

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.adyen.testcards.R
import com.adyen.testcards.domain.CredentialField
import com.adyen.testcards.domain.PaymentMethod
import com.adyen.testcards.domain.PaymentMethodEntry
import com.adyen.testcards.ui.theme.AdyenTheme

/**
 * Lazy list content type of [PaymentMethodEntry] rows, shared with favorites so their compositions can be reused.
 */
internal const val PAYMENT_METHOD_ENTRY_CONTENT_TYPE = "PaymentMethodEntry"

/**
 * A payment method section. Entries with a context (for example a country) are grouped under a header per context.
 */
internal fun LazyListScope.paymentMethodSection(
    paymentMethod: PaymentMethod,
    onFavoriteClick: (PaymentMethodEntry, Boolean) -> Unit,
    onItemClick: ((PaymentMethodEntry) -> Unit)? = null,
) {
    sectionHeader(key = paymentMethod.id, title = paymentMethod.name) {
        PaymentMethodIcon(paymentMethod.icon)
    }

    paymentMethod.entries.groupBy { it.context }.forEach { (context, entries) ->
        if (context != null) groupHeader(key = "${paymentMethod.id}/$context", title = context)

        segmentedItems(
            entries,
            key = { it.id },
            contentType = { PAYMENT_METHOD_ENTRY_CONTENT_TYPE },
        ) { entry, shapes, modifier ->
            PaymentMethodEntry(
                entry = entry,
                shapes = shapes,
                onFavoriteClick = onFavoriteClick,
                onClick = onItemClick,
                modifier = modifier,
            )
        }
    }
}

@Composable
internal fun PaymentMethodEntry(
    entry: PaymentMethodEntry,
    shapes: ListItemShapes,
    onFavoriteClick: (PaymentMethodEntry, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onClick: ((PaymentMethodEntry) -> Unit)? = null,
) {
    val details = entry.fields.drop(1).joinToString("  ·  ") { "${it.label}: ${it.value}" }

    PaymentMethodListItem(
        title = entry.fields.first().value,
        shapes = shapes,
        isFavorite = entry.isFavorite,
        onFavoriteClick = { onFavoriteClick(entry, it) },
        copyItems = { entry.fields.associate { it.label to it.value } },
        // Outside of their own section (in favorites) entries show which payment method they belong to.
        overline = listOfNotNull(entry.methodName, entry.context).joinToString(" · ").takeIf { entry.showIcon },
        icon = entry.icon.takeIf { entry.showIcon },
        onClick = onClick?.let { { it(entry) } },
        modifier = modifier,
        supportingContent = if (details.isNotEmpty()) {
            { SingleLineText(details) }
        } else {
            null
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun PaymentMethodEntryPreview() {
    val entry = PaymentMethodEntry(
        id = "paybybank:1",
        methodId = "paybybank",
        methodName = "Pay by Bank (Europe)",
        context = "UK",
        fields = listOf(
            CredentialField(key = "scenario", label = "Scenario", value = "Approved"),
            CredentialField(key = "username", label = "Username", value = "u83646180"),
            CredentialField(key = "password", label = "Password", value = "rlf446"),
        ),
        icon = R.drawable.ic_pm_bank,
        isFavorite = true,
        showIcon = true,
    )
    AdyenTheme {
        PaymentMethodEntry(entry, ListItemDefaults.segmentedShapes(0, 1), { _, _ -> })
    }
}
