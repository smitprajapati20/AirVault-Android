package com.app.airvaultandroid.activities

import android.os.Bundle
import android.view.View
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.app.airvaultandroid.R
import com.app.airvaultandroid.services.SessionManager

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        etEmail = findViewById(R.id.etEmail)

        val btnReset = findViewById<Button>(R.id.btnReset)
        val tvBack = findViewById<TextView>(R.id.tvBackToLogin)

        findViewById<View>(R.id.ivBack).setOnClickListener { finish() }

        btnReset.setOnClickListener {
            validateEmail()
        }

        tvBack.setOnClickListener {
            finish()
        }
    }

    private fun validateEmail() {

        val email = etEmail.text.toString().trim()

        if (email.isEmpty() ||
            !Patterns.EMAIL_ADDRESS.matcher(email).matches()
        ) {
            etEmail.error = "Enter a valid email address"
            etEmail.requestFocus()
            return
        }

        val button = findViewById<Button>(R.id.btnReset)
        button.isEnabled = false

        SessionManager().resetPassword(email) { error ->
            if (isFinishing || isDestroyed) return@resetPassword
            button.isEnabled = true
            Toast.makeText(
                this,
                error ?: "If this email is registered, a reset link has been sent.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}