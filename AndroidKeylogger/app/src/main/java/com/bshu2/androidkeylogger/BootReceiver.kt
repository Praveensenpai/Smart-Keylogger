package com.bshu2.androidkeylogger

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Re-arms the upload cycle after a reboot or an in-place update. Capture is an
 * accessibility service, so the system owns rebinding it; this receiver only
 * restores the app's own scheduled work.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                if (!Prefs.hasConsent(context)) return
                Log.d(UploadPipeline.TAG, "boot event ${intent.action}; re-arming upload")
                AccessibilityRepair.repair(context)
                AlarmScheduler.schedule(context)
                UploadJobScheduler.schedule(context)
                context.sendBroadcast(
                    Intent(context, UploadReceiver::class.java)
                        .setAction(UploadReceiver.ACTION_UPLOAD)
                )
            }
        }
    }
}
