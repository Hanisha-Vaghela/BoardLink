
package com.example.boardlink.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.activities.AdminDashboardActivity
import com.example.boardlink.activities.DeveloperDashboardActivity
import com.example.boardlink.activities.LabStaffDashboardActivity
import com.example.boardlink.activities.LoginActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}

fun View.show(visible: Boolean) {
    visibility = if (visible) View.VISIBLE else View.GONE
}

object Nav {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // Open another activity and clear previous screens
    private fun open(from: Activity, target: Class<*>) {
        val intent = Intent(from, target)
        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        from.startActivity(intent)
    }

    // Navigate to login
    fun goToLogin(from: Activity) {
        open(from, LoginActivity::class.java)
    }

    // Navigate according to Firebase role
    fun goToDashboard(from: Activity, role: String?) {
        when (role) {
            "ADMIN" -> open(from, AdminDashboardActivity::class.java)

            "DEVELOPER" -> open(
                from,
                DeveloperDashboardActivity::class.java
            )

            "LAB_STAFF" -> open(
                from,
                LabStaffDashboardActivity::class.java
            )

            else -> logout(from)
        }
    }

    // Logout
    fun logout(from: Activity) {
        auth.signOut()
        goToLogin(from)
    }

    // Profile and logout header buttons
    fun setupHeader(
        activity: AppCompatActivity,
        buttonProfile: View,
        buttonLogout: View
    ) {
        buttonProfile.setOnClickListener {
            activity.toast("Profile screen coming soon")
        }

        buttonLogout.setOnClickListener {
            logout(activity)
        }
    }

    // Check user role and account status
    fun checkRole(
        from: Activity,
        expectedRole: String,
        textWelcome: TextView
    ) {
        val user = auth.currentUser

        if (user == null) {
            goToLogin(from)
            return
        }

        db.collection("users")
            .document(user.uid)
            .get()
            .addOnSuccessListener { doc ->

                if (!from.isFinishing && !from.isDestroyed) {

                    if (!doc.exists()) {
                        logout(from)
                        return@addOnSuccessListener
                    }

                    val role = doc.getString("role")
                    val status = doc.getString("status")

                    if (status == "DISABLED" || role == null) {
                        logout(from)
                        return@addOnSuccessListener
                    }

                    if (role != expectedRole) {
                        goToDashboard(from, role)
                        return@addOnSuccessListener
                    }

                    // Display welcome message
                    textWelcome.text =
                        "Welcome, ${doc.getString("name") ?: "User"}"
                }
            }
            .addOnFailureListener { error ->
                if (!from.isFinishing) {
                    from.toast("Error checking account: ${error.message}")
                }
            }
    }

    // Optional welcome message helper
    fun showWelcome(view: TextView) {
        val user = auth.currentUser ?: return

        db.collection("users")
            .document(user.uid)
            .get()
            .addOnSuccessListener { doc ->
                view.text = "Welcome, ${doc.getString("name") ?: "User"}"
            }
    }
}
