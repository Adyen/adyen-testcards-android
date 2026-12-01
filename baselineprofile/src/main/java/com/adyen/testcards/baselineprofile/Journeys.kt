package com.adyen.testcards.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until

internal const val PACKAGE_NAME = "com.adyen.testcards"

private const val TIMEOUT_MILLIS = 5_000L

/**
 * Starts the app from the home screen and waits until the payment methods are listed. Dismisses the dialog asking to
 * enable the autofill service, which is shown as long as the service is disabled.
 */
internal fun MacrobenchmarkScope.startAndWaitForList() {
    pressHome()
    startActivityAndWait()
    device.findObject(By.text("Cancel"))?.click()
    check(device.wait(Until.hasObject(By.scrollable(true)), TIMEOUT_MILLIS)) { "The payment method list is not shown" }
}

/**
 * Flings through the payment method list and back.
 */
internal fun MacrobenchmarkScope.scrollList() {
    val list = device.findObject(By.scrollable(true))
    // Keeps the gestures clear of the system navigation gestures at the edges.
    list.setGestureMargin(device.displayWidth / 5)
    repeat(3) { list.fling(Direction.DOWN) }
    list.fling(Direction.UP)
    device.waitForIdle()
}

/**
 * Searches for a card brand and clears the query again.
 */
internal fun MacrobenchmarkScope.search() {
    val searchField = device.findObject(By.clazz("android.widget.EditText"))
    searchField.text = "visa"
    device.waitForIdle()
    searchField.text = ""
    device.waitForIdle()
}
