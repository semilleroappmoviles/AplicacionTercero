package com.example.aplicacioncitas.Db
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.aplicacioncitas.Data.User

class UserDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ControlUsuarios.db"
        private const val DATABASE_VERSION = 2

        // Constantes de la Tabla
        const val TABLA_USER = "usuarios"
        const val CAMPO_ID = "id"
        const val CAMPO_USUARIO = "usuario"
        const val CAMPO_CONTRASENA = "contrasena"

        // Script SQL de creación
        private const val CREAR_TABLA_USER = "CREATE TABLE $TABLA_USER (" +
                "$CAMPO_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$CAMPO_USUARIO TEXT UNIQUE, " + // UNIQUE para evitar usuarios duplicados
                "$CAMPO_CONTRASENA TEXT)"

        // ==========================================
        // TABLA: PACIENTES (Nueva)
        // ==========================================
        const val TABLA_PACIENTES = "pacientes"
        const val CAMPO_CEDULA = "cedula"       // Se define como TEXT porque las cédulas pueden empezar con 0
        const val CAMPO_NOMBRE = "nombre"
        const val CAMPO_CORREO = "correo"
        private const val CREAR_TABLA_PACIENTES = "CREATE TABLE $TABLA_PACIENTES (" +
                "$CAMPO_CEDULA TEXT PRIMARY KEY, " + // Usamos la cédula como Llave Primaria (única)
                "$CAMPO_NOMBRE TEXT, " +
                "$CAMPO_CORREO TEXT UNIQUE)"        // UNIQUE para evitar co
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREAR_TABLA_USER)
        db.execSQL(CREAR_TABLA_PACIENTES)

    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA_USER")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_PACIENTES")
        onCreate(db)
    }

    // ==========================================
    // OPERACIÓN: INSERT (Registrar Usuario)
    // ==========================================
    fun registrarUsuario(user: User): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(CAMPO_USUARIO, user.usuario)
            put(CAMPO_CONTRASENA, user.contrasena)
        }

        val resultado = db.insert(TABLA_USER, null, values)
        //db.close() // Cierre de seguridad de la base de datos
        return resultado
    }

    // ==========================================
    // OPERACIÓN: READ / VALIDAR (Buscar si existe para el Login)
    // ==========================================
    fun validarUsuario(usuario: String, contrasena: String): Boolean {
        val db = this.readableDatabase
        var existe = false

        // Consulta parametrizada para evitar Inyección SQL
        val query = "SELECT * FROM $TABLA_USER WHERE $CAMPO_USUARIO = ? AND $CAMPO_CONTRASENA = ?"
        val cursor = db.rawQuery(query, arrayOf(usuario, contrasena))

        if (cursor.moveToFirst()) {
            existe = true
        }

        cursor.close() // Cierre de seguridad del cursor
       // db.close()
        return existe
    }
}