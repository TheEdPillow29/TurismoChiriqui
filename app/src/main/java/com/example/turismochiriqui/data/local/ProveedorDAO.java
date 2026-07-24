package com.example.turismochiriqui.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.turismochiriqui.data.model.Proveedor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProveedorDAO {

    private DBHelper dbHelper;

    public ProveedorDAO(Context context) {
        this.dbHelper = new DBHelper(context);
    }

    // =================================================================
    // 1. INSERTAR O REEMPLAZAR PROVEEDOR
    // =================================================================
    public long insertarProveedor(Proveedor p) {
        // Si no tiene ID (es nuevo), le generamos uno automáticamente
        if (p.getId() == null || p.getId().isEmpty()) {
            p.setId(UUID.randomUUID().toString());
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues valores = mapearProveedor(p);

        // Usamos CONFLICT_REPLACE por si se inserta un ID que ya existe, lo actualiza
        return db.insertWithOnConflict("proveedores", null, valores, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // =================================================================
    // 2. OBTENER TODOS LOS PROVEEDORES (Para el listado/RecyclerView)
    // =================================================================
    public List<Proveedor> obtenerTodosLosProveedores() {
        List<Proveedor> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT id, nombre, tipo_servicio, telefono, email, direccion, estado " +
                "FROM proveedores ORDER BY nombre";

        try (Cursor cursor = db.rawQuery(query, null)) {
            while (cursor.moveToNext()) {
                Proveedor p = new Proveedor(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6)
                );
                lista.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    // =================================================================
    // 3. OBTENER UN SOLO PROVEEDOR (Para ver los detalles al hacer clic)
    // =================================================================
    public Proveedor obtenerProveedorPorId(String id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Proveedor proveedor = null;

        String query = "SELECT id, nombre, tipo_servicio, telefono, email, direccion, estado " +
                "FROM proveedores WHERE id = ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{id})) {
            if (cursor.moveToFirst()) {
                proveedor = new Proveedor(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6)
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return proveedor;
    }

    // =================================================================
    // 4. ACTUALIZAR PROVEEDOR
    // =================================================================
    public int actualizarProveedor(Proveedor p) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues valores = mapearProveedor(p);

        return db.update("proveedores", valores, "id = ?", new String[]{p.getId()});
    }

    // =================================================================
    // 5. ELIMINAR PROVEEDOR
    // =================================================================
    public int eliminarProveedor(String id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        return db.delete("proveedores", "id = ?", new String[]{id});
    }

    // =================================================================
    // MÉTODO AUXILIAR PARA NO REPETIR CÓDIGO
    // =================================================================
    private ContentValues mapearProveedor(Proveedor p) {
        ContentValues valores = new ContentValues();
        valores.put("id", p.getId());
        valores.put("nombre", p.getNombre());
        valores.put("tipo_servicio", p.getTipoServicio());
        valores.put("telefono", p.getTelefono());
        valores.put("email", p.getEmail());
        valores.put("direccion", p.getDireccion());
        valores.put("estado", p.getEstado());
        return valores;
    }
}