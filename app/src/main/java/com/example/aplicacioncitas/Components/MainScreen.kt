package com.example.aplicacioncitas.Components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

open class MainScreen(val route: String,
                      val title: String,
                      val icon: ImageVector) {

    object Home   : MainScreen("home", "Inicio", Icons.Default.Home)
    object Perfil : MainScreen("profile", "Perfil", Icons.Default.Person)
    object Compartir : MainScreen("compartir", "Compartir", Icons.Default.FavoriteBorder)
    object Reportar : MainScreen("reportar", "Reportar Problema", Icons.Default.Add)
}