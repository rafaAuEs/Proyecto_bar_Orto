package com.example.proyecto_bar_auto_comanda_movil;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.GET;
import retrofit2.http.Path;
import java.util.List;

public interface ApiService {

    @POST("pedidos")
    Call<Void> crearPedido(@Body PedidoRequest pedido);

    @GET("pedidos/mesa/{numero}")
    Call<Pedido> getEstadoPedidoPorMesa(@Path("numero") int numeroMesa);
}
