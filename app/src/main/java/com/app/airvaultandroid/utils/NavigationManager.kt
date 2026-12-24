package com.app.airvaultandroid.utils

import android.app.Activity
import android.content.Intent
import com.app.airvaultandroid.activities.*
import com.app.airvaultandroid.models.Role
import com.app.airvaultandroid.models.User

object NavigationManager {

    /** Opens the screen for this user and clears the back stack. */
    fun openHome(activity: Activity, user: User?) {
        val destination = when {
            user == null || !user.active -> LoginActivity::class.java
            user.role == Role.ADMIN -> AdminDashboardActivity::class.java
            user.role == Role.WAREHOUSE_STAFF -> StaffDashboardActivity::class.java
            else -> CustomerDashboardActivity::class.java
        }
        activity.startActivity(
            Intent(activity, destination)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
    }
}
