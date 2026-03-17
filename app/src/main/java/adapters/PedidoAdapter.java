package com.brayan.rapidoburger.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.brayan.rapidoburger.R;
import com.brayan.rapidoburger.models.Pedido;

import java.util.List;

public class PedidoAdapter extends RecyclerView.Adapter<PedidoAdapter.ViewHolder> {

    private Context context;
    private List<Pedido> pedidos;
    private OnCancelarListener listener;

    public interface OnCancelarListener {
        void onCancelar(Pedido pedido, int position);
    }

    public PedidoAdapter(Context context, List<Pedido> pedidos, OnCancelarListener listener) {
        this.context  = context;
        this.pedidos  = pedidos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_historial, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pedido p = pedidos.get(position);
        holder.tvId.setText("Pedido #" + p.getId());
        holder.tvFecha.setText(p.getFecha());
        holder.tvEstado.setText("● " + p.getEstado().toUpperCase());
        holder.tvTotal.setText("S/ " + String.format("%.2f", p.getTotal()));

        // Mostrar cancelar solo si está pendiente
        if (p.getEstado().equals("pendiente")) {
            holder.btnCancelar.setVisibility(View.VISIBLE);
            holder.btnCancelar.setOnClickListener(v -> listener.onCancelar(p, position));
        } else {
            holder.btnCancelar.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() { return pedidos.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvId, tvFecha, tvEstado, tvTotal, btnCancelar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId       = itemView.findViewById(R.id.tvPedidoId);
            tvFecha    = itemView.findViewById(R.id.tvFechaPedido);
            tvEstado   = itemView.findViewById(R.id.tvEstadoPedido);
            tvTotal    = itemView.findViewById(R.id.tvTotalPedido);
            btnCancelar = itemView.findViewById(R.id.btnCancelarPedido);
        }
    }
}