package com.example.android.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() = rule.collect(
        packageName = "com.example.android",
        maxIterations = 5
    ) {
        pressHome()
        startActivityAndWait()
        device.waitForIdle()

        val dashboardTab = device.wait(Until.findObject(By.text("Dashboard")), 2_000)
        if (dashboardTab != null) {
            listOf("Opportunities", "Roadmap", "Profile", "Dashboard").forEach { label ->
                device.findObject(By.text(label))?.click()
                device.waitForIdle()
            }
        }
    }
}
