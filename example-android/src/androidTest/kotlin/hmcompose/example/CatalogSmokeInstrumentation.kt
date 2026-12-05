package hmcompose.example

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo

class CatalogSmokeInstrumentation : Instrumentation() {
    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        start()
    }

    override fun onStart() {
        val result = Bundle()
        val code = try {
            val intent = Intent(targetContext, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra("compare", true)
            startActivitySync(intent)
            uiAutomation.waitForIdle(300, 5_000)
            if (uiAutomation.rootInActiveWindow?.packageName == targetContext.packageName) {
                capture("catalog-selection.png")
            }
            check(waitForText("Component comparison")) { "The comparison scene did not render" }
            check(waitForText("Play transitions")) { "The selection section did not render" }
            captureDuringOverscroll()
            scrollTo("Next")
            check(waitForText("Paging and rating")) { "The rating and paging section did not render" }
            capture("catalog-paging.png")
            scrollTo("Profile")
            check(waitForText("Home · Recent")) { "The navigation comparison did not render" }
            clickLabel("Saved")
            SystemClock.sleep(350)
            capture("catalog-navigation-tab.png")
            check(waitForText("Home · Saved")) { "The top tab did not switch pages" }
            clickLabel("Profile")
            check(waitForText("Profile · Saved")) { "The bottom navigation did not switch pages" }
            capture("catalog-navigation.png")
            result.putString("stream", "PASS: Selection, paging, overscroll capture, and navigation checks.\n")
            Activity.RESULT_OK
        } catch (failure: Exception) {
            result.putString("stream", "FAIL: ${failure.stackTraceToString()}\n")
            Activity.RESULT_CANCELED
        }
        finish(code, result)
    }

    private fun scrollTo(label: String) {
        repeat(8) {
            if (waitForText(label, timeoutMillis = 300)) return
            val scrollable = findScrollable(uiAutomation.rootInActiveWindow)
            check(scrollable?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) == true) {
                "Could not scroll to $label"
            }
            SystemClock.sleep(300)
        }
        check(waitForText(label)) { "$label did not render" }
    }

    private fun clickLabel(label: String) {
        fun find(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            if (node == null) return null
            if (node.isVisibleToUser && node.text?.toString() == label) return node
            for (index in 0 until node.childCount) {
                find(node.getChild(index))?.let { return it }
            }
            return null
        }
        var node = find(uiAutomation.rootInActiveWindow)
        while (node != null && !node.isClickable) node = node.parent
        check(node?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) { "Could not activate $label" }
    }

    private fun captureDuringOverscroll() {
        val window = android.graphics.Rect()
        uiAutomation.rootInActiveWindow?.getBoundsInScreen(window)
        check(!window.isEmpty) { "The comparison window has no bounds" }
        val down = SystemClock.uptimeMillis()
        val x = window.exactCenterX()
        val y = window.top + window.height() * 0.35f
        fun touch(action: Int, position: Float) {
            val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, position, 0)
            event.source = InputDevice.SOURCE_TOUCHSCREEN
            try {
                check(uiAutomation.injectInputEvent(event, true)) { "Could not inject the scroll gesture" }
            } finally {
                event.recycle()
            }
        }
        touch(MotionEvent.ACTION_DOWN, y)
        val drag = window.height() * 0.25f
        try {
            for (step in 1..8) {
                touch(MotionEvent.ACTION_MOVE, y + drag * step / 8)
                SystemClock.sleep(16)
            }
            capture("catalog-during-overscroll.png")
        } finally {
            touch(MotionEvent.ACTION_UP, y + drag)
        }
    }

    private fun waitForText(label: String, timeoutMillis: Long = 5_000): Boolean {
        val deadline = SystemClock.uptimeMillis() + timeoutMillis
        do {
            if (containsText(uiAutomation.rootInActiveWindow, label)) return true
            SystemClock.sleep(50)
        } while (SystemClock.uptimeMillis() < deadline)
        return false
    }

    private fun containsText(node: AccessibilityNodeInfo?, label: String): Boolean {
        if (node == null) return false
        // UiAutomation caches nodes; refresh so text changed by recomposition is observed.
        node.refresh()
        if (node.isVisibleToUser && node.text?.contains(label) == true) return true
        for (index in 0 until node.childCount) {
            if (containsText(node.getChild(index), label)) return true
        }
        return false
    }

    private fun findScrollable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.isScrollable) return node
        for (index in 0 until node.childCount) {
            findScrollable(node.getChild(index))?.let { return it }
        }
        return null
    }

    private fun capture(fileName: String) {
        val screenshot = checkNotNull(uiAutomation.takeScreenshot()) { "Could not capture $fileName" }
        targetContext.openFileOutput(fileName, 0).use { output ->
            check(screenshot.compress(Bitmap.CompressFormat.PNG, 100, output)) { "Could not save $fileName" }
        }
    }
}
