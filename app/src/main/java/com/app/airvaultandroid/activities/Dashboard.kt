package com.app.airvaultandroid.activities

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.app.airvaultandroid.R
import com.app.airvaultandroid.models.Role
import com.app.airvaultandroid.models.User
import com.app.airvaultandroid.services.SessionManager
import com.app.airvaultandroid.utils.NavigationManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.widget.LinearLayout
import com.app.airvaultandroid.services.UserService
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

abstract class BaseDashboardActivity(
    private val role: Role,
    private val header: String,
    private val menu: Int
) : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
        nav.inflateMenu(menu)
        findViewById<View>(R.id.btnLogout).visibility = View.GONE
        findViewById<TextView>(R.id.tvHeader).text = header
        findViewById<TextView>(R.id.tvContent).text = "Loading..."

        val session = SessionManager()
        session.currentUser { user, error ->
            if (isFinishing || isDestroyed) return@currentUser
            if (user == null || user.role != role) {
                error?.let { Toast.makeText(this, it, Toast.LENGTH_LONG).show() }
                NavigationManager.openHome(this, user)
                finish()
                return@currentUser
            }
            nav.setOnItemSelectedListener {
                show(it.itemId, it.title.toString(), user)
                true
            }
            findViewById<View>(R.id.btnLogout).setOnClickListener {
                session.logout()
                NavigationManager.openHome(this, null)
            }
            val item = nav.menu.findItem(nav.selectedItemId)
            show(item.itemId, item.title.toString(), user)
        }
    }

    private fun show(id: Int, section: String, user: User) {
        findViewById<LinearLayout>(R.id.listUsers).removeAllViews()
        if (id == R.id.nav_users) loadUsers()
        val profile = id == R.id.nav_profile
        findViewById<TextView>(R.id.tvHeader).text = if (profile) "My Profile" else header
        findViewById<TextView>(R.id.tvContent).text =
            if (profile) "Name: ${user.name}\n\nEmail: ${user.email}\n\nRole: " +
                    user.role.name.replace('_', ' ') + "\n\nStatus: Active"
            else "$section\n\nNothing to show yet."
        findViewById<View>(R.id.btnLogout).visibility = if (profile) View.VISIBLE else View.GONE
    }

    private fun loadUsers() {
        val status = findViewById<TextView>(R.id.tvContent)
        status.text = "Loading users..."

        UserService().allUsers { users, error ->
            val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
            // Ignore the result if the admin has already left this tab.
            if (isFinishing || isDestroyed || nav.selectedItemId != R.id.nav_users) return@allUsers

            val list = findViewById<LinearLayout>(R.id.listUsers)
            list.removeAllViews()
            if (users == null) {
                status.text = error
                return@allUsers
            }
            status.text = "Users shown: ${users.size}"

            val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            for (user in users) {
                val row = layoutInflater.inflate(R.layout.item_user, list, false)
                row.findViewById<TextView>(R.id.tvName).text = user.name
                row.findViewById<TextView>(R.id.tvEmail).text = user.email
                row.findViewById<TextView>(R.id.tvInfo).text =
                    user.role.name.replace('_', ' ') +
                            (if (user.active) " | Active" else " | Disabled") +
                            "\nRegistered: " + dateFormat.format(Date(user.createdAt))
                list.addView(row)
            }
        }
    }
}

class AdminDashboardActivity :
    BaseDashboardActivity(Role.ADMIN, "Admin Dashboard", R.menu.menu_admin)

class CustomerDashboardActivity :
    BaseDashboardActivity(Role.CUSTOMER, "Customer Dashboard", R.menu.menu_customer)

class StaffDashboardActivity :
    BaseDashboardActivity(Role.WAREHOUSE_STAFF, "Warehouse Dashboard", R.menu.menu_staff)
