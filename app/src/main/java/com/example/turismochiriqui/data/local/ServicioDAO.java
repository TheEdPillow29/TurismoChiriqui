package com.example.turismochiriqui.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.turismochiriqui.data.model.Servicio;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ServicioDAO {

    private DBHelper dbHelper;

    public ServicioDAO(Context context) {
        this.dbHelper = new DBHelper(context);
    }

    // =================================================================
    // 1. CREAR O REEMPLAZAR SERVICIO / TOUR (UPSERT BASE)
    // =================================================================
    public long insertarServicio(Servicio s) {
        if (s.getId() == null || s.getId().isEmpty()) {
            s.setId(UUID.randomUUID().toString());
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues valores = mapearServicio(s);

        // Usamos CONFLICT_REPLACE para que actúe correctamente como upsert
        return db.insertWithOnConflict("servicios", null, valores, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // =================================================================
    // 2. OBTENER CATÁLOGO COMPLETO
    // =================================================================
    public List<Servicio> obtenerTodosLosServicios() {
        List<Servicio> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT id, nombre, descripcion, categoria, duracion_horas, precio, cupo_maximo " +
                "FROM servicios ORDER BY nombre";

        try (Cursor cursor = db.rawQuery(query, null)) {
            while (cursor.moveToNext()) {
                Servicio s = new Servicio(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4),
                        cursor.getDouble(5),
                        cursor.getInt(6)
                );
                lista.add(s);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    // =================================================================
    // 3. OBTENER SERVICIOS POR CATEGORÍA (Ej. Filtrar solo "Montaña")
    // =================================================================
    public List<Servicio> obtenerServiciosPorCategoria(String categoria) {
        List<Servicio> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT id, nombre, descripcion, categoria, duracion_horas, precio, cupo_maximo " +
                "FROM servicios WHERE categoria = ? ORDER BY nombre";

        try (Cursor cursor = db.rawQuery(query, new String[]{categoria})) {
            while (cursor.moveToNext()) {
                Servicio s = new Servicio(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4),
                        cursor.getDouble(5),
                        cursor.getInt(6)
                );
                lista.add(s);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    // =================================================================
    // 4. OBTENER DETALLE DE UN SERVICIO
    // =================================================================
    public Servicio obtenerServicioPorId(String id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Servicio servicio = null;

        String query = "SELECT id, nombre, descripcion, categoria, duracion_horas, precio, cupo_maximo " +
                "FROM servicios WHERE id = ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{id})) {
            if (cursor.moveToFirst()) {
                servicio = new Servicio(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4),
                        cursor.getDouble(5),
                        cursor.getInt(6)
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return servicio;
    }

    // =================================================================
    // 5. ACTUALIZAR SERVICIO
    // =================================================================
    public int actualizarServicio(Servicio s) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues valores = mapearServicio(s);

        return db.update("servicios", valores, "id = ?", new String[]{s.getId()});
    }

    // =================================================================
    // 6. ELIMINAR SERVICIO
    // =================================================================
    public int eliminarServicio(String id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("servicios", "id = ?", new String[]{id});
    }

    // =================================================================
    // 7. UPSERT SERVICIO (Método directo para el traductor/sincronización)
    // =================================================================
    public long upsertServicio(Servicio s) {
        return insertarServicio(s);
    }

    // =================================================================
    // MÉTODO AUXILIAR
    // =================================================================
    private ContentValues mapearServicio(Servicio s) {
        ContentValues valores = new ContentValues();
        valores.put("id", s.getId());
        valores.put("nombre", s.getNombre());
        valores.put("descripcion", s.getDescripcion());
        valores.put("categoria", s.getCategoria());
        valores.put("duracion_horas", s.getDuracionHoras());
        valores.put("precio", s.getPrecio());
        valores.put("cupo_maximo", s.getCupoMaximo());
        return valores;
    }
}