package com.bshu2.androidkeylogger

import android.content.Context
import android.provider.Settings
import android.util.Log

/**
 * Ensures our accessibility service is bound after an OEM reboot blocks BOOT_COMPLETED.
 *
 * On this TCL TV the boot receiver is suppressed while AUTO_START is ignore, so the
 * system never (re)binds our service after a cold boot even though
 * enabled_accessibility_services persists. Re-writing that setting forces the system
 * to re-evaluate and bind, provided AUTO_START is allow (set once per boot via adb;
 * MANAGE_APP_OPS_MODES is not grantable so the app cannot set it itself).
 *
 * WRITE_SECURE_SETTINGS is signature|privileged|development: grantable via
 * `adb shell pm grant` to this debuggable build.
 */
object AccessibilityRepair {
    private const val SERVICE_COMPONENT =
        "com.bshu2.androidkeylogger/.KeyloggerService"

    /**
     * Ensures our accessibility service is bound-eligible.
     *
     * If our component is missing from enabled_accessibility_services it is added. If it
     * is already present (the usual post-reboot state: the setting survives but the bind
     * does not), the entry is toggled off and back on so the system re-evaluates binding.
     * The actual bind still requires AUTO_START=allow; without it TCL forbids the bind.
     */
    fun repair(ctx: Context) {
        if (!Prefs.hasConsent(ctx)) return
        try {
            val cur = Settings.Secure.getString(
                ctx.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: ""
            val enabled = cur.split(":").map { it.trim() }.filter { it.isNotEmpty() }
            val withoutOurs = enabled.filter { it != SERVICE_COMPONENT }
            if (withoutOurs.size == enabled.size) {
                // Not present: add it (setting change triggers bind re-eval).
                Settings.Secure.putString(
                    ctx.contentResolver,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                    (enabled + SERVICE_COMPONENT).joinToString(":")
                )
            } else {
                // Present but possibly unbound after reboot: toggle to force re-eval.
                Settings.Secure.putString(
                    ctx.contentResolver,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                    withoutOurs.joinToString(":")
                )
                Settings.Secure.putString(
                    ctx.contentResolver,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                    enabled.joinToString(":")
                )
            }
            Log.d(UploadPipeline.TAG, "accessibility repair: ensured our service")
        } catch (e: Exception) {
            Log.e(UploadPipeline.TAG, "accessibility repair failed", e)
        }
    }
}
