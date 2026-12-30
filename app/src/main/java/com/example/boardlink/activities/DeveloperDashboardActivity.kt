package com.example.boardlink.activities

import android.R
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityDeveloperDashboardBinding
import com.example.boardlink.utils.Nav

class DeveloperDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDeveloperDashboardBinding
    private val menuItems = listOf("Board Families", "Requests", "Bookings")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeveloperDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnHardwareInventory.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    HardwareInventoryActivity::class.java
                )
            )
        }

        binding.buttonProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        binding.buttonLogout.setOnClickListener { Nav.logout(this) }

        for (item in menuItems) {
            val button = Button(this)
            button.text = item
            button.setOnClickListener {
                if (item == "Board Families") {
                    startActivity(Intent(this, BoardFamiliesActivity::class.java))
                } else {
                    showEmpty(item)
                }
            }
            binding.menuBar.addView(button)
        }
        binding.textEmpty.text = "Choose an option above"
    }

    override fun onStart() {
        super.onStart()
        Nav.checkRole(this, "DEVELOPER", binding.textWelcome)
        Nav.showWelcome(binding.textWelcome)
    }

    private fun showEmpty(item: String) {
        binding.textEmpty.text = "No ${item.lowercase()} yet"
    }
}