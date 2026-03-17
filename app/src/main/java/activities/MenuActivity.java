package com.brayan.rapidoburger.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.brayan.rapidoburger.R;
import com.brayan.rapidoburger.adapters.ProductoAdapter;
import com.brayan.rapidoburger.models.Producto;
import com.brayan.rapidoburger.network.SupabaseApi;
import com.brayan.rapidoburger.network.SupabaseClient;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MenuActivity extends AppCompatActivity {

    RecyclerView rvProductos;
    ProductoAdapter adapter;
    SupabaseApi api;
    List<Producto> todosProductos = new ArrayList<>();
    List<Producto> carrito = new ArrayList<>();

    TextView tvCarritoCount, tvTotalCarrito;
    LinearLayout llVerPedido;
    EditText etBuscar;

    String[] categorias = {"Todos", "Hamburguesas", "Acompañamientos", "Bebidas", "Postres"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        api            = SupabaseClient.getApi();
        rvProductos    = findViewById(R.id.rvProductos);
        tvCarritoCount = findViewById(R.id.tvCarritoCount);
        tvTotalCarrito = findViewById(R.id.tvTotalCarrito);
        llVerPedido    = findViewById(R.id.llVerPedido);
        etBuscar       = findViewById(R.id.etBuscar);

        cargarCategorias();
        cargarProductos("Todos");

        etBuscar.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarPorTexto(s.toString());
            }
            public void afterTextChanged(Editable s) {}
        });

        llVerPedido.setOnClickListener(v -> {
            Intent intent = new Intent(this, CarritoActivity.class);
            intent.putParcelableArrayListExtra("carrito", new ArrayList<>(carrito));
            startActivityForResult(intent, 100);
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_menu);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_perfil) {
                startActivity(new Intent(this, PerfilActivity.class));
            } else if (id == R.id.nav_historial) {
                startActivity(new Intent(this, HistorialActivity.class));
            }
            return true;
        });
    }

    private void cargarCategorias() {
        LinearLayout llCategorias = findViewById(R.id.llCategorias);
        for (String cat : categorias) {
            TextView tv = new TextView(this);
            tv.setText(cat);
            tv.setTextSize(14);
            tv.setPadding(28, 16, 28, 16);
            tv.setTextColor(getResources().getColor(R.color.text_dark));
            tv.setBackground(getResources().getDrawable(R.drawable.bg_input));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 12, 0);
            tv.setLayoutParams(params);
            tv.setOnClickListener(v -> cargarProductos(cat));
            llCategorias.addView(tv);
        }
    }

    private void cargarProductos(String categoria) {
        Call<List<Producto>> call;
        if (categoria.equals("Todos")) {
            call = api.getTodosProductos("eq.true");
        } else {
            call = api.getProductosPorCategoria("eq." + categoria, "eq.true");
        }

        call.enqueue(new Callback<List<Producto>>() {
            @Override
            public void onResponse(Call<List<Producto>> c, Response<List<Producto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    todosProductos = response.body();
                    adapter = new ProductoAdapter(MenuActivity.this, todosProductos, producto -> {
                        carrito.add(producto);
                        actualizarCarrito();
                        Toast.makeText(MenuActivity.this,
                                producto.getNombre() + " agregado 🛒", Toast.LENGTH_SHORT).show();
                    });
                    rvProductos.setLayoutManager(new LinearLayoutManager(MenuActivity.this));
                    rvProductos.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<Producto>> c, Throwable t) {
                Toast.makeText(MenuActivity.this,
                        "Error al cargar productos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filtrarPorTexto(String texto) {
        List<Producto> filtrados = new ArrayList<>();
        for (Producto p : todosProductos) {
            if (p.getNombre().toLowerCase().contains(texto.toLowerCase())) {
                filtrados.add(p);
            }
        }
        if (adapter != null) adapter.filtrar(filtrados);
    }

    private void actualizarCarrito() {
        double total = 0;
        for (Producto p : carrito) total += p.getPrecio();
        tvCarritoCount.setText("🛒 " + carrito.size());
        tvTotalCarrito.setText(carrito.size() + "  S/ " + String.format("%.2f", total) + "  ");
        llVerPedido.setVisibility(carrito.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK) {
            carrito.clear();
            actualizarCarrito();
        }
    }
}