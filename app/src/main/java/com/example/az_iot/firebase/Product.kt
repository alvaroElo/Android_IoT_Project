package com.example.az_iot.firebase

import android.os.Parcelable
import com.google.firebase.database.PropertyName
import kotlinx.parcelize.Parcelize
import kotlin.math.roundToInt

@Parcelize
data class Product(
    val id: String = "",
    val nombre: String = "",

    @get:PropertyName("porcentaje_de_ganancia")
    @set:PropertyName("porcentaje_de_ganancia")
    var porcentajeDeGanancia: Int = 0,

    @get:PropertyName("precio_articulo")
    @set:PropertyName("precio_articulo")
    var precioArticulo: Int = 0,

    val stock: Int = 0,

    @get:PropertyName("imagenes")
    @set:PropertyName("imagenes")
    var imagenes: List<String> = emptyList()
) : Parcelable {

    // AQUÍ ESTÁ EL CAMBIO MATEMÁTICO
    val precioVenta: Int
        get() {
            // 1. Calculamos el valor exacto con decimales
            // Ejemplo: 50 * (1 + 23/100) = 50 * 1.23 = 61.5
            val precioConGanancia = precioArticulo * (1 + porcentajeDeGanancia / 100.0)

            // 2. Redondeamos al entero más cercano (regla estándar: .5 sube, .4 baja)
            // 61.5 -> se convierte en 62
            // 61.4 -> se convierte en 61
            return precioConGanancia.roundToInt()
        }

    val valorTotal: Int
        get() = precioVenta * stock
}