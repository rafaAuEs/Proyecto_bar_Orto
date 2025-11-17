package com.example.cocina;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

    // Llama a la ruta GET /pedidos/pendientes que creamos en el servidor
    @GET("pedidos/pendientes")
    Call<List<Pedido>> getPedidosPendientes();

    // Llama a la ruta PUT /pedidos/:id/servir para marcar un pedido como servido
    @PUT("pedidos/{id}/servir")
    Call<Void> marcarComoServido(@Path("id") String pedidoId);
}