package com.example.boardlink.activities

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivitySplashBinding
import com.example.boardlink.utils.Nav
import com.example.boardlink.utils.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Handler(Looper.getMainLooper()).postDelayed({ checkLogin() }, 1500)
    }

    private fun checkLogin() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Nav.goToLogin(this)
            return
        }
        // Already logged in: find the role and open the right dashboard
        FirebaseFirestore.getInstance().collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                if (doc.getString("status") == "DISABLED") {
                    toast("This account is disabled.")
                    Nav.logout(this)
                } else {
                    Nav.goToDashboard(this, doc.getString("role"))
                }
            }
            .addOnFailureListener { e ->
                toast("Error: ${e.message}")
                Nav.goToLogin(this)
            }
    }
}