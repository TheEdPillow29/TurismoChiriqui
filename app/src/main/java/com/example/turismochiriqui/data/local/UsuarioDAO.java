package com.example.turismochiriqui.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.turismochiriqui.data.model.Usuario;

public class UsuarioDAO {

    // Referencia al DBHelper para poder abrir y cerrar la base de datos
    private DBHelper dbHelper;

    // Constructor: Recibe el contexto de la aplicación y prepara el DBHelper
    public UsuarioDAO(Context context) {
        this.dbHelper = new DBHelper(context);
    }

    // =================================================================
    // 1. AUTENTICACIÓN (LOGIN)
    // =================================================================
    public Usuario buscarUsuarioPorCredenciales(String email, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Usuario usuario = null;

        // Consulta SQL
        String query = "SELECT id, email, password, rol_id FROM usuario WHERE email = ? AND password = ?";
        String[] parametros = {email, password};

        // El uso del try aquí asegura que el Cursor SIEMPRE se cierre, evitando memory leaks
        try (Cursor cursor = db.rawQuery(query, parametros)) {
            if (cursor.moveToFirst()) {
                usuario = new Usuario(
                        cursor.getString(0),   // id
                        cursor.getString(1),   // email
                        cursor.getString(2),   // password
                        cursor.getString(3)    // rol_id
                );
            }
        } catch (Exception e) {
            e.printStackTrace(); // Aquí idealmente usarías Log.e("UsuarioDAO", "Error en login", e);
        }
        // No cerramos 'db' aquí porque Android la mantiene en caché para otras consultas

        return usuario;
    }

    // =================================================================
    // 2. VALIDACIÓN (Para el registro)
    // =================================================================
    public boolean existeCorreo(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        boolean existe = false;

        String query = "SELECT id FROM usuario WHERE email = ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{email})) {
            existe = cursor.moveToFirst(); // Si devuelve true, es que encontró al menos un registro
        }

        return existe;
    }

    // =================================================================
    // 3. INSERCIÓN
    // =================================================================
    public long insertarUsuario(Usuario usuario) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("id", usuario.getId());
        valores.put("email", usuario.getEmail());
        valores.put("password", usuario.getPassword());
        valores.put("rol_id", usuario.getRolId());

        // insert devuelve el ID de la fila insertada, o -1 si hubo un error
        return db.insert("usuario", null, valores);
    }
    // =================================================================
    // 4. INSERCIÓN O ACTUALIZACIÓN (Para la sincronización con Firebase)
    // =================================================================
    public long insertarOActualizarUsuario(Usuario usuario) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("id", usuario.getId());
        valores.put("email", usuario.getEmail());
        valores.put("password", usuario.getPassword());
        valores.put("rol_id", usuario.getRolId());

        // CONFLICT_REPLACE actualiza el registro si el ID ya existe, o lo inserta si es nuevo
        return db.insertWithOnConflict("usuario", null, valores, SQLiteDatabase.CONFLICT_REPLACE);
    }
}
