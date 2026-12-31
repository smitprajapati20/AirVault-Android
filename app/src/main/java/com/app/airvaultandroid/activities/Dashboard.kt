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
import android.content.Intent
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import androidx.core.widget.doAfterTextChanged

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
        setupFilters()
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

    private var loadedUsers: List<User>? = null

    private fun show(id: Int, section: String, user: User) {
        val profile = id == R.id.nav_profile
        findViewById<TextView>(R.id.tvHeader).text = if (profile) "My Profile" else header
        findViewById<TextView>(R.id.tvContent).text =
            if (profile) "Email: ${user.email}\n\nRole: " +
                    user.role.name.replace('_', ' ') + "\n\nStatus: Active"
            else "$section\n\nNothing to show yet."
        findViewById<View>(R.id.btnLogout).visibility = if (profile) View.VISIBLE else View.GONE
        findViewById<View>(R.id.boxFilters).visibility =
            if (id == R.id.nav_users) View.VISIBLE else View.GONE
        findViewById<LinearLayout>(R.id.listUsers).removeAllViews()
        if (id == R.id.nav_users) loadUsers()

        val edit = findViewById<View>(R.id.btnEditProfile)
        edit.visibility = if (profile && user.role != Role.ADMIN) View.VISIBLE else View.GONE
        edit.setOnClickListener { startActivity(Intent(this, ProfileActivity::class.java)) }

        val trade = findViewById<Button>(R.id.btnTrade)
        trade.visibility = edit.visibility
        trade.setOnClickListener { startActivity(Intent(this, TradeActivity::class.java)) }
        if (profile && user.role != Role.ADMIN) UserService().myProfile { doc ->
            if (doc != null) trade.text = "Trade profile: ${UserService().tradeStatus(doc)}"
        }

        val isAdmin = user.role == Role.ADMIN
        val refresh = findViewById<Button>(R.id.btnRefresh)
        refresh.visibility =
            if (isAdmin && (id == R.id.nav_home || id == R.id.nav_users)) View.VISIBLE else View.GONE
        refresh.setOnClickListener { show(id, section, user) }
        if (isAdmin && id == R.id.nav_home) loadCounts()
    }

    private fun loadCounts() {
        val text = findViewById<TextView>(R.id.tvContent)
        text.text = "Loading counts..."

        UserService().activeCount("customer") { customers ->
            UserService().activeCount("staff") { staff ->
                val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
                // Don't overwrite another tab.
                if (nav.selectedItemId == R.id.nav_home) {
                    text.text = when {
                        customers == null || staff == null ->
                            "Could not load counts. Check your internet and tap Refresh."
                        customers == 0L && staff == 0L -> "No active customers or staff yet."
                        else -> "Active customers: $customers\n\nActive staff: $staff"
                    }
                }
            }
        }
    }

    // Reload after returning from the detail page.
    override fun onRestart() {
        super.onRestart()
        val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
        if (nav.selectedItemId == R.id.nav_users) loadUsers()
        if (nav.selectedItemId == R.id.nav_profile) {
            UserService().myProfile { doc ->
                if (doc != null) findViewById<Button>(R.id.btnTrade).text =
                    "Trade profile: ${UserService().tradeStatus(doc)}"
            }
        }
    }

    private fun setupFilters() {
        findViewById<EditText>(R.id.etSearch).doAfterTextChanged { renderUsers() }
        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, position: Int, id: Long) =
                renderUsers()
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
        findViewById<Spinner>(R.id.spRole).onItemSelectedListener = listener
        findViewById<Spinner>(R.id.spStatus).onItemSelectedListener = listener
    }

    private fun loadUsers() {
        loadedUsers = null
        findViewById<LinearLayout>(R.id.listUsers).removeAllViews()
        findViewById<TextView>(R.id.tvContent).text = "Loading users..."

        UserService().allUsers { users, error ->
            val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
            if (isFinishing || isDestroyed || nav.selectedItemId != R.id.nav_users) return@allUsers
            loadedUsers = users
            if (users == null) findViewById<TextView>(R.id.tvContent).text = error
            else renderUsers()
        }
    }

    private fun renderUsers() {
        val users = loadedUsers ?: return
        val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
        if (nav.selectedItemId != R.id.nav_users) return

        val query = findViewById<EditText>(R.id.etSearch).text.toString().trim()
        val roleFilter = findViewById<Spinner>(R.id.spRole).selectedItemPosition
        val statusFilter = findViewById<Spinner>(R.id.spStatus).selectedItemPosition

        val shown = users.filter {
            it.role != Role.ADMIN &&
                    (it.name.contains(query, true) || it.email.contains(query, true)) &&
                    (roleFilter != 1 || it.role == Role.CUSTOMER) &&
                    (roleFilter != 2 || it.role == Role.WAREHOUSE_STAFF) &&
                    (statusFilter != 1 || it.active) &&
                    (statusFilter != 2 || !it.active)
        }

        findViewById<TextView>(R.id.tvContent).text =
            if (shown.isEmpty()) "No users found." else "Users shown: ${shown.size}"

        val list = findViewById<LinearLayout>(R.id.listUsers)
        list.removeAllViews()
        for (user in shown) {
            val row = layoutInflater.inflate(R.layout.item_user, list, false)
            row.findViewById<TextView>(R.id.tvName).text = user.name
            row.findViewById<TextView>(R.id.tvEmail).text = user.email
            row.findViewById<TextView>(R.id.tvInfo).text =
                user.role.name.replace('_', ' ') + if (user.active) " | Active" else " | Suspended"
            row.setOnClickListener {
                startActivity(
                    Intent(this, UserDetailActivity::class.java).putExtra("uid", user.uid)
                )
            }
            list.addView(row)
        }
    }
}
class AdminDashboardActivity :
    BaseDashboardActivity(Role.ADMIN, "Admin Dashboard", R.menu.menu_admin)

class CustomerDashboardActivity :
    BaseDashboardActivity(Role.CUSTOMER, "Customer Dashboard", R.menu.menu_customer)
class StaffDashboardActivity :
    BaseDashboardActivity(Role.WAREHOUSE_STAFF, "Warehouse Dashboard", R.menu.menu_staff)
