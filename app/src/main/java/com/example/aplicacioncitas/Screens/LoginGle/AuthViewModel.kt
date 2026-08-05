
package com.example.aplicacioncitas.Screens.LoginGle
import android.content.Context
import kotlinx.coroutines.tasks.await
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacioncitas.Data.AuthState
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * El ViewModel es el cerebro de la autenticación. Se encarga de la lógica de negocio,
 * interactúa con las APIs de Google y Firebase, y expone un estado reactivo a Compose.
 */
class AuthViewModel : ViewModel() {

    // 1. Instanciamos el cliente de Firebase Authentication
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    // 2. MutableStateFlow interno: permite actualizar el estado de autenticación desde el ViewModel.
    // Inicia en 'Idle' (Estado de espera o inicial).
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)

    // 3. StateFlow público: expone el estado de forma "solo lectura" para que Compose lo observe
    // reactivamente pero no pueda modificarlo directamente desde fuera del ViewModel.
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        // Al crearse el ViewModel (cuando arranca la app), revisamos si hay una sesión activa en Firebase.
        val currentUser = auth.currentUser
        if (currentUser != null) {
            // Si el usuario ya estaba autenticado, actualizamos el estado inmediatamente a Success
            _authState.value = AuthState.Success(currentUser)
        }
    }

    /**
     * Inicia el flujo nativo de selección de cuentas de Google (Google One-Tap) en el dispositivo.
     */
    fun signInWithGoogle(context: Context) {
        // Ejecutamos la tarea dentro del scope del ViewModel (hilo secundario/corrutina)
        // para evitar bloquear la interfaz de usuario (UI Thread).
        viewModelScope.launch {
            // Pasamos el estado actual a 'Loading' para que la UI muestre una barra de progreso
            _authState.value = AuthState.Loading

            // Instanciamos el CredentialManager provisto por Android Jetpack
            val credentialManager = CredentialManager.create(context)

            // Configuramos las opciones de inicio de sesión con Google ID Token
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false) // false = muestra todas las cuentas del dispositivo; true = solo las que ya iniciaron sesión en la app antes
                // Reemplaza esta cadena con tu ID de Cliente Web real obtenido de la Consola de Firebase
                .setServerClientId("500204145749-oasf0iqrvg1v2ijhdgetdjiuvi7975lt.apps.googleusercontent.com")
                .setAutoSelectEnabled(true) // Activa el "un toque" (One-Tap) si solo hay una cuenta elegible
                .build()

            // Creamos la petición de credenciales adjuntando la configuración de Google
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            try {
                // Solicitamos de forma asíncrona (suspendida) las credenciales al sistema operativo Android.
                // Esto abrirá la hoja nativa en la parte inferior de la pantalla para elegir la cuenta de Google.
                val result = credentialManager.getCredential(context = context, request = request)
                val credential = result.credential

                // Validamos si el tipo de credencial recibida corresponde a un ID Token de Google
                if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    // Convertimos los datos crudos a un objeto de credencial de Google estructurado
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val idToken = googleIdTokenCredential.idToken

                    // Con el ID Token de Google en mano, procedemos a iniciar sesión en los servidores de Firebase
                    firebaseAuthWithGoogle(idToken)
                } else {
                    // Si por alguna razón el tipo de credencial no coincide
                    _authState.value = AuthState.Error("Tipo de credencial no soportado.")
                }
            } catch (e: GetCredentialException) {
                // Captura errores específicos del Credential Manager (ej. el usuario canceló el diálogo al pulsar fuera de él)
                _authState.value = AuthState.Error("Error de Google: ${e.message}")
            } catch (e: Exception) {
                // Captura cualquier otro fallo genérico e inesperado
                _authState.value = AuthState.Error("Error inesperado: ${e.localizedMessage}")
            }
        }
    }

    /**
     * Intercambia el ID Token de Google con el backend de Firebase Authentication.
     */
    private suspend fun firebaseAuthWithGoogle(idToken: String) {
        // Generamos la credencial de Firebase usando el Token de Google
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        try {
            // Intentamos iniciar sesión asíncronamente en Firebase
            val authResult = auth.signInWithCredential(credential).await()
            // Si la autenticación es exitosa, pasamos el estado a Success enviando los datos del usuario
            _authState.value = AuthState.Success(authResult.user)
        } catch (e: Exception) {
            // Si Firebase rechaza la credencial o hay problemas de red, pasamos a Error
            _authState.value = AuthState.Error("Fallo Firebase: ${e.localizedMessage}")
        }
    }

    /**
     * Cierra la sesión activa tanto en Firebase como en el Administrador de Credenciales del dispositivo.
     */
    fun signOut(context: Context) {
        viewModelScope.launch {
            // 1. Cerramos sesión de Firebase
            auth.signOut()

            // 2. Limpiamos el estado del CredentialManager para que Android olvide la cuenta "autoseleccionada"
            // y permita al usuario elegir una cuenta diferente la próxima vez que intente ingresar.
            val credentialManager = CredentialManager.create(context)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())

            // 3. Regresamos el estado reactivo a 'Idle' (Esto forzará a Compose a volver a pintar el login)
            _authState.value = AuthState.Idle
        }
    }
}