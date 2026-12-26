package com.nightfall.chess.data.update

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Monitors real validated internet availability (both NET_CAPABILITY_INTERNET and NET_CAPABILITY_VALIDATED)
 * so captive portals or offline Wi-Fi networks do not trigger spurious error storms.
 */
class UpdateConnectivityMonitor(context: Context) {
    private val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val _isValidatedOnline = MutableStateFlow(checkCurrentOnline())
    val isValidatedOnline: StateFlow<Boolean> = _isValidatedOnline.asStateFlow()

    @Volatile
    private var registered = false

    private val callback =
        object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                _isValidatedOnline.value = checkCurrentOnline()
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                val validated =
                    networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                _isValidatedOnline.value = validated || checkCurrentOnline()
            }

            override fun onLost(network: Network) {
                _isValidatedOnline.value = checkCurrentOnline()
            }
        }

    fun checkCurrentOnline(): Boolean {
        val mgr = cm ?: return false
        val network = mgr.activeNetwork ?: return false
        val caps = mgr.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun startMonitoring(onReconnected: () -> Unit) {
        val mgr = cm ?: return
        if (registered) return
        val req =
            NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
        runCatching {
            mgr.registerNetworkCallback(
                req,
                object : ConnectivityManager.NetworkCallback() {
                    private var wasOnline = checkCurrentOnline()

                    override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                        val nowOnline =
                            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                        val transitionedOnline = !wasOnline && nowOnline
                        wasOnline = nowOnline
                        _isValidatedOnline.value = nowOnline
                        if (transitionedOnline) onReconnected()
                    }

                    override fun onLost(network: Network) {
                        val nowOnline = checkCurrentOnline()
                        wasOnline = nowOnline
                        _isValidatedOnline.value = nowOnline
                    }
                },
            )
            registered = true
        }
    }
}
