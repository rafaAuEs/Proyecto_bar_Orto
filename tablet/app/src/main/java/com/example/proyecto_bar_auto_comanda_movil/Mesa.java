package com.example.proyecto_bar_auto_comanda_movil;

public class Mesa {
    private int numero;
    private String estado;

    // Getters para que Retrofit/Gson pueda acceder a los datos
    public int getNumero() {
        return numero;
    }

    public String getEstado() {
        return estado;
    }
}
