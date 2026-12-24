package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import com.example.boardlink.databinding.ActivityLoginBinding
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
                toast("Wrong email or password")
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
