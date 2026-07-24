package com.example.turismochiriqui.data.model;

public class Actividad {

    private String id;
    private String nombre;       // "Subida en 4x4", "Almuerzo", "Snorkel"
    private String tipo;
    private String proveedorId;  // FK -> Proveedor

    public Actividad() {
        // Constructor vacío requerido por Firebase Firestore
    }

    public Actividad(String id, String nombre, String tipo, String proveedorId) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.proveedorId = proveedorId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getProveedorId() { return proveedorId; }
    public void setProveedorId(String proveedorId) { this.proveedorId = proveedorId; }
}
