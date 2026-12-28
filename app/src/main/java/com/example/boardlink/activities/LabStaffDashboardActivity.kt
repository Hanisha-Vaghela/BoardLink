package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityLabStaffDashboardBinding
import com.example.boardlink.utils.Nav

class LabStaffDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLabStaffDashboardBinding
    private val menuItems = listOf("Requests", "Inventory", "Issues")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLabStaffDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        binding.buttonLogout.setOnClickListener { Nav.logout(this) }

        for (item in menuItems) {
            val button = Button(this)
            button.text = item
            button.setOnClickListener { showEmpty(item) }
            binding.menuBar.addView(button)
        }
        showEmpty(menuItems[0])
    }

    override fun onStart() {
        super.onStart()
        Nav.checkRole(this, "LAB_STAFF",binding.textWelcome)
        Nav.showWelcome(binding.textWelcome)
    }

    private fun showEmpty(item: String) {
        binding.textEmpty.text = "No ${item.lowercase()} yet"
    }
}