package com.example.az_iot

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.az_iot.firebase.UserData
import com.example.az_iot.firebase.writeUser
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateUserScreen(navController: NavController) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("usuario") } // Valor por defecto

    var usernameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    var telefonoError by remember { mutableStateOf<String?>(null) }


    val scope = rememberCoroutineScope()
    val deepBlue = Color(0xFF0F172A)
    val violet = Color(0xFF8B5CF6)

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.Yellow,
        unfocusedTextColor = Color.Yellow,
        errorTextColor = Color.Yellow,
        cursorColor = violet,
        focusedBorderColor = violet,
        unfocusedBorderColor = Color.White,
        focusedLabelColor = violet,
        unfocusedLabelColor = Color.White
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear Usuario", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = violet
                )
            )
        },
        containerColor = deepBlue
    ) { paddingValues ->
        Surface(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            color = deepBlue
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        if (it.length <= 20) username = it
                        usernameError = null
                    },
                    label = { Text("Nombre de usuario") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = usernameError != null,
                    colors = textFieldColors
                )
                if (usernameError != null) {
                    Text(
                        text = usernameError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = null
                    },
                    label = { Text("Correo electrónico") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = emailError != null,
                    colors = textFieldColors
                )
                if (emailError != null) {
                    Text(
                        text = emailError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = null
                    },
                    label = { Text("Contraseña") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    isError = passwordError != null,
                    colors = textFieldColors
                )
                if (passwordError != null) {
                    Text(
                        text = passwordError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        confirmPasswordError = null
                    },
                    label = { Text("Confirmar contraseña") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    isError = confirmPasswordError != null,
                    colors = textFieldColors
                )
                if (confirmPasswordError != null) {
                    Text(
                        text = confirmPasswordError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = telefono,
                    onValueChange = {
                        if (it.length <= 15 && it.all(Char::isDigit)) {
                            telefono = it
                        }
                        telefonoError = null
                    },
                    label = { Text("Teléfono") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = telefonoError != null,
                    colors = textFieldColors
                )
                if (telefonoError != null) {
                    Text(
                        text = telefonoError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                var expanded by remember { mutableStateOf(false) }
                val roles = listOf("usuario", "admin")

                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = rol,
                        onValueChange = {},
                        label = { Text("Rol") },
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = textFieldColors
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        roles.forEach {
                            DropdownMenuItem(text = {Text(it)}, onClick = {
                                rol = it
                                expanded = false
                            })
                        }
                    }
                }


                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        usernameError = if (username.isBlank()) "El nombre de usuario no puede estar vacío." else if (username.length > 20) "El nombre de usuario no puede tener más de 20 caracteres." else null
                        emailError = if (email.isBlank()) "El correo electrónico no puede estar vacío." else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) "Por favor, ingrese un correo electrónico válido." else null
                        passwordError = if (password.isBlank()) "La contraseña no puede estar vacía." else null
                        confirmPasswordError = if (confirmPassword.isBlank()) "Debe confirmar la contraseña." else if (password != confirmPassword) "Las contraseñas no coinciden." else null
                        telefonoError = if (telefono.isBlank()) "El teléfono no puede estar vacío." else if (telefono.length > 15) "El teléfono no puede tener más de 15 caracteres." else null

                        if (usernameError == null && emailError == null && passwordError == null && confirmPasswordError == null && telefonoError == null) {
                            FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        val firebaseUser = task.result?.user
                                        firebaseUser?.let {
                                            val userData = UserData(
                                                nombre = username,
                                                email = email,
                                                telefono = telefono,
                                                rol = rol,
                                                password = password
                                            )
                                            scope.launch {
                                                writeUser(it.uid, userData) { success, error ->
                                                    if (success) {
                                                        Toast.makeText(context, "Usuario creado exitosamente.", Toast.LENGTH_SHORT).show()
                                                        navController.popBackStack()
                                                    } else {
                                                        Toast.makeText(context, "Error al guardar datos: $error", Toast.LENGTH_LONG).show()
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        val exception = task.exception
                                        if (exception is FirebaseAuthUserCollisionException) {
                                            emailError = "El correo electrónico ya está en uso."
                                            Toast.makeText(context, emailError, Toast.LENGTH_LONG).show()
                                        } else {
                                            Toast.makeText(context, "Error de registro: ${exception?.message}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = violet)
                ) {
                    Text(text = "Crear Usuario", color = Color.White)
                }
            }
        }
    }
}
