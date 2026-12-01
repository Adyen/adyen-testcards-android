package com.adyen.testcards.ui

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adyen.testcards.R
import com.adyen.testcards.domain.CredentialField
import com.adyen.testcards.domain.PaymentMethod
import com.adyen.testcards.domain.PaymentMethodEntry

internal fun LazyListScope.paymentMethodSection(
    paymentMethod: PaymentMethod,
    onFavoriteClick: (PaymentMethodEntry, Boolean) -> Unit,
    onItemClick: ((PaymentMethodEntry) -> Unit)? = null,
) {
    item(key = paymentMethod.id) {
        PaymentMethodTitle(paymentMethod.name, paymentMethod.icon, Modifier.animateItem())
    }

    items(paymentMethod.entries, key = { it.id }) { entry ->
        HorizontalDivider(
            modifier = Modifier
                .animateItem()
                .padding(16.dp, 0.dp),
        )
        PaymentMethodEntry(
            entry = entry,
            onFavoriteClick = onFavoriteClick,
            onClick = onItemClick,
            modifier = Modifier.animateItem(),
        )
    }
}

@Composable
internal fun PaymentMethodEntry(
    entry: PaymentMethodEntry,
    onFavoriteClick: (PaymentMethodEntry, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onClick: ((PaymentMethodEntry) -> Unit)? = null,
) {
    var isFavorite by remember(entry) { mutableStateOf(entry.isFavorite) }
    var showCopyMenu by remember(entry) { mutableStateOf(false) }
    FavoritableRow(
        isFavorite = isFavorite,
        onFavoriteClicked = {
            isFavorite = it
            onFavoriteClick(entry, it)
        },
        icon = entry.icon.takeIf { entry.showIcon },
        modifier = modifier
            .combinedClickable(
                onClick = { onClick?.invoke(entry) },
                onLongClick = { showCopyMenu = true },
            )
            .fillMaxWidth()
            .padding(start = 16.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val title = listOfNotNull(entry.methodName.takeIf { entry.showIcon }, entry.context)
            if (title.isNotEmpty()) {
                Text(text = title.joinToString(" - "), style = MaterialTheme.typography.labelMedium)
            }
            Text(text = entry.fields.first().value)
            Spacer(modifier = Modifier.height(4.dp))
            entry.fields.drop(1).forEach { field ->
                Text(text = "${field.label}: ${field.value}", style = MaterialTheme.typography.labelSmall)
            }
        }

        CopyMenu(
            expanded = showCopyMenu,
            onDismissRequest = { showCopyMenu = false },
            items = entry.fields.associate { it.label to it.value },
        )
    }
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
    PaymentMethodEntry(entry, { _, _ -> })
}
