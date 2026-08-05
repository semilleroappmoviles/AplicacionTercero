package com.example.aplicacioncitas.Screens

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp



@SuppressLint("SuspiciousIndentation")
@Preview(showBackground = true)
@Composable
fun PantallaPerfil()
{
    var nombre by remember { mutableStateOf("") }
    var cedula by remember { mutableStateOf("") }
    var Direccion by remember { mutableStateOf("") }
    var Telefono by remember { mutableStateOf("") }
    val contexto = LocalContext.current
  /*  Box(
        modifier = Modifier.fillMaxSize() // Hace que el Box ocupe toda la pantalla
    ) {
        // 1. La Imagen de Fondo
        Image(
            painter = painterResource(id = R.drawable.tu_imagen_de_fondo), // Cambia por el nombre de tu foto en res/drawable
            contentDescription = "Fondo de pantalla",
            modifier = Modifier.fillMaxSize(),
            // CRUCIAL: Modifica la escala para que estire y cubra toda la pantalla sin deformarse
            contentScale = ContentScale.Crop
        )*/
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
            Text("Mi Perfil", style = MaterialTheme.typography.headlineLarge)

            TextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = cedula,
                onValueChange = { cedula = it },
                label = { Text("cedula") },
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = Telefono,
                onValueChange = { Telefono = it },
                label = { Text("Telefono") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    Toast.makeText(contexto, "$nombre $cedula $Telefono", Toast.LENGTH_LONG)
                        .show()
                },
            ) {
                Text("Click")
            }

       }
  //  }



}