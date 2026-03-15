package com.example.healthpro.genie

import android.content.Context
import android.content.SharedPreferences

/**
 * Feature flags for Genie. Gates automation behind a kill switch.
 *
 * isAutomationEnabled is true ONLY when:
 * 1. User preference is enabled (SharedPrefs)
 * 2. GenieAccessibilityService is actually running (system state)
 * 3. User has granted consent (ConsentManager)
 *
 * This prevents false-positive "enabled" states where the preference
 * says enabled but the service isn't actually running.
 */
object FeatureFlags {

    private const val PREFS_NAME = "genie_feature_flags"
    private const val KEY_AUTOMATION_ENABLED = "automation_enabled"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Returns true ONLY if all three conditions are met:
     * 1. User preference allows automation
     * 2. GenieAccessibilityService is running in the system
     * 3. User has granted consent
     *
     * This is the SINGLE SOURCE OF TRUTH for "can Genie automate?"
     */
    fun isAutomationEnabled(context: Context): Boolean {
        val prefEnabled = prefs(context).getBoolean(KEY_AUTOMATION_ENABLED, true)
        val serviceRunning = GenieAccessibilityService.isRunning()
        val hasConsent = ConsentManager.hasConsent(context)
        return prefEnabled && serviceRunning && hasConsent
    }

    /**
     * Returns only the user preference, ignoring system state.
     * Use this to check if the user WANTS automation, even if
     * the service isn't running yet.
     */
    fun isAutomationPreferenceEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AUTOMATION_ENABLED, true)

    fun setAutomationEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit()
            .putBoolean(KEY_AUTOMATION_ENABLED, enabled)
            .apply()
    }
}
