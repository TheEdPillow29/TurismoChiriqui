package com.example.turismochiriqui.features.cliente;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.turismochiriqui.R;
import com.example.turismochiriqui.data.local.ReservaDAO;
import com.example.turismochiriqui.data.model.Reserva;

import java.util.List;

public class MisReservasFragment extends Fragment {

    private RecyclerView rvMisReservas;
    private MisReservasAdapter adaptador;
    private ReservaDAO reservaDAO;
    private String usuarioId;

    private Reserva reservaSeleccionadaParaPago;
    private ActivityResultLauncher<String> imagePickerLauncher;

    public static MisReservasFragment newInstance(String usuarioId) {
        MisReservasFragment fragment = new MisReservasFragment();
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

        // Inicializar el selector de imágenes del dispositivo
        imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null && reservaSeleccionadaParaPago != null) {
                procesarPagoYEnviarCorreo(reservaSeleccionadaParaPago, uri);
            } else {
                Toast.makeText(getContext(), "No se seleccionó ninguna imagen", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View vista = inflater.inflate(R.layout.fragment_mis_reservas, container, false);

        rvMisReservas = vista.findViewById(R.id.rvMisReservas);
        reservaDAO = new ReservaDAO(requireContext());

        rvMisReservas.setLayoutManager(new LinearLayoutManager(getContext()));

        // Configuramos el adaptador pasando la acción del botón de pago
        adaptador = new MisReservasAdapter(reserva -> {
            reservaSeleccionadaParaPago = reserva;
            // Abre la galería o gestor de archivos para seleccionar la captura de pago
            imagePickerLauncher.launch("image/*");
        });

        rvMisReservas.setAdapter(adaptador);

        cargarReservasDelCliente();

        return vista;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarReservasDelCliente();
    }

    private void cargarReservasDelCliente() {
        if (usuarioId != null) {
            // 1. Obtener el ID real de la tabla 'clientes' usando el usuarioId del Intent
            String clienteRealId = reservaDAO.obtenerClienteIdPorUsuario(usuarioId);

            if (clienteRealId != null) {
                // 2. Consultar las reservas usando el ID correcto del cliente
                List<Reserva> lista = reservaDAO.obtenerReservasPorCliente(clienteRealId);
                if (lista != null) {
                    adaptador.setDatos(lista);
                }
            }
        }
    }

    private void procesarPagoYEnviarCorreo(Reserva reserva, Uri imageUri) {
        // 1. Usar el método que ya tienes en tu ReservaDAO para guardar la captura y cambiar el estado
        int filasAfectadas = reservaDAO.subirComprobante(reserva.getId(), imageUri.toString());

        if (filasAfectadas > 0) {
            // Reflejamos el mismo cambio en el objeto y lo subimos a Firebase
            reserva.setCapturaPagoUrl(imageUri.toString());
            reserva.setEstado("pago_por_validar");
            new com.example.turismochiriqui.data.remote.SyncManager(requireContext()).subir("reservas", reserva.getId(), reserva);

            Toast.makeText(getContext(), "¡Comprobante adjuntado! Estado: pago_por_validar", Toast.LENGTH_SHORT).show();
            cargarReservasDelCliente(); // Refresca la lista visualmente
        } else {
            Toast.makeText(getContext(), "Error al actualizar la reserva en la base de datos", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Construir la estructura JSON de la reserva para el correo
        String jsonReserva = "{\n" +
                "  \"idReserva\": \"" + reserva.getId() + "\",\n" +
                "  \"clienteId\": \"" + reserva.getClienteId() + "\",\n" +
                "  \"servicioId\": \"" + reserva.getServicioId() + "\",\n" +
                "  \"fechaTour\": \"" + reserva.getFechaTour() + "\",\n" +
                "  \"cantidadPersonas\": " + reserva.getCantidadPersonas() + ",\n" +
                "  \"precioTotal\": " + reserva.getPrecioTotal() + ",\n" +
                "  \"estado\": \"pago_por_validar\"\n" +
                "}";

        // 3. Crear el Intent para enviar el correo al Administrador con la imagen adjunta y el JSON
        Intent emailIntent = new Intent(Intent.ACTION_SEND);
        emailIntent.setType("image/*");
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{"admin@turismochiriqui.com"}); // Correo del admin
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Comprobante de Pago - Reserva ID: " + reserva.getId());
        emailIntent.putExtra(Intent.EXTRA_TEXT, "Hola Administrador,\n\nUn cliente ha realizado el pago de su reserva. Adjunto la captura del comprobante y los detalles de la transacción en formato JSON:\n\n" + jsonReserva);
        emailIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
        emailIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); // Concede permiso temporal a Gmail para leer la imagen

        try {
            startActivity(Intent.createChooser(emailIntent, "Enviar comprobante usando..."));
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error: No hay aplicaciones de correo instaladas.", Toast.LENGTH_LONG).show();
        }
    }
}