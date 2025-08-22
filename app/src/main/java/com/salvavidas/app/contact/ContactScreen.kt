package com.salvavidas.app.contact

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.ContactsContract
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.salvavidas.app.R
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun ContactScreen(){

    val context = LocalContext.current
    var contactName by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    val dbHelper = remember { UserDatabaseHelper(context) }
    var showDialog by remember { mutableStateOf(false) }

    // Mutable state list para actualizar LazyColumn en tiempo real
    val contacts = remember { mutableStateListOf<Contact>().apply { addAll(dbHelper.getAllContacts()) } }

    val pickContactLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            data?.data?.let { contactUri ->
                val cursor = context.contentResolver.query(
                    contactUri,
                    arrayOf(
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                    ),
                    null, null, null
                )
                cursor?.use {
                    if (it.moveToFirst()) {
                        val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                        val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                        contactName = it.getString(nameIndex)
                        contactNumber = it.getString(numberIndex)
                        showDialog = true

                        // Verifica si el customNumber ya existe
                    /*    if (!dbHelper.customNumberExists(contactNumber)) {
                            showDialog = true
                            val success = dbHelper.insertUser(contactName, contactNumber, "gender")
                            if (success) {
                                // Recargar la lista de contactos
                                contacts.clear()
                                contacts.addAll(dbHelper.getAllContacts())
                                Toast.makeText(context, "Usuario guardado correctamente", Toast.LENGTH_SHORT).show()

                            } else {
                                Toast.makeText(context, "Error al guardar", Toast.LENGTH_SHORT).show()
                            }
                        }else{
                            showDialog = false
                            Toast.makeText(context, "Error al guardar, *Numero existente*", Toast.LENGTH_SHORT).show()
                        }
*/

                    }
                }
            }
        }
    }

    var hasPermission by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        if (isGranted) {
           // homeViewModel.loadContacts(context.contentResolver)
        }
    }

    LaunchedEffect(Unit) {

        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            arrayOf(Manifest.permission.READ_CONTACTS)
        } else {
            emptyArray() // No se requieren permisos explícitos antes de Android M
        }

        if (permissions.isNotEmpty()) {
            val permissionCheck = permissions.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }

            if (permissionCheck) {
                hasPermission = true
                // homeViewModel.loadContacts(context.contentResolver)
            } else {
                launcher.launch(Manifest.permission.READ_CONTACTS)
            }
        } else {
            hasPermission = true
            // homeViewModel.loadContacts(context.contentResolver)
        }
    }


    Scaffold (
        floatingActionButton = {
            FloatingActionButton(onClick = {
                val intent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
                pickContactLauncher.launch(intent)
            },
                containerColor = Color(0xFF881B1B)) {
                Image(
                    painter = painterResource(id = R.drawable.baseline_save_24),
                    contentDescription = "Bandera de flag",
                    modifier = Modifier.size(24.dp),
                    colorFilter = ColorFilter.tint(Color.White) // Cambia el color aquí
                )
            }
        },
    ) {


        ContactList(
            contacts = contacts,
            context = context,
            dbHelper = dbHelper,
            onRefresh = {
                // Aquí actualizas tus contactos
                contacts.clear()
                contacts.addAll(dbHelper.getAllContacts()) // ejemplo
            }
        )


        if (showDialog) {
            ColorSelectionDialog(
                dbHelper = dbHelper,
                number = contactNumber,
                contact = contactName,
                onDismiss = { showDialog = false },
                onUpdate = { phone, newColor ->
                    val index = contacts.indexOfFirst { it.phoneNumber == phone }
                    if (index != -1) {
                        contacts[index] = contacts[index].copy(buttonColor = newColor)
                    }

                    contacts.clear()
                    contacts.addAll(dbHelper.getAllContacts())
                }
            )
        }

    }
}

@Composable
fun ContactList(
    contacts: MutableList<Contact>,
    context: Context,
    dbHelper: UserDatabaseHelper,
    onRefresh: () -> Unit // función que se ejecuta al hacer swipe
) {
    var isRefreshing by remember { mutableStateOf(false) }

    SwipeRefresh(
        state = rememberSwipeRefreshState(isRefreshing),
        onRefresh = {
            isRefreshing = true
            onRefresh()
            isRefreshing = false
        }
    ) {
        Box(modifier = Modifier.background(Color.White)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(contacts) { contact ->
                    ContactItem(contact, dbHelper, onDelete = { phone ->
                        contacts.removeAll { it.phoneNumber == phone }
                        Toast.makeText(context, "Contacto eliminado", Toast.LENGTH_SHORT).show()
                    })
                }
            }
        }
    }
}

@Composable
fun ColorSelectionDialog(
    dbHelper: UserDatabaseHelper,
    number: String,
    contact: String,
    onDismiss: () -> Unit,
    onUpdate: (String, String) -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { /* No necesitamos botón de confirmación */ },
        title = { Text("Selecciona una opción", color = Color.Black) },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val colors = listOf("red", "green", "blue", "yellow")
                val images = listOf(
                    R.drawable.security_red,
                    R.drawable.security_green,
                    R.drawable.security_blue,
                    R.drawable.security_yellow
                )

                colors.zip(images).forEach { (color, imageRes) ->
                    IconButton(onClick = {
                        if (!dbHelper.customNumberExists(number, color)) {
                            val success = dbHelper.insertUser(contact, number, color)
                            if (success) {
                                // Recargar la lista de contactos

                                Toast.makeText(
                                    context,
                                    "Usuario guardado correctamente",
                                    Toast.LENGTH_SHORT
                                ).show()

                            } else {
                                Toast.makeText(context, "Error al guardar", Toast.LENGTH_SHORT)
                                    .show()
                            }
                        }else{

                            Toast.makeText(context, "Error al guardar, *Numero existente*", Toast.LENGTH_SHORT).show()
                        }
                        onDismiss()
                    }) {
                        Image(
                            painter = painterResource(id = imageRes),
                            contentDescription = "Color $color"
                        )
                    }
                }
            }
        },
        containerColor = Color.White
    )
}

@Composable
fun ContactItem(contact: Contact, dbHelper: UserDatabaseHelper, onDelete: (String) -> Unit) {
    val contactColor = getColorFromString(contact.buttonColor)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = "Usuario",
            tint = contactColor,
            modifier = Modifier.size(40.dp)
        )

        Column(modifier = Modifier.padding(start = 8.dp)) {
            Text(text = contact.name, style = MaterialTheme.typography.bodyLarge, color = Color.Black)
            Text(text = contact.phoneNumber, style = MaterialTheme.typography.bodyMedium, color = Color.Black)
        }

        Spacer(modifier = Modifier.weight(1f))

        DeleteButton {
            val success = dbHelper.deleteContactByPhone(contact.phoneNumber, contact.buttonColor)
            if (success) {
                onDelete(contact.phoneNumber) // Notifica a la lista para actualizar LazyColumn
            }
        }
    }
}


@Composable
fun DeleteButton(onClick: () -> Unit) {
    TextButton(onClick = { onClick() }) {
        Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = "Crear nota",
            tint = Color.Black // 👈 Forzar color negro
        )
    }
}

fun getColorFromString(colorName: String): Color {
    return when (colorName.lowercase()) {
        "red" -> Color.Red
        "green" -> Color.Green
        "blue" -> Color.Blue
        "yellow" -> Color.Yellow
        else -> Color.Gray // Color por defecto si no coincide
    }
}


@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun SimpleComposablePreview() {
    ContactScreen()
}