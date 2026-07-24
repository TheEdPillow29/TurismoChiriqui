package com.example.turismochiriqui.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.turismochiriqui.data.model.ServicioActividad;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ServicioActividadDAO {

    private DBHelper dbHelper;

    public ServicioActividadDAO(Context context) {
        this.dbHelper = new DBHelper(context);
    }

    // =================================================================
    // 1. CREAR O REEMPLAZAR ACTIVIDAD EN EL ITINERARIO (UPSERT BASE)
    // =================================================================
    public long insertarServicioActividad(ServicioActividad sa) {
        if (sa.getId() == null || sa.getId().isEmpty()) {
            sa.setId(UUID.randomUUID().toString());
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("id", sa.getId());
        valores.put("servicio_id", sa.getServicioId());
        valores.put("actividad_id", sa.getActividadId());
        valores.put("hora_inicio", sa.getHoraInicio());
        valores.put("orden", sa.getOrden());

        // Usamos CONFLICT_REPLACE para que actúe correctamente como upsert
        return db.insertWithOnConflict("servicio_actividades", null, valores, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // =================================================================
    // 2. OBTENER EL ITINERARIO DE UN SERVICIO (Tour)
    // =================================================================
    public List<ServicioActividad> obtenerItinerarioPorServicio(String servicioId) {
        List<ServicioActividad> itinerario = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // IMPORTANTE: Ordenamos por la columna 'orden' para que el itinerario
        // salga en la secuencia correcta (Paso 1, Paso 2, Paso 3...)
        String query = "SELECT id, servicio_id, actividad_id, hora_inicio, orden " +
                "FROM servicio_actividades WHERE servicio_id = ? ORDER BY orden ASC";

        try (Cursor cursor = db.rawQuery(query, new String[]{servicioId})) {
            while (cursor.moveToNext()) {
                ServicioActividad sa = new ServicioActividad(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4)
                );
                itinerario.add(sa);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return itinerario;
    }

    // =================================================================
    // 3. ACTUALIZAR (Ej. Cambiar la hora de inicio de una actividad)
    // =================================================================
    public int actualizarServicioActividad(ServicioActividad sa) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("hora_inicio", sa.getHoraInicio());
        valores.put("orden", sa.getOrden());

        return db.update("servicio_actividades", valores, "id = ?", new String[]{sa.getId()});
    }

    // =================================================================
    // 4. ELIMINAR UNA ACTIVIDAD DEL ITINERARIO
    // =================================================================
    public int eliminarActividadDelItinerario(String id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("servicio_actividades", "id = ?", new String[]{id});
    }

    // =================================================================
    // 5. VACIAR EL ITINERARIO COMPLETO (Útil si se elimina o reinicia un tour)
    // =================================================================
    public int eliminarTodoElItinerario(String servicioId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("servicio_actividades", "servicio_id = ?", new String[]{servicioId});
    }

    // =================================================================
    // 6. UPSERT SERVICIO ACTIVIDAD (Método directo para el traductor/sincronización)
    // =================================================================
    public long upsertServicioActividad(ServicioActividad sa) {
        return insertarServicioActividad(sa);
    }
}