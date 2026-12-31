package com.app.airvaultandroid.activities

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.app.airvaultandroid.R
import com.app.airvaultandroid.services.UserService

class TradeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trade)

        val company = findViewById<EditText>(R.id.etCompany)
        val abn = findViewById<EditText>(R.id.etAbn)
        val licence = findViewById<EditText>(R.id.etLicence)
        val workshop = findViewById<EditText>(R.id.etWorkshop)
        val status = findViewById<TextView>(R.id.tvStatus)
        val save = findViewById<Button>(R.id.btnSave)

        status.text = "Loading..."
        UserService().myProfile { doc ->
            if (doc == null) {
                status.text = "Could not load. Check your internet."
                return@myProfile
            }
            if (savedInstanceState == null) {
                company.setText(doc.getString("companyName"))
                abn.setText(doc.getString("abn"))
                licence.setText(doc.getString("licence"))
                workshop.setText(doc.getString("workshop"))
            }
            status.text = "Profile: ${UserService().tradeStatus(doc)}"
            save.isEnabled = true
        }

        save.setOnClickListener {
            val empty = listOf(company, abn, licence, workshop)
                .firstOrNull { it.text.isBlank() }
            val abnNumber = abn.text.toString().replace(" ", "")

            if (empty != null) {
                empty.error = "Required"
                empty.requestFocus()
            } else if (!abnNumber.matches(Regex("[0-9]{11}"))) {
                abn.error = "ABN must be 11 digits"
                abn.requestFocus()
            } else {
                save.isEnabled = false
                val data = mapOf(
                    "companyName" to company.text.toString().trim(),
                    "abn" to abnNumber,
                    "licence" to licence.text.toString().trim(),
                    "workshop" to workshop.text.toString().trim()
                )
                UserService().saveTrade(data) { ok ->
                    save.isEnabled = true
                    if (ok) status.text = "Profile: Complete"
                    val message = if (ok) "Saved" else "Save failed. Check your internet."
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}