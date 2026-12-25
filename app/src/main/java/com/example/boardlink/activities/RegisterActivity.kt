package com.example.boardlink.activities

import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityRegisterBinding
import com.example.boardlink.utils.Nav
import com.example.boardlink.utils.show
import com.example.boardlink.utils.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.linkBack.setOnClickListener { finish() }
        binding.buttonRegister.setOnClickListener { register() }
    }
    private fun setBusy(busy: Boolean) {
        binding.buttonRegister.isEnabled = !busy
        binding.loadingView.root.show(busy)
    }
    private fun register() {
        val name = binding.inputName.text.toString().trim()
        val email = binding.inputEmail.text.toString().trim().lowercase()
        val password = binding.inputPassword.text.toString()
        val confirm = binding.inputConfirm.text.toString()

        if (name.isEmpty()) {
            binding.inputName.error = "Enter your name"
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.inputEmail.error = "Enter a valid email"
            return
        }
        if (password.length < 6) {
            binding.inputPassword.error = "At least 6 characters"
            return
        }
        if (password != confirm) {
            binding.inputConfirm.error = "Passwords do not match"
            return
        }

        binding.buttonRegister.isEnabled = false

        // Step 1: create the login account
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val firebaseUser = result.user!!

                // Step 2: save the profile. Public sign-up is always DEVELOPER.
                val data = hashMapOf<String, Any>(
                    "name" to name,
                    "email" to email,
                    "phone" to "",
                    "role" to "DEVELOPER",
                    "status" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("users").document(firebaseUser.uid).set(data)
                    .addOnSuccessListener {
                        Nav.goToDashboard(this, "DEVELOPER")
                    }
                    .addOnFailureListener { e ->
                        firebaseUser.delete() // remove the half-created account
                        binding.buttonRegister.isEnabled = true
                        toast("Could not save profile: ${e.message}")
                    }
            }

            .addOnFailureListener { e ->
                binding.buttonRegister.isEnabled = true
                toast("Register failed: ${e.message}")
            }
    }
}