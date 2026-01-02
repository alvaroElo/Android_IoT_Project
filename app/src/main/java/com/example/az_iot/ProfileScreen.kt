package com.example.az_iot

import android.content.Context
import android.net.Uri
import android.util.Patterns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.az_iot.firebase.UserData
import com.example.az_iot.firebase.readUser
import com.example.az_iot.firebase.writeUser
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, userId: String) {
    var userData by remember { mutableStateOf<UserData?>(null) }
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var profilePicturePath by remember { mutableStateOf("") }

    var nombreError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var telefonoError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val deepBlue = Color(0xFF0F172A)
    val violet = Color(0xFF8B5CF6)
    val errorRed = Color(0xFFFF5252)

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val localPath = saveImageToInternalStorage(context, it, userId)
            profilePicturePath = localPath
        }
    }

    LaunchedEffect(userId) {
        readUser(userId) { user, _ ->
            user?.let {
                userData = it
                nombre = it.nombre
                email = it.email
                telefono = it.telefono
                rol = it.rol
                profilePicturePath = it.profilePicturePath
            }
        }
    }

    fun validateNombre(nombre: String): String? {
        if (nombre.isBlank()) return "El nombre no puede estar vacío"
        if (nombre.length > 50) return "El nombre es demasiado largo"
        return null
    }

    fun validateEmail(email: String): String? {
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return "Formato de email inválido"
        }
        return null
    }

    fun validateTelefono(telefono: String): String? {
        if (!telefono.all { it.isDigit() }) return "El teléfono solo debe contener números"
        if (telefono.length > 15) return "El teléfono es demasiado largo"
        return null
    }

    val isFormValid by derivedStateOf {
        nombreError == null && emailError == null && telefonoError == null && nombre.isNotBlank()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil de Usuario", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate("dashboard") }) {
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
        Surface(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues), color = deepBlue) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val imagePainter = if (profilePicturePath.isNotEmpty()) {
                    rememberAsyncImagePainter(
                        ImageRequest.Builder(LocalContext.current).data(data = profilePicturePath)
                            .apply(block = fun ImageRequest.Builder.() {
                                crossfade(true)
                            }).build()
                    )
                } else {
                    if (rol == "admin") {
                        painterResource(id = R.drawable.admin_profile_picture_default)
                    } else {
                        painterResource(id = R.drawable.user_profile_picture_default)
                    }
                }

                Card(
                    modifier = Modifier
                        .size(150.dp)
                        .clickable { imagePickerLauncher.launch("image/*") },
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Image(
                        painter = imagePainter,
                        contentDescription = "Profile Picture",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                val textFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Yellow,
                    unfocusedTextColor = Color.Yellow,
                    cursorColor = violet,
                    focusedBorderColor = violet,
                    unfocusedBorderColor = Color.White,
                    focusedLabelColor = violet,
                    unfocusedLabelColor = Color.White,
                    errorBorderColor = errorRed,
                    errorLabelColor = errorRed,
                    errorTextColor = Color.Yellow
                )

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        nombreError = validateNombre(it)
                    },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    isError = nombreError != null,
                )
                nombreError?.let { Text(it, color = errorRed) }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = validateEmail(it)
                    },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    isError = emailError != null
                )
                emailError?.let { Text(it, color = errorRed) }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = telefono,
                    onValueChange = {
                        telefono = it
                        telefonoError = validateTelefono(it)
                    },
                    label = { Text("Teléfono") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    isError = telefonoError != null
                )
                telefonoError?.let { Text(it, color = errorRed) }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it },
                    label = { Text("Contraseña Actual") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    colors = textFieldColors
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Nueva Contraseña") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    colors = textFieldColors
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirmar Contraseña") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    colors = textFieldColors
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = rol,
                    onValueChange = {},
                    label = { Text("Rol") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    colors = textFieldColors
                )
                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        scope.launch {
                            val currentUser = FirebaseAuth.getInstance().currentUser ?: return@launch

                            // --- UPDATE DATABASE FIRST ---
                            val updatedUserData = UserData(
                                nombre = nombre,
                                email = email,
                                telefono = telefono,
                                rol = rol,
                                password = if (newPassword.isNotEmpty()) newPassword else userData?.password ?: "",
                                profilePicturePath = profilePicturePath
                            )
                            writeUser(userId, updatedUserData) { success, error ->
                                if (!success) {
                                    Toast.makeText(context, "Error al guardar datos: $error", Toast.LENGTH_LONG).show()
                                    return@writeUser
                                }
                            }

                            // --- THEN, UPDATE AUTHENTICATION ---
                            val originalEmail = currentUser.email
                            val isEmailChanged = email != originalEmail
                            val isPasswordChanged = newPassword.isNotEmpty()

                            if (isEmailChanged || isPasswordChanged) {
                                if (currentPassword.isBlank()) {
                                    Toast.makeText(context, "Ingrese su contraseña actual para cambiar el email o la contraseña", Toast.LENGTH_LONG).show()
                                    return@launch
                                }
                                if (isPasswordChanged && newPassword != confirmPassword) {
                                    Toast.makeText(context, "Las nuevas contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                                    return@launch
                                }

                                val credential = EmailAuthProvider.getCredential(originalEmail!!, currentPassword)
                                currentUser.reauthenticate(credential).addOnCompleteListener { reauthTask ->
                                    if (reauthTask.isSuccessful) {
                                        if (isEmailChanged) {
                                            currentUser.updateEmail(email).addOnFailureListener {
                                                Toast.makeText(context, "Error al actualizar el correo: ${it.message}", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                        if (isPasswordChanged) {
                                            currentUser.updatePassword(newPassword).addOnFailureListener {
                                                Toast.makeText(context, "Error al actualizar la contraseña: ${it.message}", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    } else {
                                        Toast.makeText(context, "Error de autenticación: Contraseña incorrecta", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                            Toast.makeText(context, "Cambios guardados", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = violet),
                    enabled = isFormValid
                ) {
                    Text(text = "Guardar cambios", color = Color.White)
                }
            }
        }
    }
}

fun saveImageToInternalStorage(context: Context, uri: Uri, userId: String): String {
    val inputStream = context.contentResolver.openInputStream(uri)
    val file = File(context.filesDir, "profile_${userId}.jpg")
    val outputStream = FileOutputStream(file)
    inputStream?.copyTo(outputStream)
    outputStream.close()
    inputStream?.close()
    return file.absolutePath
}
