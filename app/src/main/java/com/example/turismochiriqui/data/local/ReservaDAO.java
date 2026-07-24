package com.example.turismochiriqui.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.turismochiriqui.data.model.Reserva;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReservaDAO {

    private DBHelper dbHelper;

    public ReservaDAO(Context context) {
        this.dbHelper = new DBHelper(context);
    }

    // =================================================================
    // 1. CREAR O REEMPLAZAR RESERVA (UPSERT BASE)
    // =================================================================
    public long insertarReserva(Reserva r) {
        if (r.getId() == null || r.getId().isEmpty()) {
            r.setId(UUID.randomUUID().toString());
        }

        // Si no se asignó estado, por defecto es pendiente de pago
        if (r.getEstado() == null || r.getEstado().isEmpty()) {
            r.setEstado("pendiente_pago");
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // 🛡️ SOLUCIÓN DEFINITIVA: BLINDAJE DE LLAVES FORÁNEAS
        // Creamos registros temporales cumpliendo con los campos NOT NULL de DBHelper

        // 1. Blindaje para el Cliente
        try {
            String clienteId = r.getClienteId();
            if (clienteId != null && !clienteId.trim().isEmpty()) {
                Cursor c = db.rawQuery("SELECT 1 FROM clientes WHERE id = ?", new String[]{clienteId});
                if (!c.moveToFirst()) {
                    ContentValues cv = new ContentValues();
                    cv.put("id", clienteId);
                    cv.put("nombre", "Cliente temporal"); // Requerido (NOT NULL)
                    db.insertWithOnConflict("clientes", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
                }
                c.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 2. Blindaje para el Servicio (OJO: Se conecta con servicios, no con actividades)
        try {
            String servicioId = r.getServicioId();
            if (servicioId != null && !servicioId.trim().isEmpty()) {
                Cursor c = db.rawQuery("SELECT 1 FROM servicios WHERE id = ?", new String[]{servicioId});
                if (!c.moveToFirst()) {
                    ContentValues cv = new ContentValues();
                    cv.put("id", servicioId);
                    cv.put("nombre", "Servicio temporal"); // Requerido (NOT NULL)
                    cv.put("precio", 0.0);                 // Requerido (NOT NULL)
                    db.insertWithOnConflict("servicios", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
                }
                c.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 3. Blindaje para la Promoción
        try {
            String promocionId = r.getPromocionId();
            if (promocionId != null && !promocionId.trim().isEmpty()) {
                Cursor c = db.rawQuery("SELECT 1 FROM promociones WHERE id = ?", new String[]{promocionId});
                if (!c.moveToFirst()) {
                    ContentValues cv = new ContentValues();
                    cv.put("id", promocionId);
                    cv.put("nombre", "Promoción temporal"); // Requerido (NOT NULL)
                    db.insertWithOnConflict("promociones", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
                }
                c.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 4. Ahora sí, guardamos la reserva de forma 100% segura
        ContentValues valores = mapearReserva(r);

        return db.insertWithOnConflict("reservas", null, valores, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // =================================================================
    // 2. OBTENER HISTORIAL DE UN CLIENTE (Para la pantalla "Mis Viajes")
    // =================================================================
    public List<Reserva> obtenerReservasPorCliente(String clienteId) {
        List<Reserva> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT id, cliente_id, servicio_id, promocion_id, fecha_tour, " +
                "cantidad_personas, precio_total, estado, captura_pago_url, " +
                "json_transaccion, fecha_creacion_reserva " +
                "FROM reservas WHERE cliente_id = ? ORDER BY fecha_tour DESC";

        try (Cursor cursor = db.rawQuery(query, new String[]{clienteId})) {
            while (cursor.moveToNext()) {
                lista.add(extraerReservaDelCursor(cursor));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    // =================================================================
    // 3. OBTENER TODAS LAS RESERVAS (Para el panel del Administrador)
    // =================================================================
    public List<Reserva> obtenerTodasLasReservas() {
        List<Reserva> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT id, cliente_id, servicio_id, promocion_id, fecha_tour, " +
                "cantidad_personas, precio_total, estado, captura_pago_url, " +
                "json_transaccion, fecha_creacion_reserva " +
                "FROM reservas ORDER BY fecha_creacion_reserva DESC";

        try (Cursor cursor = db.rawQuery(query, null)) {
            while (cursor.moveToNext()) {
                lista.add(extraerReservaDelCursor(cursor));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    // =================================================================
    // 4. ACTUALIZAR ESTADO (Ej. El admin revisa el pago y pone "confirmada")
    // =================================================================
    public int actualizarEstadoReserva(String reservaId, String nuevoEstado) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("estado", nuevoEstado);

        return db.update("reservas", valores, "id = ?", new String[]{reservaId});
    }

    // =================================================================
    // 5. ACTUALIZAR INFO DE PAGO (Ej. El cliente sube el comprobante de Yappy/Transferencia)
    // =================================================================
    public int subirComprobante(String reservaId, String capturaUrl) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("captura_pago_url", capturaUrl);
        valores.put("estado", "pago_por_validar"); // Cambia automáticamente el estado

        return db.update("reservas", valores, "id = ?", new String[]{reservaId});
    }

    // =================================================================
    // 6. UPSERT RESERVA (Método directo para el traductor/sincronización)
    // =================================================================
    public long upsertReserva(Reserva r) {
        return insertarReserva(r);
    }

    // =================================================================
    // MÉTODOS AUXILIARES
    // =================================================================
    private ContentValues mapearReserva(Reserva r) {
        ContentValues valores = new ContentValues();
        valores.put("id", r.getId());
        valores.put("cliente_id", r.getClienteId());
        valores.put("servicio_id", r.getServicioId());
        valores.put("promocion_id", r.getPromocionId());
        valores.put("fecha_tour", r.getFechaTour());
        valores.put("cantidad_personas", r.getCantidadPersonas());
        valores.put("precio_total", r.getPrecioTotal());
        valores.put("estado", r.getEstado());
        valores.put("captura_pago_url", r.getCapturaPagoUrl());
        valores.put("json_transaccion", r.getJsonTransaccion());
        valores.put("fecha_creacion_reserva", r.getFechaCreacionReserva());
        return valores;
    }

    private Reserva extraerReservaDelCursor(Cursor cursor) {
        return new Reserva(
                cursor.getString(0),   // id
                cursor.getString(1),   // cliente_id
                cursor.getString(2),   // servicio_id
                cursor.getString(3),   // promocion_id
                cursor.getString(4),   // fecha_tour
                cursor.getInt(5),      // cantidad_personas
                cursor.getDouble(6),   // precio_total
                cursor.getString(7),   // estado
                cursor.getString(8),   // captura_pago_url
                cursor.getString(9),   // json_transaccion
                cursor.getString(10)   // fecha_creacion_reserva
        );
    }

    // Método para obtener el ID de la tabla 'clientes' a partir del ID del 'usuario'
    public String obtenerClienteIdPorUsuario(String usuarioId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String clienteId = null;

        String query = "SELECT id FROM clientes WHERE usuario_id = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{usuarioId})) {
            if (cursor != null && cursor.moveToFirst()) {
                clienteId = cursor.getString(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return clienteId;
    }

    // Método para obtener el correo electrónico del cliente asociado a la reserva
    public String obtenerEmailCliente(String clienteId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String email = null;
        String query = "SELECT email FROM clientes WHERE id = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{clienteId})) {
            if (cursor != null && cursor.moveToFirst()) {
                email = cursor.getString(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return email;
    }
}