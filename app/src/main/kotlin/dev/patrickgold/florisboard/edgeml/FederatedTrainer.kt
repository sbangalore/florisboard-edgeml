package dev.patrickgold.florisboard.edgeml

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

/**
 * Schedules federated training in the background.
 * Training runs when device is charging and on WiFi.
 *
 * Usage:
 * ```
 * // In Application.onCreate()
 * FederatedTrainer.schedule(this)
 * ```
 */
object FederatedTrainer {

    /**
     * Schedule periodic federated training.
     *
     * @param context Application context
     * @param frequency Training frequency (default: DAILY)
     */
    fun schedule(context: Context, frequency: TrainingFrequency = TrainingFrequency.DAILY) {
        val constraints = Constraints.Builder()
            .setRequiresCharging(true)
            .setRequiredNetworkType(NetworkType.UNMETERED) // WiFi only
            .setRequiresBatteryNotLow(true)
            .build()

        val trainingWork = PeriodicWorkRequestBuilder<TrainingWorker>(
            repeatInterval = frequency.intervalDays,
            repeatIntervalTimeUnit = TimeUnit.DAYS
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                "edgeml_training",
                ExistingPeriodicWorkPolicy.KEEP,
                trainingWork
            )
    }

    /**
     * Cancel scheduled training.
     */
    fun cancel(context: Context) {
        WorkManager.getInstance(context)
            .cancelUniqueWork("edgeml_training")
    }
}

/**
 * Training frequency options.
 */
enum class TrainingFrequency(val intervalDays: Long) {
    DAILY(1),
    WEEKLY(7),
    MONTHLY(30)
}

/**
 * Worker that performs on-device training and uploads model updates.
 */
class TrainingWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            // Get collected training samples
            val collector = TrainingCollector() // In real app, get from singleton
            val samples = collector.getSamples()

            // Skip if not enough samples
            if (samples.size < 100) {
                return Result.success()
            }

            // Participate in federated learning round
            EdgeMLClient.getInstance().participateInRound(
                modelId = "next-word-predictor",
                dataProvider = { samples }
            )

            // Clear samples after successful training
            collector.clearSamples()

            Result.success()
        } catch (e: Exception) {
            // Retry on failure
            Result.retry()
        }
    }
}
