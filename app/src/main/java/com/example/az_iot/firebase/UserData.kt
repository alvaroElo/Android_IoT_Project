package com.example.az_iot.firebase

data class UserData(
    var nombre: String = "",
    var email: String = "",
    var telefono: String = "",
    var rol: String = "",
    var profilePicturePath: String = "",
    var password: String = ""
) {
    // Constructor vacio (Obligatorio para Firebase)
    constructor(): this("", "", "", "", "", "")
}