package com.toker.refreshforce

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.toker.refreshforce.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: AppPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = AppPrefs(this)

        refreshPermissionBanner()
        populateDeviceCapabilities()
        populateAppList()

        binding.copyAdbCommandButton.setOnClickListener {
            val cmd = "adb shell pm grant ${packageName} android.permission.WRITE_SECURE_SETTINGS"
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("adb_grant", cmd))
            Toast.makeText(this, "copied — run from a PC with ADB + phone in debug mode", Toast.LENGTH_LONG).show()
        }

        binding.openAccessibilitySettingsButton.setOnClickListener {
            startActivity(android.content.Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissionBanner()
    }

    private fun refreshPermissionBanner() {
        val granted = RefreshRateController.hasWriteSecurePermission(this)
        binding.permissionStatus.text = if (granted) {
            "WRITE_SECURE_SETTINGS: granted — ready to force refresh rates"
        } else {
            "WRITE_SECURE_SETTINGS: not granted — run the adb command below once"
        }
        binding.permissionGatedGroup.isEnabled = granted
        binding.permissionGatedGroup.alpha = if (granted) 1.0f else 0.4f
    }

    private fun populateDeviceCapabilities() {
        val rates = RefreshRateController.supportedRefreshRates(this)
        val max = rates.maxOrNull() ?: 60f
        binding.deviceCapabilityText.text = if (max > 60f) {
            "panel supports: ${rates.joinToString(" / ") { it.toInt().toString() + "hz" }}"
        } else {
            "panel only reports 60hz modes — this device's display hardware caps at 60, no app can change that"
        }
    }

    private fun populateAppList() {
        val rates = RefreshRateController.supportedRefreshRates(this).filter { it > 60f }
        val apps = loadLaunchableApps(packageManager)
        binding.appList.layoutManager = LinearLayoutManager(this)
        binding.appList.adapter = InstalledAppsAdapter(apps, rates, prefs)
    }
}
