package com.example.boardlink.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityProfileBinding
import com.example.boardlink.utils.Nav
import com.example.boardlink.utils.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Nav.goToLogin(this)
            return
        }
        val uid = user.uid
        binding.textAccount.text = user.email

        // Show the saved name and phone
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                binding.inputName.setText(doc.getString("name"))
                binding.inputPhone.setText(doc.getString("phone"))
            }
            .addOnFailureListener { e -> toast("Error: ${e.message}") }

        binding.linkBack.setOnClickListener { finish() }
        binding.buttonSave.setOnClickListener {
            val name = binding.inputName.text.toString().trim()
            val phone = binding.inputPhone.text.toString().trim()
            if (name.isEmpty()) {
                binding.inputName.error = "Enter your name"
                return@setOnClickListener
            }
            db.collection("users").document(uid).update("name", name, "phone", phone)
                .addOnSuccessListener {
                    toast("Profile saved")
                    finish()
                }
                .addOnFailureListener { e -> toast("Error: ${e.message}") }
        }
    }
}