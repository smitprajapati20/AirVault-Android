package com.app.airvaultandroid.activities

import android.content.Intent
import android.os.Bundle
import com.app.airvaultandroid.services.SessionManager
import com.app.airvaultandroid.utils.NavigationManager
import android.view.View
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.app.airvaultandroid.R

class RegistrationActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)

        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)

        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        findViewById<View>(R.id.btnGoogle).setOnClickListener {
            Toast.makeText(this, "Google sign-in will be connected later.", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.ivBack).setOnClickListener { finish() }

        btnRegister.setOnClickListener {
            validateRegistration()
        }

        tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun validateRegistration() {

        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()
        val confirmPassword = etConfirmPassword.text.toString()

        if (name.isEmpty()) {
            etName.error = "Name is required"
            etName.requestFocus()
            return
        }

        if (email.isEmpty() ||
            !Patterns.EMAIL_ADDRESS.matcher(email).matches()
        ) {
            etEmail.error = "Enter a valid email"
            etEmail.requestFocus()
            return
        }

        if (password.length < 6) {
            etPassword.error = "Password must contain at least 6 characters"
            etPassword.requestFocus()
            return
        }

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.error = "Confirm your password"
            etConfirmPassword.requestFocus()
            return
        }

        if (password != confirmPassword) {
            etConfirmPassword.error = "Passwords do not match"
            etConfirmPassword.requestFocus()
            return
        }

        val button = findViewById<Button>(R.id.btnRegister)
        button.isEnabled = false
        button.text = "Creating account..."

        SessionManager().register(name, email, password) { user, error ->
            if (isFinishing || isDestroyed) return@register
            button.isEnabled = true
            button.text = "Register"
            if (user != null) NavigationManager.openHome(this, user)
            else Toast.makeText(this, error, Toast.LENGTH_LONG).show()
        }
    }
}