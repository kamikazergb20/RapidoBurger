package com.brayan.rapidoburger.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.brayan.rapidoburger.R;
import com.brayan.rapidoburger.models.Producto;
import com.bumptech.glide.Glide;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.ViewHolder> {

    private Context context;
    private List<Producto> carrito;
    private OnEliminarListener listener;

    private static final Map<String, String> imagenesProductos = new HashMap<>();
    static {
        imagenesProductos.put("Cheese Burger",
                "https://i.pinimg.com/1200x/8d/96/98/8d96980082e95bf36388bffb8fe4d0cd.jpg");
        imagenesProductos.put("Doble BBQ",
                "https://i.pinimg.com/736x/73/48/31/734831fa39342d6374f49748f6fd7147.jpg");
        imagenesProductos.put("Pollo Crispy",
                "https://i.pinimg.com/736x/b8/4f/2c/b84f2c860e5e47dff1f53300f7a65f68.jpg");
        imagenesProductos.put("Papas Fritas",
                "https://i.pinimg.com/1200x/3b/1c/d4/3b1cd4da41fcbcbdbab9dd911f200edf.jpg");
        imagenesProductos.put("Aros de Cebolla",
                "https://i.pinimg.com/1200x/54/a4/35/54a4354982e2b6b312511d76d6c38be6.jpg");
        imagenesProductos.put("Coca Cola",
                "https://i.pinimg.com/1200x/eb/fa/5f/ebfa5f89dff1d4bffcd5884be7557330.jpg");
        imagenesProductos.put("Limonada",
                "https://i.pinimg.com/1200x/0e/69/9f/0e699f0ca0099db8b9174a6c5d033177.jpg");
        imagenesProductos.put("Sundae Chocolate",
                "https://i.pinimg.com/1200x/92/d0/15/92d015a333d43932c4211262cebc1444.jpg");
        imagenesProductos.put("salchipapa",
                "https://i.pinimg.com/1200x/6b/1c/7a/6b1c7a5e0b6e202fcbdd3e5c66bad5e7.jpg");
    }

    public interface OnEliminarListener {
        void onEliminar(int position);
    }

    public CarritoAdapter(Context context, List<Producto> carrito, OnEliminarListener listener) {
        this.context  = context;
        this.carrito  = carrito;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_carrito, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Producto p = carrito.get(position);
        holder.tvNombre.setText(p.getNombre());
        holder.tvPrecio.setText("S/ " + String.format("%.2f", p.getPrecio()));

        String urlImagen = imagenesProductos.get(p.getNombre());
        if (urlImagen != null) {
            Glide.with(context)
                    .load(urlImagen)
                    .centerCrop()
                    .placeholder(R.color.orange_light)
                    .into(holder.imgCarrito);
        } else {
            holder.imgCarrito.setImageResource(R.color.orange_light);
        }

        holder.tvEliminar.setOnClickListener(v -> listener.onEliminar(position));
    }

    @Override
    public int getItemCount() {
        return carrito.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvPrecio, tvEliminar;
        ImageView imgCarrito;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre   = itemView.findViewById(R.id.tvNombreCarrito);
            tvPrecio   = itemView.findViewById(R.id.tvPrecioCarrito);
            tvEliminar = itemView.findViewById(R.id.btnEliminar);
            imgCarrito = itemView.findViewById(R.id.imgCarrito);
        }
    }
}