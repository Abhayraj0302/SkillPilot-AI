package com.example.android.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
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
        maxIterations = 3
    ) {
        pressHome()
        startActivityAndWait()

        // Handle login or skip login if already logged in / on welcome screen
        try {
            val loginButton = device.findObject(By.textContains("Sign in"))
            if (loginButton != null) {
                loginButton.click()
                device.wait(Until.hasObject(By.textContains("Email")), 2000)
                val emailField = device.findObject(By.clazz("android.widget.EditText"))
                emailField?.text = "aarav.sharma@college.edu"
                device.findObject(By.textContains("Login"))?.click()
                device.wait(Until.hasObject(By.textContains("Dashboard")), 3000)
            }
        } catch (_: Exception) {}

        device.waitForIdle()

        // Switch through each bottom-nav tab and scroll Opportunities list
        try {
            val opportunitiesTab = device.findObject(By.textContains("Opportunities"))
            opportunitiesTab?.click()
            device.wait(Until.hasObject(By.textContains("Opportunities")), 2000)

            val list = device.findObject(By.clazz("androidx.recyclerview.widget.RecyclerView"))
                ?: device.findObject(By.res("android:id/list"))
            list?.fling(Direction.DOWN)

            val roadmapTab = device.findObject(By.textContains("Roadmap"))
            roadmapTab?.click()
            device.wait(Until.hasObject(By.textContains("Roadmap")), 2000)

            val profileTab = device.findObject(By.textContains("Profile"))
            profileTab?.click()
            device.wait(Until.hasObject(By.textContains("Profile")), 2000)

            val dashboardTab = device.findObject(By.textContains("Dashboard"))
            dashboardTab?.click()
            device.wait(Until.hasObject(By.textContains("Dashboard")), 2000)
        } catch (_: Exception) {}
    }
}
