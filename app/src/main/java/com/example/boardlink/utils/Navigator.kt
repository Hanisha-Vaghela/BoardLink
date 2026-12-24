package com.example.boardlink.utils

import android.app.Activity
import android.content.Intent
import com.example.boardlink.activities.AdminDashboardActivity
import com.example.boardlink.activities.DeveloperDashboardActivity
import com.example.boardlink.activities.LabStaffDashboardActivity
import com.example.boardlink.activities.LoginActivity
import com.example.boardlink.models.Role

object Navigator {
    /** Opens the dashboard for the role and clears the back stack. */
    fun openDashboard(from: Activity, role: Role) {
        val target = when (role) {
            Role.ADMIN -> AdminDashboardActivity::class.java
            Role.LAB_STAFF -> LabStaffDashboardActivity::class.java
            Role.DEVELOPER -> DeveloperDashboardActivity::class.java
        }
        startFresh(from, target)
    }

    fun openLogin(from: Activity) = startFresh(from, LoginActivity::class.java)

    private fun startFresh(from: Activity, target: Class<out Activity>) {
        from.startActivity(
            Intent(from, target)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
    }
}
