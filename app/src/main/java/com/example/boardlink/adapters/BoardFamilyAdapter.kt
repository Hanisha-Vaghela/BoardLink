package com.example.boardlink.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.boardlink.databinding.ItemBoardFamilyBinding
import com.example.boardlink.models.BoardFamily

class BoardFamilyAdapter(private val onClick: (BoardFamily) -> Unit) :
    RecyclerView.Adapter<BoardFamilyAdapter.Holder>() {

    private var items: List<BoardFamily> = emptyList()

    class Holder(val binding: ItemBoardFamilyBinding) : RecyclerView.ViewHolder(binding.root)

    fun submit(list: List<BoardFamily>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemBoardFamilyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val family = items[position]
        holder.binding.textName.text = family.name + if (family.archived) " (archived)" else ""
        holder.binding.textModelProtocol.text = "${family.model} • ${family.protocol}"
        holder.binding.textAvailability.text = family.availabilityLabel
        holder.binding.textAvailability.setTextColor(family.availabilityColor(holder.itemView.context))
        holder.itemView.setOnClickListener { onClick(family) }
    }

    override fun getItemCount() = items.size
}
