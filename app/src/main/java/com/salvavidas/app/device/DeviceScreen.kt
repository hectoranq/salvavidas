package com.salvavidas.app.device

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.compose.material3.ListItem // asegúrate de usar material3
import androidx.compose.ui.graphics.Color

@SuppressLint("MissingPermission")
@Composable
fun DeviceScreen(){
    val context = LocalContext.current

    val bluetoothAdapter: BluetoothAdapter? =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter

    val isBluetoothOn = remember { mutableStateOf(bluetoothAdapter?.isEnabled == true) }
    val pairedDevices = remember { mutableStateListOf<BluetoothDevice>() }

    LaunchedEffect(Unit) {
        if (bluetoothAdapter?.isEnabled == true) {
            val bonded = bluetoothAdapter.bondedDevices
            pairedDevices.clear()
            pairedDevices.addAll(bonded)
        }
    }

    if (!isBluetoothOn.value) {
        Column(
            modifier = Modifier.fillMaxSize()  .background(Color.White),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Bluetooth está apagado")
            Button(onClick = {
                context.startActivity(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            }) {
                Text("Encender Bluetooth")
            }
        }
    } else {

        LazyColumn(modifier = Modifier.padding(16.dp)  .background(Color.White)) {
            items(pairedDevices) { device ->
                ListItem(
                    headlineContent = {
                        Text(device.name ?: "Desconocido")
                    },
                    supportingContent = {
                        Text(device.address ?: "Sin dirección")
                    },
                    trailingContent = {
                        Button(onClick = {
                            Toast.makeText(context, "Intentar conectar a ${device.name}", Toast.LENGTH_SHORT).show()
                        }) {
                            Text("Conectar")
                        }
                    }
                )
                Divider()
            }

        }
    }
}