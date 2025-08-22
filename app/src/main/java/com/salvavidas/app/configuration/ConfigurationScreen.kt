package com.salvavidas.app.configuration

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.telephony.TelephonyManager
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.salvavidas.app.R
import com.salvavidas.app.home.PreferencesManager
import com.salvavidas.app.ui.theme.comfortaaFamily
import java.util.Locale

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun ConfigurationScreen(){
    var refreshTrigger by remember { mutableStateOf(0) } // Estado para forzar la recomposición

    val context = LocalContext.current
    var preferencesManager = PreferencesManager.getInstance(context)

    val messageSaved = preferencesManager.getMessage()
    var message = rememberSaveable { mutableStateOf("") }
    if (messageSaved != null){
        message = rememberSaveable { mutableStateOf(messageSaved) }
    }

    var showPopup by remember { mutableStateOf(false) }
    val countries by remember {
        mutableStateOf(parseJson(loadJsonFromAssets(context, "country.json")))
    }
    val savedDialCode = preferencesManager.getCodePais() // ejemplo: "+591"

    var selectedCountry by remember {
        mutableStateOf(
            countries.firstOrNull { it.dial_code == savedDialCode }
        )
    }
    var checked by remember {
        mutableStateOf(preferencesManager.getSendWathssap())
    }

    val celular = remember { mutableStateOf(preferencesManager.getNumberCel() ?: "") }

    Scaffold (
        floatingActionButton = {
            FloatingActionButton(onClick = {
                preferencesManager = PreferencesManager(context)
                preferencesManager.saveMessage(message.value)
                preferencesManager.saveNumberCel(celular.value)
                preferencesManager.saveCodePais(selectedCountry?.dial_code ?: "")
                preferencesManager.saveSendWathssap(checked)

                Toast.makeText(context, context.getString(R.string.saved), Toast.LENGTH_SHORT).show()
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
        Column ( modifier = Modifier
            .fillMaxSize()
            .padding(5.dp)
            .background(Color.White)
        ) {
            Row (modifier = Modifier.padding(10.dp, 2.dp)) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Crear nota",

                    )
                Text(context.getString(R.string.settings), fontSize = 18.sp,
                    fontFamily = comfortaaFamily,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold)
            }
            Row( modifier = Modifier.padding(10.dp, 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.baseline_flag_24),
                    contentDescription = "Bandera de flag",
                    modifier = Modifier.size(24.dp),
                    colorFilter = ColorFilter.tint(Color(0xFF1976D2)) // Cambia el color aquí
                )
                Text(context.getString(R.string.country), fontSize = 18.sp,
                    fontFamily = comfortaaFamily,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = { showPopup = true },
                    modifier = Modifier

                        .height(35.dp),
                    shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Row {
                        Image(
                            painter = painterResource(id = getFlagResource(selectedCountry?.code ?: "")),
                            contentDescription = "Bandera de ${selectedCountry?.name}",
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = selectedCountry?.name ?: "Bolivia",
                            fontSize = 14.sp,
                            modifier = Modifier.height(20.dp),
                            color = Color.Black
                        )

                        Icon(
                            imageVector = Icons.Outlined.ArrowDropDown,
                            contentDescription = "Abrir menú",
                            tint = Color.Gray
                        )
                    }
                }


            }

            Row( modifier = Modifier.padding(10.dp, 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.baseline_language_24),
                    contentDescription = "Bandera de flag",
                    modifier = Modifier.size(24.dp),
                    colorFilter = ColorFilter.tint(Color(0xFFEF6C00)) // Cambia el color aquí
                )
                Text(context.getString(R.string.settings_language), fontSize = 18.sp,
                    fontFamily = comfortaaFamily,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                LanguageDropdownMenu(context)
            }

            Row( modifier = Modifier.padding(10.dp, 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.whatsapp),
                    contentDescription = "Bandera de flag",
                    modifier = Modifier.size(24.dp),
                    colorFilter = ColorFilter.tint(Color.Green) // Cambia el color aquí
                )
                Text(context.getString(R.string.whatsapp), fontSize = 18.sp,
                    fontFamily = comfortaaFamily,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                SwitchMinimal(
                    checked = checked,
                    onCheckedChange = { newValue -> checked = newValue }
                )
            }

            Row( modifier = Modifier.padding(10.dp, 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "Crear nota",
                    tint = Color.Black
                )
                Text(context.getString(R.string.custom_number), fontSize = 18.sp,
                    fontFamily = comfortaaFamily,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))

            }

            SimpleOutlinedTextField(textState = celular)
            Row( modifier = Modifier.padding(10.dp, 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Crear nota",
                    tint = Color.Black
                )
                Text(context.getString(R.string.message_strategy), fontSize = 18.sp,
                    fontFamily = comfortaaFamily,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))

            }
            Textarea(textState = message, context)
            if (showPopup) {
                CountrySearchPopup(
                    countries = countries,
                    onDismiss = { showPopup = false },
                    onCountrySelected = { selectedCountry = it }
                )
            }
        }
    }

}

@Composable
fun CountrySearchPopup(
    countries: List<Country>,
    onDismiss: () -> Unit,
    onCountrySelected: (Country) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val isDark = isSystemInDarkTheme()
    val filteredCountries = remember(searchQuery) {
        countries.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.code.contains(searchQuery, ignoreCase = true) ||
                    it.dial_code.contains(searchQuery, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buscar País") },
        text = {
            Column {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Escribe un país...") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .height(250.dp) // Altura de la lista
                        .fillMaxWidth()
                ) {
                    items(filteredCountries) { country ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCountrySelected(country)
                                    onDismiss() // Cierra el popup al seleccionar
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Image(
                                painter = painterResource(id = getFlagResource(country?.code ?: "")),
                                contentDescription = "Bandera de ${country?.name}",
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = country?.name ?: "Bolivia",
                                fontSize = 14.sp,
                                modifier = Modifier.height(20.dp),
                                color = if (isDark) Color.White else Color.Black
                            )


                        }
                        Divider()
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}


@Composable
fun Textarea(textState: MutableState<String>, context: Context) {
    val maxCharacters = 100 // Límite de caracteres
    Log.i("textarea", textState.value)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
            .background(Color.White)
    ) {
        TextField(
            value = textState.value,
            onValueChange = {
                if (it.length <= maxCharacters) {
                    textState.value = it
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .border(BorderStroke(1.dp, Color.Transparent)) // Sin borde
                .drawBehind {
                    drawLine(
                        color = Color.Black,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 2.dp.toPx()
                    )
                },
            singleLine = false,
            maxLines = 5
        )

        // Contador de caracteres
        Text(
            text = "${textState.value.length} / $maxCharacters",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.End)
        )
    }
}

@Composable
fun SimpleOutlinedTextField(textState: MutableState<String>) {
    OutlinedTextField(
        modifier = Modifier.padding(10.dp),
        value = textState.value,
        onValueChange = { textState.value = it },
        label = { Text("6000001") },
        keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number)
    )

}

@Composable
fun SwitchMinimal(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange
    )
}

@Composable
fun CountryPicker() {
    val countries = listOf(
        "Español", "English"
    )

    var expanded by remember { mutableStateOf(false) }
    var selectedCountry by remember { mutableStateOf(countries[0]) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            countries.forEach { country ->
                DropdownMenuItem(
                    text = { Text(text = country) },
                    onClick = {
                        selectedCountry = country
                        expanded = false
                    }
                )
            }
        }
    }
}


@Composable
fun LanguageDropdownMenu(context: Context) {

    var refreshTrigger by remember { mutableStateOf(0) } // Estado para forzar la recomposición
    var expanded by remember { mutableStateOf(false) }
    val preferencesManager = PreferencesManager(context)
    //val savedMessage = preferencesManager.getMessage() ?: "Mensaje por defecto"
    var selectedLanguage by remember { mutableStateOf( preferencesManager.getLanguage() ?: "Español") }
    val languages = listOf(
        "Español", "English", "Arabic", "Chinese", "Dutch", "French",
        "German", "Greek", "Hindi", "Italian", "Japanese", "Kanuri",
        "Polish", "Portuguese", "Russian", "Turkish", "Ukrainian"
    )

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
    Box(
        modifier = Modifier

            .width(150.dp)
    ) {
        Button(
            onClick = { expanded = !expanded },
            modifier = Modifier
                .fillMaxWidth()
                .height(35.dp),
            shape = RoundedCornerShape(5.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
        ) {
            Row {

                Text(
                    text = selectedLanguage,
                    fontSize = 14.sp,
                    modifier = Modifier.height(20.dp),
                    color = Color.Black
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Outlined.ArrowDropDown,
                    contentDescription = "Abrir menú",
                    tint = Color.Gray
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(Color.White)
                .width(200.dp)
        ) {
            languages.forEach { language ->
                DropdownMenuItem(
                    onClick = {
                        selectedLanguage = language
                        preferencesManager.saveLanguage(selectedLanguage)
                        expanded = false
                        val localeCode = localeMap[language] ?: "es"
                        setAppLocale(context, localeCode)
                        refreshTrigger++ // Cambiar el estado para forzar recomposición
                    },
                    text = { Text(text = language, fontSize = 14.sp, color = Color.Black ) }
                )
            }
        }
    }
}

// Función para cambiar el idioma de la aplicación
fun setAppLocale(context: Context, language: String) {
    val locale = Locale(language)
    Locale.setDefault(locale)
    val config = Configuration(context.resources.configuration)
    config.setLocale(locale)
    context.resources.updateConfiguration(config, context.resources.displayMetrics)
}

@Composable
fun CountryDropdownMenu(countries: List<Country>, context: Context) {

    var preferencesManager: PreferencesManager
    var expanded by remember { mutableStateOf(false) }
    val region = getSimRegion(context)
    var selectedLanguage by remember {
        mutableStateOf(countries.firstOrNull { it.code == region } ?: countries[0])
    }
    preferencesManager = PreferencesManager(context)
    preferencesManager.saveCodePais(selectedLanguage.dial_code)
    Box(
        modifier = Modifier
            .padding(16.dp)
            .width(150.dp)
    ) {
        Button(
            onClick = { expanded = !expanded },
            modifier = Modifier
                .fillMaxWidth()
                .height(35.dp),
            shape = RoundedCornerShape(5.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
        ) {
            Row {
                Image(
                    painter = painterResource(id = getFlagResource(selectedLanguage.code)),
                    contentDescription = "Bandera de ${selectedLanguage.name}",
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = selectedLanguage.name,
                    fontSize = 14.sp,
                    modifier = Modifier.height(20.dp),
                    color = Color.Black
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Outlined.ArrowDropDown,
                    contentDescription = "Abrir menú",
                    tint = Color.Gray
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(Color.White)
                .width(200.dp)
        ) {
            countries.forEach { language ->
                DropdownMenuItem(
                    onClick = {
                        selectedLanguage = language
                        expanded = false
                    },
                    text = { Text(text = language.name, fontSize = 14.sp) }
                )
            }
        }
    }
}

fun getFlagResource(code: String): Int {
    return when (code) {
        "AF" -> R.drawable.af
        "AX" -> R.drawable.ax
        "AL" -> R.drawable.al
        "DZ" -> R.drawable.dz
        "AD" -> R.drawable.ad
        "AO" -> R.drawable.ao
        "AI" -> R.drawable.ai
        "AQ" -> R.drawable.aq
        "AG" -> R.drawable.ag
        "AR" -> R.drawable.ar
        "AM" -> R.drawable.am
        "AW" -> R.drawable.aw
        "AU" -> R.drawable.au
        "AT" -> R.drawable.at
        "AZ" -> R.drawable.az
        "BS" -> R.drawable.bs
        "BH" -> R.drawable.bh
        "BD" -> R.drawable.bd
        "BB" -> R.drawable.bb
        "BY" -> R.drawable.by
        "BE" -> R.drawable.be
        "BZ" -> R.drawable.bz
        "BJ" -> R.drawable.bj
        "BM" -> R.drawable.bm
        "BT" -> R.drawable.bt
        "BO" -> R.drawable.bo
        "BA" -> R.drawable.ba
        "BW" -> R.drawable.bw
        "BV" -> R.drawable.bv
        "BR" -> R.drawable.br
        "IO" -> R.drawable.io
        "BN" -> R.drawable.bn
        "BG" -> R.drawable.bg
        "BF" -> R.drawable.bf
        "BI" -> R.drawable.bi
        "KH" -> R.drawable.kh
        "CM" -> R.drawable.cm
        "CA" -> R.drawable.ca
        "CV" -> R.drawable.cv
        "KY" -> R.drawable.ky
        "CF" -> R.drawable.cf
        "TD" -> R.drawable.td
        "CL" -> R.drawable.cl
        "CN" -> R.drawable.cn
        "CX" -> R.drawable.cx
        "CC" -> R.drawable.cc
        "CO" -> R.drawable.co
        "KM" -> R.drawable.km
        "CG" -> R.drawable.cg
        "CD" -> R.drawable.cd
        "CK" -> R.drawable.ck
        "CR" -> R.drawable.cr
        "CI" -> R.drawable.ci
        "HR" -> R.drawable.hr
        "CU" -> R.drawable.cu
        "CY" -> R.drawable.cy
        "CZ" -> R.drawable.cz
        "DK" -> R.drawable.dk
        "DJ" -> R.drawable.dj
        "DM" -> R.drawable.dm
        "EC" -> R.drawable.ec
        "EG" -> R.drawable.eg
        "SV" -> R.drawable.sv
        "GQ" -> R.drawable.gq
        "ER" -> R.drawable.er
        "EE" -> R.drawable.ee
        "ET" -> R.drawable.et
        "FK" -> R.drawable.fk
        "FO" -> R.drawable.fo
        "FJ" -> R.drawable.fj
        "FI" -> R.drawable.fi
        "FR" -> R.drawable.fr
        "GF" -> R.drawable.gf
        "PF" -> R.drawable.pf
        "TF" -> R.drawable.tf
        "GA" -> R.drawable.ga
        "GM" -> R.drawable.gm
        "GE" -> R.drawable.ge
        "DE" -> R.drawable.de
        "GH" -> R.drawable.gh
        "GI" -> R.drawable.gi
        "GR" -> R.drawable.gr
        "GL" -> R.drawable.gl
        "GD" -> R.drawable.gd
        "GP" -> R.drawable.gp
        "GU" -> R.drawable.gu
        "GT" -> R.drawable.gt
        "GG" -> R.drawable.gg
        "GN" -> R.drawable.gn
        "GW" -> R.drawable.gw
        "GY" -> R.drawable.gy
        "HT" -> R.drawable.ht
        "HM" -> R.drawable.hm
        "VA" -> R.drawable.va
        "HN" -> R.drawable.hn
        "HK" -> R.drawable.hk
        "HU" -> R.drawable.hu
        "ID" -> R.drawable.id
        "IR" -> R.drawable.ir
        "IQ" -> R.drawable.iq
        "IE" -> R.drawable.ie
        "IM" -> R.drawable.im
        "IL" -> R.drawable.il
        "IT" -> R.drawable.it
        "JM" -> R.drawable.jm
        "JP" -> R.drawable.jp
        "JE" -> R.drawable.je
        "JO" -> R.drawable.jo
        "KZ" -> R.drawable.kz
        "KE" -> R.drawable.ke
        "KI" -> R.drawable.ki
        "KP" -> R.drawable.kp
        "KR" -> R.drawable.kr
        "XK" -> R.drawable.xk
        "KW" -> R.drawable.kw
        "KG" -> R.drawable.kg
        "LA" -> R.drawable.la
        "LV" -> R.drawable.lv
        "LB" -> R.drawable.lb
        "LS" -> R.drawable.ls
        "LR" -> R.drawable.lr
        "LY" -> R.drawable.ly
        "LI" -> R.drawable.li
        "LT" -> R.drawable.lt
        "LU" -> R.drawable.lu
        "MO" -> R.drawable.mo
        "MK" -> R.drawable.mk
        "MG" -> R.drawable.mg
        "MW" -> R.drawable.mw
        "MY" -> R.drawable.my
        "MV" -> R.drawable.mv
        "ML" -> R.drawable.ml
        "MT" -> R.drawable.mt
        "MH" -> R.drawable.mh
        "MQ" -> R.drawable.mq
        "MR" -> R.drawable.mr
        "MU" -> R.drawable.mu
        "YT" -> R.drawable.yt
        "MX" -> R.drawable.mx
        "FM" -> R.drawable.fm
        "MD" -> R.drawable.md
        "MC" -> R.drawable.mc
        "MN" -> R.drawable.mn
        "ME" -> R.drawable.me
        "MS" -> R.drawable.ms
        "MA" -> R.drawable.ma
        "MZ" -> R.drawable.mz
        "MM" -> R.drawable.mm
        "NA" -> R.drawable.na
        "NR" -> R.drawable.nr
        "NP" -> R.drawable.np
        "NL" -> R.drawable.nl
        "NC" -> R.drawable.nc
        "NZ" -> R.drawable.nz
        "NI" -> R.drawable.ni
        "NE" -> R.drawable.ne
        "NG" -> R.drawable.ng
        "NU" -> R.drawable.nu
        "NF" -> R.drawable.nf
        "MP" -> R.drawable.mp
        "NO" -> R.drawable.no
        "OM" -> R.drawable.om
        "PK" -> R.drawable.pk
        "PW" -> R.drawable.pw
        "PS" -> R.drawable.ps
        "PA" -> R.drawable.pa
        "PG" -> R.drawable.pg
        "PY" -> R.drawable.py
        "PE" -> R.drawable.pe
        "PH" -> R.drawable.ph
        "PN" -> R.drawable.pn
        "PL" -> R.drawable.pl
        "PT" -> R.drawable.pt
        "PR" -> R.drawable.pr
        "QA" -> R.drawable.qa
        "RO" -> R.drawable.ro
        "RU" -> R.drawable.ru
        "RW" -> R.drawable.rw
        "RE" -> R.drawable.re
        "BL" -> R.drawable.bl
        "SH" -> R.drawable.sh
        "KN" -> R.drawable.kn
        "LC" -> R.drawable.lc
        "MF" -> R.drawable.mf
        "PM" -> R.drawable.pm
        "VC" -> R.drawable.vc
        "WS" -> R.drawable.ws
        "SM" -> R.drawable.sm
        "ST" -> R.drawable.st
        "SA" -> R.drawable.sa
        "SN" -> R.drawable.sn
        "RS" -> R.drawable.rs
        "SC" -> R.drawable.sc
        "SL" -> R.drawable.sl
        "SG" -> R.drawable.sg
        "SK" -> R.drawable.sk
        "SI" -> R.drawable.si
        "SB" -> R.drawable.sb
        "SO" -> R.drawable.so
        "ZA" -> R.drawable.za
        "SS" -> R.drawable.ss
        "GS" -> R.drawable.gs
        "ES" -> R.drawable.es
        "LK" -> R.drawable.lk
        "SD" -> R.drawable.sd
        "SR" -> R.drawable.sr
        "SJ" -> R.drawable.sj
        "SZ" -> R.drawable.sz
        "SE" -> R.drawable.se
        "CH" -> R.drawable.ch
        "SY" -> R.drawable.sy
        "TW" -> R.drawable.tw
        "TJ" -> R.drawable.tj
        "TZ" -> R.drawable.tz
        "TH" -> R.drawable.th
        "TL" -> R.drawable.tl
        "TG" -> R.drawable.tg
        "TK" -> R.drawable.tk
        "TO" -> R.drawable.to
        "TT" -> R.drawable.tt
        "TN" -> R.drawable.tn
        "TR" -> R.drawable.tr
        "TM" -> R.drawable.tm
        "TC" -> R.drawable.tc
        "TV" -> R.drawable.tv
        "UG" -> R.drawable.ug
        "UA" -> R.drawable.ua
        "AE" -> R.drawable.ae
        "GB" -> R.drawable.gb
        "US" -> R.drawable.us
        "UY" -> R.drawable.uy
        "UZ" -> R.drawable.uz
        "VU" -> R.drawable.vu
        "VE" -> R.drawable.ve
        "VN" -> R.drawable.vn
        "VG" -> R.drawable.vg
        "VI" -> R.drawable.vi
        "WF" -> R.drawable.wf
        "YE" -> R.drawable.ye
        "ZM" -> R.drawable.zm
        "ZW" -> R.drawable.zw
        else -> R.drawable.bo // Recurso por defecto si no hay coincidencia
    }
}

fun getSimRegion(context: Context): String {
    val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    return telephonyManager.simCountryIso.uppercase() // Ejemplo: "ES", "BR"
}

fun loadJsonFromAssets(context: Context, fileName: String): String {
    return context.assets.open(fileName).bufferedReader().use { it.readText() }
}

fun parseJson(json: String): List<Country> {
    val gson = Gson()
    val listType = object : TypeToken<List<Country>>() {}.type
    return gson.fromJson(json, listType)
}



@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun SimpleComposablePreview() {
    ConfigurationScreen()
}