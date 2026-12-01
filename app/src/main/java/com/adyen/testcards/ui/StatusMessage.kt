package com.adyen.testcards.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.adyen.testcards.R

/**
 * Shown instead of the list when there is nothing to list, usually because the search query has no matches.
 */
@Composable
internal fun EmptyState(query: String, modifier: Modifier = Modifier) {
    val hasQuery = query.isNotBlank()
    StatusMessage(
        image = R.drawable.card_phone_payment,
        title = stringResource(if (hasQuery) R.string.empty_search_title else R.string.empty_title),
        description = if (hasQuery) {
            stringResource(R.string.empty_search_description, query.trim())
        } else {
            stringResource(R.string.empty_description)
        },
        modifier = modifier,
    )
}

/**
 * Shown instead of the list when the test data could not be loaded.
 */
@Composable
internal fun ErrorState(modifier: Modifier = Modifier) {
    StatusMessage(
        image = R.drawable.man_shrugging,
        title = stringResource(R.string.error_title),
        description = stringResource(R.string.error_description),
        modifier = modifier,
    )
}

@Composable
private fun StatusMessage(
    @DrawableRes image: Int,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            imageVector = ImageVector.vectorResource(image),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth(.8f),
        )
        Spacer(Modifier.padding(32.dp))
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        Text(
            text = description,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp, 8.dp),
        )
    }
}

@Composable
internal fun AppVersion(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    // Looking up the package info is an IPC call, so it is remembered instead of repeated on every recomposition.
    val versionName = remember(context) { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
    versionName?.let { version ->
        Text(
            stringResource(R.string.app_version, version),
            style = MaterialTheme.typography.labelMedium,
            modifier = modifier
        )
    }
}
