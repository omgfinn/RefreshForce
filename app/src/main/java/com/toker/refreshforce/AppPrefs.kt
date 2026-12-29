package com.toker.refreshforce

import android.content.Context
import android.content.SharedPreferences

class AppPrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("refreshforce_prefs", Context.MODE_PRIVATE)

    fun setTargetHz(packageName: String, hz: Float) {
        prefs.edit().putFloat(key(packageName), hz).apply()
    }

    fun clearTargetHz(packageName: String) {
        prefs.edit().remove(key(packageName)).apply()
    }

    fun getTargetHz(packageName: String): Float? {
        val v = prefs.getFloat(key(packageName), -1f)
        return if (v < 0f) null else v
    }

    fun allOverrides(): Map<String, Float> =
        prefs.all
            .filterKeys { it.startsWith(PREFIX) }
            .mapNotNull { (k, v) ->
                if (v is Float) k.removePrefix(PREFIX) to v else null
            }
            .toMap()

    fun captureDefaultIfAbsent(peak: Float, min: Float) {
        if (!prefs.contains(DEFAULT_PEAK)) {
            prefs.edit()
                .putFloat(DEFAULT_PEAK, peak)
                .putFloat(DEFAULT_MIN, min)
                .apply()
        }
    }

    fun defaultPeak(): Float = prefs.getFloat(DEFAULT_PEAK, 0f)
    fun defaultMin(): Float = prefs.getFloat(DEFAULT_MIN, 0f)

    private fun key(packageName: String) = PREFIX + packageName

    companion object {
        private const val PREFIX = "hz_"
        private const val DEFAULT_PEAK = "default_peak"
        private const val DEFAULT_MIN = "default_min"
    }
}
