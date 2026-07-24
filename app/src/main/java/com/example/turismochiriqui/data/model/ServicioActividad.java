package com.example.turismochiriqui.data.model;

public class ServicioActividad {

    private String id;
    private String servicioId;    // FK -> Servicio
    private String actividadId;   // FK -> Actividad
    private String horaInicio;    // "07:00 AM"
    private int orden;            // secuencia dentro del itinerario

    public ServicioActividad() {
        // Constructor vacío requerido por Firebase Firestore
    }

    public ServicioActividad(String id, String servicioId, String actividadId,
                             String horaInicio, int orden) {
        this.id = id;
        this.servicioId = servicioId;
        this.actividadId = actividadId;
        this.horaInicio = horaInicio;
        this.orden = orden;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getServicioId() { return servicioId; }
    public void setServicioId(String servicioId) { this.servicioId = servicioId; }

    public String getActividadId() { return actividadId; }
    public void setActividadId(String actividadId) { this.actividadId = actividadId; }

    public String getHoraInicio() { return horaInicio; }
    public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }

    public int getOrden() { return orden; }
    public void setOrden(int orden) { this.orden = orden; }
}

