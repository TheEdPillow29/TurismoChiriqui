package com.example.turismochiriqui.data.model;

public class Servicio {

    private String id;
    private String nombre;
    private String descripcion;
    private String categoria;     // Montaña / Playa / Isla / Cultural
    private int duracionHoras;
    private double precio;
    private int cupoMaximo;

    public Servicio() {
        // Constructor vacío requerido por Firebase Firestore
    }

    public Servicio(String id, String nombre, String descripcion, String categoria,
                    int duracionHoras, double precio, int cupoMaximo) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.duracionHoras = duracionHoras;
        this.precio = precio;
        this.cupoMaximo = cupoMaximo;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public int getDuracionHoras() { return duracionHoras; }
    public void setDuracionHoras(int duracionHoras) { this.duracionHoras = duracionHoras; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getCupoMaximo() { return cupoMaximo; }
    public void setCupoMaximo(int cupoMaximo) { this.cupoMaximo = cupoMaximo; }
}