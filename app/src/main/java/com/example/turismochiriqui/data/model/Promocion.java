package com.example.turismochiriqui.data.model;

public class Promocion {

    private String id;
    private String servicioId;   // FK -> Servicio (a qué tour aplica)
    private String nombre;
    private String descripcion;
    private double porcentajeDescuento;
    private String fechaInicio;
    private String fechaFin;

    public Promocion() {
        // Constructor vacío requerido por Firebase Firestore
    }

    public Promocion(String id, String servicioId, String nombre, String descripcion,
                     double porcentajeDescuento, String fechaInicio, String fechaFin) {
        this.id = id;
        this.servicioId = servicioId;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.porcentajeDescuento = porcentajeDescuento;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getServicioId() { return servicioId; }
    public void setServicioId(String servicioId) { this.servicioId = servicioId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getPorcentajeDescuento() { return porcentajeDescuento; }
    public void setPorcentajeDescuento(double porcentajeDescuento) { this.porcentajeDescuento = porcentajeDescuento; }

    public String getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(String fechaInicio) { this.fechaInicio = fechaInicio; }

    public String getFechaFin() { return fechaFin; }
    public void setFechaFin(String fechaFin) { this.fechaFin = fechaFin; }
}
