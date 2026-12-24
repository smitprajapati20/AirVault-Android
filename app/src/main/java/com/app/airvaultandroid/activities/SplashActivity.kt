package com.app.airvaultandroid.activities

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.app.airvaultandroid.R
import com.app.airvaultandroid.services.SessionManager
import com.app.airvaultandroid.utils.NavigationManager

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({

            startActivity(
                Intent(this, LoginActivity::class.java)
            )

            restoreSession()

        }, 1800)
    }
    private fun restoreSession() {
        SessionManager().currentUser { user, error ->
            if (isFinishing || isDestroyed) return@currentUser
            if (error == null) {
                NavigationManager.openHome(this, user)
                finish()
            } else {
                AlertDialog.Builder(this)
                    .setMessage(error)
                    .setCancelable(false)
                    .setPositiveButton("Retry") { _, _ -> restoreSession() }
                    .setNegativeButton("Go to login") { _, _ ->
                        NavigationManager.openHome(this, null)
                        finish()
                    }
                    .show()
            }
        }
    }
}