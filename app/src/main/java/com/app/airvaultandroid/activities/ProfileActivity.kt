package com.app.airvaultandroid.activities

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.app.airvaultandroid.R
import com.app.airvaultandroid.services.UserService

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val name = findViewById<EditText>(R.id.etName)
        val phone = findViewById<EditText>(R.id.etPhone)
        val address = findViewById<EditText>(R.id.etAddress)
        val info = findViewById<TextView>(R.id.tvReadOnly)
        val save = findViewById<Button>(R.id.btnSave)

        info.text = "Loading..."
        UserService().myProfile { doc ->
            if (doc == null) {
                info.text = "Could not load profile. Check your internet."
                return@myProfile
            }
            // Keep typed text after screen rotation.
            if (savedInstanceState == null) {
                name.setText(doc.getString("name"))
                phone.setText(doc.getString("phone"))
                address.setText(doc.getString("address"))
            }
            info.text = "Email: ${doc.getString("email")}\n" +
                    "Role: ${doc.getString("role")}\n" +
                    "Status: ${doc.getString("status")}"
            save.isEnabled = true
        }

        save.setOnClickListener {
            val newName = name.text.toString().trim()
            val newPhone = phone.text.toString().trim()

            if (newName.isEmpty()) {
                name.error = "Name is required"
            } else if (!newPhone.matches(Regex("\\+?[0-9 ]{8,15}"))) {
                phone.error = "Enter a valid phone number"
            } else {
                save.isEnabled = false
                UserService().saveProfile(newName, newPhone, address.text.toString().trim()) { ok ->
                    save.isEnabled = true
                    val message = if (ok) "Profile saved" else "Save failed. Check your internet."
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}