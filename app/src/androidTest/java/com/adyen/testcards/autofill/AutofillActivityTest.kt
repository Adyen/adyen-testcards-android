package com.adyen.testcards.autofill

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AutofillActivityTest {

    @Test
    fun cancelsWhenStartedWithoutParsedStructure() {
        assertCancelled(intent())
    }

    @Test
    fun cancelsWhenParsedStructureHasAnotherType() {
        val bundle = Bundle().apply { putParcelable(AutofillActivity.EXTRA_PARSED_RESULT, Bundle()) }
        assertCancelled(intent().putExtra(AutofillActivity.EXTRA_BUNDLE, bundle))
    }

    private fun intent() = Intent(ApplicationProvider.getApplicationContext(), AutofillActivity::class.java)

    private fun assertCancelled(intent: Intent) {
        ActivityScenario.launchActivityForResult<AutofillActivity>(intent).use { scenario ->
            assertEquals(Activity.RESULT_CANCELED, scenario.result.resultCode)
        }
    }
}
