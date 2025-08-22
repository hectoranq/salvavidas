package com.salvavidas.app.home

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.location.Location
import android.net.Uri
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salvavidas.app.R
import com.salvavidas.app.ui.theme.comfortaaFamily
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.salvavidas.app.configuration.getSimRegion
import com.salvavidas.app.configuration.loadJsonFromAssets
import com.salvavidas.app.configuration.parseJson
import com.salvavidas.app.contact.UserDatabaseHelper
import java.net.URLEncoder
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale


@Composable
fun HomeScreen(shortcutId: String?,homeViewModel: HomeViewModel){
    var hasPermission by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    val cameraPositionState = rememberCameraPositionState()
    val dbHelper = remember { UserDatabaseHelper(context) }
    val preferencesManager = PreferencesManager(context)
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"

    var showPopup by remember { mutableStateOf(true) }

    // Lista de permisos requeridos
    val permissions = listOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.SEND_SMS,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.BLUETOOTH,
        Manifest.permission.BLUETOOTH_ADMIN,
        Manifest.permission.BLUETOOTH_CONNECT,
    )
    val countries by remember {
        mutableStateOf(parseJson(loadJsonFromAssets(context, "country.json")))
    }

    val savedDialCode = preferencesManager.getCodePais() // ejemplo: "+591"
    val region = getSimRegion(context)

    var selectedCountry by remember {
        mutableStateOf(
            if (savedDialCode != null) {
                countries.firstOrNull { it.dial_code == savedDialCode }
            } else {
                countries.firstOrNull { it.code == region } ?: countries[0]
            }
        )
    }

// Si no había código guardado, guarda el obtenido por región
    if (savedDialCode == null && selectedCountry != null) {
        preferencesManager.saveCodePais(selectedCountry!!.dial_code)
    }
    // Estado para saber si todos los permisos han sido concedidos
    var allPermissionsGranted by remember { mutableStateOf(false) }

    // Estado para saber si el permiso de ubicación ha sido concedido
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsResult ->
        allPermissionsGranted = permissionsResult.all { it.value }

        hasLocationPermission = permissionsResult[Manifest.permission.ACCESS_FINE_LOCATION] == true

        if (hasLocationPermission) {
            getUserLocation(fusedLocationClient) { location ->
                userLocation = location
                cameraPositionState.position = CameraPosition.fromLatLngZoom(location, 15f)
            }
        }
    }

    val checked by remember {
        mutableStateOf(preferencesManager.getSendWathssap())
    }

    var locale by remember { mutableStateOf( preferencesManager.getLanguage() ?: "Español") }

    val celular = preferencesManager.getNumberCel() ?: ""
    val localeMap = mapOf(
        "Español" to "es",
        "English" to "en",
        "Arabic" to "ar",
        "Chinese" to "zh",
        "Dutch" to "nl",
        "French" to "fr",
        "German" to "de",
        "Greek" to "el",
        "Hindi" to "hi",
        "Italian" to "it",
        "Japanese" to "ja",
        "Kanuri" to "kr",
        "Polish" to "pl",
        "Portuguese" to "pt",
        "Russian" to "ru",
        "Turkish" to "tr",
        "Ukrainian" to "uk"
    )

    val localeCode = localeMap[locale] ?: "es"
    com.salvavidas.app.configuration.setAppLocale(context, localeCode)

    // Solicitar permisos al inicio si no están otorgados
    LaunchedEffect(shortcutId) {
        val deniedPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }

        if (deniedPermissions.isNotEmpty()) {
            permissionLauncher.launch(deniedPermissions.toTypedArray())
        } else {
            allPermissionsGranted = true
            hasLocationPermission = true
        }
        getUserLocation(fusedLocationClient) { location ->
            userLocation = location
            cameraPositionState.position = CameraPosition.fromLatLngZoom(location, 15f)
            when (shortcutId) {
                "boton_rojo" -> {
                    handleAlertButtonClick(
                        context = context,
                        dbHelper = dbHelper,
                        preferencesManager = preferencesManager,
                        homeViewModel = homeViewModel,
                        userLocation = userLocation,
                        checked = checked,
                        color = "red",
                        defaultMessage = context.getString(R.string.red_button_message),
                        extraNumber = celular
                    )
                }
                "boton_amarillo" -> {
                    handleAlertButtonClick(
                        context = context,
                        dbHelper = dbHelper,
                        preferencesManager = preferencesManager,
                        homeViewModel = homeViewModel,
                        userLocation = userLocation,
                        checked = checked,
                        color = "yellow",
                        defaultMessage = context.getString(R.string.yellow_button_message)
                    )
                }
                "boton_verde" -> {
                    handleAlertButtonClick(
                        context = context,
                        dbHelper = dbHelper,
                        preferencesManager = preferencesManager,
                        homeViewModel = homeViewModel,
                        userLocation = userLocation,
                        checked = checked,
                        color = "green",
                        defaultMessage = context.getString(R.string.green_button_message)
                    )
                }
                "boton_azul" -> {
                    handleAlertButtonClick(
                        context = context,
                        dbHelper = dbHelper,
                        preferencesManager = preferencesManager,
                        homeViewModel = homeViewModel,
                        userLocation = userLocation,
                        checked = checked,
                        color = "blue",
                        defaultMessage = context.getString(R.string.blue_button_message)
                    )
                }
                // manejar otros colores si es necesario
            }
        }


        //**************** valida suscripcion ******************

        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val userId = user.uid
            val ref = FirebaseDatabase.getInstance().getReference("subscriptions").child(userId)

            ref.get().addOnSuccessListener { snapshot ->
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                val today = LocalDate.now()

                if (snapshot.exists()) {
                    // Ya existe suscripción
                    val startDateStr = snapshot.child("startDate").getValue(String::class.java)
                    val endDateStr = snapshot.child("endDate").getValue(String::class.java)

                    val startDate = LocalDate.parse(startDateStr, formatter)
                    val endDate = LocalDate.parse(endDateStr, formatter)

                    if (today.isBefore(startDate) || today.isAfter(endDate)) {
                        showPopup = true
                    }
                } else {
                    // No existe suscripción → Guardar una nueva
                    val end = today.plusWeeks(1)
                    val newSub = Subscription(
                        userId = userId,
                        type = "week",
                        startDate = today.format(formatter),
                        endDate = end.format(formatter),
                        paymentStatus = "paid"
                    )
                    ref.setValue(newSub).addOnSuccessListener {
                        showPopup = true
                    }.addOnFailureListener {
                        Toast.makeText(context, "Error al guardar suscripción", Toast.LENGTH_SHORT).show()
                    }
                }
            }.addOnFailureListener {
                Toast.makeText(context, "Error al leer suscripción", Toast.LENGTH_SHORT).show()
            }
        }
    }

    homeViewModel.requestSmsPermission()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)

    ) {
      //  userLocation?.let { location ->
      //      Text("Ubicación: ${location.latitude}, ${location.longitude}")
      //  } ?: Text("Ubicación no disponible")

            GoogleMap(
                modifier = Modifier.fillMaxWidth().height(230.dp), // Ocupa la mitad de la pantalla (ajustable),
                cameraPositionState = cameraPositionState
            ) {
                userLocation?.let {
                    Marker(
                        state = MarkerState(position = it),
                        title = "Tu ubicación"
                    )
                }
            }


        ButtonWarning(
            onClick = {
                handleAlertButtonClick(
                    context = context,
                    dbHelper = dbHelper,
                    preferencesManager = preferencesManager,
                    homeViewModel = homeViewModel,
                    userLocation = userLocation,
                    checked = checked,
                    color = "red",
                    defaultMessage = context.getString(R.string.red_button_message),
                    extraNumber = celular
                )
            },
            imageResId = R.drawable.security_red,
            description = context.getString(R.string.red_button)
        )

        ButtonWarning(
            onClick = {
                handleAlertButtonClick(
                    context = context,
                    dbHelper = dbHelper,
                    preferencesManager = preferencesManager,
                    homeViewModel = homeViewModel,
                    userLocation = userLocation,
                    checked = checked,
                    color = "yellow",
                    defaultMessage = context.getString(R.string.yellow_button_message)
                )
            },
            imageResId = R.drawable.security_yellow,
            description = context.getString(R.string.yellow_button)
        )

        ButtonWarning(
            onClick = {
                handleAlertButtonClick(
                    context = context,
                    dbHelper = dbHelper,
                    preferencesManager = preferencesManager,
                    homeViewModel = homeViewModel,
                    userLocation = userLocation,
                    checked = checked,
                    color = "green",
                    defaultMessage = context.getString(R.string.green_button_message)
                )
            },
            imageResId = R.drawable.security_green,
            description = context.getString(R.string.green_button)
        )

        ButtonWarning(
            onClick = {
                handleAlertButtonClick(
                    context = context,
                    dbHelper = dbHelper,
                    preferencesManager = preferencesManager,
                    homeViewModel = homeViewModel,
                    userLocation = userLocation,
                    checked = checked,
                    color = "blue",
                    defaultMessage = context.getString(R.string.blue_button_message)
                )
            },
            imageResId = R.drawable.security_blue,
            description = context.getString(R.string.blue_button)
        )

        Text(
            text = context.getString(R.string.disclaimer), // Descripción en el texto
            fontSize = 12.sp,
            fontFamily = comfortaaFamily,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(5.dp),
            lineHeight = 18.sp, // Reduce el interlineado
        )

        if (showPopup) {
            SubscriptionPopup(
                onDismiss = { showPopup = false },
                onSubscribe = { type ->
                    showPopup = false
                    when (type) {
                        SubscriptionType.Free -> {

                        }
                        SubscriptionType.Basic -> { /* Lógica para 3 meses */
                            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                            val today = LocalDate.now()
                            val end = today.plusMonths(3)

                            val subscription = Subscription(
                                userId = userId,
                                type = "monthlys",
                                startDate = today.format(formatter),
                                endDate = end.format(formatter),
                                paymentStatus = "paid"
                            )
                            saveSubscriptionToFirebase(subscription)
                            openPayPalBasic(context)
                        }

                        SubscriptionType.Standart -> { /* Lógica para 3 meses */
                            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                            val today = LocalDate.now()
                            val end = today.plusMonths(6)

                            val subscription = Subscription(
                                userId = userId,
                                type = "monthlys",
                                startDate = today.format(formatter),
                                endDate = end.format(formatter),
                                paymentStatus = "paid"
                            )
                            saveSubscriptionToFirebase(subscription)
                            openPayPalStandart(context)
                        }

                        SubscriptionType.Premium -> { /* Lógica para 3 meses */
                            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                            val today = LocalDate.now()
                            val end = today.plusMonths(12)

                            val subscription = Subscription(
                                userId = userId,
                                type = "monthlys",
                                startDate = today.format(formatter),
                                endDate = end.format(formatter),
                                paymentStatus = "paid"
                            )
                            saveSubscriptionToFirebase(subscription)
                            openPayPalPremium(context)
                        }

                        SubscriptionType.Lifetime -> { /* Lógica para compra permanente */
                            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                            val today = LocalDate.now()
                            val end = today.plusMonths(99)

                            val subscription = Subscription(
                                userId = userId,
                                type = "monthlys",
                                startDate = today.format(formatter),
                                endDate = end.format(formatter),
                                paymentStatus = "paid"
                            )
                            saveSubscriptionToFirebase(subscription)
                            openPayPalIlimitated(context)
                        }
                    }
                }
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}

fun openPayPalBasic(context: Context) {
    val url = "https://www.paypal.com/ncp/payment/CUNKGYXFJ5DGN"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    context.startActivity(intent)
}

fun openPayPalStandart(context: Context) {
    val url = "https://www.paypal.com/ncp/payment/DUW7WYTVETKKU"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    context.startActivity(intent)
}

fun openPayPalPremium(context: Context) {
    val url = "https://www.paypal.com/ncp/payment/YFV5QSDYERW4U"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    context.startActivity(intent)
}

fun openPayPalIlimitated(context: Context) {
    val url = "https://www.paypal.com/ncp/payment/AR8GZ7A5FLYW2"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    context.startActivity(intent)
}


fun saveSubscriptionToFirebase(subscription: Subscription) {
    val database = FirebaseDatabase.getInstance()
    val ref = database.getReference("subscriptions").child(subscription.userId)
    ref.setValue(subscription)
        .addOnSuccessListener {
            Log.d("Firebase", "Suscripción guardada exitosamente")
        }
        .addOnFailureListener { e ->
            Log.e("Firebase", "Error al guardar suscripción", e)
        }
}

private fun handleAlertButtonClick(
    context: Context,
    dbHelper:  UserDatabaseHelper,
    preferencesManager: PreferencesManager,
    homeViewModel: HomeViewModel,
    userLocation: LatLng?,
    checked: Boolean,
    color: String,
    defaultMessage: String,
    extraNumber: String? = null
) {
    val contacts = dbHelper.getContactsByColor(color)

    if (contacts.isEmpty()) {
        Toast.makeText(context, context.getString(R.string.empty_contacts), Toast.LENGTH_SHORT).show()
        return
    }

    val numbers = (contacts.map { contact ->
        formatPhoneNumber(contact.phoneNumber, preferencesManager.getCodePais().toString())
    } + listOfNotNull(extraNumber?.let { formatPhoneNumber(it, preferencesManager.getCodePais().toString()) }))
        .joinToString(",")

    var message = if (color == "blue") {
        preferencesManager.getMessage().takeIf { !it.isNullOrBlank() }
            ?: context.getString(R.string.blue_button_message)
    } else {
        defaultMessage
    }

    //message = normalizeMessage(replaceSpecialCharacters(message))

    userLocation?.let { location ->
        val fullMessage = "$message: https://www.google.com/maps?q=${location.latitude},${location.longitude}"
        if (checked) {
            val numberList = numbers.split(',')
            sendToMultipleWhatsAppNumbersIndividually(context, numberList, fullMessage)
        } else {
            if (homeViewModel.sendSms(numbers, fullMessage, context)) {
                Toast.makeText(context, "Se envió el mensaje", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

@Composable
fun SubscriptionPopup(
    onDismiss: () -> Unit,
    onSubscribe: (SubscriptionType) -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(context.getString(R.string.SubscriptionsTitle)) },
        text = {
            Column {

                Spacer(modifier = Modifier.height(16.dp))
                SubscriptionOption(context.getString(R.string.SubscriptionsFree)) {onSubscribe(SubscriptionType.Free)}
                SubscriptionOption(context.getString(R.string.SubscriptionsBasic)) {onSubscribe(SubscriptionType.Basic)}
                SubscriptionOption(context.getString(R.string.SubscriptionsStandard)) { onSubscribe(SubscriptionType.Standart) }
                SubscriptionOption(context.getString(R.string.SubscriptionsPremium)) { onSubscribe(SubscriptionType.Premium) }
                SubscriptionOption(context.getString(R.string.SubscripcionsPermanent)) { onSubscribe(SubscriptionType.Lifetime) }

            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun SubscriptionOption(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(label)
    }
}

enum class SubscriptionType {
    Basic, Standart, Lifetime, Free, Premium
}

fun ejecutarAlarma() {
    Log.d("Alarma", "Ejecutando alarma desde shortcut")
    // Puedes poner lógica real aquí, como sonidos, notificaciones, etc.
}


fun sendToMultipleWhatsAppNumbers(context: Context, numbers: List<String>, message: String) {
    try {
        // Formatear los números (eliminar espacios y prefijos)
        val formattedNumbers = numbers.map { it.replace(" ", "").replace("+", "") }

        // Crear el Intent para abrir el selector de contactos de WhatsApp
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, message)
            type = "text/plain"
            setPackage("com.whatsapp") // Forzar a que solo WhatsApp lo maneje
        }

        // Mostrar el selector de WhatsApp
        context.startActivity(Intent.createChooser(sendIntent, "Enviar mensaje a través de"))
    } catch (e: Exception) {
        Toast.makeText(context, "WhatsApp no está instalado", Toast.LENGTH_SHORT).show()
    }
}

fun sendToMultipleWhatsAppNumbersIndividually(context: Context, numbers: List<String>, message: String) {
    numbers.forEach { number ->
        try {
            val formattedNumber = number.replace(" ", "").replace("+", "")
            val url = "https://wa.me/$formattedNumber?text=${URLEncoder.encode(message, "UTF-8")}"

            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }

            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Error al abrir WhatsApp para $number", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun sendViaWhatsApp(context: Context, phoneNumber: String, message: String, onError: () -> Unit) {
    try {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("https://wa.me/$phoneNumber?text=${URLEncoder.encode(message, "UTF-8")}")
        }
        context.startActivity(intent)
        Toast.makeText(context, "Abriendo WhatsApp", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        onError()
    }
}

@Composable
fun ButtonWarning(
    onClick: () -> Unit,
    imageResId: Int, // Nuevo parámetro para la imagen
    description: String // Nuevo parámetro para la descripción
) {
    Button(
        onClick = { onClick() },
        colors = ButtonDefaults.textButtonColors()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = imageResId), // Imagen dinámica
                contentDescription = description, // Descripción dinámica
                modifier = Modifier
                    .padding(5.dp)
                    .size(50.dp)
            )

            Text(
                text = description, // Descripción en el texto
                fontSize = 14.sp,
                fontFamily = comfortaaFamily,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun normalizeMessage(message: String): String {
    val gsm7Chars = "@£$¥èéùìòÇ\nØø\rÅåΔ_ΦΓΛΩΠΨΣΘΞ1BÆæßÉ !\"#¤%&'()*+,-./0123456789:;<=>?" +
            "¡ABCDEFGHIJKLMNOPQRSTUVWXYZÄÖÑÜ§¿abcdefghijklmnopqrstuvwxyzäöñüà"

    return message.map { if (it in gsm7Chars) it else ' ' }.joinToString("")
}

fun replaceSpecialCharacters(text: String): String {
    val replacements = mapOf(
        'á' to 'a', 'é' to 'e', 'í' to 'i', 'ó' to 'o', 'ú' to 'u',
        'Á' to 'A', 'É' to 'E', 'Í' to 'I', 'Ó' to 'O', 'Ú' to 'U',
        'ñ' to 'n', 'Ñ' to 'N'
    )

    return text.map { replacements[it] ?: it }.joinToString("")
}


fun formatPhoneNumber(phoneNumber: String, countryCode: String): String {
    val cleanNumber = if (phoneNumber.startsWith(countryCode)) {
        phoneNumber.removePrefix(countryCode)
    } else {
        phoneNumber
    }
    return "$countryCode $cleanNumber"
}

@SuppressLint("MissingPermission")
fun getUserLocation(
    fusedLocationClient: FusedLocationProviderClient,
    onLocationReceived: (LatLng) -> Unit
) {
    fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
        if (location != null) {
            Log.d("Location", "Ubicación obtenida con lastLocation")
            onLocationReceived(LatLng(location.latitude, location.longitude))
        } else {
            Log.e("Location", "Ubicación es null, solicitando actualizaciones...")
            val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000).build()
            val locationCallback = object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    val newLocation = locationResult.lastLocation
                    if (newLocation != null) {
                        Log.d("Location", "Ubicación obtenida con requestLocationUpdates")
                        onLocationReceived(LatLng(newLocation.latitude, newLocation.longitude))
                        fusedLocationClient.removeLocationUpdates(this) // Detener después de obtener la ubicación
                    }
                }
            }
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
        }
    }.addOnFailureListener { e ->
        Log.e("Location", "Error obteniendo ubicación: ${e.localizedMessage}")
    }
}

@Composable
fun RequestSmsPermission(onPermissionGranted: () -> Unit) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onPermissionGranted()
        } else {
            Log.e("SmsPermission", "Permiso denegado")
        }
    }
}

@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun SimpleComposablePreview() {
    HomeScreen("",HomeViewModel())
}

fun setAppLocale(context: Context, language: String) {
    val locale = Locale(language)
    Locale.setDefault(locale)
    val config = Configuration(context.resources.configuration)
    config.setLocale(locale)
    context.resources.updateConfiguration(config, context.resources.displayMetrics)
}