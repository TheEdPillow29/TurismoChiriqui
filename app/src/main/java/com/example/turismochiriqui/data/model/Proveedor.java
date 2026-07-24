package com.example.turismochiriqui.data.model;

public class Proveedor {

    private String id;
    private String nombre;
    private String tipoServicio;   // transporte / alimentación / guía / lanchas / hospedaje
    private String telefono;
    private String email;
    private String direccion;
    private String estado;         // activo / inactivo

    public Proveedor() {
        // Constructor vacío requerido por Firebase Firestore
    }

    public Proveedor(String id, String nombre, String tipoServicio, String telefono,
                     String email, String direccion, String estado) {
        this.id = id;
        this.nombre = nombre;
        this.tipoServicio = tipoServicio;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.estado = estado;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTipoServicio() { return tipoServicio; }
    public void setTipoServicio(String tipoServicio) { this.tipoServicio = tipoServicio; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
