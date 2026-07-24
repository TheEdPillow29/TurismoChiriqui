package com.example.turismochiriqui.data.local;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "turismo_chiriqui.db";
    private static final int DB_VERSION = 8; // 🌟 Incrementado para forzar la actualización

    // IDs fijos para los roles (útiles globalmente en la app)
    public static final String ROL_ADMIN_ID = "rol_admin";
    public static final String ROL_CLIENTE_ID = "rol_cliente";

    private final Context context; // 🌟 1. Variable para guardar el contexto

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context; // 🌟 2. Inicializamos el contexto
    }

    // Activamos la comprobación de llaves foráneas en SQLite
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // 1. Tabla ROL
        db.execSQL("CREATE TABLE rol (" +
                "id TEXT PRIMARY KEY," +
                "nombre TEXT NOT NULL)");

        // 2. Tabla USUARIO
        db.execSQL("CREATE TABLE usuario (" +
                "id TEXT PRIMARY KEY," +
                "email TEXT NOT NULL UNIQUE," +
                "password TEXT NOT NULL," +
                "rol_id TEXT NOT NULL," +
                "FOREIGN KEY (rol_id) REFERENCES rol(id))");

        // 3. Tabla CLIENTES
        db.execSQL("CREATE TABLE clientes (" +
                "id TEXT PRIMARY KEY," +
                "usuario_id TEXT," +
                "nombre TEXT NOT NULL," +
                "telefono TEXT," +
                "email TEXT," +
                "fecha_registro TEXT," +
                "FOREIGN KEY (usuario_id) REFERENCES usuario(id))");

        // 4. Tabla PROVEEDORES
        db.execSQL("CREATE TABLE proveedores (" +
                "id TEXT PRIMARY KEY," +
                "nombre TEXT NOT NULL," +
                "tipo_servicio TEXT," +
                "telefono TEXT," +
                "email TEXT," +
                "direccion TEXT," +
                "estado TEXT DEFAULT 'activo')");

        // 5. Tabla ACTIVIDADES
        db.execSQL("CREATE TABLE actividades (" +
                "id TEXT PRIMARY KEY," +
                "nombre TEXT NOT NULL," +
                "tipo TEXT," +
                "proveedor_id TEXT NOT NULL," +
                "FOREIGN KEY (proveedor_id) REFERENCES proveedores(id))");

        // 6. Tabla SERVICIOS
        db.execSQL("CREATE TABLE servicios (" +
                "id TEXT PRIMARY KEY," +
                "nombre TEXT NOT NULL," +
                "descripcion TEXT," +
                "categoria TEXT," +
                "duracion_horas INTEGER," +
                "precio REAL NOT NULL," +
                "cupo_maximo INTEGER)");

        // 7. Tabla SERVICIO_ACTIVIDADES
        db.execSQL("CREATE TABLE servicio_actividades (" +
                "id TEXT PRIMARY KEY," +
                "servicio_id TEXT NOT NULL," +
                "actividad_id TEXT NOT NULL," +
                "hora_inicio TEXT," +
                "orden INTEGER," +
                "FOREIGN KEY (servicio_id) REFERENCES servicios(id)," +
                "FOREIGN KEY (actividad_id) REFERENCES actividades(id))");

        // 8. Tabla PROMOCIONES
        db.execSQL("CREATE TABLE promociones (" +
                "id TEXT PRIMARY KEY," +
                "servicio_id TEXT," +
                "nombre TEXT NOT NULL," +
                "descripcion TEXT," +
                "porcentaje_descuento REAL," +
                "fecha_inicio TEXT," +
                "fecha_fin TEXT," +
                "FOREIGN KEY (servicio_id) REFERENCES servicios(id))");

        // 9. Tabla RESERVAS
        db.execSQL("CREATE TABLE reservas (" +
                "id TEXT PRIMARY KEY," +
                "cliente_id TEXT NOT NULL," +
                "servicio_id TEXT NOT NULL," +
                "promocion_id TEXT," +
                "fecha_tour TEXT NOT NULL," +
                "cantidad_personas INTEGER NOT NULL," +
                "precio_total REAL NOT NULL," +
                "estado TEXT DEFAULT 'pendiente_pago'," +
                "captura_pago_url TEXT," +
                "json_transaccion TEXT," +
                "fecha_creacion_reserva TEXT," +
                "FOREIGN KEY (cliente_id) REFERENCES clientes(id)," +
                "FOREIGN KEY (servicio_id) REFERENCES servicios(id)," +
                "FOREIGN KEY (promocion_id) REFERENCES promociones(id))");

        // 🌟 3. Ejecutamos el archivo .sql externo ubicado en la carpeta assets
        ejecutarScriptSqlDesdeAssets(db, "datos.sql");
    }

    // Método privado para leer el archivo .sql línea por línea
    private void ejecutarScriptSqlDesdeAssets(SQLiteDatabase db, String nombreArchivo) {
        try {
            InputStream inputStream = context.getAssets().open(nombreArchivo);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String linea;
            StringBuilder sqlBuilder = new StringBuilder();

            while ((linea = reader.readLine()) != null) {
                String lineaTrim = linea.trim();
                // Omitir comentarios y líneas vacías
                if (lineaTrim.startsWith("--") || lineaTrim.isEmpty()) {
                    continue;
                }

                sqlBuilder.append(linea);
                // Si la sentencia SQL termina en punto y coma, la ejecutamos
                if (lineaTrim.endsWith(";")) {
                    db.execSQL(sqlBuilder.toString());
                    sqlBuilder.setLength(0); // Limpiar para la siguiente sentencia
                }
            }
            reader.close();
            inputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Orden estricto de borrado por las llaves foráneas (de tablas hijas a tablas padres)
        db.execSQL("DROP TABLE IF EXISTS reservas");
        db.execSQL("DROP TABLE IF EXISTS promociones");
        db.execSQL("DROP TABLE IF EXISTS servicio_actividades");
        db.execSQL("DROP TABLE IF EXISTS servicios");
        db.execSQL("DROP TABLE IF EXISTS actividades");
        db.execSQL("DROP TABLE IF EXISTS proveedores");
        db.execSQL("DROP TABLE IF EXISTS clientes");
        db.execSQL("DROP TABLE IF EXISTS usuario");
        db.execSQL("DROP TABLE IF EXISTS rol");
        onCreate(db);
    }
}