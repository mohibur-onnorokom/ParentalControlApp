package tech.utkorsho.parentalcontrol.util

import android.util.Log

object AppBlocker {
    fun blockApp(appName: String) {
        Log.d("AppBlocker", "Blocking app: $appName")
        // TODO: Implement using DevicePolicyManager or Accessibility API
    }

    fun unblockApp(appName: String) {
        Log.d("AppBlocker", "Unblocking app: $appName")
    }
}
