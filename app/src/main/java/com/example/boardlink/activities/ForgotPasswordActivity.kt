package com.example.boardlink.activities

import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityForgotPasswordBinding
import com.example.boardlink.utils.show
import com.example.boardlink.utils.toast
import com.google.firebase.auth.FirebaseAuth

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.linkBack.setOnClickListener { finish() }

        binding.buttonReset.setOnClickListener {
            val email = binding.inputEmail.text.toString().trim()
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.inputEmail.error = "Enter a valid email"
                return@setOnClickListener
            }
            setBusy(true)
            FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                .addOnSuccessListener {
                    setBusy(false)
                    toast("Reset link sent. Check your email.")
                }
                .addOnFailureListener { e ->
                    setBusy(false)
                    toast("Error: ${e.message}")
                }
        }
    }

    private fun setBusy(busy: Boolean) {
        binding.buttonReset.isEnabled = !busy
        binding.loadingView.root.show(busy)
    }
}