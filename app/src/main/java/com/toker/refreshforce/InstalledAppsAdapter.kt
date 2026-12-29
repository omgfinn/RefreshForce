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
        spinnerAdapter.setDropDownView
