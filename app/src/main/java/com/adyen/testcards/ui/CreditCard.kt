package com.adyen.testcards.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adyen.testcards.R
import com.adyen.testcards.domain.CreditCard
import com.adyen.testcards.domain.CreditCardGroup
import com.adyen.testcards.ui.theme.AdyenTheme

/**
 * Lazy list content type of [CreditCard] rows, shared with favorites so their compositions can be reused.
 */
internal const val CREDIT_CARD_CONTENT_TYPE = "CreditCard"

private val TabularNumbers = TextStyle(fontFeatureSettings = "tnum")

internal fun LazyListScope.creditCardSection(
    title: String,
    groups: List<CreditCardGroup>,
    onFavoriteClick: (CreditCard, Boolean) -> Unit,
    onItemClick: ((CreditCard) -> Unit)? = null,
) {
    sectionHeader(key = "Credit cards", title = title) {
        PaymentMethodIcon(R.drawable.ic_pm_card)
    }

    groups.forEach { group ->
        groupHeader(key = group.group, title = group.group) {
            PaymentMethodIcon(group.icon, width = 28.dp)
        }

        segmentedItems(
            group.items,
            key = { it.number },
            contentType = { CREDIT_CARD_CONTENT_TYPE },
        ) { card, shapes, modifier ->
            CreditCard(
                card = card,
                shapes = shapes,
                onFavoriteClick = onFavoriteClick,
                onClick = onItemClick,
                modifier = modifier,
            )
        }
    }
}

@Composable
internal fun CreditCard(
    card: CreditCard,
    shapes: ListItemShapes,
    onFavoriteClick: (CreditCard, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onClick: ((CreditCard) -> Unit)? = null,
) {
    val securityCode = card.securityCode ?: stringResource(R.string.cvc_not_applicable)

    PaymentMethodListItem(
        title = card.number,
        titleStyle = TabularNumbers,
        shapes = shapes,
        isFavorite = card.isFavorite,
        onFavoriteClick = { onFavoriteClick(card, it) },
        copyItems = {
            buildMap {
                set(stringResource(R.string.copy_card_number), card.number)
                set(stringResource(R.string.copy_card_expiry_date), card.expiryDate)
                card.securityCode?.let { set(stringResource(R.string.copy_card_security_code), it) }
            }
        },
        icon = card.icon,
        onClick = onClick?.let { { it(card) } },
        modifier = modifier,
    ) {
        // Baseline alignment keeps the tag on the text's baseline. Otherwise the list item measures the supporting
        // content as multiline and grows to a three-line item.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Shrinks (with an ellipsis) before the tag is pushed out of view.
            SingleLineText(
                text = listOfNotNull(card.expiryDate, securityCode, card.issuingCountry).joinToString("  ·  "),
                modifier = Modifier
                    .alignByBaseline()
                    .weight(1f, fill = false),
            )
            if (card.is3DS) Tag(stringResource(R.string.tag_3ds), Modifier.alignByBaseline())
        }
    }
}

@Preview(showBackground = true, name = "All params are set")
@Composable
private fun CreditCardPreview() {
    val card = CreditCard(
        number = "1234 1234 1234 1234",
        expiryDate = "03/30",
        securityCode = "123",
        issuingCountry = "NL",
        is3DS = true,
        isFavorite = true,
        icon = R.drawable.ic_pm_visa,
    )
    AdyenTheme {
        CreditCard(card = card, shapes = ListItemDefaults.segmentedShapes(0, 1), onFavoriteClick = { _, _ -> })
    }
}

@Preview(showBackground = true, name = "All optional params are null")
@Composable
private fun CreditCardMinimalPreview() {
    val card = CreditCard(
        number = "1234 1234 1234 1234",
        expiryDate = "03/30",
        securityCode = null,
        issuingCountry = null,
        is3DS = false,
        isFavorite = false,
        icon = null,
    )
    AdyenTheme {
        CreditCard(card = card, shapes = ListItemDefaults.segmentedShapes(0, 1), onFavoriteClick = { _, _ -> })
    }
}
