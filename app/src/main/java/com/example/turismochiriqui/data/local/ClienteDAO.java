package com.example.turismochiriqui.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.turismochiriqui.data.model.Cliente;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClienteDAO {

    private DBHelper dbHelper;

    public ClienteDAO(Context context) {
        this.dbHelper = new DBHelper(context);
    }

    // =================================================================
    // 1. INSERTAR O REEMPLAZAR CLIENTE (UPSERT BASE)
    // =================================================================
    public long insertarCliente(Cliente cliente) {
        if (cliente.getId() == null || cliente.getId().isEmpty()) {
            cliente.setId(UUID.randomUUID().toString());
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("id", cliente.getId());
        valores.put("usuario_id", cliente.getUsuarioId()); // Puede ser null
        valores.put("nombre", cliente.getNombre());
        valores.put("telefono", cliente.getTelefono());
        valores.put("email", cliente.getEmail());
        valores.put("fecha_registro", cliente.getFechaRegistro());

        // Usamos CONFLICT_REPLACE para que actúe correctamente como upsert
        return db.insertWithOnConflict("clientes", null, valores, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // =================================================================
    // 2. OBTENER PERFIL (Al hacer login)
    // =================================================================
    public Cliente obtenerClientePorUsuarioId(String usuarioId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cliente cliente = null;

        String query = "SELECT id, usuario_id, nombre, telefono, email, fecha_registro " +
                "FROM clientes WHERE usuario_id = ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{usuarioId})) {
            if (cursor.moveToFirst()) {
                cliente = new Cliente(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5)
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return cliente;
    }

    // =================================================================
    // 3. OBTENER TODOS LOS CLIENTES (Para el panel del Administrador)
    // =================================================================
    public List<Cliente> obtenerTodosLosClientes() {
        List<Cliente> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT id, usuario_id, nombre, telefono, email, fecha_registro FROM clientes ORDER BY nombre";

        try (Cursor cursor = db.rawQuery(query, null)) {
            while (cursor.moveToNext()) {
                Cliente c = new Cliente(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5)
                );
                lista.add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    // =================================================================
    // 4. ACTUALIZAR CLIENTE (Editar perfil)
    // =================================================================
    public int actualizarCliente(Cliente cliente) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("nombre", cliente.getNombre());
        valores.put("telefono", cliente.getTelefono());
        valores.put("email", cliente.getEmail());

        // Actualizamos basándonos en el ID del cliente
        return db.update("clientes", valores, "id = ?", new String[]{cliente.getId()});
    }

    // =================================================================
    // 5. UPSERT CLIENTE (Método directo para el traductor/sincronización)
    // =================================================================
    public long upsertCliente(Cliente cliente) {
        return insertarCliente(cliente);
    }

    // =================================================================
    // MÉTODO DE REGISTRO INTEGRADO (Usuario + Cliente)
    // =================================================================
    public boolean registrarCliente(String nombre, String telefono, String email, String password) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        boolean registrado = false;

        // 1. Primero verificamos si el correo ya existe en la tabla usuario
        String queryVerificar = "SELECT id FROM usuario WHERE email = ?";
        try (Cursor cursor = db.rawQuery(queryVerificar, new String[]{email})) {
            if (cursor.moveToFirst()) {
                return false; // El correo ya está registrado, salimos retornando falso
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        // 2. Generamos los IDs únicos necesarios
        String usuarioId = UUID.randomUUID().toString();
        String clienteId = UUID.randomUUID().toString();
        String rolClienteId = "rol_cliente"; // El ID por defecto para los clientes
        String fechaActual = String.valueOf(System.currentTimeMillis());

        // Usamos una transacción para asegurar que o se crean ambos (Usuario y Cliente) o no se crea ninguno
        db.beginTransaction();
        try {
            // Insertar en la tabla USUARIO
            ContentValues valoresUsuario = new ContentValues();
            valoresUsuario.put("id", usuarioId);
            valoresUsuario.put("email", email);
            valoresUsuario.put("password", password);
            valoresUsuario.put("rol_id", rolClienteId);
            long idUser = db.insert("usuario", null, valoresUsuario);

            // Insertar en la tabla CLIENTES
            ContentValues valoresCliente = new ContentValues();
            valoresCliente.put("id", clienteId);
            valoresCliente.put("usuario_id", usuarioId);
            valoresCliente.put("nombre", nombre);
            valoresCliente.put("telefono", telefono);
            valoresCliente.put("email", email);
            valoresCliente.put("fecha_registro", fechaActual);
            long idClient = db.insert("clientes", null, valoresCliente);

            // Si ambas inserciones fueron exitosas (diferentes de -1)
            if (idUser != -1 && idClient != -1) {
                db.setTransactionSuccessful(); // Confirmamos la transacción
                registrado = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction(); // Cerramos la transacción
        }

        return registrado;
    }
    public Cliente obtenerClientePorCorreo(String emailBuscado) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cliente cliente = null;
        String query = "SELECT id, usuario_id, nombre, telefono, email, fecha_registro FROM clientes WHERE email = ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{emailBuscado})) {
            if (cursor != null && cursor.moveToFirst()) {
                cliente = new Cliente(
                        cursor.getString(0), // id
                        cursor.getString(1), // usuario_id
                        cursor.getString(2), // nombre
                        cursor.getString(3), // telefono
                        cursor.getString(4), // email
                        cursor.getString(5)  // fecha_registro
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return cliente;
    }
}