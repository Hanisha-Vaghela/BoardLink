package com.example.boardlink.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.boardlink.databinding.ItemHardwareBinding
import com.example.boardlink.models.HardwareItem

/** Draws one row (item_hardware.xml) for each hardware record. */
class HardwareAdapter(
    private val items: List<HardwareItem>,
    private val onItemClick: (HardwareItem) -> Unit
) : RecyclerView.Adapter<HardwareAdapter.Holder>() {

    // The holder keeps the row's views so they are reused while scrolling
    class Holder(val binding: ItemHardwareBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemHardwareBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        val row = holder.binding

        row.tvHardwareName.text = item.hardwareName
        row.tvHardwareModel.text = "Model: ${item.model} • ID: ${item.serialNumber}"
        row.tvHardwareProtocol.text = "Protocol: ${item.protocol}"
        row.tvAvailability.text = item.availabilityStatus

        // Maintenance line also shows pending / archived notes
        var maintenance = item.maintenanceStatus
        if (item.approvalStatus == "PENDING") maintenance += " • Pending approval"
        if (item.archived) maintenance += " • Archived"
        row.tvMaintenance.text = maintenance

        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = items.size
}