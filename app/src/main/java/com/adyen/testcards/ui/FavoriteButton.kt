package com.adyen.testcards.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.adyen.testcards.ui.theme.AdyenTheme

@Composable
internal fun FavoriteButton(
    isFavorite: Boolean,
    onClick: (Boolean) -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    IconToggleButton(
        checked = isFavorite,
        onCheckedChange = { checked ->
            hapticFeedback.performHapticFeedback(
                if (checked) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff,
            )
            onClick(checked)
        },
        // The toggle state (on/off) is announced on top of this label.
        modifier = Modifier.semantics { contentDescription = "Favorite" },
    ) {
        AnimatedContent(
            targetState = isFavorite,
            transitionSpec = {
                // Favoriting pops the filled heart in with a bounce, unfavoriting settles back without one.
                val dampingRatio = if (targetState) Spring.DampingRatioMediumBouncy else Spring.DampingRatioNoBouncy
                val enter = scaleIn(spring(dampingRatio, Spring.StiffnessMediumLow), initialScale = 0.4f) +
                    fadeIn(tween(durationMillis = 90))
                val exit =
                    scaleOut(tween(durationMillis = 90), targetScale = 0.4f) + fadeOut(tween(durationMillis = 90))
                enter togetherWith exit
            },
            label = "favorite",
        ) { favorite ->
            if (favorite) {
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            } else {
                Icon(
                    Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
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
