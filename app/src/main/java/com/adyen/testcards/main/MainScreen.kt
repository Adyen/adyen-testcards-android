package com.adyen.testcards.main

import android.content.Intent
import android.provider.Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE
import android.view.autofill.AutofillManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adyen.testcards.domain.TestDataItem
import com.adyen.testcards.ui.AdyenSearchBar
import com.adyen.testcards.ui.AppVersion
import com.adyen.testcards.ui.EmptyState
import com.adyen.testcards.ui.ErrorState
import com.adyen.testcards.ui.PaymentMethodList
import com.adyen.testcards.ui.PaymentMethodsUIState
import com.adyen.testcards.ui.fadeThrough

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
        // Keyed on the kind of state, so the list only fades when it appears or switches to the empty or error state.
        AnimatedContent(
            targetState = uiState,
            contentKey = { it::class },
            transitionSpec = { fadeThrough() },
            label = "main",
        ) { state ->
            when (state) {
                is PaymentMethodsUIState.Loading -> Unit
                is PaymentMethodsUIState.Content -> MainContent(state, onFavoriteClick, innerPadding)
                is PaymentMethodsUIState.Empty -> MainEmpty(state.query, innerPadding)
                is PaymentMethodsUIState.Error -> MainError(innerPadding)
            }
        }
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
            title = { Text("Almost there!") },
            text = { Text("Enable the Adyen Test Cards service to easily fill in test data.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        currentContext.startActivity(
                            Intent(ACTION_REQUEST_SET_AUTOFILL_SERVICE, "package:com.adyen.testcards".toUri()),
                        )
                        shouldShowDialog = false
                    },
                ) { Text("Go to settings") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        shouldShowDialog = false
                    },
                ) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun MainContent(
    uiState: PaymentMethodsUIState.Content,
    onFavoriteClick: (TestDataItem, Boolean) -> Unit,
    innerPadding: PaddingValues,
) {
    // The insets go into the content padding, so the list scrolls behind the system bars instead of being clipped.
    val layoutDirection = LocalLayoutDirection.current
    PaymentMethodList(
        paymentMethods = uiState.paymentMethods,
        query = uiState.query,
        onFavoriteClick = onFavoriteClick,
        contentPadding = PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
            top = innerPadding.calculateTopPadding(),
            end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
            bottom = innerPadding.calculateBottomPadding() + 16.dp,
        ),
        modifier = Modifier.consumeWindowInsets(innerPadding),
    ) {
        item(contentType = "AppVersion") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                AppVersion()
            }
        }
    }
}

@Composable
private fun MainEmpty(query: String, innerPadding: PaddingValues) {
    Box(Modifier.padding(innerPadding)) {
        EmptyState(query)
        AppVersion(
            Modifier
                .padding(16.dp)
                .align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun MainError(innerPadding: PaddingValues) {
    Box(Modifier.padding(innerPadding)) {
        ErrorState()
        AppVersion(
            Modifier
                .padding(16.dp)
                .align(Alignment.BottomCenter),
        )
    }
}
