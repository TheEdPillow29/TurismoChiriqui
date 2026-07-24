package com.example.turismochiriqui.features.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.local.ReservaDAO;
import com.example.turismochiriqui.data.model.Reserva;

import java.util.List;

public class AdminReservasFragment extends Fragment {

    private RecyclerView rvAdminReservas;
    private AdminReservasAdapter adaptador;
    private ReservaDAO reservaDAO;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View vista = inflater.inflate(R.layout.fragment_admin_reservas, container, false);

        rvAdminReservas = vista.findViewById(R.id.rvAdminReservas);
        reservaDAO = new ReservaDAO(requireContext());

        rvAdminReservas.setLayoutManager(new LinearLayoutManager(getContext()));

        adaptador = new AdminReservasAdapter(reserva -> {
            confirmarPagoYNotificarCliente(reserva);
        });

        rvAdminReservas.setAdapter(adaptador);

        cargarReservasPendientes();

        return vista;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarReservasPendientes();
    }

    private void cargarReservasPendientes() {
        List<Reserva> lista = reservaDAO.obtenerTodasLasReservas();
        if (lista != null) {
            adaptador.setDatos(lista);
        }
    }

    private void confirmarPagoYNotificarCliente(Reserva reserva) {
        // 1. Cambiar el estado al ciclo final en SQLite: "completada"
        int filasAfectadas = reservaDAO.actualizarEstadoReserva(reserva.getId(), "completada");

        if (filasAfectadas > 0) {
            // 2. Reflejar el mismo cambio en el objeto y subirlo a Firebase
            reserva.setEstado("completada");
            new com.example.turismochiriqui.data.remote.SyncManager(requireContext()).subir("reservas", reserva.getId(), reserva);

            Toast.makeText(getContext(), "¡Reserva marcada como completada!", Toast.LENGTH_SHORT).show();
            cargarReservasPendientes(); // Refrescar lista
        } else {
            Toast.makeText(getContext(), "Error al actualizar la base de datos", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Obtener el correo electrónico del cliente desde la base de datos
        String emailCliente = reservaDAO.obtenerEmailCliente(reserva.getClienteId());

        if (emailCliente == null || emailCliente.isEmpty()) {
            Toast.makeText(getContext(), "Estado actualizado, pero el cliente no tiene un correo registrado.", Toast.LENGTH_LONG).show();
            return;
        }

        // 3. Generar el JSON de confirmación de pago
        String jsonConfirmacion = "{\n" +
                "  \"idReserva\": \"" + reserva.getId() + "\",\n" +
                "  \"servicioId\": \"" + reserva.getServicioId() + "\",\n" +
                "  \"fechaTour\": \"" + reserva.getFechaTour() + "\",\n" +
                "  \"cantidadPersonas\": " + reserva.getCantidadPersonas() + ",\n" +
                "  \"precioTotal\": " + reserva.getPrecioTotal() + ",\n" +
                "  \"estadoFinal\": \"completada\",\n" +
                "  \"mensaje\": \"Pago verificado y validado exitosamente por la administración.\"\n" +
                "}";

        // 4. Enviar el correo mediante un Intent al cliente
        Intent emailIntent = new Intent(Intent.ACTION_SEND);
        emailIntent.setType("message/rfc822"); // Formato para correo de texto
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{emailCliente});
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "¡Pago Confirmado! - Reserva Turismo Chiriquí");
        emailIntent.putExtra(Intent.EXTRA_TEXT, "Estimado cliente,\n\nSu pago ha sido verificado y su reserva ha sido completada con éxito.\n\nA continuación, los detalles de su transacción en formato JSON:\n\n" + jsonConfirmacion);

        try {
            startActivity(Intent.createChooser(emailIntent, "Enviar correo de confirmación usando..."));
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error: No hay aplicaciones de correo instaladas.", Toast.LENGTH_LONG).show();
        }
    }
}