package com.adyen.testcards.main

import android.content.Intent
import android.provider.Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE
import android.view.autofill.AutofillManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adyen.testcards.ui.AdyenSearchBar
import com.adyen.testcards.ui.AppVersion
import com.adyen.testcards.ui.EmptyState
import com.adyen.testcards.ui.ErrorState
import com.adyen.testcards.ui.creditCardSection
import com.adyen.testcards.ui.fadeThrough
import com.adyen.testcards.ui.favoritesSection
import com.adyen.testcards.ui.paymentMethodSection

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
    uiState: MainUIState,
    onQueryChange: (String) -> Unit,
    onFavoriteClick: (Any, Boolean) -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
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
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Keyed on the kind of state, so the list only fades when switching to or from the empty or error state.
            AnimatedContent(
                targetState = uiState,
                contentKey = { it::class to it.isLoading },
                transitionSpec = { fadeThrough() },
                label = "main",
            ) { state ->
                when (state) {
                    is MainUIState.Content -> MainContent(state, onFavoriteClick)
                    is MainUIState.Empty -> if (!state.isLoading) MainEmpty(state.query)
                    is MainUIState.Error -> MainError()
                }
            }
        }
    }

    val currentContext = LocalContext.current
    var shouldShowDialog by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val autofillManager = currentContext.getSystemService(AutofillManager::class.java)
        shouldShowDialog = autofillManager.isAutofillSupported && !autofillManager.hasEnabledAutofillServices()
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
    uiState: MainUIState.Content,
    onFavoriteClick: (Any, Boolean) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        val paymentMethods = uiState.paymentMethods

        if (paymentMethods.hasFavorites()) {
            favoritesSection(
                paymentMethods.favoriteCreditCards,
                paymentMethods.favoriteEntries,
                onFavoriteClick,
            )
        }

        if (paymentMethods.creditCards.isNotEmpty()) {
            creditCardSection(paymentMethods.creditCards, onFavoriteClick)
        }

        paymentMethods.paymentMethods.forEach { paymentMethod ->
            paymentMethodSection(paymentMethod, onFavoriteClick)
        }

        item {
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
private fun MainEmpty(query: String) {
    Box {
        EmptyState(query)
        AppVersion(
            Modifier
                .padding(16.dp)
                .align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun MainError() {
    Box {
        ErrorState()
        AppVersion(
            Modifier
                .padding(16.dp)
                .align(Alignment.BottomCenter),
        )
    }
}
