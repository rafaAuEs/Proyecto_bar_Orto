package com.example.proyecto_bar_auto_comanda_movil;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MenuMesa extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_mesa);

        Button btnMesa1 = findViewById(R.id.btnMesa1);
        Button btnMesa2 = findViewById(R.id.btnMesa2);
        Button btnMesa3 = findViewById(R.id.btnMesa3);
        Button btnMesa4 = findViewById(R.id.btnMesa4);
        Button btnMesa5 = findViewById(R.id.btnMesa5);

        // Un listener genérico para todos los botones
        View.OnClickListener listenerDeMesas = v -> {
            Button botonPulsado = (Button) v;
            String textoDelBoton = botonPulsado.getText().toString(); // Ej: "Mesa 5"
            // Extraemos solo el número
            int numeroDeMesa = Integer.parseInt(textoDelBoton.replaceAll("[^0-9]", ""));

            // Abrimos la pantalla de pedido, pasándole el número
            abrirMenuDePedidos(numeroDeMesa);
        };

        // Asignamos el listener a cada botón
        btnMesa1.setOnClickListener(listenerDeMesas);
        btnMesa2.setOnClickListener(listenerDeMesas);
        btnMesa3.setOnClickListener(listenerDeMesas);
        btnMesa4.setOnClickListener(listenerDeMesas);
        btnMesa5.setOnClickListener(listenerDeMesas);
    }

    private void abrirMenuDePedidos(int numeroMesa) {
        Intent intent = new Intent(MenuMesa.this, MenuPedido.class);
        intent.putExtra("NUMERO_MESA", numeroMesa);
        startActivity(intent);
    }
}
