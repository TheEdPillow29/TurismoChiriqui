package com.example.turismochiriqui.features.cliente;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.local.ReservaDAO;
import com.example.turismochiriqui.data.remote.SyncManager;

public class HomeActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private BottomNavigationView bottomNavigationView;
    private String usuarioId;
    private SyncManager syncManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // 1. Vincular componentes del layout
        toolbar = findViewById(R.id.toolbar);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Configurar la Toolbar
        setSupportActionBar(toolbar);

        // 2. Recuperar el ID del usuario enviado desde el Login
        Intent intent = getIntent();
        if (intent != null) {
            usuarioId = intent.getStringExtra("USER_ID");
        }

        // 2.1 Arrancar la sincronización en tiempo real, filtrada solo a los datos de ESTE cliente
        ReservaDAO reservaDAO = new ReservaDAO(this);
        String clienteId = reservaDAO.obtenerClienteIdPorUsuario(usuarioId);

        syncManager = new SyncManager(this);
        syncManager.iniciarComoCliente(clienteId);

        // 3. Configurar la navegación inferior (BottomNavigationView)
        bottomNavigationView.setOnItemSelectedListener(navigationListener);

        // 4. Forzar a que la app inicie mostrando la pestaña de exploración por defecto
        if (savedInstanceState == null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_servicios);
        }
    }

    // 5. Listener para alternar entre fragmentos de cliente
    private final NavigationBarView.OnItemSelectedListener navigationListener = new NavigationBarView.OnItemSelectedListener() {
        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem item) {
            int id = item.getItemId();

            if (id == R.id.nav_servicios) {
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Turismo Chiriquí - Explorar Paquetes");
                }
                // TODO: Descomentar cuando crees tu ServiciosFragment
                ServiciosFragment fragment = ServiciosFragment.newInstance(usuarioId);
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .commit();
                return true;

            } else if (id == R.id.nav_mis_reservas) {
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Turismo Chiriquí - Mis Reservas");
                }

                // 🌟 SOLUCIÓN: Descomentar estas líneas para que cargue el fragmento correctamente
                MisReservasFragment fragment = MisReservasFragment.newInstance(usuarioId);
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .commit();
                return true;
            }

            return false;
        }
    };

    public void irAMisReservas() {
        bottomNavigationView.setSelectedItemId(R.id.nav_mis_reservas);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (syncManager != null) {
            syncManager.detener();
        }
    }
}