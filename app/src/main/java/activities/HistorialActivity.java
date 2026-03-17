package com.brayan.rapidoburger.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.brayan.rapidoburger.R;
import com.brayan.rapidoburger.adapters.PedidoAdapter;
import com.brayan.rapidoburger.models.Pedido;
import com.brayan.rapidoburger.network.SupabaseApi;
import com.brayan.rapidoburger.network.SupabaseClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistorialActivity extends AppCompatActivity {

    RecyclerView rvHistorial;
    LinearLayout llVacio;
    SupabaseApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        api         = SupabaseClient.getApi();
        rvHistorial = findViewById(R.id.rvHistorial);
        llVacio     = findViewById(R.id.llVacio);

        TextView btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(v -> finish());

        cargarHistorial();
    }

    private void cargarHistorial() {
        SharedPreferences prefs = getSharedPreferences("sesion", MODE_PRIVATE);
        int usuarioId = prefs.getInt("id", -1);

        api.getPedidosUsuario("eq." + usuarioId)
                .enqueue(new Callback<List<Pedido>>() {
                    @Override
                    public void onResponse(Call<List<Pedido>> call, Response<List<Pedido>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Pedido> pedidos = response.body();
                            if (pedidos.isEmpty()) {
                                rvHistorial.setVisibility(View.GONE);
                                llVacio.setVisibility(View.VISIBLE);
                            } else {
                                rvHistorial.setVisibility(View.VISIBLE);
                                llVacio.setVisibility(View.GONE);

                                PedidoAdapter adapter = new PedidoAdapter(
                                        HistorialActivity.this, pedidos, (pedido, position) -> {
                                    new android.app.AlertDialog.Builder(HistorialActivity.this)
                                            .setTitle("Cancelar pedido")
                                            .setMessage("¿Cancelar Pedido #" + pedido.getId() + "?")
                                            .setPositiveButton("Sí, cancelar", (dialog, which) -> {
                                                Map<String, Object> body = new HashMap<>();
                                                body.put("estado", "cancelado");
                                                api.cancelarPedido("eq." + pedido.getId(), body)
                                                        .enqueue(new Callback<Void>() {
                                                            @Override
                                                            public void onResponse(Call<Void> c, Response<Void> r) {
                                                                pedidos.set(position, new Pedido(
                                                                        pedido.getId(),
                                                                        pedido.getUsuarioId(),
                                                                        pedido.getTotal(),
                                                                        "cancelado",
                                                                        pedido.getFecha()
                                                                ));
                                                                rvHistorial.getAdapter().notifyItemChanged(position);
                                                            }

                                                            @Override
                                                            public void onFailure(Call<Void> c, Throwable t) {}
                                                        });
                                            })
                                            .setNegativeButton("No", null)
                                            .show();
                                });
                                rvHistorial.setLayoutManager(new LinearLayoutManager(HistorialActivity.this));
                                rvHistorial.setAdapter(adapter);
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Pedido>> call, Throwable t) {}
                });
    }
}