package com.example.turismochiriqui.features.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.model.Proveedor;

import java.util.List;

public class ProveedorAdapter extends BaseAdapter {

    private final Context context;
    private final List<Proveedor> listaProveedores;
    private final AdminProveedoresFragment fragment;

    public ProveedorAdapter(Context context, List<Proveedor> listaProveedores, AdminProveedoresFragment fragment) {
        this.context = context;
        this.listaProveedores = listaProveedores;
        this.fragment = fragment;
    }

    @Override
    public int getCount() {
        return listaProveedores != null ? listaProveedores.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return listaProveedores != null ? listaProveedores.get(position) : null;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_proveedor, parent, false);
        }

        TextView tvNombre = convertView.findViewById(R.id.tvProvNombre);
        TextView tvTipo = convertView.findViewById(R.id.tvProvTipo);
        TextView tvTelefono = convertView.findViewById(R.id.tvProvTelefono);
        ImageButton btnEditar = convertView.findViewById(R.id.btnProvEditar);
        ImageButton btnEliminar = convertView.findViewById(R.id.btnProvEliminar);

        Proveedor p = listaProveedores.get(position);

        tvNombre.setText(p.getNombre());
        tvTipo.setText("[" + (p.getTipoServicio() != null ? p.getTipoServicio() : "") + "]");
        tvTelefono.setText(p.getTelefono());

        btnEditar.setOnClickListener(v -> {
            if (fragment.isAdded()) {
                fragment.abrirDialogoEdicion(p);
            }
        });

        btnEliminar.setOnClickListener(v -> {
            if (fragment.isAdded()) {
                fragment.confirmarEliminacion(p);
            }
        });

        return convertView;
    }
}
