package com.example.turismochiriqui.features.admin;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.local.ActividadDAO;
import com.example.turismochiriqui.data.local.ServicioActividadDAO;
import com.example.turismochiriqui.data.local.ServicioDAO;
import com.example.turismochiriqui.data.model.Actividad;
import com.example.turismochiriqui.data.model.Servicio;
import com.example.turismochiriqui.data.model.ServicioActividad;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AdminServiciosFragment extends Fragment {

    private ServicioDAO servicioDAO;
    private ServicioActividadDAO servicioActividadDAO;
    private ActividadDAO actividadDAO;

    // 1. VARIABLE DECLARADA
    private ListView listViewServicios;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_servicios, container, false);

        servicioDAO = new ServicioDAO(requireContext());
        servicioActividadDAO = new ServicioActividadDAO(requireContext());
        actividadDAO = new ActividadDAO(requireContext());

        // 2. VINCULACIÓN DEL LISTVIEW
        listViewServicios = view.findViewById(R.id.listViewServicios);

        View fabAgregar = view.findViewById(R.id.fabAgregarServicio);
        if (fabAgregar != null) {
            fabAgregar.setOnClickListener(v -> abrirDialogoNuevoServicio());
        }

        // 3. CARGA INICIAL DE DATOS
        cargarServicios();

        return view;
    }

    public void cargarServicios() {
        List<Servicio> listaServicios = servicioDAO.obtenerTodosLosServicios();
        ServicioAdapter adaptador = new ServicioAdapter(requireContext(), listaServicios, this);
        listViewServicios.setAdapter(adaptador);
    }

    // =================================================================
    // PASO 1: CREAR EL SERVICIO BASE
    // =================================================================
    private void abrirDialogoNuevoServicio() {
        View viewDialogo = LayoutInflater.from(getContext()).inflate(R.layout.dialog_servicio, null);

        EditText etNombre = viewDialogo.findViewById(R.id.etDialogServicioNombre);
        EditText etDescripcion = viewDialogo.findViewById(R.id.etDialogServicioDescripcion);
        EditText etCategoria = viewDialogo.findViewById(R.id.etDialogServicioCategoria);
        EditText etDuracion = viewDialogo.findViewById(R.id.etDialogServicioDuracion);
        EditText etPrecio = viewDialogo.findViewById(R.id.etDialogServicioPrecio);
        EditText etCupo = viewDialogo.findViewById(R.id.etDialogServicioCupo);

        Button btnSiguiente = viewDialogo.findViewById(R.id.btnDialogServicioSiguiente);
        Button btnCancelar = viewDialogo.findViewById(R.id.btnDialogServicioCancelar);

        AlertDialog dialogPaso1 = new AlertDialog.Builder(requireContext())
                .setView(viewDialogo)
                .setCancelable(false)
                .create();

        if (dialogPaso1.getWindow() != null) {
            dialogPaso1.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        btnSiguiente.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String descripcion = etDescripcion.getText().toString().trim();
            String categoria = etCategoria.getText().toString().trim();
            String duracionStr = etDuracion.getText().toString().trim();
            String precioStr = etPrecio.getText().toString().trim();
            String cupoStr = etCupo.getText().toString().trim();

            if (nombre.isEmpty() || descripcion.isEmpty() || categoria.isEmpty() ||
                    duracionStr.isEmpty() || precioStr.isEmpty() || cupoStr.isEmpty()) {
                Toast.makeText(getContext(), "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            int duracion = Integer.parseInt(duracionStr);
            double precio = Double.parseDouble(precioStr);
            int cupo = Integer.parseInt(cupoStr);

            String nuevoServicioId = UUID.randomUUID().toString();
            Servicio nuevoServicio = new Servicio(nuevoServicioId, nombre, descripcion, categoria, duracion, precio, cupo);

            long idFila = servicioDAO.insertarServicio(nuevoServicio);
            new com.example.turismochiriqui.data.remote.SyncManager(requireContext()).subir("servicios", nuevoServicio.getId(), nuevoServicio);

            if (idFila != -1) {
                Toast.makeText(getContext(), "Servicio creado. Ahora agrega las actividades.", Toast.LENGTH_SHORT).show();
                dialogPaso1.dismiss();
                abrirDialogoAsignarActividades(nuevoServicioId);
            } else {
                Toast.makeText(getContext(), "Error al crear el servicio", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancelar.setOnClickListener(v -> dialogPaso1.dismiss());
        dialogPaso1.show();
    }

    // =================================================================
    // PASO 2: ASIGNAR ACTIVIDADES AL ITINERARIO
    // =================================================================
    private void abrirDialogoAsignarActividades(String servicioId) {
        View viewDialogo = LayoutInflater.from(getContext()).inflate(R.layout.dialog_asignar_actividad, null);

        AutoCompleteTextView autoCompleteActividad = viewDialogo.findViewById(R.id.autoCompleteActividadAsignar);
        EditText etHoraInicio = viewDialogo.findViewById(R.id.etDialogAsignarHora);
        EditText etOrden = viewDialogo.findViewById(R.id.etDialogAsignarOrden);
        ListView lvItinerario = viewDialogo.findViewById(R.id.lvItinerarioAgregado);

        Button btnAgregarOtra = viewDialogo.findViewById(R.id.btnDialogAsignarOtra);
        Button btnFinalizar = viewDialogo.findViewById(R.id.btnDialogAsignarFinalizar);

        // --- Cargar desplegable con actividades disponibles ---
        List<Actividad> listaRealActividades = actividadDAO.obtenerTodasLasActividades();
        List<String> nombresActividades = new ArrayList<>();
        List<String> idsActividades = new ArrayList<>();

        for (Actividad act : listaRealActividades) {
            nombresActividades.add(act.getNombre());
            idsActividades.add(act.getId());
        }

        android.widget.ArrayAdapter<String> adapterDropdown = new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, nombresActividades);
        autoCompleteActividad.setAdapter(adapterDropdown);

        final String[] actividadIdSeleccionada = {""};
        autoCompleteActividad.setOnItemClickListener((parent, view, position, id) -> {
            actividadIdSeleccionada[0] = idsActividades.get(position);
        });

        // --- Función interna para recargar la lista de actividades en tiempo real ---
        Runnable recargarListaVisual = () -> {
            List<ServicioActividad> itinerario = servicioActividadDAO.obtenerItinerarioPorServicio(servicioId);
            List<String> resumenItinerario = new ArrayList<>();

            for (ServicioActividad sa : itinerario) {
                Actividad act = actividadDAO.obtenerActividadPorId(sa.getActividadId());
                String nombreActividad = (act != null) ? act.getNombre() : "Actividad";
                resumenItinerario.add(sa.getOrden() + ". " + nombreActividad + " (" + sa.getHoraInicio() + ")");
            }

            android.widget.ArrayAdapter<String> adapterLista = new android.widget.ArrayAdapter<>(
                    requireContext(), android.R.layout.simple_list_item_1, resumenItinerario);
            lvItinerario.setAdapter(adapterLista);
        };

        // Cargar la lista por primera vez
        recargarListaVisual.run();

        AlertDialog dialogPaso2 = new AlertDialog.Builder(requireContext())
                .setView(viewDialogo)
                .setCancelable(false)
                .create();

        if (dialogPaso2.getWindow() != null) {
            dialogPaso2.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        // --- Agregar elemento al presionar el botón ---
        btnAgregarOtra.setOnClickListener(v -> {
            String hora = etHoraInicio.getText().toString().trim();
            String ordenStr = etOrden.getText().toString().trim();
            String actId = actividadIdSeleccionada[0];

            if (hora.isEmpty() || ordenStr.isEmpty() || actId.isEmpty()) {
                Toast.makeText(getContext(), "Selecciona una actividad, hora y orden", Toast.LENGTH_SHORT).show();
                return;
            }

            int orden = Integer.parseInt(ordenStr);
            ServicioActividad sa = new ServicioActividad(null, servicioId, actId, hora, orden);

            // Guardar en SQLite
            servicioActividadDAO.insertarServicioActividad(sa);
            new com.example.turismochiriqui.data.remote.SyncManager(requireContext()).subir("servicio_actividades", sa.getId(), sa);

            Toast.makeText(getContext(), "Actividad añadida", Toast.LENGTH_SHORT).show();

            // Actualizar la lista en el cuadro de diálogo
            recargarListaVisual.run();

            // Limpiar campos y autoincrementar el número de orden
            autoCompleteActividad.setText("", false);
            etHoraInicio.setText("");
            etOrden.setText(String.valueOf(orden + 1));
            actividadIdSeleccionada[0] = "";
            autoCompleteActividad.clearFocus();
        });

        // --- Cerrar el diálogo cuando el usuario decida que terminó ---
        btnFinalizar.setOnClickListener(v -> {
            Toast.makeText(getContext(), "¡Servicio configurado con éxito!", Toast.LENGTH_SHORT).show();
            dialogPaso2.dismiss();
            cargarServicios(); // Refresca el fragmento principal
        });

        dialogPaso2.show();
    }

    // =================================================================
    // MÉTODOS REQUERIDOS POR ServicioAdapter (EDICIÓN Y GESTIÓN)
    // =================================================================
    public void abrirDialogoEdicionServicio(Servicio servicio) {
        View viewDialogo = LayoutInflater.from(getContext()).inflate(R.layout.dialog_servicio, null);

        EditText etNombre = viewDialogo.findViewById(R.id.etDialogServicioNombre);
        EditText etDescripcion = viewDialogo.findViewById(R.id.etDialogServicioDescripcion);
        EditText etCategoria = viewDialogo.findViewById(R.id.etDialogServicioCategoria);
        EditText etDuracion = viewDialogo.findViewById(R.id.etDialogServicioDuracion);
        EditText etPrecio = viewDialogo.findViewById(R.id.etDialogServicioPrecio);
        EditText etCupo = viewDialogo.findViewById(R.id.etDialogServicioCupo);

        Button btnGuardar = viewDialogo.findViewById(R.id.btnDialogServicioSiguiente);
        Button btnCancelar = viewDialogo.findViewById(R.id.btnDialogServicioCancelar);

        btnGuardar.setText("Actualizar");

        // Precargar los datos actuales
        etNombre.setText(servicio.getNombre());
        etDescripcion.setText(servicio.getDescripcion());
        etCategoria.setText(servicio.getCategoria());
        etDuracion.setText(String.valueOf(servicio.getDuracionHoras()));
        etPrecio.setText(String.valueOf(servicio.getPrecio()));
        etCupo.setText(String.valueOf(servicio.getCupoMaximo()));

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(viewDialogo)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        btnGuardar.setOnClickListener(v -> {
            servicio.setNombre(etNombre.getText().toString().trim());
            servicio.setDescripcion(etDescripcion.getText().toString().trim());
            servicio.setCategoria(etCategoria.getText().toString().trim());
            servicio.setDuracionHoras(Integer.parseInt(etDuracion.getText().toString().trim()));
            servicio.setPrecio(Double.parseDouble(etPrecio.getText().toString().trim()));
            servicio.setCupoMaximo(Integer.parseInt(etCupo.getText().toString().trim()));

            servicioDAO.actualizarServicio(servicio);
            new com.example.turismochiriqui.data.remote.SyncManager(requireContext()).subir("servicios", servicio.getId(), servicio);
            Toast.makeText(getContext(), "Servicio actualizado", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
            cargarServicios();
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    public void abrirDialogoGestionarItinerario(Servicio servicio) {
        // Abre el Paso 2 directamente con el ID del servicio seleccionado para agregarle más actividades
        abrirDialogoAsignarActividades(servicio.getId());
    }
}