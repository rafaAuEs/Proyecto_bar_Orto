package com.example.cocina;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.List;

public class HelloController {

    @FXML
    private VBox pedidosContainer; // Este es el VBox que definimos en el FXML

    private ApiService apiService;

    // El método initialize() se ejecuta automáticamente cuando se carga la vista
    @FXML
    public void initialize() {
        // 1. Configurar Retrofit para que apunte a nuestro servidor
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://192.168.43.151:3000/") // Ip magica localhost Ip movil 192.168.43.151
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);

        //  Crear un temporizador que llame a la API cada 5 segundos
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(5), event -> {
            System.out.println("Actualizando pedidos...");
            cargarPedidosPendientes();
        }));
        timeline.setCycleCount(Timeline.INDEFINITE); // Para que se repita indefinidamente
        timeline.play();

        //  Cargar los pedidos por primera vez al iniciar la aplicación
        cargarPedidosPendientes();
    }

    private void cargarPedidosPendientes() {
        apiService.getPedidosPendientes().enqueue(new Callback<List<Pedido>>() {
            @Override
            public void onResponse(Call<List<Pedido>> call, Response<List<Pedido>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Pedido> pedidos = response.body();
                    Platform.runLater(() -> actualizarVista(pedidos));
                } else {
                    System.err.println("Error al cargar pedidos: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Pedido>> call, Throwable t) {
                System.err.println("Error de red al cargar pedidos: " + t.getMessage());
            }
        });
    }

    private void actualizarVista(List<Pedido> pedidos) {
        pedidosContainer.getChildren().clear(); // Limpiamos la lista para repintarla

        if (pedidos.isEmpty()) {
            Label noPedidosLabel = new Label("No hay pedidos pendientes.");
            noPedidosLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
            noPedidosLabel.setTextFill(Color.WHITE);
            pedidosContainer.getChildren().add(noPedidosLabel);
            return;
        }

        for (Pedido pedido : pedidos) {
            // Por cada pedido, creamos una "tarjeta" visual
            VBox pedidoCard = new VBox(10);
            pedidoCard.setPadding(new Insets(15));
            pedidoCard.setStyle("-fx-background-color: #424242; -fx-background-radius: 10;");

            Label mesaLabel = new Label("Mesa: " + pedido.getNumeroMesa());
            mesaLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
            mesaLabel.setTextFill(Color.ORANGE);

            VBox productosBox = new VBox(5);
            for (Producto producto : pedido.getProductos()) {
                Label productoLabel = new Label("- " + producto.getNombre());
                productoLabel.setFont(Font.font(18));
                productoLabel.setTextFill(Color.WHITE);
                productosBox.getChildren().add(productoLabel);
            }

            Button completarBtn = new Button("Marcar como Servido");
            completarBtn.setFont(Font.font(16));
            completarBtn.setOnAction(event -> marcarComoServido(pedido.getId()));

            pedidoCard.getChildren().addAll(mesaLabel, productosBox, completarBtn);
            pedidosContainer.getChildren().add(pedidoCard);
        }
    }

    private void marcarComoServido(String pedidoId) {
        apiService.marcarComoServido(pedidoId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    System.out.println("Pedido " + pedidoId + " marcado como servido.");
                    // Refrescamos la lista inmediatamente para que desaparezca de la pantalla
                    cargarPedidosPendientes();
                } else {
                    System.err.println("Error al marcar como servido: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                System.err.println("Error de red al marcar como servido: " + t.getMessage());
            }
        });
    }
}
