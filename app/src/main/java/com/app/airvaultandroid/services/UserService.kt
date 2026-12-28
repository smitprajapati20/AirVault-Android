package com.app.airvaultandroid.services

import com.app.airvaultandroid.models.Role
import com.app.airvaultandroid.models.User
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source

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
    fun setActive(uid: String, active: Boolean, onResult: (Boolean) -> Unit) {
        db.runTransaction {
            it.update(users.document(uid), "status", if (active) "active" else "suspended")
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
}