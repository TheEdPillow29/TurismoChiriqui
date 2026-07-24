package com.example.turismochiriqui.features.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.model.Promocion;

import java.util.List;

public class PromocionAdapter extends BaseAdapter {

    private Context context;
    private List<Promocion> listaPromociones;
    private LayoutInflater inflater;

    public PromocionAdapter(Context context, List<Promocion> listaPromociones) {
        this.context = context;
        this.listaPromociones = listaPromociones;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return listaPromociones.size();
    }

    @Override
    public Object getItem(int position) {
        return listaPromociones.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_promocion, parent, false);
        }

        TextView tvTitulo = convertView.findViewById(R.id.tvPromoItemTitulo);
        TextView tvFechas = convertView.findViewById(R.id.tvPromoItemFechas);

        Promocion p = listaPromociones.get(position);

        tvTitulo.setText(p.getNombre() + " (" + p.getPorcentajeDescuento() + "%)");
        tvFechas.setText("Válido: " + p.getFechaInicio() + " al " + p.getFechaFin());

        return convertView;
    }
}