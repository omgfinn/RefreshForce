package com.toker.refreshforce

import android.content.Context
import android.provider.Settings
import android.util.Log
import android.view.Display
import android.view.WindowManager

object RefreshRateController {

    private const val TAG = "RefreshRateController"
    private const val KEY_PEAK = "peak_refresh_rate"
    private const val KEY_MIN = "min_refresh_rate"

    fun supportedRefreshRates(context: Context): List<Float> {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val display: Display = wm.defaultDisplay
        return display.supportedModes
            .map { it.refreshRate }
            .distinct()
            .sorted()
    }

    fun maxSupportedRefreshRate(context: Context): Float =
        supportedRefreshRates(context).maxOrNull() ?: 60f

    fun currentPeak(context: Context): Float =
        Settings.System.getFloat(context.contentResolver, KEY_PEAK, 0f)

    fun currentMin(context: Context): Float =
        Settings.System.getFloat(context.contentResolver, KEY_MIN, 0f)

    fun apply(context: Context, hz: Float): Boolean {
        return try {
            Settings.System.putFloat(context.contentResolver, KEY_PEAK, hz)
            Settings.System.putFloat(context.contentResolver, KEY_MIN, hz)
            Log.d(TAG, "applied ${hz}hz")
            true
        } catch (e: SecurityException) {
            Log.e(TAG, "WRITE_SECURE_SETTINGS not granted", e)
            false
        }
    }

    fun restoreDefault(context: Context, defaultPeak: Float, defaultMin: Float): Boolean {
        return try {
            Settings.System.putFloat(context.contentResolver, KEY_PEAK, defaultPeak)
            Settings.System.putFloat(context.contentResolver, KEY_MIN, defaultMin)
            true
        } catch (e: SecurityException) {
            false
        }
    }

    fun hasWriteSecurePermission(context: Context): Boolean {
        return try {
            val cur = currentPeak(context)
            Settings.System.putFloat(context.contentResolver, KEY_PEAK, cur)
            true
        } catch (e: SecurityException) {
            false
        }
    }
}
