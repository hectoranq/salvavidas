package com.salvavidas.app.modulehelp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salvavidas.app.R

@Composable
fun TermAndConditionsPage() {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(10.dp)
                .background(Color.White)
        ) {
            Text(
                text = context.getString(R.string.terms), // Asegúrate de tener "terms" en strings.xml
                fontSize = 20.sp,
                color = Color.Black
            )
        }
    }
}