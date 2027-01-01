package com.app.airvaultandroid.services

import com.app.airvaultandroid.models.Role
import com.app.airvaultandroid.models.User
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.*
import com.google.firebase.firestore.*

class SessionManager {

    private val auth = FirebaseAuth.getInstance()
    private val users = FirebaseFirestore.getInstance().collection("users")

    fun currentUser(onResult: (User?, String?) -> Unit) {
        val account = auth.currentUser ?: return onResult(null, null)

        // Read from the server so a disabled status or role change is not missed.
        users.document(account.uid).get(Source.SERVER)
            .addOnSuccessListener { doc ->
                val role = when (doc.getString("role")) {
                    "admin" -> Role.ADMIN
                    "staff" -> Role.WAREHOUSE_STAFF
                    "customer" -> Role.CUSTOMER
                    else -> null
                }
                if (role == null) {
                    logout()
                    onResult(null, "Account profile not found. Contact support.")
                } else if (doc.getString("status") != "active") {
                    logout()
                    onResult(null, "This account is suspended.")
                } else {
                    onResult(
                        User(
                            doc.getString("name").orEmpty(),
                            doc.getString("email").orEmpty(),
                            role,
                            true,
                            doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                        ), null
                    )
                }
            }
            .addOnFailureListener {
                val code = (it as? FirebaseFirestoreException)?.code
                if (code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    logout()
                    onResult(null, "This account is suspended.")
                } else {
                    onResult(null, message(it))
                }
            }    }

    fun login(email: String, password: String, onResult: (User?, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { currentUser(onResult) }
            .addOnFailureListener { onResult(null, message(it)) }
    }

    fun register(name: String, email: String, password: String, onResult: (User?, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val account = result.user!!
                val profile = mapOf(
                    "name" to name,
                    "email" to account.email,
                    "role" to "customer",
                    "status" to "active",
                    "createdAt" to FieldValue.serverTimestamp()
                )
                users.document(account.uid).set(profile)
                    .addOnSuccessListener { currentUser(onResult) }
                    .addOnFailureListener {
                        account.delete() // don't leave a login without a profile
                        onResult(null, message(it))
                    }
            }
            .addOnFailureListener { onResult(null, message(it)) }
    }

    fun resetPassword(email: String, onResult: (String?) -> Unit) {
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { onResult(message(it)) }
    }

    fun logout() = auth.signOut()

    private fun message(e: Exception) = when (e) {
        is FirebaseNetworkException -> "No internet connection. Try again."
        is FirebaseAuthWeakPasswordException -> "Choose a stronger password."
        is FirebaseAuthInvalidCredentialsException -> "Incorrect email or password."
        is FirebaseAuthInvalidUserException -> "This account is disabled or does not exist."
        is FirebaseAuthUserCollisionException -> "An account with this email already exists."
        is FirebaseFirestoreException ->
            if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE)
                "Cannot reach the server. Check your internet."
            else "Could not access your account data."
        else -> "Something went wrong. Please try again."
    }
}