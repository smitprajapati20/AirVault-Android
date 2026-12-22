package com.app.airvaultandroid.utils

import android.app.Activity
import android.content.Context
import android.content.Intent

object NavigationManager {

    fun navigate(
        context: Context,
        destination: Class<out Activity>
    ) {
        val intent = Intent(context, destination)
        context.startActivity(intent)
    }
}