package com.example.az_iot.firebase

import com.google.firebase.database.FirebaseDatabase

fun updateProduct(product: Product, onResult: (Boolean) -> Unit) {
    val database = FirebaseDatabase.getInstance()
    val productsRef = database.getReference("equipo")

    productsRef.child(product.id).setValue(product)
        .addOnSuccessListener {
            onResult(true)
        }
        .addOnFailureListener {
            onResult(false)
        }
}
