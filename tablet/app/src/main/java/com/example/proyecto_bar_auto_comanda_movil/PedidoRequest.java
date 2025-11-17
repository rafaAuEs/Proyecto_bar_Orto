package com.example.proyecto_bar_auto_comanda_movil;

import java.util.List;

public class PedidoRequest {

    private int numeroMesa;
    private double total;
    private List<Producto> productos; // Producto ya es Serializable.

    // Constructor
    public PedidoRequest(int numeroMesa, double total, List<Producto> productos) {
        this.numeroMesa = numeroMesa;
        this.total = total;
        this.productos = productos;
    }
}