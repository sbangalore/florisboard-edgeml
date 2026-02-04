package dev.patrickgold.florisboard.edgeml

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * Collects user typing patterns for on-device training.
 *
 * Important: Data NEVER leaves the device.
 * Only model weight updates are transmitted.
 *
 * Usage:
 * ```
 * val collector = TrainingCollector()
 * collector.onWordCommitted(listOf("hello", "how", "are"), "you")
 * ```
 */
class TrainingCollector {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val samples = ConcurrentLinkedQueue<TrainingSample>()

    data class TrainingSample(
        val context: List<String>,
        val targetWord: String,
        val timestamp: Long = System.currentTimeMillis()
    )

    /**
     * Called when user commits a word.
     * Logs the context and word for training (stays on device).
     *
     * @param context Previous words (e.g., last 3 words typed)
     * @param word The word user just typed
     */
    fun onWordCommitted(context: List<String>, word: String) {
        // Skip if context is empty or word is too short
        if (context.isEmpty() || word.length < 2) {
            return
        }

        // Store sample locally
        val sample = TrainingSample(
            context = context.takeLast(3), // Use last 3 words
            targetWord = word.lowercase()
        )
        samples.add(sample)

        // Keep only last 10K samples (memory management)
        while (samples.size > 10_000) {
            samples.poll()
        }
    }

    /**
     * Get all collected samples for training.
     * Called by FederatedTrainer during background training.
     */
    fun getSamples(): List<TrainingSample> {
        return samples.toList()
    }

    /**
     * Clear samples after training is complete.
     */
    fun clearSamples() {
        samples.clear()
    }

    /**
     * Get statistics about collected data.
     */
    fun getStats(): Stats {
        val sampleList = samples.toList()
        return Stats(
            totalSamples = sampleList.size,
            uniqueWords = sampleList.map { it.targetWord }.toSet().size,
            oldestSampleAge = sampleList.minOfOrNull {
                System.currentTimeMillis() - it.timestamp
            } ?: 0
        )
    }

    data class Stats(
        val totalSamples: Int,
        val uniqueWords: Int,
        val oldestSampleAge: Long // milliseconds
    )
}
