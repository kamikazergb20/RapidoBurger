package com.brayan.rapidoburger.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.brayan.rapidoburger.R;
import com.brayan.rapidoburger.models.Producto;

import java.util.List;

public class AdminProductoAdapter extends RecyclerView.Adapter<AdminProductoAdapter.ViewHolder> {

    private Context context;
    private List<Producto> productos;
    private OnEliminarListener listener;

    public interface OnEliminarListener {
        void onEliminar(Producto producto, int position);
    }

    public AdminProductoAdapter(Context context, List<Producto> productos, OnEliminarListener listener) {
        this.context   = context;
        this.productos = productos;
        this.listener  = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_admin_producto, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Producto p = productos.get(position);
        holder.tvNombre.setText(p.getNombre());
        holder.tvCategoria.setText(p.getCategoria());
        holder.tvPrecio.setText("S/ " + String.format("%.2f", p.getPrecio()));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(p, position));
    }

    @Override
    public int getItemCount() { return productos.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvCategoria, tvPrecio, btnEliminar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre    = itemView.findViewById(R.id.tvNombreAdmin);
            tvCategoria = itemView.findViewById(R.id.tvCategoriaAdmin);
            tvPrecio    = itemView.findViewById(R.id.tvPrecioAdmin);
            btnEliminar = itemView.findViewById(R.id.btnEliminarAdmin);
        }
    }
}
