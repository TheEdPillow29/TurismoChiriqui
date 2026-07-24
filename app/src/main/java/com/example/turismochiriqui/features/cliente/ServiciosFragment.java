package com.example.turismochiriqui.features.cliente;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.local.ServicioDAO;
import com.example.turismochiriqui.data.model.Servicio;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ServiciosFragment extends Fragment {

    private RecyclerView rvServicios;
    private ServiciosAdapter adaptador;
    private Spinner spinnerCategorias;
    private ServicioDAO servicioDAO;
    private String usuarioId;

    // Lista para mantener el control de las categorías cargadas en el Spinner
    private List<String> categoriasList = new ArrayList<>();

    public static ServiciosFragment newInstance(String usuarioId) {
        ServiciosFragment fragment = new ServiciosFragment();
        Bundle args = new Bundle();
        args.putString("USER_ID", usuarioId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            usuarioId = getArguments().getString("USER_ID");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View vista = inflater.inflate(R.layout.fragment_servicios, container, false);

        rvServicios = vista.findViewById(R.id.rvServicios);
        spinnerCategorias = vista.findViewById(R.id.spinnerCategoriasServicios);
        servicioDAO = new ServicioDAO(requireContext());

        rvServicios.setLayoutManager(new LinearLayoutManager(getContext()));
        adaptador = new ServiciosAdapter(getChildFragmentManager(), usuarioId);
        rvServicios.setAdapter(adaptador);

        cargarServiciosYCategorias();

        return vista;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Se recarga automáticamente al volver a la pantalla para mostrar nuevos servicios/categorías
        cargarServiciosYCategorias();
    }

    private void cargarServiciosYCategorias() {
        List<Servicio> listaServicios = servicioDAO.obtenerTodosLosServicios();
        if (listaServicios == null) {
            listaServicios = new ArrayList<>();
        }

        // 1. Extraer categorías únicas de la base de datos sin duplicados
        Set<String> categoriasSet = new LinkedHashSet<>();
        categoriasSet.add("Todos"); // Siempre la primera opción

        for (Servicio servicio : listaServicios) {
            if (servicio.getCategoria() != null && !servicio.getCategoria().trim().isEmpty()) {
                categoriasSet.add(servicio.getCategoria().trim());
            }
        }

        categoriasList = new ArrayList<>(categoriasSet);

        // 2. Poblar el Spinner de manera dinámica
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categoriasList
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorias.setAdapter(spinnerAdapter);

        // 3. Escuchar la selección del Spinner
        spinnerCategorias.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < categoriasList.size()) {
                    String categoriaSeleccionada = categoriasList.get(position);
                    adaptador.filtrarPorCategoria(categoriaSeleccionada);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 4. Pasar los datos al adaptador del RecyclerView
        adaptador.setDatos(listaServicios);
        adaptador.filtrarPorCategoria("Todos");
    }
}