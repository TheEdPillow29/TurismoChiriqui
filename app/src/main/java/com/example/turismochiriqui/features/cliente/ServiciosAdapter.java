package com.example.turismochiriqui.features.cliente;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.local.PromocionDAO;
import com.example.turismochiriqui.data.local.ReservaDAO;
import com.example.turismochiriqui.data.model.Promocion;
import com.example.turismochiriqui.data.model.Reserva;
import com.example.turismochiriqui.data.model.Servicio;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ServiciosAdapter extends RecyclerView.Adapter<ServiciosAdapter.ServicioViewHolder> {

    private final List<Servicio> listaOriginal = new ArrayList<>();
    private final List<Servicio> listaFiltrada = new ArrayList<>();
    private final FragmentManager fragmentManager;
    private final String usuarioId;

    public ServiciosAdapter(FragmentManager fragmentManager, String usuarioId) {
        this.fragmentManager = fragmentManager;
        this.usuarioId = usuarioId;
    }

    public void setDatos(List<Servicio> servicios) {
        listaOriginal.clear();
        listaFiltrada.clear();

        if (servicios != null) {
            listaOriginal.addAll(servicios);
        }
        listaFiltrada.addAll(listaOriginal);
        notifyDataSetChanged();
    }

    public void filtrarPorCategoria(String categoria) {
        listaFiltrada.clear();

        if (categoria.equals("Todos")) {
            listaFiltrada.addAll(listaOriginal);
        } else {
            for (Servicio servicio : listaOriginal) {
                if (servicio.getCategoria() != null && servicio.getCategoria().equalsIgnoreCase(categoria)) {
                    listaFiltrada.add(servicio);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ServicioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_servicio_cliente, parent, false);
        return new ServicioViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ServicioViewHolder holder, int position) {
        Servicio servicio = listaFiltrada.get(position);

        holder.tvNombre.setText(servicio.getNombre());
        holder.tvDescripcion.setText(servicio.getDescripcion());
        holder.tvCategoriaDuracion.setText(servicio.getCategoria() + " • " + servicio.getDuracionHoras() + " hrs");
        holder.tvPrecio.setText(String.format("$%.2f", servicio.getPrecio()));

        // Acción al presionar el botón de reservar
        holder.btnReservar.setOnClickListener(v -> abrirDialogoReserva(v.getContext(), servicio));
    }

    private void abrirDialogoReserva(Context context, Servicio servicio) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_reservar, null);

        TextView tvTitulo = dialogView.findViewById(R.id.tvReservarTituloServicio);
        EditText etFecha = dialogView.findViewById(R.id.etReservarFecha);
        EditText etCantidad = dialogView.findViewById(R.id.etReservarCantidadPersonas);
        TextView tvPromoAplicada = dialogView.findViewById(R.id.tvReservarPromoAplicada);
        TextView tvPrecioTotal = dialogView.findViewById(R.id.tvReservarPrecioTotal);
        Button btnConfirmar = dialogView.findViewById(R.id.btnConfirmarReserva);

        tvTitulo.setText("Reservar: " + servicio.getNombre());

        PromocionDAO promocionDAO = new PromocionDAO(context);

        // Recalcula el precio (con promo si aplica) cada vez que cambia fecha o cantidad
        Runnable recalcular = () -> {
            String fecha = etFecha.getText().toString().trim();
            int cantidad = parseCantidad(etCantidad.getText().toString().trim());

            if (fecha.isEmpty() || cantidad <= 0) {
                tvPromoAplicada.setText("");
                tvPrecioTotal.setText(String.format(Locale.getDefault(), "Total: $%.2f", 0.0));
                return;
            }

            Promocion promoVigente = promocionDAO.obtenerPromocionVigente(servicio.getId(), fecha);
            double precioBase = servicio.getPrecio() * cantidad;

            if (promoVigente != null) {
                double descuento = promoVigente.getPorcentajeDescuento();
                double precioFinal = precioBase * (1 - (descuento / 100.0));
                tvPromoAplicada.setText("✓ Promoción aplicada: " + promoVigente.getNombre() + " (-" + descuento + "%)");
                tvPrecioTotal.setText(String.format(Locale.getDefault(), "Total: $%.2f", precioFinal));
            } else {
                tvPromoAplicada.setText("");
                tvPrecioTotal.setText(String.format(Locale.getDefault(), "Total: $%.2f", precioBase));
            }
        };

        etFecha.setFocusable(false);
        etFecha.setClickable(true);
        etFecha.setOnClickListener(v -> mostrarSelectorFecha(context, etFecha, recalcular));

        etCantidad.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { recalcular.run(); }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        btnConfirmar.setOnClickListener(v -> {
            String fecha = etFecha.getText().toString().trim();
            int cantidad = parseCantidad(etCantidad.getText().toString().trim());

            if (fecha.isEmpty()) {
                Toast.makeText(context, "Selecciona la fecha del tour", Toast.LENGTH_SHORT).show();
                return;
            }
            if (cantidad <= 0) {
                Toast.makeText(context, "La cantidad de personas debe ser mayor a 0", Toast.LENGTH_SHORT).show();
                return;
            }
            if (esFechaPasada(fecha)) {
                Toast.makeText(context, "La fecha del tour no puede ser anterior a hoy", Toast.LENGTH_SHORT).show();
                return;
            }

            ReservaDAO reservaDAO = new ReservaDAO(context);
            String clienteRealId = reservaDAO.obtenerClienteIdPorUsuario(usuarioId);

            if (clienteRealId == null) {
                Toast.makeText(context, "Error: No se encontró el perfil de cliente para este usuario", Toast.LENGTH_SHORT).show();
                return;
            }

            Promocion promoVigente = promocionDAO.obtenerPromocionVigente(servicio.getId(), fecha);
            double precioBase = servicio.getPrecio() * cantidad;
            double precioTotal = (promoVigente != null)
                    ? precioBase * (1 - (promoVigente.getPorcentajeDescuento() / 100.0))
                    : precioBase;
            String promocionId = (promoVigente != null) ? promoVigente.getId() : null;

            Reserva nuevaReserva = new Reserva(
                    null,
                    clienteRealId,
                    servicio.getId(),
                    promocionId,
                    fecha,
                    cantidad,
                    precioTotal,
                    "pendiente_pago",
                    null,
                    null,
                    String.valueOf(System.currentTimeMillis())
            );

            long resultado = reservaDAO.insertarReserva(nuevaReserva);
            new com.example.turismochiriqui.data.remote.SyncManager(context).subir("reservas", nuevaReserva.getId(), nuevaReserva);

            if (resultado != -1) {
                Toast.makeText(context, "¡Reserva generada con éxito!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                if (context instanceof HomeActivity) {
                    ((HomeActivity) context).irAMisReservas();
                }
            } else {
                Toast.makeText(context, "Error al generar la reserva", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }

    private void mostrarSelectorFecha(Context context, EditText campoFecha, Runnable alSeleccionar) {
        Calendar calendario = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                context,
                (view, year, month, dayOfMonth) -> {
                    String mesFormateado = (month + 1 < 10) ? "0" + (month + 1) : String.valueOf(month + 1);
                    String diaFormateado = (dayOfMonth < 10) ? "0" + dayOfMonth : String.valueOf(dayOfMonth);
                    campoFecha.setText(year + "-" + mesFormateado + "-" + diaFormateado);
                    alSeleccionar.run();
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        );

        // No permitir seleccionar fechas anteriores a hoy
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private boolean esFechaPasada(String fechaYYYYMMDD) {
        String hoy = new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new java.util.Date());
        return fechaYYYYMMDD.compareTo(hoy) < 0;
    }

    private int parseCantidad(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public int getItemCount() {
        return listaFiltrada.size();
    }

    public static class ServicioViewHolder extends RecyclerView.ViewHolder {
        public TextView tvNombre, tvDescripcion, tvCategoriaDuracion, tvPrecio;
        public Button btnReservar;

        public ServicioViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvClienteServicioNombre);
            tvDescripcion = itemView.findViewById(R.id.tvClienteServicioDescripcion);
            tvCategoriaDuracion = itemView.findViewById(R.id.tvClienteServicioCategoria);
            tvPrecio = itemView.findViewById(R.id.tvClienteServicioPrecio);
            btnReservar = itemView.findViewById(R.id.btnClienteReservar);
        }
    }
}