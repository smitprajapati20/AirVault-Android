package com.app.airvaultandroid.services

import com.app.airvaultandroid.models.Role
import com.app.airvaultandroid.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.AggregateSource
class UserService {

    private val db = FirebaseFirestore.getInstance()
    private val users = db.collection("users")

    fun allUsers(onResult: (List<User>?, String?) -> Unit) {
        users.orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(200)
            .get(Source.SERVER)
            .addOnSuccessListener { onResult(it.documents.map(::toUser), null) }
            .addOnFailureListener { onResult(null, "Could not load users. Check your internet.") }
    }

    fun user(uid: String, onResult: (User?) -> Unit) {
        users.document(uid).get(Source.SERVER)
            .addOnSuccessListener { onResult(if (it.exists()) toUser(it) else null) }
            .addOnFailureListener { onResult(null) }
    }

    // A transaction fails when offline, instead of waiting forever.
    fun update(uid: String, field: String, value: String, onResult: (Boolean) -> Unit) {
        db.runTransaction {
            it.update(users.document(uid), field, value)
            true
        }
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    private fun toUser(doc: DocumentSnapshot) = User(
        doc.getString("name").orEmpty(),
        doc.getString("email").orEmpty(),
        when (doc.getString("role")) {
            "admin" -> Role.ADMIN
            "staff" -> Role.WAREHOUSE_STAFF
            else -> Role.CUSTOMER
        },
        doc.getString("status") == "active",
        doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L,
        doc.id
    )

    private fun myDocument() = users.document(FirebaseAuth.getInstance().currentUser!!.uid)

    fun myProfile(onResult: (DocumentSnapshot?) -> Unit) {
        myDocument().get(Source.SERVER)
            .addOnSuccessListener { onResult(it) }
            .addOnFailureListener { onResult(null) }
    }

    fun saveProfile(name: String, phone: String, address: String, onResult: (Boolean) -> Unit) {
        db.runTransaction {
            it.update(myDocument(), "name", name, "phone", phone, "address", address)
            true
        }
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun saveTrade(data: Map<String, Any>, onResult: (Boolean) -> Unit) {
        db.runTransaction {
            it.update(myDocument(), data)
            true
        }
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun tradeStatus(doc: DocumentSnapshot): String {
        val fields = listOf("companyName", "abn", "licence", "workshop")
        val done = fields.count { !doc.getString(it).isNullOrBlank() }
        return if (done == 4) "Complete" else "Incomplete ($done of 4)"
    }

    // count() is cheap: it doesn't download the users.
    fun activeCount(role: String, onResult: (Long?) -> Unit) {
        users.whereEqualTo("role", role)
            .whereEqualTo("status", "active")
            .count()
            .get(AggregateSource.SERVER)
            .addOnSuccessListener { onResult(it.count) }
            .addOnFailureListener { onResult(null) }
    }
}