package com.example.az_iot.firebase

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// Transformamos la función en un Flow para que sea reactiva y segura
fun getProductsFlow(): Flow<List<Product>> = callbackFlow {
    val database = FirebaseDatabase.getInstance().getReference("equipo")

    val listener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            val products = snapshot.children.mapNotNull {
                // Firebase mapeará automáticamente los campos gracias a @PropertyName
                it.getValue(Product::class.java)?.copy(id = it.key ?: "")
            }
            trySend(products) // Enviamos la lista actualizada al flujo
        }

        override fun onCancelled(error: DatabaseError) {
            close(error.toException()) // Cerramos el flujo si hay error
        }
    }

    database.addValueEventListener(listener)

    // Esta línea es CRÍTICA: Elimina el listener cuando sales de la pantalla
    awaitClose { database.removeEventListener(listener) }
}