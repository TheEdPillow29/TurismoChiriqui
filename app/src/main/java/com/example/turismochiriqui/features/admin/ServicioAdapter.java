package com.example.turismochiriqui.features.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.model.Servicio;

import java.util.List;

public class ServicioAdapter extends ArrayAdapter<Servicio> {

    private final Context context;
    private final List<Servicio> listaServicios;
    private final AdminServiciosFragment fragment;

    public ServicioAdapter(@NonNull Context context, List<Servicio> listaServicios, AdminServiciosFragment fragment) {
        super(context, 0, listaServicios);
        this.context = context;
        this.listaServicios = listaServicios;
        this.fragment = fragment;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_servicio, parent, false);
        }

        Servicio servicio = listaServicios.get(position);

        TextView tvNombre = convertView.findViewById(R.id.tvItemServicioNombre);
        TextView tvCategoria = convertView.findViewById(R.id.tvItemServicioCategoria);
        TextView tvPrecio = convertView.findViewById(R.id.tvItemServicioPrecio);

        ImageButton btnEditar = convertView.findViewById(R.id.btnItemEditarServicio);
        ImageButton btnItinerario = convertView.findViewById(R.id.btnItemGestionarItinerario);

        if (servicio != null) {
            tvNombre.setText(servicio.getNombre());
            tvCategoria.setText(servicio.getCategoria() + " • " + servicio.getDuracionHoras() + " hrs");
            tvPrecio.setText(String.format("$%.2f", servicio.getPrecio()));

            // Botón 1: Editar los datos concurrentes/principales del servicio
            btnEditar.setOnClickListener(v -> fragment.abrirDialogoEdicionServicio(servicio));

            // Botón 2: Gestionar / Editar las actividades asignadas en la tabla intermedia
            btnItinerario.setOnClickListener(v -> fragment.abrirDialogoGestionarItinerario(servicio));
        }

        return convertView;
    }
}