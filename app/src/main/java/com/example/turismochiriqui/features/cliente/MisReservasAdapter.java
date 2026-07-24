package com.example.turismochiriqui.features.cliente;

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

public class MisReservasAdapter extends RecyclerView.Adapter<MisReservasAdapter.ReservaViewHolder> {

    private final List<Reserva> listaReservas = new ArrayList<>();
    private final OnPagarClickListener listener;

    // Interfaz para escuchar el evento de pago
    public interface OnPagarClickListener {
        void onPagarClick(Reserva reserva);
    }

    public MisReservasAdapter(OnPagarClickListener listener) {
        this.listener = listener;
    }

    public void setDatos(List<Reserva> reservas) {
        listaReservas.clear();
        if (reservas != null) {
            listaReservas.addAll(reservas);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReservaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reserva_cliente, parent, false);
        return new ReservaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservaViewHolder holder, int position) {
        Reserva r = listaReservas.get(position);

        holder.tvEstado.setText("Estado: " + r.getEstado());
        holder.tvPrecio.setText(String.format("Total: $%.2f", r.getPrecioTotal()));
        holder.tvCantidad.setText("Personas: " + r.getCantidadPersonas());
        holder.tvFechaTour.setText("Fecha del Tour: " + r.getFechaTour());

        // Si ya está pagada o validada, puedes ocultar o cambiar el botón opcionalmente
        if ("pendiente_pago".equalsIgnoreCase(r.getEstado())) {
            holder.btnPagar.setVisibility(View.VISIBLE);
            holder.btnPagar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPagarClick(r);
                }
            });
        } else {
            holder.btnPagar.setVisibility(View.GONE); // Ocultar si ya fue enviada o validada
        }
    }

    @Override
    public int getItemCount() {
        return listaReservas.size();
    }

    public static class ReservaViewHolder extends RecyclerView.ViewHolder {
        public TextView tvEstado, tvPrecio, tvCantidad, tvFechaTour;
        public Button btnPagar;

        public ReservaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEstado = itemView.findViewById(R.id.tvReservaEstado);
            tvPrecio = itemView.findViewById(R.id.tvReservaPrecio);
            tvCantidad = itemView.findViewById(R.id.tvReservaCantidad);
            tvFechaTour = itemView.findViewById(R.id.tvReservaFechaTour);
            btnPagar = itemView.findViewById(R.id.btnPagarReserva);
        }
    }
}