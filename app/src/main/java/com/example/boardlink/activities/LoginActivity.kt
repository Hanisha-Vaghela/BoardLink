package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityLoginBinding
import com.example.boardlink.utils.Nav
import com.example.boardlink.utils.show
import com.example.boardlink.utils.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    //hold all view of this screen
    private lateinit var binding: ActivityLoginBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonLogin.setOnClickListener { login() }
        binding.linkRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
        binding.linkForgot.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }

    private fun login() {
        val email = binding.inputEmail.text.toString().trim()
        val password = binding.inputPassword.text.toString()

        if (email.isEmpty()) {
            binding.inputEmail.error = "Enter your email"
            return
        }
        if (password.isEmpty()) {
            binding.inputPassword.error = "Enter your password"
            return
        }

        setBusy(true)

        // Step 1: check email and password
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->

                // Step 2: read the role and status from Firestore
                db.collection("users").document(result.user!!.uid).get()
                    .addOnSuccessListener { doc ->
                        setBusy(false)
                        if (!doc.exists()) {
                            auth.signOut()
                            toast("Profile not found. Contact an admin.")
                        } else if (doc.getString("status") == "DISABLED") {
                            auth.signOut()
                            toast("This account is disabled.")
                        } else {
                            Nav.goToDashboard(this, doc.getString("role"))
                        }
                    }
                    .addOnFailureListener { e ->
                        setBusy(false)
                        auth.signOut()
                        toast("Error: ${e.message}")
                    }
            }
            .addOnFailureListener { e ->
                setBusy(false)
                toast("Login failed: ${e.message}")
            }
    }

    private fun setBusy(busy: Boolean) {
        binding.buttonLogin.isEnabled = !busy
        binding.loadingView.root.show(busy)
    }
}