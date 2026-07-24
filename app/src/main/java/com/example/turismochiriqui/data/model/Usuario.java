package com.example.turismochiriqui.data.model;

public class Usuario {

    private String id;
    private String email;
    private String password;
    private String rolId;   // FK -> Rol

    public Usuario() {
        // Constructor vacío requerido por Firebase Firestore
    }

    public Usuario(String id, String email, String password, String rolId) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.rolId = rolId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRolId() { return rolId; }
    public void setRolId(String rolId) { this.rolId = rolId; }
}
