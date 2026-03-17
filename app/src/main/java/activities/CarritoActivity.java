package com.brayan.rapidoburger.activities;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.brayan.rapidoburger.R;
import com.brayan.rapidoburger.adapters.CarritoAdapter;
import com.brayan.rapidoburger.models.Pedido;
import com.brayan.rapidoburger.models.Producto;
import com.brayan.rapidoburger.network.SupabaseApi;
import com.brayan.rapidoburger.network.SupabaseClient;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CarritoActivity extends AppCompatActivity {

    RecyclerView rvCarrito;
    CarritoAdapter adapter;
    TextView tvTotal, btnVolver;
    Button btnRealizarPedido;
    List<Producto> carrito;
    SupabaseApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_carrito);

        api               = SupabaseClient.getApi();
        rvCarrito         = findViewById(R.id.rvCarrito);
        tvTotal           = findViewById(R.id.tvTotal);
        btnVolver         = findViewById(R.id.btnVolver);
        btnRealizarPedido = findViewById(R.id.btnRealizarPedido);

        carrito = getIntent().getParcelableArrayListExtra("carrito");
        if (carrito == null) carrito = new ArrayList<>();

        cargarCarrito();
        calcularTotal();

        btnVolver.setOnClickListener(v -> finish());
        btnRealizarPedido.setOnClickListener(v -> confirmarPedido());
    }

    private void cargarCarrito() {
        adapter = new CarritoAdapter(this, carrito, position -> {
            carrito.remove(position);
            adapter.notifyItemRemoved(position);
            calcularTotal();
        });
        rvCarrito.setLayoutManager(new LinearLayoutManager(this));
        rvCarrito.setAdapter(adapter);
    }

    private void calcularTotal() {
        double subtotal = 0;
        for (Producto p : carrito) subtotal += p.getPrecio();
        double total = subtotal + 6.00;
        tvTotal.setText("S/ " + String.format("%.2f", total));
    }

    private void confirmarPedido() {
        if (carrito.isEmpty()) {
            Toast.makeText(this, "Tu carrito está vacío", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Confirmar pedido")
                .setMessage("¿Deseas realizar el pedido?")
                .setPositiveButton("Sí, pedir", (dialog, which) -> guardarPedido())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void guardarPedido() {
        SharedPreferences prefs = getSharedPreferences("sesion", MODE_PRIVATE);
        int usuarioId = prefs.getInt("id", -1);

        if (usuarioId == -1) {
            Toast.makeText(this, "Debes iniciar sesión", Toast.LENGTH_SHORT).show();
            return;
        }

        double subtotal = 0;
        for (Producto p : carrito) subtotal += p.getPrecio();
        double total = subtotal + 6.00;

        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm",
                Locale.getDefault()).format(new Date());

        Map<String, Object> body = new HashMap<>();
        body.put("usuario_id", usuarioId);
        body.put("total", total);
        body.put("fecha", fecha);
        body.put("estado", "pendiente");

        btnRealizarPedido.setEnabled(false);
        btnRealizarPedido.setText("Procesando...");

        api.guardarPedido(body).enqueue(new Callback<List<Pedido>>() {
            @Override
            public void onResponse(Call<List<Pedido>> call, Response<List<Pedido>> response) {
                if (response.isSuccessful() && response.body() != null
                        && !response.body().isEmpty()) {
                    int pedidoId = response.body().get(0).getId();
                    guardarDetalles(pedidoId);
                } else {
                    btnRealizarPedido.setEnabled(true);
                    btnRealizarPedido.setText("REALIZAR PEDIDO");
                    Toast.makeText(CarritoActivity.this,
                            "Error al guardar pedido", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Pedido>> call, Throwable t) {
                btnRealizarPedido.setEnabled(true);
                btnRealizarPedido.setText("REALIZAR PEDIDO");
                Toast.makeText(CarritoActivity.this,
                        "Error de conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void guardarDetalles(int pedidoId) {
        final int[] contador = {0};
        for (Producto p : carrito) {
            Map<String, Object> detalle = new HashMap<>();
            detalle.put("pedido_id", pedidoId);
            detalle.put("producto_id", p.getId());
            detalle.put("cantidad", 1);
            detalle.put("precio_unitario", p.getPrecio());

            api.guardarDetalle(detalle).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    contador[0]++;
                    if (contador[0] == carrito.size()) {
                        Toast.makeText(CarritoActivity.this,
                                "¡Pedido realizado con éxito! 🎉", Toast.LENGTH_LONG).show();
                        setResult(RESULT_OK);
                        finish();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(CarritoActivity.this,
                            "Error al guardar detalle", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}