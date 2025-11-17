package com.example.proyecto_bar_auto_comanda_movil;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

public class AdaptadorResumen extends RecyclerView.Adapter<AdaptadorResumen.ResumenViewHolder> {

    private final List<Producto> listaProductos;
    private final Context context;

    public AdaptadorResumen(Context context, List<Producto> listaProductos) {
        this.context = context;
        this.listaProductos = listaProductos;
    }

    @NonNull
    @Override
    public ResumenViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_producto_resumen, parent, false);
        return new ResumenViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResumenViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);
        holder.nombreProducto.setText(producto.getNombre());
        holder.precioProducto.setText(String.format(Locale.getDefault(), "%.2f €", producto.getPrecio()));
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    public static class ResumenViewHolder extends RecyclerView.ViewHolder {
        TextView nombreProducto;
        TextView precioProducto;

        public ResumenViewHolder(@NonNull View itemView) {
            super(itemView);
            nombreProducto = itemView.findViewById(R.id.nombreProductoResumen);
            precioProducto = itemView.findViewById(R.id.precioProductoResumen);
        }
    }
}

