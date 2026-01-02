package com.example.az_iot.firebase

import android.util.Log
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

suspend fun readUser(
    userId: String,
    onResult: (UserData?, String?) -> Unit
) {
    val database = FirebaseDatabase.getInstance()
    val myRef = database.getReference("users").child(userId)

    try {
        val snapshot = myRef.get().await()
        if (snapshot.exists()) {
            val user = snapshot.getValue(UserData::class.java)
            if (user != null) {
                Log.d("FirebaseRead", "User data read successfully: $user")
                onResult(user, null)
            } else {
                Log.d("FirebaseRead", "User data is null")
                onResult(null, "User data is null")
            }
        } else {
            Log.d("FirebaseRead", "User does not exist")
            onResult(null, "User does not exist")
        }
    } catch (e: Exception) {
        Log.e("FirebaseRead", "Error reading user data", e)
        onResult(null, e.message)
    }
}

fun readUsers(onResult: (List<UserData>?, String?) -> Unit) {
    val database = FirebaseDatabase.getInstance()
    val myRef = database.getReference("users")

    myRef.get().addOnSuccessListener { snapshot ->
        if (snapshot.exists()) {
            val userList = mutableListOf<UserData>()
            for (userSnapshot in snapshot.children) {
                val user = userSnapshot.getValue(UserData::class.java)
                user?.let { userList.add(it) }
            }
            Log.d("FirebaseRead", "Users data read successfully: $userList")
            onResult(userList, null)
        } else {
            Log.d("FirebaseRead", "No users exist")
            onResult(emptyList(), "No users exist")
        }
    }.addOnFailureListener {
        Log.e("FirebaseRead", "Error reading users data", it)
        onResult(null, it.message)
    }
}