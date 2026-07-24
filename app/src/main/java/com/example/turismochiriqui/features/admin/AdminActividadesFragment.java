package com.example.turismochiriqui.features.admin;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.local.ActividadDAO;
import com.example.turismochiriqui.data.local.ProveedorDAO;
import com.example.turismochiriqui.data.model.Actividad;
import com.example.turismochiriqui.data.model.Proveedor;

import java.util.ArrayList;
import java.util.List;

public class AdminActividadesFragment extends Fragment {

    private ListView listViewActividades;
    private ActividadDAO actividadDAO;
    private List<Actividad> listaActividades = new ArrayList<>();
    private ActividadAdapter adaptador;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_actividades, container, false);

        actividadDAO = new ActividadDAO(requireContext());
        listViewActividades = view.findViewById(R.id.listViewCrudActividades);

        View fabAgregar = view.findViewById(R.id.fabAgregarActividad);
        fabAgregar.setOnClickListener(v -> abrirDialogoNuevaActividad());

        cargarActividades();

        return view;
    }

    private void cargarActividades() {
        listaActividades = actividadDAO.obtenerTodasLasActividades();
        adaptador = new ActividadAdapter(requireContext(), listaActividades, this);
        listViewActividades.setAdapter(adaptador);
    }

    private void abrirDialogoNuevaActividad() {
        View viewDialogo = LayoutInflater.from(getContext()).inflate(R.layout.dialog_actividad, null);

        TextView tvTitulo = viewDialogo.findViewById(R.id.tvDialogActividadTitulo);
        EditText etNombre = viewDialogo.findViewById(R.id.etDialogActividadNombre);
        EditText etTipo = viewDialogo.findViewById(R.id.etDialogActividadTipo);
        AutoCompleteTextView autoCompleteProveedor = viewDialogo.findViewById(R.id.autoCompleteProveedor);

        Button btnGuardar = viewDialogo.findViewById(R.id.btnDialogActividadGuardar);
        Button btnCancelar = viewDialogo.findViewById(R.id.btnDialogActividadCancelar);

        tvTitulo.setText("Nueva Actividad");

        List<String> nombresProveedores = new ArrayList<>();
        List<String> idsProveedores = new ArrayList<>();

        ProveedorDAO proveedorDAO = new ProveedorDAO(requireContext());

        // CORREGIDO: Se llama al método correcto
        List<Proveedor> listaRealProveedores = proveedorDAO.obtenerTodosLosProveedores();

        for (Proveedor proveedor : listaRealProveedores) {
            nombresProveedores.add(proveedor.getNombre());
            idsProveedores.add(String.valueOf(proveedor.getId()));
        }

        android.widget.ArrayAdapter<String> adapterProveedores = new android.widget.ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                nombresProveedores
        );
        autoCompleteProveedor.setAdapter(adapterProveedores);

        final String[] proveedorIdSeleccionado = {""};

        autoCompleteProveedor.setOnItemClickListener((parent, view, position, id) -> {
            proveedorIdSeleccionado[0] = idsProveedores.get(position);
        });

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(viewDialogo)
                .setCancelable(false)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        dialog.show();

        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String tipo = etTipo.getText().toString().trim();
            String proveedorId = proveedorIdSeleccionado[0];

            if (nombre.isEmpty() || tipo.isEmpty() || proveedorId.isEmpty()) {
                android.widget.Toast.makeText(getContext(), "Por favor, completa todos los campos y selecciona un proveedor", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            Actividad nueva = new Actividad(null, nombre, tipo, proveedorId);
            long idGenerado = actividadDAO.insertarActividad(nueva);
            new com.example.turismochiriqui.data.remote.SyncManager(requireContext()).subir("actividades", nueva.getId(), nueva);

            if (idGenerado != -1) {
                android.widget.Toast.makeText(getContext(), "Actividad agregada exitosamente", android.widget.Toast.LENGTH_SHORT).show();
                cargarActividades();
                dialog.dismiss();
            } else {
                android.widget.Toast.makeText(getContext(), "Error al guardar la actividad", android.widget.Toast.LENGTH_SHORT).show();
            }
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());
    }

    public void abrirDialogoEdicionActividad(Actividad actividad) {
        View viewDialogo = LayoutInflater.from(getContext()).inflate(R.layout.dialog_actividad, null);

        TextView tvTitulo = viewDialogo.findViewById(R.id.tvDialogActividadTitulo);
        EditText etNombre = viewDialogo.findViewById(R.id.etDialogActividadNombre);
        EditText etTipo = viewDialogo.findViewById(R.id.etDialogActividadTipo);

        // CORREGIDO: Se cambia el EditText viejo por el AutoCompleteTextView nuevo
        AutoCompleteTextView autoCompleteProveedor = viewDialogo.findViewById(R.id.autoCompleteProveedor);

        Button btnGuardar = viewDialogo.findViewById(R.id.btnDialogActividadGuardar);
        Button btnCancelar = viewDialogo.findViewById(R.id.btnDialogActividadCancelar);

        tvTitulo.setText("Editar Actividad");

        etNombre.setText(actividad.getNombre());
        etTipo.setText(actividad.getTipo());

        // CORREGIDO: Lógica del Dropdown para recuperar y mostrar proveedores
        ProveedorDAO proveedorDAO = new ProveedorDAO(requireContext());
        List<String> nombresProveedores = new ArrayList<>();
        List<String> idsProveedores = new ArrayList<>();
        List<Proveedor> listaRealProveedores = proveedorDAO.obtenerTodosLosProveedores();

        int posicionSeleccionada = -1;

        for (int i = 0; i < listaRealProveedores.size(); i++) {
            Proveedor p = listaRealProveedores.get(i);
            nombresProveedores.add(p.getNombre());
            idsProveedores.add(p.getId());

            if (p.getId().equals(actividad.getProveedorId())) {
                posicionSeleccionada = i;
            }
        }

        android.widget.ArrayAdapter<String> adapterProveedores = new android.widget.ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                nombresProveedores
        );
        autoCompleteProveedor.setAdapter(adapterProveedores);

        final String[] proveedorIdSeleccionado = {actividad.getProveedorId()};

        if (posicionSeleccionada != -1) {
            autoCompleteProveedor.setText(nombresProveedores.get(posicionSeleccionada), false);
        }

        autoCompleteProveedor.setOnItemClickListener((parent, view, position, id) -> {
            proveedorIdSeleccionado[0] = idsProveedores.get(position);
        });

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(viewDialogo)
                .setCancelable(false)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String tipo = etTipo.getText().toString().trim();
            // CORREGIDO: Se obtiene el ID seleccionado del arreglo final
            String proveedorId = proveedorIdSeleccionado[0];

            if (nombre.isEmpty() || tipo.isEmpty() || proveedorId.isEmpty()) {
                Toast.makeText(getContext(), "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            actividad.setNombre(nombre);
            actividad.setTipo(tipo);
            actividad.setProveedorId(proveedorId);

            int actualizados = actividadDAO.actualizarActividad(actividad);
            new com.example.turismochiriqui.data.remote.SyncManager(requireContext()).subir("actividades", actividad.getId(), actividad);

            if (actualizados > 0) {
                Toast.makeText(getContext(), "Actividad actualizada", Toast.LENGTH_SHORT).show();
                cargarActividades();
                dialog.dismiss();
            } else {
                Toast.makeText(getContext(), "Error al actualizar", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());
    }
}