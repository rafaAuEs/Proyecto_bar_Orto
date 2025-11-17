package com.example.proyecto_bar_auto_comanda_movil;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MenuPagar extends AppCompatActivity {

    private List<Producto> productosDelCarrito;
    private int numeroDeMesa;

    private TextView textoNumeroMesa, textoPrecioTotal;
    private RecyclerView recyclerResumenPedido;
    private AdaptadorResumen adaptadorResumen;
    private Button btnPagar, btnVolver;
    private ApiService apiService;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable chequeoEstadoPedido;
    private TextView textoEstadoPedido;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_pagar);

        Retrofit retrofit = new Retrofit.Builder()//Ip magica 10.0.2.2
                .baseUrl("http://192.168.43.151:3000/") //Ip red movil 192.168.43.151
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        Intent intent = getIntent();
        numeroDeMesa = intent.getIntExtra("NUMERO_MESA", 0);
        productosDelCarrito = (ArrayList<Producto>) intent.getSerializableExtra("LISTA_PRODUCTOS_CARRITO");

        if (productosDelCarrito == null) {
            productosDelCarrito = new ArrayList<>();
        }

        inicializarVistas();
        poblarDatos();
        configurarBotones();
        iniciarChequeoDeEstado();
    }

    private void inicializarVistas() {
        textoNumeroMesa = findViewById(R.id.textoNumeroMesa);
        textoPrecioTotal = findViewById(R.id.textoPrecioTotal);
        recyclerResumenPedido = findViewById(R.id.recyclerResumenPedido);
        btnPagar = findViewById(R.id.btnPagar);
        btnVolver = findViewById(R.id.btnVolverAPedido);
        textoEstadoPedido = findViewById(R.id.textoEstadoPedido);
    }

    private void poblarDatos() {
        textoNumeroMesa.setText(String.valueOf(numeroDeMesa));
        double total = GestorCarrito.getInstancia().getPrecioTotal(); // Usar el gestor es más fiable
        textoPrecioTotal.setText(String.format(Locale.getDefault(), "%.2f €", total));

        adaptadorResumen = new AdaptadorResumen(this, productosDelCarrito);
        recyclerResumenPedido.setLayoutManager(new LinearLayoutManager(this));
        recyclerResumenPedido.setAdapter(adaptadorResumen);
    }

    private void configurarBotones() {
        btnVolver.setOnClickListener(v -> finish());
        btnPagar.setEnabled(false);
        btnPagar.setText("Esperando a la cocina...");

        btnPagar.setOnClickListener(v -> {
            Toast.makeText(this, "¡Pedido para la mesa " + numeroDeMesa + " confirmado!", Toast.LENGTH_LONG).show();
            finalizarPedidoYVolverAlInicio();
        });
    }

    private void iniciarChequeoDeEstado() {
        chequeoEstadoPedido = new Runnable() {
            @Override
            public void run() {
                apiService.getEstadoPedidoPorMesa(numeroDeMesa).enqueue(new Callback<Pedido>() {
                    @Override
                    public void onResponse(Call<Pedido> call, Response<Pedido> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Pedido pedido = response.body();
                            String estado = pedido.getEstado();
                            textoEstadoPedido.setText("Estado: " + estado.toUpperCase());

                            if ("servido".equalsIgnoreCase(estado)) {
                                btnPagar.setEnabled(true);
                                btnPagar.setText("Pagar Factura");
                                handler.removeCallbacks(chequeoEstadoPedido);
                            } else {
                                handler.postDelayed(chequeoEstadoPedido, 5000);
                            }
                        } else {
                            textoEstadoPedido.setText("Estado: Buscando pedido...");
                            handler.postDelayed(chequeoEstadoPedido, 5000);
                        }
                    }

                    @Override
                    public void onFailure(Call<Pedido> call, Throwable t) {
                        textoEstadoPedido.setText("Estado: Error de conexión");
                        // En caso de fallo de red, reintentamos en 5 segundos.
                        handler.postDelayed(chequeoEstadoPedido, 5000);
                    }
                });
            }
        };
        // Lanzamos la tarea por primera vez
        handler.post(chequeoEstadoPedido);
    }
    @Override
    protected void onStop() {
        super.onStop();
        if (handler != null && chequeoEstadoPedido != null) {
            handler.removeCallbacks(chequeoEstadoPedido);
        }
    }

    private void finalizarPedidoYVolverAlInicio() {
        GestorCarrito.getInstancia().limpiarCarrito();
        Intent intent = new Intent(MenuPagar.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}