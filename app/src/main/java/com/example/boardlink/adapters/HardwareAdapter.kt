
package com.example.boardlink.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.boardlink.R
import com.example.boardlink.models.HardwareItem

class HardwareAdapter(
    private val items: List<HardwareItem>,
    private val onItemClick: (HardwareItem) -> Unit
) : RecyclerView.Adapter<HardwareAdapter.HardwareViewHolder>() {

    class HardwareViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvHardwareName)
        val model: TextView = view.findViewById(R.id.tvHardwareModel)
        val protocol: TextView = view.findViewById(R.id.tvHardwareProtocol)
        val availability: TextView =
            view.findViewById(R.id.tvAvailability)
        val maintenance: TextView =
            view.findViewById(R.id.tvMaintenance)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): HardwareViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hardware, parent, false)
        return HardwareViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: HardwareViewHolder,
        position: Int
    ) {
        val item = items[position]

        holder.name.text = item.hardwareName
        holder.model.text = "Model: ${item.model} • ID: ${item.serialNumber}"
        holder.protocol.text = "Protocol: ${item.protocol}"
        holder.availability.text = item.availabilityStatus
        var maintenance = item.maintenanceStatus
        if (item.approvalStatus == "PENDING") maintenance += " • Pending approval"
        if (item.archived) maintenance += " • Archived"
        holder.maintenance.text = maintenance

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = items.size
}
