package com.example.aplicacioncitas

import android.app.Application
import com.google.firebase.FirebaseApp

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Esto se ejecuta ANTES de que cualquier Activity o ViewModel exista
        FirebaseApp.initializeApp(this)
    }
}