package com.example.boardlink.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.boardlink.databinding.ItemUserBinding
import com.example.boardlink.models.UserItem

class UserAdapter(private val onToggle: (UserItem) -> Unit) :
    RecyclerView.Adapter<UserAdapter.Holder>() {

    private var items: List<UserItem> = emptyList()

    class Holder(val binding: ItemUserBinding) : RecyclerView.ViewHolder(binding.root)

    fun submit(list: List<UserItem>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val user = items[position]
        holder.binding.textName.text = user.name
        holder.binding.textEmail.text = user.email
        holder.binding.textRoleStatus.text = "${user.role} • ${user.status}"
        holder.binding.buttonToggle.text = if (user.status == "ACTIVE") "Disable" else "Enable"
        holder.binding.buttonToggle.setOnClickListener { onToggle(user) }
    }

    override fun getItemCount() = items.size
}