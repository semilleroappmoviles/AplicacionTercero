package com.example.aplicacioncitas.Data

data class Reporte(
    val id: String = "",
    val tipo: String = "",
    val referencia: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val fotoBase64: String = "", // El "blob" comprimido en WebP convertido a string
    val fecha: Long = System.currentTimeMillis()
)
