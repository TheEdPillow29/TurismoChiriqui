package com.example.turismochiriqui.features.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.model.Usuario;
import com.example.turismochiriqui.data.local.UsuarioDAO;
import com.example.turismochiriqui.data.remote.SyncManager;
import com.example.turismochiriqui.features.admin.AdminActivity;
import com.example.turismochiriqui.features.cliente.HomeActivity;



public class MainActivity extends AppCompatActivity {

    private EditText etCorreo, etPassword;
    private Button btnIngresar, btnIrARegistro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicialización de vistas
        etCorreo       = findViewById(R.id.etCorreo);
        etPassword     = findViewById(R.id.etPassword);
        btnIngresar    = findViewById(R.id.btnIngresar);
        btnIrARegistro = findViewById(R.id.btnIrARegistro);

        // ---> NUEVO: Sincronizar usuarios de la nube a SQLite al abrir la app <---
        sincronizarUsuariosAlIniciar();

        // Evento para procesar el inicio de sesión
        btnIngresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String correo   = etCorreo.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (correo.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Por favor, llena todos los campos", Toast.LENGTH_SHORT).show();
                } else {
                    ejecutarLogin(correo, password);
                }
            }
        });

        // Evento para navegar a la pantalla de creación de usuario
        btnIrARegistro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RegistroActivity.class);
                startActivity(intent);
            }
        });
    }

    // Método auxiliar para traerte los usuarios de Firebase a SQLite en segundo plano
    private void sincronizarUsuariosAlIniciar() {
        SyncManager syncManager = new SyncManager(this);
        syncManager.descargarUsuariosASqlite(); // Método que trae los usuarios de la nube y los inserta en SQLite
    }
    private void sincronizarDatosAlIniciar() {
        SyncManager syncManager = new SyncManager(this);
        syncManager.descargarUsuariosASqlite(); // Sincroniza la tabla usuario
        syncManager.descargarRolesASqlite();    // Sincroniza la tabla rol
    }

    private void ejecutarLogin(String correo, String password) {
        // Usamos UsuarioDAO en lugar de llamar a DBHelper directamente
        UsuarioDAO usuarioDAO = new UsuarioDAO(this);
        Usuario usuarioLogueado = usuarioDAO.buscarUsuarioPorCredenciales(correo, password);

        if (usuarioLogueado != null) {
            String rolId = usuarioLogueado.getRolId();

            if (rolId.equals(AdminActivity.ROL_ADMINISTRADOR)) {
                Intent intent = new Intent(MainActivity.this, AdminActivity.class);
                intent.putExtra(AdminActivity.EXTRA_ROL, AdminActivity.ROL_ADMINISTRADOR);
                startActivity(intent);
                finish();
            } else {
                Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                intent.putExtra("USER_ID", usuarioLogueado.getId());
                startActivity(intent);
                finish();
            }
        } else {
            Toast.makeText(MainActivity.this,
                    "Credenciales incorrectas o usuario no encontrado",
                    Toast.LENGTH_LONG).show();
        }
    }
}