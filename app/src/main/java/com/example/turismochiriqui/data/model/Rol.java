package com.example.turismochiriqui.data.model;

public class Rol {

    private String id;
    private String nombre;   // "Administrador" / "Cliente"

    public Rol() {
        // Constructor vacío requerido por Firebase Firestore
    }

    public Rol(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
