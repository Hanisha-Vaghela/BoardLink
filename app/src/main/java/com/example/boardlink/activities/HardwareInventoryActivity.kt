
package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.boardlink.R
import com.example.boardlink.adapters.HardwareAdapter
import com.example.boardlink.models.HardwareItem
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class HardwareInventoryActivity : BaseActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: HardwareAdapter

    private val hardwareList = mutableListOf<HardwareItem>()
    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hardware_inventory)

        recyclerView = findViewById(R.id.recyclerHardware)
        tvEmpty = findViewById(R.id.tvEmpty)

        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = HardwareAdapter(hardwareList) { item ->
            val intent = Intent(
                this,
                HardwareDetailsActivity::class.java
            )
            intent.putExtra("hardwareId", item.id)
            startActivity(intent)
        }

        recyclerView.adapter = adapter

        findViewById<Button>(R.id.btnAddHardware)
            .setOnClickListener {
                startActivity(
                    Intent(this, AddHardwareActivity::class.java)
                )
            }

        loadHardware()
    }

    private fun loadHardware() {
        listener = db.collection("hardware_inventory")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    Toast.makeText(
                        this,
                        "Failed to load inventory: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    return@addSnapshotListener
                }

                hardwareList.clear()

                snapshot?.documents?.forEach { document ->
                    val item = document.toObject(HardwareItem::class.java)

                    if (item != null) {
                        item.id = document.id
                        hardwareList.add(item)
                    }
                }

                adapter.notifyDataSetChanged()

                tvEmpty.visibility =
                    if (hardwareList.isEmpty()) View.VISIBLE
                    else View.GONE

                recyclerView.visibility =
                    if (hardwareList.isEmpty()) View.GONE
                    else View.VISIBLE
            }
    }

    override fun onDestroy() {
        listener?.remove()
        super.onDestroy()
    }
}
