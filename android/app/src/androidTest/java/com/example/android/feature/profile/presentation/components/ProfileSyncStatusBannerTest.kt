package com.example.android.feature.profile.presentation.components

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.android.core.ui.theme.SkillPilotTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class ProfileSyncStatusBannerTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun syncFailureShowsRetryAndDoesNotShowConflictResolution() {
        var retryCount = 0
        composeRule.setContent {
            SkillPilotTheme {
                ProfileSyncStatusBanner(
                    isRefreshing = false,
                    isStale = false,
                    isPendingSync = false,
                    isSyncFailed = false,
                    onRetrySync = { retryCount += 1 }
                )
            }
        }

        composeRule.onAllNodesWithText("Review").assertCountEquals(0)
        composeRule.onAllNodesWithText("Resolve profile changes").assertCountEquals(0)
        composeRule.onAllNodesWithText("Profile changes could not sync. Your local copy is retained.").assertCountEquals(0)

        composeRule.setContent {
            SkillPilotTheme {
                ProfileSyncStatusBanner(
                    isRefreshing = false,
                    isStale = false,
                    isPendingSync = false,
                    isSyncFailed = true,
                    onRetrySync = { retryCount += 1 }
                )
            }
        }
        composeRule.onNodeWithText("Profile changes could not sync. Your local copy is retained.").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals(1, retryCount) }
    }
}