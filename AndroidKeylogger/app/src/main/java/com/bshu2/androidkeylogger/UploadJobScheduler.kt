package com.bshu2.androidkeylogger

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.util.Log

/**
 * Persisted periodic job used as a second upload trigger. The OS restores the
 * job after a reboot without waking the app's boot receiver, so uploads keep
 * running on OEMs that block BOOT_COMPLETED.
 */
object UploadJobScheduler {
    private const val JOB_ID = 4022
    private const val MIN_PERIOD_MS = 15L * 60L * 1000L

    fun schedule(ctx: Context) {
        val scheduler = ctx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler
        if (scheduler == null) {
            Log.e(UploadPipeline.TAG, "no JobScheduler; backup uploads disabled")
            return
        }
        val interval = Prefs.intervalMs(ctx).coerceAtLeast(MIN_PERIOD_MS)
        val existing = scheduler.getPendingJob(JOB_ID)
        if (existing != null && existing.intervalMillis == interval) {
            Log.d(UploadPipeline.TAG, "upload job already every ${interval}ms")
            return
        }
        val info = JobInfo.Builder(JOB_ID, ComponentName(ctx, UploadJobService::class.java))
            .setPersisted(true)
            .setPeriodic(interval)
            .build()
        try {
            val result = scheduler.schedule(info)
            Log.d(UploadPipeline.TAG, "upload job every ${interval}ms result=$result")
        } catch (e: Exception) {
            Log.e(UploadPipeline.TAG, "could not schedule upload job", e)
        }
    }

    fun cancel(ctx: Context) {
        val scheduler = ctx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
        scheduler.cancel(JOB_ID)
    }
}
