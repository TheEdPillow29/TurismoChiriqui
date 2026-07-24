package com.example.turismochiriqui.features.admin;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.local.DBHelper;
import com.example.turismochiriqui.data.remote.SyncManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminActivity extends AppCompatActivity {

    public static final String EXTRA_ROL = "extra_rol";
    public static final String ROL_ADMINISTRADOR = DBHelper.ROL_ADMIN_ID;

    private SyncManager syncManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Arrancamos la sincronización en tiempo real con Firebase, con acceso completo (rol Admin)
        syncManager = new SyncManager(this);
        syncManager.iniciarComoAdministrador();

        BottomNavigationView bottomNav = findViewById(R.id.adminBottomNav);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragmentoSeleccionado = null;
            String titulo = "";

            int id = item.getItemId();

            if (id == R.id.nav_proveedores) {
                fragmentoSeleccionado = new AdminProveedoresFragment();
                titulo = "Panel de Administrador - Proveedores";

            } else if (id == R.id.nav_actividades) {
                fragmentoSeleccionado = new AdminActividadesFragment();
                titulo = "Panel de Administrador - Actividades";

            } else if (id == R.id.nav_servicios) {
                fragmentoSeleccionado = new AdminServiciosFragment();
                titulo = "Panel de Administrador - Servicios";

            } else if (id == R.id.nav_reservas) {
                // ✅ Descomentado: Ahora cargará el AdminReservasFragment correctamente
                fragmentoSeleccionado = new AdminReservasFragment();
                titulo = "Panel de Administrador - Reservas";

            } else if (id == R.id.nav_promociones) {
                fragmentoSeleccionado = new AdminPromocionesFragment();
                titulo = "Panel de Administrador - Promociones";
            }

            if (fragmentoSeleccionado != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.adminFragmentContainer, fragmentoSeleccionado)
                        .commit();
            }

            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(titulo);
            }

            return true;
        });

        // Seleccionar Proveedores por defecto al inicio
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_proveedores);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (syncManager != null) {
            syncManager.detener();
        }
    }
}