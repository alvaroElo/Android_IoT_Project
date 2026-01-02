package com.example.az_iot.firebase

import android.util.Log
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

suspend fun writeUser(
    userId: String,
    user: UserData,
    onResult: (Boolean, String?) -> Unit
) {
    val database = FirebaseDatabase.getInstance()
    val myRef = database.getReference("users").child(userId)

    try {
        myRef.setValue(user).await()
        Log.d("FirebaseWrite", "User data saved successfully: $user")
        onResult(true, null)
    } catch (e: Exception) {
        Log.e("FirebaseWrite", "Error saving user data", e)
        onResult(false, e.message)
    }
}
