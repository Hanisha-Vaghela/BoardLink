package com.example.boardlink.activities

import android.os.Bundle
import android.widget.Toast
import com.example.boardlink.databinding.ActivityRegisterBinding
import com.example.boardlink.services.AuthService
import com.example.boardlink.services.SessionManager
import com.example.boardlink.utils.Navigator
import com.example.boardlink.utils.Validator

class RegisterActivity : BaseActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.linkBack.setOnClickListener { finish() }
        binding.buttonRegister.setOnClickListener {
            if (!Validator.required(binding.inputName)
                || !Validator.email(binding.inputEmail) ||
                !Validator.password(binding.inputPassword) ||
                !Validator.matches(binding.inputConfirm,
                    binding.inputPassword)
            ) return@setOnClickListener

            val user = AuthService.register(
                Validator.text(binding.inputName),
                Validator.text(binding.inputEmail),
                binding.inputPassword.text.toString()
            )
            if (user == null) {
                Toast.makeText(this, "This email is already registered", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            SessionManager(this).save(user)
            Navigator.openDashboard(this, user.role)
        }
    }
}
