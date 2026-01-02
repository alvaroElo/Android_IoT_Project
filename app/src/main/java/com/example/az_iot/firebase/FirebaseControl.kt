package com.example.az_iot.firebase

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

data class ControlState(
    val luz: Boolean = false,
    val puerta: Boolean = false,
    val temperatura: Float = 0f,
    val humedad: Float = 0f
)

fun setupControlListener(onStateChange: (ControlState) -> Unit) {
    val database = FirebaseDatabase.getInstance()

    // Referencia 1: Carpeta "control" (para Luz y Puerta)
    val controlRef = database.getReference("control")

    // Referencia 2: Carpeta "mediciones" (para Temperatura y Humedad)
    // Usamos .limitToLast(1) para obtener solo el dato más reciente
    val medicionesRef = database.getReference("mediciones").limitToLast(1)

    // Variable local para mantener el estado combinado
    var currentState = ControlState()

    // --- LISTENER 1: Escuchar cambios en Luz y Puerta ---
    controlRef.addValueEventListener(object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            val luz = snapshot.child("luz").getValue(Boolean::class.java) ?: false
            val puerta = snapshot.child("puerta").getValue(Boolean::class.java) ?: false

            // Actualizamos solo luz y puerta, manteniendo temp/hum previos
            currentState = currentState.copy(luz = luz, puerta = puerta)
            onStateChange(currentState)
        }

        override fun onCancelled(error: DatabaseError) { /* Manejo de error */ }
    })

    // --- LISTENER 2: Escuchar la última medición del sensor ---
    medicionesRef.addValueEventListener(object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            // Como usamos limitToLast(1), esto devuelve una lista de 1 elemento.
            // Iteramos (aunque sea solo uno) para entrar al hijo (ej: "test_id_001")
            for (child in snapshot.children) {
                // Leemos como Double y convertimos a Float para evitar errores de tipo
                val temp = child.child("temperatura").getValue(Double::class.java)?.toFloat() ?: 0f
                val hum = child.child("humedad").getValue(Double::class.java)?.toFloat() ?: 0f

                // Actualizamos solo temp y hum, manteniendo luz/puerta previos
                currentState = currentState.copy(temperatura = temp, humedad = hum)
                onStateChange(currentState)
            }
        }

        override fun onCancelled(error: DatabaseError) { /* Manejo de error */ }
    })
}

// Funciones para escribir cambios (Botones)
fun setLuz(estado: Boolean) {
    val database = FirebaseDatabase.getInstance()
    database.getReference("control").child("luz").setValue(estado)
}

fun setPuerta(estado: Boolean) {
    val database = FirebaseDatabase.getInstance()
    database.getReference("control").child("puerta").setValue(estado)
}