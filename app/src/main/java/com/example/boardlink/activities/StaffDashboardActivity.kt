
package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityStaffDashboardBinding
import com.example.boardlink.utils.Nav
import com.example.boardlink.utils.addMenuButtons
import com.example.boardlink.utils.addMenuButtons

/**
 * Shared screen for Developer and Lab Staff dashboards.
 */
abstract class StaffDashboardActivity(
    private val role: String,
    private val dashboardTitle: String,
    private val menuItems: List<String>
) : AppCompatActivity() {

    private lateinit var binding: ActivityStaffDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityStaffDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.textTitle.text = dashboardTitle

        Nav.setupHeader(
            this,
            binding.buttonProfile,
            binding.buttonLogout
        )

        binding.menuBar.addMenuButtons(menuItems) { item ->
            onMenuClick(item)
        }

        binding.textEmpty.text = "Choose an option above"
    }

    override fun onStart() {
        super.onStart()

        Nav.checkRole(this, role, binding.textWelcome)
    }

    private fun onMenuClick(item: String) {
        if (item == "Board Families") {
            startActivity(
                Intent(this, BoardFamiliesActivity::class.java)
            )
        } else {
            showEmpty(item)
        }
    }

    private fun showEmpty(item: String) {
        binding.textEmpty.text = "No ${item.lowercase()} yet"
    }
}
