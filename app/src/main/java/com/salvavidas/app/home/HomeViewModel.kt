package com.salvavidas.app.home
import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.SmsManager
import android.util.Log
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat

class HomeViewModel {

    private var requestPermissionLauncher: ActivityResultLauncher<String>? = null



    fun requestSmsPermission() {
        requestPermissionLauncher?.launch(Manifest.permission.SEND_SMS)
            ?: Log.e("SmsViewModel", "ActivityResultLauncher no inicializado")
    }

    fun sendSms(phoneNumber: String, message: String, context: Context,  sendDirect: Boolean = false): Boolean {
        try {
            if (sendDirect) {
                val smsManager = SmsManager.getDefault()
                smsManager.sendTextMessage(phoneNumber, null, message, null, null)
                Log.d("SmsViewModel", "SMS enviado correctamente")

            } else {
                // Abrir app de SMS con contenido precargado
                val uri = Uri.parse("smsto:" + phoneNumber)
                val intent = Intent(Intent.ACTION_SENDTO, uri)
                intent.putExtra("sms_body", message)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                ContextCompat.startActivity(context, intent, null)
            }
            return true
        } catch (e: Exception) {
            Log.e("SmsViewModel", "Error al enviar SMS: ${e.message}")
            return  false
        }
    }

    fun sendSMSContext(phoneNumber: String, message: String, context: Context) {

        val sentPI: PendingIntent = PendingIntent.getBroadcast(context, 0, Intent("SMS_SENT"),
            PendingIntent.FLAG_IMMUTABLE)
        SmsManager.getDefault().sendTextMessage(phoneNumber, null, message, sentPI, null)
    }
}