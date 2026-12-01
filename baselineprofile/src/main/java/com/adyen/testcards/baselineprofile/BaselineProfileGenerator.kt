package com.adyen.testcards.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates the Baseline Profile of the app. Run `./gradlew :app:generateReleaseBaselineProfile` with a device or
 * emulator (API 33+, or rooted API 28+) connected, and commit the updated profiles in `app/src/release/generated`.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    // Only startup goes into the startup profile, so the classes on the critical path are laid out together in the dex.
    @Test
    fun startup() = rule.collect(packageName = PACKAGE_NAME, includeInStartupProfile = true) {
        startAndWaitForList()
    }

    @Test
    fun browseAndSearch() = rule.collect(packageName = PACKAGE_NAME) {
        startAndWaitForList()
        scrollList()
        search()
    }
}
