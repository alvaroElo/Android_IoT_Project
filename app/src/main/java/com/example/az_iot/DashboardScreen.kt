package com.example.az_iot

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.az_iot.firebase.UserData
import com.example.az_iot.firebase.readUser
import com.google.firebase.auth.FirebaseAuth

@Composable
fun DashboardScreen(navController: NavController) {
    val deepBlue = Color(0xFF0F172A)
    val currentUser = FirebaseAuth.getInstance().currentUser
    var user by remember { mutableStateOf<UserData?>(null) }

    // Estado para permitir el scroll
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        currentUser?.uid?.let {
            readUser(it) { userData, _ ->
                user = userData
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = deepBlue
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState) // <--- Habilita el scroll vertical
                .padding(30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(50.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .height(150.dp)
                        .padding(16.dp)
                        .align(Alignment.CenterHorizontally),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            val imagePainter = if (!user?.profilePicturePath.isNullOrEmpty()) {
                rememberAsyncImagePainter(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(user!!.profilePicturePath)
                        .error(if (user?.rol == "admin") R.drawable.admin_profile_picture_default else R.drawable.user_profile_picture_default)
                        .crossfade(true)
                        .build()
                )
            } else {
                painterResource(id = if (user?.rol == "admin") R.drawable.admin_profile_picture_default else R.drawable.user_profile_picture_default)
            }

            Image(
                painter = imagePainter,
                contentDescription = "Foto de perfil",
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Bienvenido, ${user?.nombre ?: "..."}",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Rol: ${user?.rol ?: "..."}",
                color = Color.White,
                fontSize = 18.sp
            )


            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                DashboardButton(text = "Monitorear Bodega", onClick = { navController.navigate("monitorearBodega") }, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.size(16.dp))
                DashboardButton(text = "Productos", onClick = { navController.navigate("products") }, modifier = Modifier.weight(1f))

            }
            Spacer(modifier = Modifier.height(16.dp))

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    DashboardButton(text = "Perfil Usuario", onClick = { navController.navigate("profile") }, modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    if (user?.rol != "admin") {
                        DashboardButton(text = "Cerrar Sesión", onClick = {
                            FirebaseAuth.getInstance().signOut()
                            navController.navigate("login") {
                                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            }
                        }, modifier = Modifier.weight(1f))
                    } else {
                        DashboardButton(text = "Agregar Usuario", onClick = { navController.navigate("createUser") }, modifier = Modifier.weight(1f))
                    }
                }

                if (user?.rol == "admin") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        DashboardButton(text = "Mostrar usuarios", onClick = { navController.navigate("userList") }, modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.size(16.dp))
                        DashboardButton(text = "Cerrar Sesión", onClick = {
                            FirebaseAuth.getInstance().signOut()
                            navController.navigate("login") {
                                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            }
                        }, modifier = Modifier.weight(1f))
                    }
                }
            }
            // Un pequeño espacio al final para que no quede pegado al borde si se scrollea hasta abajo
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun DashboardButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val darkGray = Color(0xFF1E293B)
    Button(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = darkGray)
    ) {
        Text(text = text, color = Color.White, fontSize = 16.sp, textAlign = TextAlign.Center)
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    DashboardScreen(rememberNavController())
}