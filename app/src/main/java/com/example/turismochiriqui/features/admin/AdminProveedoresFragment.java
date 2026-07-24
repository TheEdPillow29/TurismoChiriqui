package com.example.turismochiriqui.features.admin;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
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
import com.example.turismochiriqui.data.local.ProveedorDAO;
import com.example.turismochiriqui.data.model.Proveedor;

import java.util.ArrayList;
import java.util.List;

public class AdminProveedoresFragment extends Fragment {

    private ListView listView;
    private List<Proveedor> listaProveedores = new ArrayList<>();
    private ProveedorAdapter adaptador;
    private ProveedorDAO proveedorDAO;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_proveedores, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        proveedorDAO = new ProveedorDAO(requireContext());
        listView = view.findViewById(R.id.listViewCrudProveedores);
        View fabAgregar = view.findViewById(R.id.fabAgregarProveedor);

        adaptador = new ProveedorAdapter(requireContext(), listaProveedores, this);
        listView.setAdapter(adaptador);

        fabAgregar.setOnClickListener(v -> abrirDialogoNuevo());

        cargarProveedores();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarProveedores();
    }

    private void cargarProveedores() {
        listaProveedores.clear();
        listaProveedores.addAll(proveedorDAO.obtenerTodosLosProveedores());
        adaptador.notifyDataSetChanged();
    }

    // ================== AGREGAR NUEVO ==================

    private void abrirDialogoNuevo() {
        View viewDialogo = LayoutInflater.from(getContext()).inflate(R.layout.dialog_proveedor, null);
        TextView tvTitulo = viewDialogo.findViewById(R.id.tvDialogTitulo);
        EditText etNombre = viewDialogo.findViewById(R.id.etDialogNombre);
        EditText etTipo = viewDialogo.findViewById(R.id.etDialogTipoServicio);
        EditText etTelefono = viewDialogo.findViewById(R.id.etDialogTelefono);
        EditText etEmail = viewDialogo.findViewById(R.id.etDialogEmail);
        EditText etDireccion = viewDialogo.findViewById(R.id.etDialogDireccion);
        Button btnGuardar = viewDialogo.findViewById(R.id.btnDialogGuardar);
        Button btnCancelar = viewDialogo.findViewById(R.id.btnDialogCancelar);

        tvTitulo.setText("Nuevo Proveedor");

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(viewDialogo)
                .setCancelable(false)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setGravity(android.view.Gravity.CENTER);
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String tipo = etTipo.getText().toString().trim();
            String telefono = etTelefono.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String direccion = etDireccion.getText().toString().trim();

            if (nombre.isEmpty()) {
                etNombre.setError("El nombre es obligatorio");
                return;
            }

            Proveedor nuevo = new Proveedor(null, nombre, tipo, telefono, email, direccion, "activo");
            proveedorDAO.insertarProveedor(nuevo);
            new com.example.turismochiriqui.data.remote.SyncManager(requireContext()).subir("proveedores", nuevo.getId(), nuevo);

            Toast.makeText(getContext(), "Proveedor agregado exitosamente", Toast.LENGTH_SHORT).show();
            cargarProveedores();
            dialog.dismiss();
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());
    }

    // ================== EDITAR ==================

    public void abrirDialogoEdicion(Proveedor p) {
        View viewDialogo = LayoutInflater.from(getContext()).inflate(R.layout.dialog_proveedor, null);
        TextView tvTitulo = viewDialogo.findViewById(R.id.tvDialogTitulo);
        EditText etNombre = viewDialogo.findViewById(R.id.etDialogNombre);
        EditText etTipo = viewDialogo.findViewById(R.id.etDialogTipoServicio);
        EditText etTelefono = viewDialogo.findViewById(R.id.etDialogTelefono);
        EditText etEmail = viewDialogo.findViewById(R.id.etDialogEmail);
        EditText etDireccion = viewDialogo.findViewById(R.id.etDialogDireccion);
        Button btnGuardar = viewDialogo.findViewById(R.id.btnDialogGuardar);
        Button btnCancelar = viewDialogo.findViewById(R.id.btnDialogCancelar);

        tvTitulo.setText("Editar Proveedor");
        etNombre.setText(p.getNombre());
        etTipo.setText(p.getTipoServicio());
        etTelefono.setText(p.getTelefono());
        etEmail.setText(p.getEmail());
        etDireccion.setText(p.getDireccion());

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(viewDialogo)
                .setCancelable(false)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setGravity(android.view.Gravity.CENTER);
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();

            if (nombre.isEmpty()) {
                etNombre.setError("El nombre es obligatorio");
                return;
            }

            p.setNombre(nombre);
            p.setTipoServicio(etTipo.getText().toString().trim());
            p.setTelefono(etTelefono.getText().toString().trim());
            p.setEmail(etEmail.getText().toString().trim());
            p.setDireccion(etDireccion.getText().toString().trim());

            proveedorDAO.actualizarProveedor(p);
            new com.example.turismochiriqui.data.remote.SyncManager(requireContext()).subir("proveedores", p.getId(), p);

            Toast.makeText(getContext(), "Proveedor actualizado exitosamente", Toast.LENGTH_SHORT).show();
            cargarProveedores();
            dialog.dismiss();
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());
    }

    // ================== ELIMINAR ==================

    public void confirmarEliminacion(Proveedor p) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Confirmar eliminación")
                .setMessage("¿Seguro que deseas eliminar \"" + p.getNombre() + "\"?\n\nEsta acción no se puede deshacer.")
                .setPositiveButton("Sí, eliminar", (dialog, which) -> {
                    proveedorDAO.eliminarProveedor(p.getId());
                    new com.example.turismochiriqui.data.remote.SyncManager(requireContext()).eliminar("proveedores", p.getId());
                    Toast.makeText(getContext(), "Proveedor eliminado", Toast.LENGTH_SHORT).show();
                    cargarProveedores();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}