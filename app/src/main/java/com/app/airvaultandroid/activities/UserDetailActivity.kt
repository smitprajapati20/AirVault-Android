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
        val button = findViewById<Button>(R.id.btnStatus)
        detail.text = "Loading..."
        button.visibility = View.GONE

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

            if (user.role == Role.ADMIN) return@user
            val action = if (user.active) "Suspend" else "Activate"
            button.text = "$action account"
            button.isEnabled = true
            button.visibility = View.VISIBLE
            button.setOnClickListener {
                AlertDialog.Builder(this)
                    .setMessage("$action ${user.name}?")
                    .setPositiveButton(action) { _, _ ->
                        button.isEnabled = false
                        UserService().setActive(uid, !user.active) { success ->
                            if (isFinishing || isDestroyed) return@setActive
                            if (!success) Toast.makeText(
                                this, "Update failed. Check your internet.", Toast.LENGTH_LONG
                            ).show()
                            load(uid)
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }
}