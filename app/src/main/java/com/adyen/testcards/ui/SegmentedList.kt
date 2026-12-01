package com.adyen.testcards.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Header of a top level section, such as "Credit cards" or a payment method.
 */
internal fun LazyListScope.sectionHeader(
    key: Any,
    title: String,
    leadingContent: @Composable () -> Unit,
) {
    item(key = key, contentType = "SectionHeader") {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .animateItem()
                .fillMaxWidth()
                .padding(start = 4.dp, top = 24.dp, bottom = 12.dp),
        ) {
            leadingContent()
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

/**
 * Header of a group of items within a section, such as a card brand or a country.
 */
internal fun LazyListScope.groupHeader(
    key: Any,
    title: String,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    item(key = key, contentType = if (leadingContent != null) "GroupHeaderWithIcon" else "GroupHeader") {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .animateItem()
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, bottom = 8.dp),
        ) {
            leadingContent?.invoke()

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Adds [items] as one group of segmented list items: the first and last item get rounded outer corners and the items
 * are separated by a small gap.
 */
internal fun <T> LazyListScope.segmentedItems(
    items: List<T>,
    key: (T) -> Any,
    contentType: (T) -> Any,
    itemContent: @Composable LazyItemScope.(item: T, shapes: ListItemShapes, modifier: Modifier) -> Unit,
) {
    itemsIndexed(items, key = { _, item -> key(item) }, contentType = { _, item -> contentType(item) }) { index, item ->
        val modifier = Modifier
            .animateItem()
            .padding(top = if (index == 0) 0.dp else ListItemDefaults.SegmentedGap)
        itemContent(item, ListItemDefaults.segmentedShapes(index = index, count = items.size), modifier)
    }
}

/**
 * Text for list item slots: a single line with an ellipsis on overflow, so all items keep the same height.
 */
@Composable
internal fun SingleLineText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
) {
    Text(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis, style = style, modifier = modifier)
}

/**
 * Small label, for example to mark 3D Secure cards.
 */
@Composable
internal fun Tag(text: String, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}
