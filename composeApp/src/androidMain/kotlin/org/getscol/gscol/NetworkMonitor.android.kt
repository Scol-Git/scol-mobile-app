package org.getscol.gscol

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities

/**
 * Android-only network monitor that updates the common `NetworkStatus` holder.
 *
 * Only the *default* network is watched, so events from a secondary network
 * (cellular still attached while on Wi-Fi, for one) can't overwrite the state
 * of the network the app is actually using.
 */
object NetworkMonitor {
    private var callback: ConnectivityManager.NetworkCallback? = null

    fun start(context: Context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return

        // Set initial state
        NetworkStatus.isAvailable.value = cm.hasValidatedInternet(cm.activeNetwork)

        // Already registered?
        if (callback != null) return

        callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                // Validation usually lands a moment later in onCapabilitiesChanged;
                // read what is known now so a validated network is reflected at once.
                NetworkStatus.isAvailable.value = cm.hasValidatedInternet(network)
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                NetworkStatus.isAvailable.value = networkCapabilities.hasValidatedInternet()
            }

            override fun onLost(network: Network) {
                // The default network is gone. If another one takes over,
                // onAvailable/onCapabilitiesChanged follow for it.
                NetworkStatus.isAvailable.value = false
            }

            override fun onUnavailable() {
                NetworkStatus.isAvailable.value = false
            }
        }

        callback?.let { cm.registerDefaultNetworkCallback(it) }
    }

    fun stop(context: Context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        callback?.let { cm.unregisterNetworkCallback(it) }
        callback = null
    }

    private fun ConnectivityManager.hasValidatedInternet(network: Network?): Boolean =
        getNetworkCapabilities(network)?.hasValidatedInternet() == true

    private fun NetworkCapabilities.hasValidatedInternet(): Boolean =
        hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
