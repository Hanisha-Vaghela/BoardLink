package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityDeveloperDashboardBinding
import com.example.boardlink.models.HardwareItem
import com.example.boardlink.utils.Nav
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class DeveloperDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDeveloperDashboardBinding
    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null

    // CHANGED: "Hardware Inventory" is now part of the menu list
    private val menuItems = listOf("Board Families", "Hardware Inventory", "Requests", "Bookings")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeveloperDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        binding.buttonLogout.setOnClickListener { Nav.logout(this) }

        for (item in menuItems) {
            val button = Button(this)
            button.text = item
            // CHANGED: when() so each menu item can open its own screen
            button.setOnClickListener {
                when (item) {
                    "Board Families" ->
                        startActivity(Intent(this, BoardFamiliesActivity::class.java))
                    "Hardware Inventory" ->
                        startActivity(Intent(this, HardwareInventoryActivity::class.java))
                    else -> showEmpty(item)
                }
            }
            binding.menuBar.addView(button)
        }
        binding.textEmpty.text = "Choose an option above"
    }

    override fun onStart() {
        super.onStart()
        Nav.checkRole(this, "DEVELOPER", binding.textWelcome)

        // Live hardware summary: changes made by Admin / Lab Staff show up here by themselves
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        listener = db.collection(HardwareItem.COLLECTION).addSnapshotListener { snap, e ->
            if (e != null || snap == null) return@addSnapshotListener
            val items = snap.documents
                .mapNotNull { HardwareItem.from(it) }
                .filter { it.visibleTo("DEVELOPER", uid) }
            binding.textSummary.text = "Hardware: " + HardwareItem.summary(items)
        }
    }

    override fun onStop() {
        super.onStop()
        listener?.remove()
    }

    private fun showEmpty(item: String) {
        binding.textEmpty.text = "No ${item.lowercase()} yet"
    }
}