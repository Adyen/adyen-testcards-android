package com.adyen.testcards.main

import android.content.Intent
import android.provider.Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE
import android.view.autofill.AutofillManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adyen.testcards.R
import com.adyen.testcards.domain.TestDataItem
import com.adyen.testcards.ui.AdyenSearchBar
import com.adyen.testcards.ui.AppVersion
import com.adyen.testcards.ui.PaymentMethodsContent
import com.adyen.testcards.ui.PaymentMethodsUIState

@Composable
internal fun MainScreen(
    mainViewModel: MainViewModel = viewModel(),
) {
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

    MainScreen(
        uiState = uiState,
        onQueryChange = mainViewModel::onQueryChange,
        onFavoriteClick = mainViewModel::onFavoriteClick,
    )
}

@Composable
private fun MainScreen(
    uiState: PaymentMethodsUIState,
    onQueryChange: (String) -> Unit,
    onFavoriteClick: (TestDataItem, Boolean) -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    // The list scrolls behind the search bar, so the bar needs its own background.
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                AdyenSearchBar(
                    query = uiState.query,
                    onQueryChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        // Includes the keyboard, so the end of the list stays reachable while searching.
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        PaymentMethodsContent(
            uiState = uiState,
            onFavoriteClick = onFavoriteClick,
            contentPadding = innerPadding,
            footer = { AppVersion(it) },
        )
    }

    val currentContext = LocalContext.current
    // Checked once when entering the screen. This is synchronous, so it doesn't need a coroutine and the dialog shows in
    // the first frame.
    var shouldShowDialog by remember {
        val autofillManager = currentContext.getSystemService(AutofillManager::class.java)
        mutableStateOf(autofillManager.isAutofillSupported && !autofillManager.hasEnabledAutofillServices())
    }

    if (shouldShowDialog) {
        AlertDialog(
            onDismissRequest = { shouldShowDialog = false },
            icon = { Icon(Icons.Default.Settings, null) },
            title = { Text(stringResource(R.string.enable_autofill_title)) },
            text = { Text(stringResource(R.string.enable_autofill_description)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        currentContext.startActivity(
                            Intent(ACTION_REQUEST_SET_AUTOFILL_SERVICE, "package:com.adyen.testcards".toUri()),
                        )
                        shouldShowDialog = false
                    },
                ) { Text(stringResource(R.string.enable_autofill_confirm)) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        shouldShowDialog = false
                    },
                ) { Text(stringResource(R.string.enable_autofill_dismiss)) }
            },
        )
    }
}
