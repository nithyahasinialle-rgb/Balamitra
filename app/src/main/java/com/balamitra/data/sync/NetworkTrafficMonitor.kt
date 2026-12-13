package com.balamitra.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.TrafficStats
import android.os.Build
import android.os.Process
import android.speech.SpeechRecognizer
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.security.MessageDigest
import java.util.Locale

/**
 * Real OS-level telemetry for Balamitra's network footprint and connectivity state.
 * - Uses TrafficStats UID counters for exact socket bytes used by com.balamitra.app (0 B offline).
 * - Separately tracks estimated system SpeechRecognizer service bytes when cloud ASR is used,
 *   because Android's SpeechRecognizer executes under Google's system UID rather than the app UID.
 */
object NetworkTrafficMonitor {

    private var baselineUidBytes: Long? = null

    @Volatile
    var appSyncBytesToday: Long = 0L
        private set

    @Volatile
    var estimatedSpeechServiceBytesToday: Long = 0L
        private set

    @Volatile
    var speechUtterancesOfflineCount: Int = 0
        private set

    @Volatile
    var speechUtterancesCloudEstCount: Int = 0
        private set

    fun ensureBaseline() {
        if (baselineUidBytes == null) {
            baselineUidBytes = readRawUidBytes()
        }
    }

    private fun readRawUidBytes(): Long {
        val uid = Process.myUid()
        val tx = TrafficStats.getUidTxBytes(uid)
        val rx = TrafficStats.getUidRxBytes(uid)
        val safeTx = if (tx == TrafficStats.UNSUPPORTED.toLong() || tx < 0L) 0L else tx
        val safeRx = if (rx == TrafficStats.UNSUPPORTED.toLong() || rx < 0L) 0L else rx
        return safeTx + safeRx
    }

    fun getAppUidNetworkBytesDelta(): Long {
        val base = baselineUidBytes ?: run {
            val init = readRawUidBytes()
            baselineUidBytes = init
            init
        }
        return (readRawUidBytes() - base).coerceAtLeast(0L)
    }

    fun getTotalObservedBytesToday(): Long {
        return getAppUidNetworkBytesDelta() + appSyncBytesToday + estimatedSpeechServiceBytesToday
    }

    fun recordSyncPayloadBytes(bytes: Long) {
        if (bytes > 0) {
            appSyncBytesToday += bytes
        }
    }

    fun recordSpeechRecognitionUsage(context: Context, speakingDurationMs: Long) {
        val online = isNetworkAvailable(context)
        val onDeviceSupported = isOnDeviceAsrSupported(context)
        if (!online || onDeviceSupported) {
            speechUtterancesOfflineCount++
        } else {
            // Compressed AMR-WB / Opus (~2.2 KB/s) + RPC framing (~2 KB) billed to system Speech UID
            val secs = (speakingDurationMs.coerceAtLeast(1000L)) / 1000.0
            val est = (secs * 2200.0).toLong() + 2048L
            estimatedSpeechServiceBytesToday += est
            speechUtterancesCloudEstCount++
        }
    }

    fun isOnDeviceAsrSupported(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
            } catch (_: Throwable) {
                false
            }
        } else {
            false
        }
    }

    fun isNetworkAvailable(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
            val active = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(active) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } catch (_: Throwable) {
            false
        }
    }

    fun observeConnectivity(context: Context): Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        trySend(isNetworkAvailable(context))
        if (cm == null) {
            awaitClose {}
            return@callbackFlow
        }
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }

            override fun onLost(network: Network) {
                trySend(isNetworkAvailable(context))
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                val hasInternet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                trySend(hasInternet)
            }
        }
        val req = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        try {
            cm.registerNetworkCallback(req, callback)
        } catch (_: Throwable) {
            trySend(isNetworkAvailable(context))
        }
        awaitClose {
            try {
                cm.unregisterNetworkCallback(callback)
            } catch (_: Throwable) {
            }
        }
    }

    fun formatBytes(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L)
        return when {
            safe < 1024L * 1024L -> String.format(Locale.US, "%.2f KB", safe / 1024.0)
            else -> String.format(Locale.US, "%.2f MB", safe / (1024.0 * 1024.0))
        }
    }

    fun sha256Hex(payload: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
            digest.joinToString("") { "%02x".format(it) }.take(16)
        } catch (_: Throwable) {
            payload.hashCode().toString(16)
        }
    }
}
