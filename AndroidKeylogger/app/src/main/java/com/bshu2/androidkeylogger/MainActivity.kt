package com.bshu2.androidkeylogger

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.content.ContextCompat
import com.bshu2.androidkeylogger.core.design.AppTheme
import com.bshu2.androidkeylogger.ui.AppScaffold

/** Single Compose host. Tabs live in [AppScaffold]; no second activity. */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recoverUploads()
        setContent {
            AppTheme { AppScaffold(onOpenAccessibility = ::openAccessibilitySettings) }
        }
    }

    /**
     * Opening the app is a recovery point: re-arm both triggers and flush any
     * queued logs. This restores uploads after an OEM drops the alarm or
     * skips the boot receiver.
     */
    private fun recoverUploads() {
        if (!Prefs.hasConsent(this)) return
        AccessibilityRepair.repair(this)
        AlarmScheduler.schedule(this)
        UploadJobScheduler.schedule(this)
        UploadPipeline.runAsync(this)
    }

    private fun openAccessibilitySettings() {
        requestNotificationPermission()
        try {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, R.string.enable_service_hint, Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, R.string.cannot_open_settings, Toast.LENGTH_LONG).show()
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
        }
    }
}
