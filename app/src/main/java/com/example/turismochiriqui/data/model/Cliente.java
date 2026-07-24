package com.example.turismochiriqui.data.model;

public class Cliente {

    private String id;
    private String usuarioId;   // FK -> Usuario, NULLABLE (alta manual del Admin no requiere login)
    private String nombre;
    private String telefono;
    private String email;
    private String fechaRegistro;

    public Cliente() {
        // Constructor vacío requerido por Firebase Firestore
    }

    public Cliente(String id, String usuarioId, String nombre, String telefono,
                   String email, String fechaRegistro) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.fechaRegistro = fechaRegistro;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
