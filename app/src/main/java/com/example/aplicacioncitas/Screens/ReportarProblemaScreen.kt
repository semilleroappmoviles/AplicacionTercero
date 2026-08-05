package com.example.aplicacioncitas.Screens

import android.Manifest
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplicacioncitas.Data.Reporte
import com.example.aplicacioncitas.ViewModels.ReporteViewModel
import kotlinx.coroutines.launch

@Composable
fun ReportarProblemaScreen(
    viewModel: ReporteViewModel = viewModel(),
    onFinished: () -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var tipoSeleccionado by remember { mutableStateOf("") }
    var fotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var referencia by remember { mutableStateOf("") }
    var ubicacionText by remember { mutableStateOf("Detectando ubicación...") }
    var latLng by remember { mutableStateOf(Pair(0.0, 0.0)) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Permisos
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            scope.launch {
                val loc = viewModel.getCurrentLocation(context)
                if (loc != null) {
                    latLng = Pair(loc.latitude, loc.longitude)
                    ubicacionText = "Ubicación detectada: ${loc.latitude}, ${loc.longitude}"
                } else {
                    ubicacionText = "No se pudo obtener la ubicación exacta."
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            fotoBitmap = bitmap
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Paso $step de 3",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        LinearProgressIndicator(
            progress = { step / 3f },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (step) {
            1 -> Paso1QueSucede { tipo ->
                tipoSeleccionado = tipo
                step = 2
                // Solicitar ubicación al pasar al paso 2
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
            2 -> Paso2DondeYFoto(
                fotoBitmap = fotoBitmap,
                onTomarFoto = { cameraLauncher.launch() },
                ubicacionText = ubicacionText,
                referencia = referencia,
                onReferenciaChange = { referencia = it },
                onNext = { step = 3 },
                onBack = { step = 1 }
            )
            3 -> Paso3ConfirmarYEnviar(
                tipo = tipoSeleccionado,
                referencia = referencia,
                fotoBitmap = fotoBitmap,
                onBack = { step = 2 },
                onConfirmar = {
                    val base64Image = fotoBitmap?.let { viewModel.compressAndEncodeImage(it) } ?: ""
                    val nuevoReporte = Reporte(
                        tipo = tipoSeleccionado,
                        referencia = referencia,
                        latitud = latLng.first,
                        longitud = latLng.second,
                        fotoBase64 = base64Image
                    )
                    viewModel.guardarReporte(nuevoReporte) { success ->
                        if (success) onFinished()
                    }
                }
            )
        }
    }
}

@Composable
fun Paso1QueSucede(onSeleccion: (String) -> Unit) {
    val opciones = listOf(
        "Bache / Calzada" to "🕳️",
        "Falta de Luz / Poste" to "💡",
        "Inseguridad" to "🚨",
        "Agua / Alcantarillado" to "💧"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "¿Qué sucede?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(24.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(opciones) { (titulo, icono) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clickable { onSeleccion(titulo) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = icono, fontSize = 48.sp)
                        Text(
                            text = titulo,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(8.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Paso2DondeYFoto(
    fotoBitmap: Bitmap?,
    onTomarFoto: () -> Unit,
    ubicacionText: String,
    referencia: String,
    onReferenciaChange: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "¿Dónde y Foto?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onTomarFoto,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "📸", fontSize = 32.sp)
                Text(text = "Tomar Foto")
            }
        }

        fotoBitmap?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Blue)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = ubicacionText, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = referencia,
            onValueChange = onReferenciaChange,
            label = { Text("Referencia (ej. Frente a la tienda)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.weight(1f))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Atrás")
            }
            Button(onClick = onNext, modifier = Modifier.weight(1f), enabled = fotoBitmap != null) {
                Text("Siguiente")
            }
        }
    }
}

@Composable
fun Paso3ConfirmarYEnviar(
    tipo: String,
    referencia: String,
    fotoBitmap: Bitmap?,
    onBack: () -> Unit,
    onConfirmar: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Confirmar y Enviar",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Resumen del Reporte", fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Tipo: $tipo", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(text = "Ref: $referencia", fontSize = 16.sp)
                Spacer(modifier = Modifier.height(16.dp))
                fotoBitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Atrás")
            }
            Button(
                onClick = onConfirmar,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Publicar Reporte", fontWeight = FontWeight.Bold)
            }
        }
    }
}
