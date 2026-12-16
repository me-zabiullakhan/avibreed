package com.example

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.*
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AviaryAlarm
import com.example.monetization.BillingSubscriptionManager
import com.example.util.AlarmScheduler
import com.example.util.AviBootReceiver
import com.example.util.EssentialAlertManager
import com.example.util.NotificationHelper
import com.example.util.configureAppCheck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StartupAndMigrationTest {

    @get:Rule
    val composeTestRule = androidx.compose.ui.test.junit4.createAndroidComposeRule<MainActivity>()

    @Test
    fun `MainActivity full compose composition reaches idle without crash`() {
        composeTestRule.waitForIdle()
    }

    @Test
    fun `MainActivity transitions from Onboarding to AuthScreen upon clicking skip`() {
        composeTestRule.mainClock.advanceTimeBy(3500L)
        composeTestRule.waitForIdle()
        val skipButton = composeTestRule.onAllNodes(hasTestTag("onboarding_skip_button"))
        if (skipButton.fetchSemanticsNodes().isNotEmpty()) {
            skipButton.onFirst().performClick()
            composeTestRule.waitForIdle()
        }
        composeTestRule.onNode(hasTestTag("auth_mode_email")).assertExists()
    }

    @Test
    fun `app metadata and recaptcha site key resources are intact`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("AVIBREED", context.getString(R.string.app_name))
        val siteKey = context.getString(R.string.recaptcha_site_key)
        assertTrue("recaptcha_site_key should not be blank", siteKey.isNotBlank())
    }

    @Test
    fun `configureAppCheck does not crash on startup`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        configureAppCheck(context, null)
        configureAppCheck(
            context,
            Intent(Intent.ACTION_MAIN).putExtra("FIREBASE_APPCHECK_DEBUG_TOKEN", "test-debug-token")
        )
    }

    @Test
    fun `MainActivity launches cleanly on fresh prefs`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).create()
        assertNotNull(controller.get())
        controller.destroy()
    }

    @Test
    fun `MainActivity launches cleanly with corrupted legacy prefs types`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("avibreed_prefs", Context.MODE_PRIVATE)
            .edit()
            .putInt("preferred_theme_mode", 42)
            .putString("onboarding_completed_v1", "not_a_boolean")
            .putInt("preferred_language", 99)
            .putString("startup_permissions_prompted", "bad_bool")
            .commit()

        val controller = Robolectric.buildActivity(MainActivity::class.java).create()
        assertNotNull(controller.get())
        controller.destroy()
    }

    @Test
    fun `BillingSubscriptionManager initializes cleanly even with corrupted legacy billing prefs`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("avibreed_billing_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("trial_started_at_ms", "invalid_long")
            .putString("pro_expires_at_ms", "invalid_long")
            .putString("referral_count_int", "invalid_int")
            .putInt("active_product_id", 1234)
            .commit()

        val manager = BillingSubscriptionManager.getInstance(context)
        assertNotNull(manager)
        assertNotNull(manager.state.value)
        manager.refreshPurchasesAndProducts()
    }

    @Test
    fun `AviBootReceiver AlarmScheduler and NotificationHelper handle package update safely`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NotificationHelper.ensureChannel(context)

        // Seed cached alarm and also corrupt auxiliary pref types to verify upgrade resilience.
        val sampleAlarm = AviaryAlarm(
            id = "alarm_feed_1",
            title = "Morning Softfood",
            category = "Feeding",
            hour = 7L,
            minute = 30L,
            repeatDays = listOf(1L, 2L, 3L, 4L, 5L),
            enabled = true
        )
        AlarmScheduler.syncAlarms(context, listOf(sampleAlarm))
        AlarmScheduler.rescheduleAllFromCache(context)

        context.getSharedPreferences("avibreed_essential_alerts", Context.MODE_PRIVATE)
            .edit()
            .putString("essential_alerts_enabled", "bad_bool")
            .putString("last_alert_at_ms", "bad_long")
            .commit()

        assertTrue(EssentialAlertManager.isEnabled(context))
        EssentialAlertManager.ensureScheduled(context)

        val receiver = AviBootReceiver()
        receiver.onReceive(context, Intent(Intent.ACTION_MY_PACKAGE_REPLACED))
        receiver.onReceive(context, Intent(Intent.ACTION_BOOT_COMPLETED))
    }

    @Test
    fun `MainActivity progresses through start resume and initial compose frames without hang or crash`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java)
            .create()
            .start()
            .resume()
        org.robolectric.shadows.ShadowLooper.idleMainLooper(300, java.util.concurrent.TimeUnit.MILLISECONDS)
        controller.pause().stop().destroy()
        org.robolectric.shadows.ShadowLooper.idleMainLooper(100, java.util.concurrent.TimeUnit.MILLISECONDS)
    }
}
