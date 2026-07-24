package com.example.turismochiriqui.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.turismochiriqui.data.model.Promocion;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PromocionDAO {

    private DBHelper dbHelper;

    public PromocionDAO(Context context) {
        this.dbHelper = new DBHelper(context);
    }

    // ================== INSERTAR ==================
    public void insertarPromocion(Promocion p) {
        if (p.getId() == null || p.getId().isEmpty()) {
            p.setId(UUID.randomUUID().toString());
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("id", p.getId());
        valores.put("servicio_id", p.getServicioId()); // Puede ser null si es general
        valores.put("nombre", p.getNombre());
        valores.put("descripcion", p.getDescripcion());
        valores.put("porcentaje_descuento", p.getPorcentajeDescuento());
        valores.put("fecha_inicio", p.getFechaInicio());
        valores.put("fecha_fin", p.getFechaFin());

        db.insertWithOnConflict("promociones", null, valores, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    // ================== OBTENER TODAS ==================
    public List<Promocion> obtenerTodasLasPromociones() {
        List<Promocion> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM promociones", null);

        if (cursor.moveToFirst()) {
            do {
                Promocion p = new Promocion(
                        cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("servicio_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                        cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("porcentaje_descuento")),
                        cursor.getString(cursor.getColumnIndexOrThrow("fecha_inicio")),
                        cursor.getString(cursor.getColumnIndexOrThrow("fecha_fin"))
                );
                lista.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    // ================== ACTUALIZAR ==================
    public void actualizarPromocion(Promocion p) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("servicio_id", p.getServicioId());
        valores.put("nombre", p.getNombre());
        valores.put("descripcion", p.getDescripcion());
        valores.put("porcentaje_descuento", p.getPorcentajeDescuento());
        valores.put("fecha_inicio", p.getFechaInicio());
        valores.put("fecha_fin", p.getFechaFin());

        db.update("promociones", valores, "id = ?", new String[]{p.getId()});
        db.close();
    }

    // ================== ELIMINAR ==================
    public void eliminarPromocion(String id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("promociones", "id = ?", new String[]{id});
        db.close();
    }

    // ================== OBTENER PROMOCIÓN VIGENTE PARA UN SERVICIO ==================
    // Busca una promoción cuya fecha_inicio/fecha_fin cubran la fechaTour dada.
    // Prioriza una promoción específica del servicio sobre una general (servicio_id NULL).
    // Las fechas se guardan como "YYYY-MM-DD", por lo que la comparación de texto
    // funciona correctamente para determinar orden cronológico.
    public Promocion obtenerPromocionVigente(String servicioId, String fechaTour) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Promocion promo = null;

        String query = "SELECT * FROM promociones " +
                "WHERE (servicio_id = ? OR servicio_id IS NULL) " +
                "AND fecha_inicio <= ? AND fecha_fin >= ? " +
                "ORDER BY (servicio_id IS NULL) ASC " + // false(0) = específica primero, true(1) = general después
                "LIMIT 1";

        try (Cursor cursor = db.rawQuery(query, new String[]{servicioId, fechaTour, fechaTour})) {
            if (cursor.moveToFirst()) {
                promo = new Promocion(
                        cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("servicio_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                        cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("porcentaje_descuento")),
                        cursor.getString(cursor.getColumnIndexOrThrow("fecha_inicio")),
                        cursor.getString(cursor.getColumnIndexOrThrow("fecha_fin"))
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return promo;
    }
}