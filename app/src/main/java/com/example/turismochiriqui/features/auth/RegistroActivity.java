package com.example.turismochiriqui.features.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.local.ClienteDAO; // Reemplazamos DBHelper por ClienteDAO
import com.example.turismochiriqui.data.local.DBHelper;

public class RegistroActivity extends AppCompatActivity {

    private EditText etRegNombre, etRegTelefono, etRegCorreo, etRegPassword;
    private Button btnRegistrarUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        etRegNombre         = findViewById(R.id.etRegNombre);
        etRegTelefono       = findViewById(R.id.etRegTelefono);
        etRegCorreo         = findViewById(R.id.etRegCorreo);
        etRegPassword       = findViewById(R.id.etRegPassword);
        btnRegistrarUsuario = findViewById(R.id.btnRegistrarUsuario);

        btnRegistrarUsuario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nombre   = etRegNombre.getText().toString().trim();
                String telefono = etRegTelefono.getText().toString().trim();
                String correo   = etRegCorreo.getText().toString().trim();
                String password = etRegPassword.getText().toString().trim();

                if (nombre.isEmpty() || telefono.isEmpty() || correo.isEmpty() || password.isEmpty()) {
                    Toast.makeText(RegistroActivity.this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
                } else {
                    ejecutarRegistro(nombre, telefono, correo, password);
                }
            }
        });
    }

    private void ejecutarRegistro(String nombre, String telefono, String correo, String password) {
        ClienteDAO clienteDAO = new ClienteDAO(this);

        // 1. Guardamos localmente en SQLite
        boolean exito = clienteDAO.registrarCliente(nombre, telefono, correo, password);

        if (exito) {
            // 2. Recuperamos el cliente recién creado para obtener su ID autogenerado
            com.example.turismochiriqui.data.model.Cliente nuevoCliente = clienteDAO.obtenerClientePorCorreo(correo);

            if (nuevoCliente != null) {
                // 3. 🚀 USAMOS SYNC MANAGER PARA SUBIR A FIRESTORE
                com.example.turismochiriqui.data.remote.SyncManager syncManager = new com.example.turismochiriqui.data.remote.SyncManager(this);

                // Subimos el cliente a la colección "clientes"
                syncManager.subir("clientes", nuevoCliente.getId(), nuevoCliente);

                // Opcional: Si también quieres asegurarte de subir el registro a la colección "usuario"
                // para que aparezca tal cual lo ves en tu consola de Firebase:
                if (nuevoCliente.getUsuarioId() != null) {
                    com.example.turismochiriqui.data.model.Usuario nuevoUsuario = new com.example.turismochiriqui.data.model.Usuario(
                            nuevoCliente.getUsuarioId(),
                            correo,
                            password,
                            DBHelper.ROL_CLIENTE_ID
                    );
                    syncManager.subir("usuario", nuevoUsuario.getId(), nuevoUsuario);
                }
            }

            Toast.makeText(RegistroActivity.this, "¡Usuario registrado correctamente y sincronizado!", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(RegistroActivity.this, "Ese correo ya está registrado", Toast.LENGTH_LONG).show();
        }
    }
}