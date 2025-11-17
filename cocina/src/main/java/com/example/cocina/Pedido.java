package com.example.cocina;

import com.google.gson.annotations.SerializedName;
import java.util.Date;
import java.util.List;

public class Pedido {
    @SerializedName("_id")
    private String id;

    private int numeroMesa;
    private double total;
    private List<Producto> productos;
    private Date fecha;
    private String estado;

    public String getId() {
        return id;
    }
    public int getNumeroMesa() {
        return numeroMesa;
    }
    public List<Producto> getProductos() {
        return productos;
    }
    public String getEstado() {
        return estado;
    }
}
