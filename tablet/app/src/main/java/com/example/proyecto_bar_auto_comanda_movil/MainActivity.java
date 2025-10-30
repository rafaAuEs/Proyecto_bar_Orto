package com.example.proyecto_bar_auto_comanda_movil;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Button mainBtn1 = findViewById(R.id.mainBtn1);
        Button mainBtn2 = findViewById(R.id.mainBtn2);
        Button mainBtn3 = findViewById(R.id.mainBtn3);
        Button mainBtn4 = findViewById(R.id.mainBtn4);
        Button mainBtn5 = findViewById(R.id.mainBtn5);
        mainBtn1.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, menuPedido.class);
            startActivity(intent);
        });
        mainBtn2.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, menuPedido.class);
            startActivity(intent);
        });
        mainBtn3.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, menuPedido.class);
            startActivity(intent);
        });
        mainBtn4.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, menuPedido.class);
            startActivity(intent);
        });
        mainBtn5.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, menuPedido.class);
            startActivity(intent);
        });
    }
}