package com.app.airvaultandroid.activities

import android.content.Intent
import android.os.Bundle
import com.app.airvaultandroid.services.SessionManager
import com.app.airvaultandroid.utils.NavigationManager
import android.view.View
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.widget.CheckBox
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.app.airvaultandroid.R

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)

        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)
        val tvForgot = findViewById<TextView>(R.id.tvForgotPassword)

        findViewById<View>(R.id.btnGoogle).setOnClickListener {
            Toast.makeText(this, "Google sign-in will be connected later.", Toast.LENGTH_SHORT).show()
        }

        val prefs = getPreferences(MODE_PRIVATE)
        val cbRemember = findViewById<CheckBox>(R.id.cbRemember)
        if (savedInstanceState == null) {
            prefs.getString("email", null)?.let {
                etEmail.setText(it)
                cbRemember.isChecked = true
            }
        }

        findViewById<View>(R.id.ivToggle).setOnClickListener {
            val hidden = etPassword.transformationMethod is PasswordTransformationMethod
            etPassword.transformationMethod =
                if (hidden) HideReturnsTransformationMethod.getInstance()
                else PasswordTransformationMethod.getInstance()
            etPassword.setSelection(etPassword.text.length)
        }

        btnLogin.setOnClickListener {
            validateLogin()
        }

        tvRegister.setOnClickListener {
            startActivity(
                Intent(this, RegistrationActivity::class.java)
            )
        }

        tvForgot.setOnClickListener {
            startActivity(
                Intent(this, ForgotPasswordActivity::class.java)
            )
        }
    }

    private fun validateLogin() {

        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

        if (email.isEmpty()) {
            etEmail.error = "Email is required"
            etEmail.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Enter a valid email"
            etEmail.requestFocus()
            return
        }

        if (password.isEmpty()) {
            etPassword.error = "Password is required"
            etPassword.requestFocus()
            return
        }

        // Only the email is remembered; never store the password.
        val editor = getPreferences(MODE_PRIVATE).edit()
        if (findViewById<CheckBox>(R.id.cbRemember).isChecked) editor.putString("email", email)
        else editor.remove("email")
        editor.apply()

        val button = findViewById<Button>(R.id.btnLogin)
        button.isEnabled = false
        button.text = "Signing in..."

        SessionManager().login(email, password) { user, error ->
            if (isFinishing || isDestroyed) return@login
            button.isEnabled = true
            button.text = "Login"
            if (user != null) NavigationManager.openHome(this, user)
            else Toast.makeText(this, error, Toast.LENGTH_LONG).show()
        }
    }
}