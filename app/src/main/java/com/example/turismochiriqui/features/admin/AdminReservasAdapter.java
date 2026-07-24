package com.example.turismochiriqui.features.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.model.Reserva;

import java.util.ArrayList;
import java.util.List;

public class AdminReservasAdapter extends RecyclerView.Adapter<AdminReservasAdapter.AdminReservaViewHolder> {

    private final List<Reserva> listaReservas = new ArrayList<>();
    private final OnValidarPagoListener listener;

    public interface OnValidarPagoListener {
        void onValidarPagoClick(Reserva reserva);
    }

    public AdminReservasAdapter(OnValidarPagoListener listener) {
        this.listener = listener;
    }

    public void setDatos(List<Reserva> reservas) {
        listaReservas.clear();
        if (reservas != null) {
            // Filtramos opcionalmente para mostrar las que requieran atención del admin
            for (Reserva r : reservas) {
                if ("pago_por_validar".equalsIgnoreCase(r.getEstado()) || "pendiente_pago".equalsIgnoreCase(r.getEstado())) {
                    listaReservas.add(r);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AdminReservaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_reserva, parent, false);
        return new AdminReservaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminReservaViewHolder holder, int position) {
        Reserva r = listaReservas.get(position);

        holder.tvClienteId.setText("Cliente ID: " + r.getClienteId());
        holder.tvEstado.setText("Estado: " + r.getEstado());
        holder.tvPrecio.setText(String.format("Total: $%.2f", r.getPrecioTotal()));
        holder.tvFecha.setText("Fecha Tour: " + r.getFechaTour());

        // Si ya está confirmada/completada, ocultamos el botón de validar
        if ("completada".equalsIgnoreCase(r.getEstado()) || "confirmada".equalsIgnoreCase(r.getEstado())) {
            holder.btnValidar.setVisibility(View.GONE);
        } else {
            holder.btnValidar.setVisibility(View.VISIBLE);
            holder.btnValidar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onValidarPagoClick(r);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return listaReservas.size();
    }

    public static class AdminReservaViewHolder extends RecyclerView.ViewHolder {
        public TextView tvClienteId, tvEstado, tvPrecio, tvFecha;
        public Button btnValidar;

        public AdminReservaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvClienteId = itemView.findViewById(R.id.tvAdminClienteId);
            tvEstado = itemView.findViewById(R.id.tvAdminEstado);
            tvPrecio = itemView.findViewById(R.id.tvAdminPrecio);
            tvFecha = itemView.findViewById(R.id.tvAdminFecha);
            btnValidar = itemView.findViewById(R.id.btnAdminValidar);
        }
    }
}