package com.adyen.testcards.autofill

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.service.autofill.Dataset
import android.view.autofill.AutofillManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.os.BundleCompat
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.adyen.testcards.ui.theme.AdyenTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
internal class AutofillActivity : ComponentActivity() {

    private val viewModel: AutofillViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Without the parsed structure there is nothing to autofill, so the request is cancelled instead of crashing.
        if (getParsedStructure(intent.getBundleExtra(EXTRA_BUNDLE)) == null) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        viewModel.dataset
            .flowWithLifecycle(lifecycle)
            .onEach(::onDataset)
            .launchIn(lifecycleScope)

        enableEdgeToEdge()
        setContent {
            AdyenTheme {
                AutofillScreen(
                    viewModel = viewModel,
                    onDismiss = ::finish,
                )
            }
        }
    }

    private fun onDataset(dataset: Dataset) {
        val resultIntent = Intent().apply {
            putExtra(AutofillManager.EXTRA_AUTHENTICATION_RESULT, dataset)
        }
        setResult(RESULT_OK, resultIntent)
        finish()
    }

    companion object {

        internal const val EXTRA_BUNDLE = "EXTRA_BUNDLE"
        internal const val EXTRA_PARSED_RESULT = "EXTRA_PARSED_RESULT"

        /**
         * Reads the [ParsedStructure] from the [EXTRA_BUNDLE] extra, or returns `null` when it is missing or of
         * another type.
         */
        internal fun getParsedStructure(bundle: Bundle?): ParsedStructure? =
            bundle?.let { BundleCompat.getParcelable(it, EXTRA_PARSED_RESULT, ParsedStructure::class.java) }

        internal fun createPendingIntent(
            context: Context,
            parsedStructure: ParsedStructure,
            requestCode: Int,
        ): PendingIntent {
            val intent = Intent(context, AutofillActivity::class.java).apply {
                // Wrap parsed structure in a bundle to ensure it's available in extra's on older android versions.
                val bundle = Bundle().apply { putParcelable(EXTRA_PARSED_RESULT, parsedStructure) }
                putExtra(EXTRA_BUNDLE, bundle)
            }

            // Immutable, because the app being autofilled launches it. The extras the system adds (such as the assist
            // structure) are not needed, since the structure is already parsed by the service.
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_CANCEL_CURRENT,
            )
        }
    }
}
