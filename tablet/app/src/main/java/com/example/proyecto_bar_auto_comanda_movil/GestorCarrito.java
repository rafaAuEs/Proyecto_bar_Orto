package com.example.proyecto_bar_auto_comanda_movil;

import java.util.ArrayList;
import java.util.List;

public class GestorCarrito {

    private static GestorCarrito instancia;//instancia de clase
    private List<Producto> productosEnCarrito;

    // Constructor privado para que solo se pueda crear una instancia desde aquí
    private GestorCarrito() {
        productosEnCarrito = new ArrayList<>();
    }

    // Método público para obtener la única instancia de la clase
    public static synchronized GestorCarrito getInstancia() {
        if (instancia == null) {
            instancia = new GestorCarrito();
        }
        return instancia;
    }

    public void agregarProducto(Producto producto) {
        productosEnCarrito.add(producto);
    }

    public List<Producto> getProductosEnCarrito() {
        return productosEnCarrito;
    }

    public double getPrecioTotal() {
        double total = 0;
        for (Producto p : productosEnCarrito) {
            total += p.getPrecio();
        }
        return total;
    }

    // Método importante para empezar un nuevo pedido limpio
    public void limpiarCarrito() {
        productosEnCarrito.clear();
    }
}