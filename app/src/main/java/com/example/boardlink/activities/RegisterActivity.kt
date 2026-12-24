package com.example.boardlink.activities

import android.os.Bundle
import com.example.boardlink.databinding.ActivityRegisterBinding
import com.example.boardlink.utils.Navigator
import com.example.boardlink.utils.Validator
import com.google.android.gms.cast.framework.SessionManager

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
                toast("This email is already registered")
                return@setOnClickListener
            }
            SessionManager(this).save(user)
            Navigator.openDashboard(this, user.role)
        }
    }
}
