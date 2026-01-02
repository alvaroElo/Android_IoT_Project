package com.example.az_iot

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.az_iot.firebase.UserData
import com.example.az_iot.firebase.writeUser
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController) {
    val context = LocalContext.current

    // Estados de los campos
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // Estados de error (String? para mensajes específicos)
    var usernameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val deepBlue = Color(0xFF0F172A)
    val violet = Color(0xFF8B5CF6)

    // Definición de colores idéntica a CreateUserScreen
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
                title = { Text("Registro de Usuarios", color = Color.White) },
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
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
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
                // Mantenemos el Logo característico del Login/Register
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "Logo",
                        modifier = Modifier
                            .height(140.dp)
                            .padding(16.dp)
                            .align(Alignment.CenterHorizontally),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Campo Usuario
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

                // Campo Email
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

                // Campo Contraseña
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

                // Campo Confirmar Contraseña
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

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        // Lógica de validación idéntica a CreateUserScreen
                        usernameError = if (username.isBlank()) "El nombre de usuario no puede estar vacío." else if (username.length > 20) "El nombre de usuario no puede tener más de 20 caracteres." else null
                        emailError = if (email.isBlank()) "El correo electrónico no puede estar vacío." else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) "Por favor, ingrese un correo electrónico válido." else null
                        passwordError = if (password.isBlank()) "La contraseña no puede estar vacía." else null
                        confirmPasswordError = if (confirmPassword.isBlank()) "Debe confirmar la contraseña." else if (password != confirmPassword) "Las contraseñas no coinciden." else null

                        // Si no hay errores, proceder
                        if (usernameError == null && emailError == null && passwordError == null && confirmPasswordError == null) {
                            FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        val firebaseUser = task.result?.user
                                        firebaseUser?.let {
                                            // Crear objeto UserData con Rol fijo "usuario" y teléfono vacío (no requerido en registro)
                                            val userData = UserData(
                                                nombre = username,
                                                email = email,
                                                telefono = "", // Se deja vacío ya que no se pide en registro
                                                rol = "usuario", // Rol forzado
                                                password = password
                                            )

                                            // Uso de scope.launch en lugar de runBlocking
                                            scope.launch {
                                                writeUser(it.uid, userData) { success, error ->
                                                    if (success) {
                                                        Toast.makeText(context, "Registro exitoso.", Toast.LENGTH_SHORT).show()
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
                    Text(text = "Registrar Usuario", color = Color.White)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen(rememberNavController())
}