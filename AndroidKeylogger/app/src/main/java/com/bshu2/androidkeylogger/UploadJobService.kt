package com.bshu2.androidkeylogger

import android.app.job.JobParameters
import android.app.job.JobService
import android.util.Log
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/** Runs one pipeline pass for the persisted backup job. */
class UploadJobService : JobService() {

    private val io: ExecutorService = Executors.newSingleThreadExecutor()

    override fun onStartJob(params: JobParameters): Boolean {
        Log.d(UploadPipeline.TAG, "job started id=${params.jobId}")
        AccessibilityRepair.repair(applicationContext)
        io.execute {
            try {
                UploadPipeline.run(applicationContext)
            } catch (e: Exception) {
                Log.e(UploadPipeline.TAG, "job pipeline failed", e)
            } finally {
                jobFinished(params, false)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        Log.d(UploadPipeline.TAG, "job stopped id=${params.jobId}")
        return true
    }

    override fun onDestroy() {
        io.shutdown()
        super.onDestroy()
    }
}
