package com.app.airvaultandroid.services

import com.app.airvaultandroid.models.Role
import com.app.airvaultandroid.models.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source

class UserService {

    fun allUsers(onResult: (List<User>?, String?) -> Unit) {
        FirebaseFirestore.getInstance().collection("users")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50) // newest 50, to limit Firestore reads
            .get(Source.SERVER)
            .addOnSuccessListener { result ->
                val users = result.documents.map { doc ->
                    User(
                        doc.getString("name").orEmpty(),
                        doc.getString("email").orEmpty(),
                        when (doc.getString("role")) {
                            "admin" -> Role.ADMIN
                            "staff" -> Role.WAREHOUSE_STAFF
                            else -> Role.CUSTOMER
                        },
                        doc.getString("status") == "active",
                        doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                    )
                }
                onResult(users, null)
            }
            .addOnFailureListener {
                onResult(null, "Could not load users. Check your internet and tap Users again.")
            }
    }
}