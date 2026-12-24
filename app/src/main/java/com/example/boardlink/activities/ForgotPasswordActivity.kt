package com.example.boardlink.activities

import android.os.Bundle
import android.widget.Toast
import com.example.boardlink.databinding.ActivityForgotPasswordBinding
import com.example.boardlink.utils.Validator

class ForgotPasswordActivity : BaseActivity() {
    private lateinit var binding: ActivityForgotPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.linkBack.setOnClickListener { finish() }
        binding.buttonReset.setOnClickListener {
            if (!Validator.email(binding.inputEmail)) return@setOnClickListener
            // Firebase will send the real email in a later step.
            Toast.makeText(this,"Demo only: no email is sent yet", Toast.LENGTH_SHORT).show()
        }
    }
}
