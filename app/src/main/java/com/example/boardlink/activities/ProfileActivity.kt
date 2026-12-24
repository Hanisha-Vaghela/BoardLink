package com.example.boardlink.activities

import android.os.Bundle
import android.widget.Toast
import com.example.boardlink.databinding.ActivityProfileBinding
import com.example.boardlink.services.SessionManager
import com.example.boardlink.utils.Navigator
import com.example.boardlink.utils.Validator

class ProfileActivity : BaseActivity() {
    private lateinit var binding: ActivityProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        val user = session.user
        if (user == null) {
            Navigator.openLogin(this)
            return
        }
        binding.inputName.setText(user.name)
        binding.inputPhone.setText(user.phone)
        binding.textAccount.text = user.email

        binding.linkBack.setOnClickListener { finish() }
        binding.buttonSave.setOnClickListener {
            if (!Validator.required(binding.inputName)) return@setOnClickListener
            user.name = Validator.text(binding.inputName)
            user.phone = Validator.text(binding.inputPhone)
            session.save(user)
            Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
