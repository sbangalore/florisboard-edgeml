package dev.patrickgold.florisboard.edgeml

import ai.edgeml.client.FederatedClient
import android.content.Context

/**
 * Wrapper for EdgeML client initialization.
 *
 * Usage:
 * ```
 * EdgeMLClient.initialize(context, "ek_live_...")
 * val client = EdgeMLClient.getInstance()
 * ```
 */
object EdgeMLClient {
    private lateinit var client: FederatedClient

    /**
     * Initialize EdgeML client with API key.
     * Call this in your Application.onCreate()
     */
    fun initialize(context: Context, apiKey: String) {
        client = FederatedClient(
            apiKey = apiKey,
            serverUrl = "https://api.edgeml.ai"
        )
    }

    /**
     * Get the initialized client instance.
     */
    fun getInstance(): FederatedClient {
        check(::client.isInitialized) { "EdgeMLClient not initialized. Call initialize() first." }
        return client
    }
}
