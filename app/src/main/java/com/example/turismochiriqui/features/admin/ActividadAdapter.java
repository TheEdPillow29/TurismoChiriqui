package com.example.turismochiriqui.features.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.local.ActividadDAO;
import com.example.turismochiriqui.data.model.Actividad;

import java.util.List;

public class ActividadAdapter extends ArrayAdapter<Actividad> {

    private final Context context;
    private final List<Actividad> listaActividades;
    private final AdminActividadesFragment fragmentoPadre;
    private final ActividadDAO actividadDAO;

    public ActividadAdapter(@NonNull Context context, List<Actividad> listaActividades, AdminActividadesFragment fragmentoPadre) {
        super(context, 0, listaActividades);
        this.context = context;
        this.listaActividades = listaActividades;
        this.fragmentoPadre = fragmentoPadre;
        this.actividadDAO = new ActividadDAO(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_actividad, parent, false);
        }

        Actividad actividadActual = listaActividades.get(position);

        TextView tvNombre = convertView.findViewById(R.id.tvItemActividadNombre);
        TextView tvTipo = convertView.findViewById(R.id.tvItemActividadTipo);
        TextView tvProveedor = convertView.findViewById(R.id.tvItemActividadProveedor);
        Button btnEditar = convertView.findViewById(R.id.btnEditarActividad);
        Button btnEliminar = convertView.findViewById(R.id.btnEliminarActividad);

        if (actividadActual != null) {
            tvNombre.setText(actividadActual.getNombre());
            tvTipo.setText("Tipo: " + actividadActual.getTipo());
            tvProveedor.setText("ID Proveedor: " + actividadActual.getProveedorId());
        }

        btnEditar.setOnClickListener(v -> {
            if (fragmentoPadre != null && actividadActual != null) {
                fragmentoPadre.abrirDialogoEdicionActividad(actividadActual);
            }
        });

        btnEliminar.setOnClickListener(v -> mostrarDialogoConfirmacion(actividadActual, position));

        return convertView;
    }

    private void mostrarDialogoConfirmacion(Actividad actividad, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Eliminar Actividad")
                .setMessage("¿Estás seguro de que deseas eliminar '" + actividad.getNombre() + "'?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    int eliminados = actividadDAO.eliminarActividad(actividad.getId());
                    if (eliminados > 0) {
                        listaActividades.remove(position);
                        notifyDataSetChanged();
                        Toast.makeText(context, "Actividad eliminada", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Error al eliminar", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}