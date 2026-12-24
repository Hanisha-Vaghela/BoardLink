package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.example.boardlink.databinding.ActivityLoginBinding
import com.example.boardlink.services.AuthService
import com.example.boardlink.services.SessionManager
import com.example.boardlink.utils.Navigator
import com.example.boardlink.utils.Validator

class LoginActivity : BaseActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonLogin.setOnClickListener {
            if (!Validator.email(binding.inputEmail) || !Validator.required(binding.inputPassword)) {
                return@setOnClickListener
            }
            val user = AuthService.login(
                Validator.text(binding.inputEmail), binding.inputPassword.text.toString()
            )
            if (user == null) {
                Toast.makeText(this, "Wrong email or password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            SessionManager(this).save(user)
            Navigator.openDashboard(this, user.role)
        }
        binding.linkRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
        binding.linkForgot.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }
}
