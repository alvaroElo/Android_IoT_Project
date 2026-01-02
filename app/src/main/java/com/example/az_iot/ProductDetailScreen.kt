package com.example.az_iot

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.az_iot.firebase.Product
import com.example.az_iot.firebase.updateProduct
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.HorizontalPagerIndicator
import com.google.accompanist.pager.rememberPagerState
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

// Función para guardar imagen en almacenamiento local
fun saveImageToInternalStorage(context: Context, uri: Uri): Uri? {
    val fileName = "img_${UUID.randomUUID()}.jpg"
    val file = File(context.filesDir, fileName)
    return try {
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(file).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        Uri.fromFile(file)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPagerApi::class)
@Composable
fun ProductDetailScreen(navController: NavController) {
    val product = navController.previousBackStackEntry?.savedStateHandle?.get<Product>("product")
    if (product == null) {
        navController.popBackStack()
        return
    }

    val context = LocalContext.current
    var nombre by remember { mutableStateOf(product.nombre) }
    var stock by remember { mutableStateOf(product.stock.toString()) }
    var precioArticulo by remember { mutableStateOf(product.precioArticulo.toString()) }
    var porcentajeDeGanancia by remember { mutableStateOf(product.porcentajeDeGanancia.toString()) }

    // 1. CARGA INICIAL DE IMÁGENES
    val images = remember {
        mutableStateListOf<Any>().apply {
            if (product.imagenes.isNotEmpty()) {
                addAll(product.imagenes.map { Uri.parse(it) })
            } else {
                add(R.drawable.sensor_place_holder)
            }
        }
    }

    val pagerState = rememberPagerState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Estado para permitir el scroll vertical
    val scrollState = rememberScrollState()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            val savedUri = saveImageToInternalStorage(context, selectedUri)
            if (savedUri != null) {
                if (images.size == 1 && images[0] == R.drawable.sensor_place_holder) {
                    images[0] = savedUri
                } else {
                    images.add(savedUri)
                }
            } else {
                scope.launch { snackbarHostState.showSnackbar("Error al guardar imagen") }
            }
        }
    }

    val deepBlue = Color(0xFF0F172A)
    val violet = Color(0xFF8B5CF6)
    val redError = Color(0xFFEF4444)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Producto", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = violet)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = deepBlue
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // CARRUSEL
            HorizontalPager(
                count = images.size,
                state = pagerState,
                modifier = Modifier.height(200.dp).fillMaxWidth()
            ) { page ->
                // Verificación de seguridad adicional por si el estado cambia rápido
                if (page < images.size) {
                    val painter = when (val image = images[page]) {
                        is Int -> painterResource(id = image)
                        is Uri -> rememberAsyncImagePainter(image)
                        else -> painterResource(id = R.drawable.sensor_place_holder)
                    }
                    Image(
                        painter = painter,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            HorizontalPagerIndicator(
                pagerState = pagerState,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(8.dp),
            )

            // --- BOTONES DE IMAGEN ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botón Añadir
                Button(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = violet)
                ) {
                    Text("Añadir (+)")
                }

                // NUEVO: Botón Borrar
                // Determinamos si ya es solo el placeholder para deshabilitar el botón
                val isOnlyPlaceholder = images.size == 1 && images[0] == R.drawable.sensor_place_holder

                Button(
                    onClick = {
                        scope.launch {
                            // 1. Volvemos a la página 0 antes de borrar para evitar crashes del Pager
                            pagerState.scrollToPage(0)
                            // 2. Limpiamos la lista
                            images.clear()
                            // 3. Añadimos el placeholder
                            images.add(R.drawable.sensor_place_holder)
                            snackbarHostState.showSnackbar("Imágenes borradas. Recuerda guardar cambios.")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = redError,
                        disabledContainerColor = Color.Gray
                    ),
                    enabled = !isOnlyPlaceholder // Se deshabilita si ya está "vacío"
                ) {
                    Text("Borrar Todas")
                }
            }
            // -------------------------

            Spacer(modifier = Modifier.height(16.dp))

            // Inputs
            OutlinedTextField(
                value = nombre, onValueChange = { nombre = it },
                label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = violet, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = stock, onValueChange = { stock = it },
                label = { Text("Stock") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = violet, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = precioArticulo, onValueChange = { precioArticulo = it },
                label = { Text("Precio Artículo") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = violet, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = porcentajeDeGanancia, onValueChange = { porcentajeDeGanancia = it },
                label = { Text("Porcentaje Ganancia") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = violet, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            Spacer(modifier = Modifier.height(16.dp))

            // 2. LÓGICA DE GUARDADO
            // Filtramos solo las URIs válidas. Si solo queda el placeholder (Int), la lista a guardar será vacía.
            val listaParaGuardar = images.filterIsInstance<Uri>().map { it.toString() }

            val editedProduct = product.copy(
                nombre = nombre,
                stock = stock.toIntOrNull() ?: product.stock,
                precioArticulo = precioArticulo.toIntOrNull() ?: product.precioArticulo,
                porcentajeDeGanancia = porcentajeDeGanancia.toIntOrNull() ?: product.porcentajeDeGanancia,
                // Guardamos la lista filtrada (si borramos todo, esto será una lista vacía)
                imagenes = listaParaGuardar
            )

            Text("Precio de Venta: $${editedProduct.precioVenta}", color = Color(0xFF22C55E))
            Text("Valor Total Stock: $${editedProduct.valorTotal}", color = Color.White)
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    updateProduct(editedProduct) { success ->
                        scope.launch {
                            if (success) {
                                snackbarHostState.showSnackbar("Producto actualizado correctamente")
                            } else {
                                snackbarHostState.showSnackbar("Error al actualizar")
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = violet)
            ) {
                Text("Guardar Cambios")
            }

            // Espacio extra al final
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}