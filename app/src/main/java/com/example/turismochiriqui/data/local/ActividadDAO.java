package com.example.turismochiriqui.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.turismochiriqui.data.model.Actividad;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ActividadDAO {

    private DBHelper dbHelper;

    // 👇 AGREGA ESTAS TRES LÍNEAS 👇
    public ActividadDAO(Context context) {
        this.dbHelper = new DBHelper(context);
    }
    // 👆 HASTA AQUÍ 👆

    // =================================================================
    // 1. CREAR O REEMPLAZAR ACTIVIDAD (UPSERT BASE)
    // =================================================================
    public long insertarActividad(Actividad a) {
        if (a.getId() == null || a.getId().isEmpty()) {
            a.setId(UUID.randomUUID().toString());
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String proveedorId = a.getProveedorId();

        // 🛡️ SOLUCIÓN: BLINDAJE DE LLAVE FORÁNEA
        // Si la actividad llega con un proveedor_id, verificamos si ese proveedor ya existe.
        if (proveedorId != null && !proveedorId.trim().isEmpty()) {
            Cursor cursor = db.rawQuery("SELECT 1 FROM proveedores WHERE id = ?", new String[]{proveedorId});
            if (!cursor.moveToFirst()) {
                // Si el proveedor no existe, lo creamos temporalmente para evitar el "FOREIGN KEY constraint failed"
                ContentValues provValues = new ContentValues();
                provValues.put("id", proveedorId);
                provValues.put("nombre", "Proveedor temporal"); // Nombre por defecto
                provValues.put("estado", "activo");
                db.insertWithOnConflict("proveedores", null, provValues, SQLiteDatabase.CONFLICT_IGNORE);
            }
            cursor.close();
        }

        // Ahora sí, insertamos la actividad de forma segura
        ContentValues valores = new ContentValues();
        valores.put("id", a.getId());
        valores.put("nombre", a.getNombre());
        valores.put("tipo", a.getTipo());
        valores.put("proveedor_id", proveedorId);

        // Usamos CONFLICT_REPLACE para que actúe correctamente como upsert
        return db.insertWithOnConflict("actividades", null, valores, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // =================================================================
    // 2. OBTENER TODAS LAS ACTIVIDADES (Para listados generales)
    // =================================================================
    public List<Actividad> obtenerTodasLasActividades() {
        List<Actividad> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT id, nombre, tipo, proveedor_id FROM actividades ORDER BY nombre";

        try (Cursor cursor = db.rawQuery(query, null)) {
            while (cursor.moveToNext()) {
                Actividad a = new Actividad(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3)
                );
                lista.add(a);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    // =================================================================
    // 3. OBTENER ACTIVIDADES POR PROVEEDOR (Ej. Ver qué ofrece un proveedor específico)
    // =================================================================
    public List<Actividad> obtenerActividadesPorProveedor(String proveedorId) {
        List<Actividad> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT id, nombre, tipo, proveedor_id FROM actividades WHERE proveedor_id = ? ORDER BY nombre";

        try (Cursor cursor = db.rawQuery(query, new String[]{proveedorId})) {
            while (cursor.moveToNext()) {
                Actividad a = new Actividad(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3)
                );
                lista.add(a);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    // =================================================================
    // 4. OBTENER UNA ACTIVIDAD POR ID
    // =================================================================
    public Actividad obtenerActividadPorId(String id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Actividad actividad = null;

        String query = "SELECT id, nombre, tipo, proveedor_id FROM actividades WHERE id = ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{id})) {
            if (cursor.moveToFirst()) {
                actividad = new Actividad(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3)
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return actividad;
    }

    // =================================================================
    // 5. ACTUALIZAR ACTIVIDAD
    // =================================================================
    public int actualizarActividad(Actividad a) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("nombre", a.getNombre());
        valores.put("tipo", a.getTipo());
        valores.put("proveedor_id", a.getProveedorId());

        return db.update("actividades", valores, "id = ?", new String[]{a.getId()});
    }

    // =================================================================
    // 6. ELIMINAR ACTIVIDAD
    // =================================================================
    public int eliminarActividad(String id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("actividades", "id = ?", new String[]{id});
    }

    // =================================================================
    // 7. UPSERT ACTIVIDAD (Método directo para el traductor/sincronización)
    // =================================================================
    public long upsertActividad(Actividad a) {
        return insertarActividad(a);
    }
}