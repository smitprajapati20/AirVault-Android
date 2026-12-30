package com.app.airvaultandroid.activities

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.app.airvaultandroid.R
import com.app.airvaultandroid.models.Role
import com.app.airvaultandroid.services.UserService
import java.text.DateFormat
import java.util.Date

class UserDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_detail)
        load(intent.getStringExtra("uid") ?: return finish())
    }

    private fun load(uid: String) {
        val detail = findViewById<TextView>(R.id.tvDetail)
        detail.text = "Loading..."
        findViewById<Button>(R.id.btnStatus).visibility = View.GONE
        findViewById<Button>(R.id.btnRole).visibility = View.GONE

        UserService().user(uid) { user ->
            if (isFinishing || isDestroyed) return@user
            if (user == null) {
                detail.text = "Could not load this user. Go back and try again."
                return@user
            }
            detail.text = "Name: ${user.name}\n\nEmail: ${user.email}\n\n" +
                    "Role: ${user.role.name.replace('_', ' ')}\n\n" +
                    "Status: ${if (user.active) "Active" else "Suspended"}\n\n" +
                    "Registered: ${DateFormat.getDateInstance().format(Date(user.createdAt))}"

            // Admin accounts are protected: no buttons.
            if (user.role == Role.ADMIN) return@user

            if (user.active) showAction(R.id.btnStatus, "Suspend account", uid, "status", "suspended")
            else showAction(R.id.btnStatus, "Activate account", uid, "status", "active")

            if (user.role == Role.CUSTOMER) showAction(R.id.btnRole, "Make staff", uid, "role", "staff")
            else showAction(R.id.btnRole, "Make customer", uid, "role", "customer")
        }
    }

    private fun showAction(buttonId: Int, label: String, uid: String, field: String, value: String) {
        val button = findViewById<Button>(buttonId)
        button.text = label
        button.isEnabled = true
        button.visibility = View.VISIBLE
        button.setOnClickListener {
            AlertDialog.Builder(this)
                .setMessage("$label?")
                .setPositiveButton("Yes") { _, _ ->
                    button.isEnabled = false
                    UserService().update(uid, field, value) { success ->
                        if (isFinishing || isDestroyed) return@update
                        if (!success) Toast.makeText(this, "Update failed.", Toast.LENGTH_LONG).show()
                        load(uid)
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

}