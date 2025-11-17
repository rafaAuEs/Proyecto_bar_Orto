package com.example.proyecto_bar_auto_comanda_movil;

import java.io.Serializable;//?

public class Producto implements Serializable{//?

    private String nombre;
    private double precio;
    private int imagenId;

    // Constructor
    public Producto(String nombre, double precio, int imagenId) {
        this.nombre = nombre;
        this.precio = precio;
        this.imagenId = imagenId;
    }

    // Getters
    public String getNombre() {
        return nombre;
    }
    public double getPrecio() {
        return precio;
    }
    public int getImagenId() {
        return imagenId;
    }
}