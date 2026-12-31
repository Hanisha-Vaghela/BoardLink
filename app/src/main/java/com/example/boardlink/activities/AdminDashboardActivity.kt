package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.boardlink.adapters.UserAdapter
import com.example.boardlink.databinding.ActivityAdminDashboardBinding
import com.example.boardlink.models.UserItem
import com.example.boardlink.utils.Nav
import com.example.boardlink.utils.SeedData
import com.example.boardlink.utils.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding
    private val db = FirebaseFirestore.getInstance()

    // CHANGED: "Boards" is now "Board Families" and "Hardware" is new
//    private val menuItems = listOf("Users", "Board Families", "Hardware", "Requests")
    private val menuItems = listOf("Users", "Board Families", "Hardware", "Requests", "Reports")
    private var currentTab = "Users"
    private val allUsers = mutableListOf<UserItem>()
    private val adapter = UserAdapter { user -> toggleStatus(user) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.textWelcome.setOnLongClickListener { SeedData.run(this); true }

        binding.recyclerUsers.layoutManager = LinearLayoutManager(this)
        binding.recyclerUsers.adapter = adapter

        binding.buttonProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        binding.buttonLogout.setOnClickListener { Nav.logout(this) }
        binding.inputSearch.doAfterTextChanged { refresh() }

        for (item in menuItems) {
            val button = Button(this)
            button.text = item
            // CHANGED: this click handler is the new code
            button.setOnClickListener {
                when (item) {
                    "Board Families" ->
                        startActivity(Intent(this, BoardFamiliesActivity::class.java))
                    "Hardware" ->
                        startActivity(Intent(this, HardwareInventoryActivity::class.java))
                    else -> {
                        currentTab = item
                        refresh()
                    }
                }
            }
            binding.menuBar.addView(button)
        }
        refresh()
    }

    override fun onStart() {
        super.onStart()
        Nav.checkRole(this, "ADMIN", binding.textWelcome)
        Nav.showWelcome(binding.textWelcome)
        loadUsers()
    }

    private fun loadUsers() {
        db.collection("users").get()
            .addOnSuccessListener { snap ->
                allUsers.clear()
                for (doc in snap) {
                    allUsers.add(
                        UserItem(
                            id = doc.id,
                            name = doc.getString("name") ?: "",
                            email = doc.getString("email") ?: "",
                            role = doc.getString("role") ?: "",
                            status = doc.getString("status") ?: "ACTIVE"
                        )
                    )
                }
                allUsers.sortBy { it.name.lowercase() }
                refresh()
            }
            .addOnFailureListener { e -> toast("Could not load users: ${e.message}") }
    }

    private fun toggleStatus(user: UserItem) {
        if (user.id == FirebaseAuth.getInstance().currentUser?.uid) {
            toast("You cannot disable your own account")
            return
        }
        val newStatus = if (user.status == "ACTIVE") "DISABLED" else "ACTIVE"
        db.collection("users").document(user.id).update("status", newStatus)
            .addOnSuccessListener {
                user.status = newStatus
                refresh()
                toast("Account is now $newStatus")
            }
            .addOnFailureListener { e -> toast("Error: ${e.message}") }
    }

    /** Shows either the user list (Users tab) or an empty state (other tabs). */
    private fun refresh() {
        if (currentTab == "Users") {
            val query = binding.inputSearch.text.toString().trim().lowercase()
            val shown = allUsers.filter {
                it.name.lowercase().contains(query) || it.email.lowercase().contains(query)
            }
            adapter.submit(shown)
            binding.inputSearch.visibility = View.VISIBLE
            binding.recyclerUsers.visibility = if (shown.isEmpty()) View.GONE else View.VISIBLE
            binding.textEmpty.visibility = if (shown.isEmpty()) View.VISIBLE else View.GONE
            binding.textEmpty.text = "No users found"
        } else {
            binding.inputSearch.visibility = View.GONE
            binding.recyclerUsers.visibility = View.GONE
            binding.textEmpty.visibility = View.VISIBLE
            binding.textEmpty.text = "No ${currentTab.lowercase()} yet"
        }
    }
}