package com.adyen.testcards.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle

/**
 * Segmented list item for a test card or credential.
 *
 * Clicking calls [onClick], or opens the copy menu when [onClick] is `null`. Long clicking always opens the copy menu
 * with [copyItems] (label to value), which is only called once the menu opens.
 */
@Composable
internal fun PaymentMethodListItem(
    title: String,
    shapes: ListItemShapes,
    isFavorite: Boolean,
    onFavoriteClick: (Boolean) -> Unit,
    copyItems: @Composable () -> Map<String, String>,
    modifier: Modifier = Modifier,
    titleStyle: TextStyle = TextStyle.Default,
    overline: String? = null,
    @DrawableRes icon: Int? = null,
    onClick: (() -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
) {
    var isFavoriteState by remember(isFavorite) { mutableStateOf(isFavorite) }
    var showCopyMenu by remember { mutableStateOf(false) }

    SegmentedListItem(
        onClick = { if (onClick != null) onClick() else showCopyMenu = true },
        onLongClick = { showCopyMenu = true },
        shapes = shapes,
        colors = segmentedListItemColors(),
        leadingContent = icon?.let { { PaymentMethodIcon(it) } },
        overlineContent = overline?.let { { SingleLineText(it) } },
        supportingContent = supportingContent,
        trailingContent = {
            FavoriteButton(isFavoriteState) {
                isFavoriteState = it
                onFavoriteClick(it)
            }
        },
        // The default aligns leading and trailing content to the top in three-line items (for example in favorites).
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Box {
            SingleLineText(text = title, style = LocalTextStyle.current.merge(titleStyle))
            CopyMenu(expanded = showCopyMenu, onDismissRequest = { showCopyMenu = false }, items = copyItems)
        }
    }
}

// Segments are drawn on the surfaceContainer background, so they use the brighter surface to stand out.
@Composable
private fun segmentedListItemColors(): ListItemColors =
    ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceBright)
