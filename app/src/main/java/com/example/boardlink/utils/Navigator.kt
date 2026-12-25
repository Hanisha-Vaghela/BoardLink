package com.example.boardlink.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.TextView
import android.widget.Toast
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

    private fun open(from: Activity, target: Class<*>) {
        val intent = Intent(from, target)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        from.startActivity(intent)
    }

    fun goToLogin(from: Activity) = open(from, LoginActivity::class.java)

    fun goToDashboard(from: Activity, role: String?) {
        when (role) {
            "ADMIN" -> open(from, AdminDashboardActivity::class.java)
            "DEVELOPER" -> open(from, DeveloperDashboardActivity::class.java)
            "LAB_STAFF" -> open(from, LabStaffDashboardActivity::class.java)
            else -> logout(from) // unknown role: do not let them in
        }
    }

    fun logout(from: Activity) {
        FirebaseAuth.getInstance().signOut()
        goToLogin(from)
    }

    /** Call from a dashboard. Sends the user away if the role is wrong or the account is disabled. */
    fun checkRole(from: Activity, expectedRole: String) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            goToLogin(from)
            return
        }
        FirebaseFirestore.getInstance().collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                val role = doc.getString("role")
                val status = doc.getString("status")
                if (role == null || status == "DISABLED") {
                    logout(from)
                } else if (role != expectedRole) {
                    goToDashboard(from, role)
                }
            }
            .addOnFailureListener { e -> from.toast("Error: ${e.message}") }
    }

    /** Shows "Welcome, <name>" in a TextView. */
    fun showWelcome(view: TextView) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        FirebaseFirestore.getInstance().collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                view.text = "Welcome, ${doc.getString("name") ?: ""}"
            }
    }
}