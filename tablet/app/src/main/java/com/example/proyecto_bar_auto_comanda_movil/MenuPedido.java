package com.example.proyecto_bar_auto_comanda_movil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.appcompat.app.AppCompatActivity;


import java.util.ArrayList;
import java.util.List;

public class MenuPedido extends AppCompatActivity {

    private int numeroDeMesaRecibido;

    private RecyclerView recyclerPlatos, recyclerBebidas, recyclerPostres;
    private AdaptadorProducto adaptadorPlatos, adaptadorBebidas, adaptadorPostres;
    private List<Producto> listaPlatos, listaBebidas, listaPostres;

    private Button btnFactura, btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu_pedido);
        GestorCarrito.getInstancia().limpiarCarrito();//?
        recibirNumeroDeMesa();//?
        inicializarVistas();//?
        inicializarDatosDeEjemplo();//?
        configurarAdaptadores();//?
        configurarBotones();//?
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Intent intentRecibido = getIntent();
        numeroDeMesaRecibido = intentRecibido.getIntExtra("NUMERO_MESA", 0);
        TextView titulo = findViewById(R.id.menuPedidoTitulo);
        if (numeroDeMesaRecibido != 0) {
            titulo.setText("Pedido Mesa " + numeroDeMesaRecibido);
        } else {
            Toast.makeText(this, "Error: No se ha sleccionado una mesa.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
    }
    private void recibirNumeroDeMesa() {//?
        Intent intentRecibido = getIntent();
        numeroDeMesaRecibido = intentRecibido.getIntExtra("NUMERO_MESA", 0);

        TextView titulo = findViewById(R.id.menuPedidoTitulo);
        if (numeroDeMesaRecibido != 0) {
            titulo.setText("Pedido Mesa " + numeroDeMesaRecibido);
        } else {
            Toast.makeText(this, "Error: No se ha sleccionado una mesa.", Toast.LENGTH_LONG).show();
            finish();
        }
    }
    private void inicializarVistas() {//?
        recyclerPlatos = findViewById(R.id.recyclerPlatos);
        recyclerBebidas = findViewById(R.id.recyclerBebidas);
        recyclerPostres = findViewById(R.id.recyclerPostres);
        btnFactura = findViewById(R.id.btnFacturaMenuPedido);
        btnVolver = findViewById(R.id.btnSalirMenuPedido);
    }
    private void configurarAdaptadores() {//?
        adaptadorPlatos = new AdaptadorProducto(this, listaPlatos);
        recyclerPlatos.setLayoutManager(new GridLayoutManager(this, 1));
        recyclerPlatos.setAdapter(adaptadorPlatos);

        adaptadorBebidas = new AdaptadorProducto(this, listaBebidas);
        recyclerBebidas.setLayoutManager(new GridLayoutManager(this, 1));
        recyclerBebidas.setAdapter(adaptadorBebidas);

        adaptadorPostres = new AdaptadorProducto(this, listaPostres);
        recyclerPostres.setLayoutManager(new GridLayoutManager(this, 1));
        recyclerPostres.setAdapter(adaptadorPostres);

    }
    private void configurarBotones() {//?
        btnVolver.setOnClickListener(v -> {
            Intent intent = new Intent(MenuPedido.this, MainActivity.class);
            startActivity(intent);
        });
        btnFactura.setOnClickListener(v -> {
            if (GestorCarrito.getInstancia().getProductosEnCarrito().isEmpty()) {
                Toast.makeText(MenuPedido.this, "Por favor, añada al menos un producto al carrito.", Toast.LENGTH_SHORT).show();
            } else {
                abrirPantallaDePago();
            }
        });
    }
    private void abrirPantallaDePago() {//?
        List<Producto> productosDelCarrito = GestorCarrito.getInstancia().getProductosEnCarrito();
        double totalFactura = GestorCarrito.getInstancia().getPrecioTotal();
        //Configurar Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                // Ip 192.168.43.151
                // la Ip magica 10.0.2.2
                .baseUrl("http://192.168.43.151:3000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        // crear una instancia de nuestro servidor de API
        ApiService apiService = retrofit.create(ApiService.class);

        //crear el objeto de la peticion con los datos del pedido
        PedidoRequest pedidoRequest = new PedidoRequest(numeroDeMesaRecibido, totalFactura, productosDelCarrito);

        // Realizar lallamada a la API de forma asincrona
        Toast.makeText(this, "Guardando pedido...", Toast.LENGTH_SHORT).show();
        apiService.crearPedido(pedidoRequest).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    //si el servidor confirma que el pedido se guardó
                    Toast.makeText(MenuPedido.this, "Pedido guardado correctamente", Toast.LENGTH_SHORT).show();

                    // entonces navegamos a la pantalla de pago.
                    Intent intent = new Intent(MenuPedido.this, MenuPagar.class);
                    intent.putExtra("NUMERO_MESA", numeroDeMesaRecibido);
                    intent.putExtra("LISTA_PRODUCTOS_CARRITO", (ArrayList<Producto>) GestorCarrito.getInstancia().getProductosEnCarrito());
                    startActivity(intent);
                } else {
                    Toast.makeText(MenuPedido.this, "Error del servidor: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(MenuPedido.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void inicializarDatosDeEjemplo() {
        listaPlatos = new ArrayList<>();
        listaPlatos.add(new Producto("Big Mac", 8.50, R.drawable.big_mac));

        listaBebidas = new ArrayList<>();
        listaBebidas.add(new Producto("Refresco de Cola", 2.50, R.drawable.coca_cola));

        listaPostres = new ArrayList<>();
        listaPostres.add(new Producto("Helado de chocolate", 3.50, R.drawable.helado_chocolate));
    }
}