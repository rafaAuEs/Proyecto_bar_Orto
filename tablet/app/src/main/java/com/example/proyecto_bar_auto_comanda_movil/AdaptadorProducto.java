package com.example.proyecto_bar_auto_comanda_movil;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class AdaptadorProducto extends RecyclerView.Adapter<AdaptadorProducto.ProductoViewHolder> {

    private List<Producto> listaProductos;
    private Context context;

    // Constructor del adaptador
    public AdaptadorProducto(Context context, List<Producto> listaProductos) {
        this.context = context;
        this.listaProductos = listaProductos;
    }

    //Llama a este método para crear una nueva vista de elemento.
    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(view);
    }
    //Llama a este método para vincular los datos de un producto (de la lista)
    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);

        // Asignamos los datos del producto a los elementos del layout
        holder.nombreProducto.setText(producto.getNombre());
        // Formateamos el precio para que siempre muestre dos decimales
        holder.precioProducto.setText(String.format(Locale.getDefault(), "%.2f €", producto.getPrecio()));
        holder.imagenProducto.setImageResource(producto.getImagenId());

        // Configuramos el evento click para el botón "Añadir"
        holder.btnAnadir.setOnClickListener(v -> {
            GestorCarrito.getInstancia().agregarProducto(producto);
            Toast.makeText(context, "Añadido: " + producto.getNombre(), Toast.LENGTH_SHORT).show();
        });
    }

    //Devuelve el número total de elementos en la lista.
    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    public static class ProductoViewHolder extends RecyclerView.ViewHolder {
        ImageView imagenProducto;
        TextView nombreProducto;
        TextView precioProducto;
        Button btnAnadir;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            // Vinculamos las variables con los IDs del layout item_producto.xml
            imagenProducto = itemView.findViewById(R.id.imagenProducto);
            nombreProducto = itemView.findViewById(R.id.nombreProducto);
            precioProducto = itemView.findViewById(R.id.precioProducto);
            btnAnadir = itemView.findViewById(R.id.btnAnadirProducto);
        }
    }
}
