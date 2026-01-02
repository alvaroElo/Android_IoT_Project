package com.example.az_iot.firebase

import android.util.Log
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

/**
 * Updates only the password for a given user.
 */
suspend fun updateUserPassword(
    userId: String,
    newPassword: String,
    onResult: (Boolean, String?) -> Unit
) {
    val database = FirebaseDatabase.getInstance()
    val myRef = database.getReference("users").child(userId)

    try {
        myRef.child("password").setValue(newPassword).await()
        Log.d("FirebaseUpdate", "User password updated successfully.")
        onResult(true, null)
    } catch (e: Exception) {
        Log.e("FirebaseUpdate", "Error updating user password", e)
        onResult(false, e.message)
    }
}

