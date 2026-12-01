package com.adyen.testcards.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.adyen.testcards.R
import com.adyen.testcards.ui.theme.AdyenTheme
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

private const val TOGGLE_INITIAL_SCALE = 0.4f

/**
 * Toggles an item as favorite. The haptic feedback is performed by [PaymentMethodList], so it is read once for the
 * whole list instead of in every row.
 */
@Composable
internal fun FavoriteButton(
    isFavorite: Boolean,
    onClick: (Boolean) -> Unit,
) {
    // A single animated icon instead of AnimatedContent, so rows that are never toggled don't set up a transition.
    val scale = remember { Animatable(1f) }
    val coroutineScope = rememberCoroutineScope()
    val label = stringResource(R.string.favorite)

    IconToggleButton(
        checked = isFavorite,
        onCheckedChange = { checked ->
            onClick(checked)
            // Undispatched, so the icon has already shrunk when the new icon is drawn.
            coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                // Favoriting pops the filled heart in with a bounce, unfavoriting settles back without one.
                val dampingRatio = if (checked) Spring.DampingRatioMediumBouncy else Spring.DampingRatioNoBouncy
                scale.snapTo(TOGGLE_INITIAL_SCALE)
                scale.animateTo(1f, spring(dampingRatio, Spring.StiffnessMediumLow))
            }
        },
        // The toggle state (on/off) is announced on top of this label.
        modifier = Modifier.semantics { contentDescription = label },
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = null,
            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            // Read in the draw phase, so the animation doesn't recompose the row.
            modifier = Modifier.graphicsLayer {
                val currentScale = scale.value
                scaleX = currentScale
                scaleY = currentScale
                // Fades in during the first part of the scale animation.
                alpha = ((currentScale - TOGGLE_INITIAL_SCALE) / 0.3f).coerceIn(0f, 1f)
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoriteButtonPreview() {
    AdyenTheme {
        Column {
            FavoriteButton(isFavorite = true) {}
            FavoriteButton(isFavorite = false) {}
        }
    }
}
