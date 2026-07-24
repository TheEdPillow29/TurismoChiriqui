package com.example.turismochiriqui.features.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.local.PromocionDAO;
import com.example.turismochiriqui.data.local.ServicioDAO;
import com.example.turismochiriqui.data.model.Promocion;
import com.example.turismochiriqui.data.model.Servicio;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class AdminPromocionesFragment extends Fragment {

    private ListView listViewPromociones;
    private FloatingActionButton fabAgregarPromocion;
    private PromocionDAO promocionDAO;
    private List<Promocion> listaPromociones;
    private PromocionAdapter adaptador;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_promociones, container, false);

        listViewPromociones = view.findViewById(R.id.listViewPromociones);
        fabAgregarPromocion = view.findViewById(R.id.fabAgregarPromocion);
        promocionDAO = new PromocionDAO(requireContext());

        cargarPromociones();

        fabAgregarPromocion.setOnClickListener(v -> mostrarDialogoPromocion(null));

        listViewPromociones.setOnItemClickListener((parent, view1, position, id) -> {
            Promocion promocionSeleccionada = listaPromociones.get(position);
            mostrarOpcionesPromocion(promocionSeleccionada);
        });

        return view;
    }

    private void cargarPromociones() {
        listaPromociones = promocionDAO.obtenerTodasLasPromociones();
        adaptador = new PromocionAdapter(requireContext(), listaPromociones);
        listViewPromociones.setAdapter(adaptador);
    }

    private void mostrarDialogoPromocion(@Nullable Promocion promocionExistente) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_agregar_promocion, null);
        builder.setView(dialogView);

        EditText etNombre = dialogView.findViewById(R.id.etPromoNombre);
        EditText etDescripcion = dialogView.findViewById(R.id.etPromoDescripcion);
        EditText etDescuento = dialogView.findViewById(R.id.etPromoDescuento);
        EditText etFechaInicio = dialogView.findViewById(R.id.etPromoFechaInicio);
        EditText etFechaFin = dialogView.findViewById(R.id.etPromoFechaFin);
        Spinner spinnerServicio = dialogView.findViewById(R.id.spinnerPromoServicio);
        Button btnGuardar = dialogView.findViewById(R.id.btnGuardarPromo);

        // ---- Poblar el Spinner: "General (todos los servicios)" + lista real de Servicios ----
        ServicioDAO servicioDAO = new ServicioDAO(requireContext());
        List<Servicio> listaServicios = servicioDAO.obtenerTodosLosServicios();
        if (listaServicios == null) listaServicios = new ArrayList<>();

        List<String> nombresSpinner = new ArrayList<>();
        nombresSpinner.add("General (todos los servicios)");
        for (Servicio s : listaServicios) {
            nombresSpinner.add(s.getNombre());
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, nombresSpinner);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerServicio.setAdapter(spinnerAdapter);

        final List<Servicio> serviciosParaSpinner = listaServicios;

        etFechaInicio.setFocusable(false);
        etFechaInicio.setClickable(true);
        etFechaFin.setFocusable(false);
        etFechaFin.setClickable(true);

        etFechaInicio.setOnClickListener(v -> mostrarCalendario(etFechaInicio));
        etFechaFin.setOnClickListener(v -> mostrarCalendario(etFechaFin));

        boolean esEdicion = (promocionExistente != null);
        if (esEdicion) {
            etNombre.setText(promocionExistente.getNombre());
            etDescripcion.setText(promocionExistente.getDescripcion());
            etDescuento.setText(String.valueOf(promocionExistente.getPorcentajeDescuento()));
            etFechaInicio.setText(promocionExistente.getFechaInicio());
            etFechaFin.setText(promocionExistente.getFechaFin());

            // Preseleccionar en el Spinner el Servicio que ya tenía asignado (si tenía uno)
            String servicioIdExistente = promocionExistente.getServicioId();
            if (servicioIdExistente != null) {
                for (int i = 0; i < serviciosParaSpinner.size(); i++) {
                    if (serviciosParaSpinner.get(i).getId().equals(servicioIdExistente)) {
                        spinnerServicio.setSelection(i + 1); // +1 porque la posición 0 es "General"
                        break;
                    }
                }
            }
        }

        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String descripcion = etDescripcion.getText().toString().trim();
            String descuentoStr = etDescuento.getText().toString().trim();
            String fechaInicio = etFechaInicio.getText().toString().trim();
            String fechaFin = etFechaFin.getText().toString().trim();

            if (nombre.isEmpty()) {
                etNombre.setError("El nombre es obligatorio");
                return;
            }
            if (descuentoStr.isEmpty()) {
                etDescuento.setError("El descuento es obligatorio");
                return;
            }

            double descuento;
            try {
                descuento = Double.parseDouble(descuentoStr);
                if (descuento <= 0 || descuento > 100) {
                    etDescuento.setError("Debe ser un valor entre 1 y 100");
                    return;
                }
            } catch (NumberFormatException e) {
                etDescuento.setError("Ingrese un número válido");
                return;
            }

            if (fechaInicio.isEmpty() || fechaFin.isEmpty()) {
                Toast.makeText(requireContext(), "Las fechas de inicio y fin son requeridas", Toast.LENGTH_SHORT).show();
                return;
            }

            if (fechaFin.compareTo(fechaInicio) < 0) {
                Toast.makeText(requireContext(), "La fecha de fin no puede ser anterior a la fecha de inicio", Toast.LENGTH_SHORT).show();
                return;
            }

            // Determinar el servicio_id según lo elegido en el Spinner (posición 0 = General = null)
            int posicionSpinner = spinnerServicio.getSelectedItemPosition();
            String servicioIdSeleccionado = (posicionSpinner == 0)
                    ? null
                    : serviciosParaSpinner.get(posicionSpinner - 1).getId();

            if (esEdicion) {
                promocionExistente.setNombre(nombre);
                promocionExistente.setDescripcion(descripcion);
                promocionExistente.setPorcentajeDescuento(descuento);
                promocionExistente.setFechaInicio(fechaInicio);
                promocionExistente.setFechaFin(fechaFin);
                promocionExistente.setServicioId(servicioIdSeleccionado);

                promocionDAO.actualizarPromocion(promocionExistente);
                new com.example.turismochiriqui.data.remote.SyncManager(requireContext()).subir("promociones", promocionExistente.getId(), promocionExistente);
                Toast.makeText(requireContext(), "Promoción actualizada exitosamente", Toast.LENGTH_SHORT).show();
            } else {
                Promocion nuevaPromo = new Promocion(null, servicioIdSeleccionado, nombre, descripcion, descuento, fechaInicio, fechaFin);
                promocionDAO.insertarPromocion(nuevaPromo);
                new com.example.turismochiriqui.data.remote.SyncManager(requireContext()).subir("promociones", nuevaPromo.getId(), nuevaPromo);
                Toast.makeText(requireContext(), "Promoción creada exitosamente", Toast.LENGTH_SHORT).show();
            }

            cargarPromociones();
            dialog.dismiss();
        });

        dialog.show();

        // Ajustamos el ancho y centrado después del show() con la sintaxis correcta
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }

    private void mostrarCalendario(EditText campoFecha) {
        java.util.Calendar calendario = java.util.Calendar.getInstance();
        int anio = calendario.get(java.util.Calendar.YEAR);
        int mes = calendario.get(java.util.Calendar.MONTH);
        int dia = calendario.get(java.util.Calendar.DAY_OF_MONTH);

        android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    String mesFormateado = (month + 1 < 10) ? "0" + (month + 1) : String.valueOf(month + 1);
                    String diaFormateado = (dayOfMonth < 10) ? "0" + dayOfMonth : String.valueOf(dayOfMonth);

                    String fechaSeleccionada = year + "-" + mesFormateado + "-" + diaFormateado;
                    campoFecha.setText(fechaSeleccionada);
                },
                anio, mes, dia
        );
        datePickerDialog.show();
    }

    private void mostrarOpcionesPromocion(Promocion promocion) {
        CharSequence[] opciones = {"Editar", "Eliminar"};
        new AlertDialog.Builder(requireContext())
                .setTitle(promocion.getNombre())
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        mostrarDialogoPromocion(promocion);
                    } else if (which == 1) {
                        promocionDAO.eliminarPromocion(promocion.getId());
                        new com.example.turismochiriqui.data.remote.SyncManager(requireContext()).eliminar("promociones", promocion.getId());
                        cargarPromociones();
                        Toast.makeText(requireContext(), "Promoción eliminada", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}