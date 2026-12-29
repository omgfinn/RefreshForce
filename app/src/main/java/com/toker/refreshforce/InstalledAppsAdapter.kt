package com.toker.refreshforce

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AdapterView
import androidx.recyclerview.widget.RecyclerView
import com.toker.refreshforce.databinding.ItemAppBinding

data class AppEntry(
    val packageName: String,
    val label: String,
    val icon: Drawable?
)

class InstalledAppsAdapter(
    private val apps: List<AppEntry>,
    private val supportedHz: List<Float>,
    private val prefs: AppPrefs
) : RecyclerView.Adapter<InstalledAppsAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemAppBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAppBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = apps.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val entry = apps[position]
        holder.binding.appIcon.setImageDrawable(entry.icon)
        holder.binding.appLabel.text = entry.label

        val options = listOf("Off") + supportedHz.map { it.toInt().toString() }
        val spinnerAdapter = ArrayAdapter(
            holder.itemView.context,
            android.R.layout.simple_spinner_item,
            options
        )
        spinnerAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        holder.binding.hzSpinner.adapter = spinnerAdapter

        val current = prefs.getTargetHz(entry.packageName)
        val selectedIndex = if (current == null) {
            0
        } else {
            val idx = supportedHz.indexOf(current)
            if (idx >= 0) idx + 1 else 0
        }
        holder.binding.hzSpinner.setSelection(selectedIndex, false)

        holder.binding.hzSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                if (pos == 0) {
                    prefs.clearTargetHz(entry.packageName)
                } else {
                    prefs.setTargetHz(entry.packageName, supportedHz[pos - 1])
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
}

fun loadLaunchableApps(pm: PackageManager): List<AppEntry> {
    val intent = android.content.Intent(android.content.Intent.ACTION_MAIN)
    intent.addCategory(android.content.Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, 0)
        .map { it.activityInfo.applicationInfo }
        .distinctBy { it.packageName }
        .filter { it.packageName != "com.toker.refreshforce" }
        .map { ai: ApplicationInfo ->
            AppEntry(
                packageName = ai.packageName,
                label = pm.getApplicationLabel(ai).toString(),
                icon = pm.getApplicationIcon(ai)
            )
        }
        .sortedBy { it.label.lowercase() }
}
