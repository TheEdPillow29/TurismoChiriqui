package com.example.turismochiriqui.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.turismochiriqui.data.model.Rol;

import java.util.ArrayList;
import java.util.List;

public class RolDAO {

    private DBHelper dbHelper;

    public RolDAO(Context context) {
        this.dbHelper = new DBHelper(context);
    }

    // =================================================================
    // 1. OBTENER UN ROL POR SU ID (Ej. para saber si es Admin o Cliente)
    // =================================================================
    public Rol obtenerRolPorId(String id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Rol rol = null;

        String query = "SELECT id, nombre FROM rol WHERE id = ?";

        // El try cierra el Cursor automáticamente para evitar fugas de memoria
        try (Cursor cursor = db.rawQuery(query, new String[]{id})) {
            if (cursor.moveToFirst()) {
                rol = new Rol(
                        cursor.getString(0), // id
                        cursor.getString(1)  // nombre
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return rol;
    }

    // =================================================================
    // 2. OBTENER TODOS LOS ROLES (Ej. para llenar un Spinner/Desplegable)
    // =================================================================
    public List<Rol> obtenerTodosLosRoles() {
        List<Rol> listaRoles = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT id, nombre FROM rol ORDER BY nombre";

        try (Cursor cursor = db.rawQuery(query, null)) {
            while (cursor.moveToNext()) {
                Rol rol = new Rol(
                        cursor.getString(0),
                        cursor.getString(1)
                );
                listaRoles.add(rol);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return listaRoles;
    }

    // =================================================================
    // 3. INSERTAR ROL (Opcional)
    // =================================================================
    // Nota: Como ya insertas los roles básicos en el DBHelper,
    // solo usarías esto si en el futuro quieres crear nuevos roles
    // dinámicamente desde la app (ej. "Guía", "Conductor").
    public long insertarRol(Rol rol) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("id", rol.getId());
        valores.put("nombre", rol.getNombre());

        // Retorna el ID de la fila insertada o -1 si falla
        return db.insert("rol", null, valores);
    }

    // =================================================================
    // 4. INSERCIÓN O ACTUALIZACIÓN (Para la sincronización con Firebase)
    // =================================================================
    public long insertarOActualizarRol(Rol rol) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("id", rol.getId());
        valores.put("nombre", rol.getNombre());

        // Actualiza el rol si ya existe el ID, o lo inserta si es nuevo
        return db.insertWithOnConflict("rol", null, valores, SQLiteDatabase.CONFLICT_REPLACE);
    }
}