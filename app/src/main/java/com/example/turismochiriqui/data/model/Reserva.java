package com.example.turismochiriqui.data.model;

public class Reserva {

    private String id;
    private String clienteId;      // FK -> Cliente
    private String servicioId;     // FK -> Servicio
    private String promocionId;    // FK -> Promocion, NULLABLE
    private String fechaTour;
    private int cantidadPersonas;
    private double precioTotal;
    private String estado;         // pendiente_pago / pago_por_validar / confirmada / cancelada
    private String capturaPagoUrl;
    private String jsonTransaccion;
    private String fechaCreacionReserva;

    public Reserva() {
        // Constructor vacío requerido por Firebase Firestore
    }

    public Reserva(String id, String clienteId, String servicioId, String promocionId,
                   String fechaTour, int cantidadPersonas, double precioTotal, String estado,
                   String capturaPagoUrl, String jsonTransaccion, String fechaCreacionReserva) {
        this.id = id;
        this.clienteId = clienteId;
        this.servicioId = servicioId;
        this.promocionId = promocionId;
        this.fechaTour = fechaTour;
        this.cantidadPersonas = cantidadPersonas;
        this.precioTotal = precioTotal;
        this.estado = estado;
        this.capturaPagoUrl = capturaPagoUrl;
        this.jsonTransaccion = jsonTransaccion;
        this.fechaCreacionReserva = fechaCreacionReserva;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getClienteId() { return clienteId; }
    public void setClienteId(String clienteId) { this.clienteId = clienteId; }

    public String getServicioId() { return servicioId; }
    public void setServicioId(String servicioId) { this.servicioId = servicioId; }

    public String getPromocionId() { return promocionId; }
    public void setPromocionId(String promocionId) { this.promocionId = promocionId; }

    public String getFechaTour() { return fechaTour; }
    public void setFechaTour(String fechaTour) { this.fechaTour = fechaTour; }

    public int getCantidadPersonas() { return cantidadPersonas; }
    public void setCantidadPersonas(int cantidadPersonas) { this.cantidadPersonas = cantidadPersonas; }

    public double getPrecioTotal() { return precioTotal; }
    public void setPrecioTotal(double precioTotal) { this.precioTotal = precioTotal; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getCapturaPagoUrl() { return capturaPagoUrl; }
    public void setCapturaPagoUrl(String capturaPagoUrl) { this.capturaPagoUrl = capturaPagoUrl; }

    public String getJsonTransaccion() { return jsonTransaccion; }
    public void setJsonTransaccion(String jsonTransaccion) { this.jsonTransaccion = jsonTransaccion; }

    public String getFechaCreacionReserva() { return fechaCreacionReserva; }
    public void setFechaCreacionReserva(String fechaCreacionReserva) { this.fechaCreacionReserva = fechaCreacionReserva; }
}
