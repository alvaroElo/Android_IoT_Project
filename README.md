# 📱 Android IoT Project

> Pequeño proyecto para aprender las bases de Kotlin y Jetpack Compose junto a tecnologías IoT

Sistema de monitoreo IoT con Android + Firebase para control de dispositivos en tiempo real.

**Autor:** Alvaro Elo [Alzor]

---

## ✨ Características

- 🔐 Autenticación con Firebase (roles: Usuario/Admin)
- 📊 Monitoreo IoT en tiempo real (temperatura, humedad, luces, puertas)
- 👥 Gestión de usuarios y perfiles
- 📦 Sistema de productos con imágenes
- 🎨 Material Design 3

---

## 🛠️ Stack Tecnológico

**Frontend:** Kotlin • Jetpack Compose • Material 3 • Navigation Compose  
**Backend:** Firebase Auth • Firebase Realtime Database  
**Herramientas:** Gradle (Kotlin DSL) • Coroutines • Flow • Coil

---

## 🚀 Instalación

### Requisitos
- Android Studio Hedgehog o superior
- JDK 17+
- Android SDK 34+

### Pasos

1. **Clonar repositorio**
   ```bash
   git clone <tu-repositorio>
   ```

2. **Configurar Firebase**
    - Crea proyecto en [Firebase Console](https://console.firebase.google.com/)
    - Descarga `google-services.json`
    - Colócalo en `app/google-services.json`

3. **Estructura de Firebase Database**
   ```
   
   /users/{userId}        → Datos de usuario
   /control               → Estados IoT (luz, puerta)
   /mediciones            → Sensores (temperatura, humedad)
   /productos/{id}        → Inventario

   control
    luz:false
    puerta:false

   equipo
    equipo_id_001
        id:"equipo_id_001"
        nombre:"sensor1"
        porcentaje_de_ganancia:23
        precioVenta:62
        precio_articulo:50
        stability:0
        stock:2
        valorTotal:124

   mediciones
    test_id_001
        fecha:"2025-12-04"
        hora:"12:37:00"
        humedad:60
        sensor:"NodeMCU_8266"
        temperatura:15
        tipo:"Sensor"

   productos
    equipo_id_001
        id:"equipo_id_001"
        nombre:"sensor1"
        porcentaje_de_ganancia:25
        precioVenta:70
        precio_articulo:50
        stock:2
        valorTotal:140

   users
    4SnBw8u7zWWFuJjy1BTYcY3OUcd2
        email:""
        nombre:""
        password:""
        profilePicturePath:""
        rol:""
        telefono:""

   ```



4. **Ejecutar**
   ```bash
   ./gradlew build
   # O desde Android Studio: Run ▶️
   ```

---

## 📱 Funcionalidades

| Pantalla | Descripción |
|----------|-------------|
| **Login/Registro** | Autenticación con validaciones |
| **Dashboard** | Acciones según rol (usuario/admin) |
| **Perfil** | Editar datos, foto y contraseña |
| **Monitoreo IoT** | Lecturas en tiempo real + controles |
| **Productos** | Lista y detalle con imágenes |
| **Usuarios (Admin)** | Crear y listar usuarios |

---

## 📂 Estructura

```
app/src/main/java/com/example/az_iot/
├── *Screen.kt           # UI con Compose
├── firebase/            # Modelos y lógica Firebase
└── ui/theme/            # Colores y tipografía
```

---

## 🔒 Seguridad

✅ Contraseñas gestionadas por Firebase Auth  
✅ Re-autenticación para cambios sensibles  
✅ Control de acceso basado en roles


---


## 📄 Licencia

Código abierto

---

**⭐ Proyecto educativo para aprender Kotlin + Jetpack Compose + IoT**
