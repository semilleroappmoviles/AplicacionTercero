package com.example.aplicacioncitas.ViewModels

import android.content.Context
import android.graphics.Bitmap
import android.location.Location
import android.os.Build
import android.util.Base64
import androidx.lifecycle.ViewModel
import com.example.aplicacioncitas.Data.Reporte
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream

class ReporteViewModel : ViewModel() {

    private val database = FirebaseDatabase.getInstance().getReference("reportes")

    // Comprime la imagen a WebP y la convierte a Base64 (similar a un BLOB para RTDB)
    fun compressAndEncodeImage(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            @Suppress("DEPRECATION")
            Bitmap.CompressFormat.WEBP
        }
        
        // Comprimimos al 70% para que sea muy liviana
        bitmap.compress(format, 70, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    // Obtiene la ubicación actual por GPS
    suspend fun getCurrentLocation(context: Context): Location? {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        return try {
            // Intentamos obtener la última ubicación conocida o la actual con alta precisión
            val location = fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).await()
            location
        } catch (e: Exception) {
            null
        }
    }

    fun guardarReporte(reporte: Reporte, onResult: (Boolean) -> Unit) {
        val id = database.push().key ?: return
        val reporteConId = reporte.copy(id = id)
        database.child(id).setValue(reporteConId)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }
}
