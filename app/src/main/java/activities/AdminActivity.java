package com.brayan.rapidoburger.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.brayan.rapidoburger.R;
import com.brayan.rapidoburger.adapters.AdminProductoAdapter;
import com.brayan.rapidoburger.models.Producto;
import com.brayan.rapidoburger.network.SupabaseApi;
import com.brayan.rapidoburger.network.SupabaseClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminActivity extends AppCompatActivity {

    EditText etNombre, etDesc, etPrecio;
    Spinner spinnerCategoria;
    Button btnAgregar;
    RecyclerView rvProductos;
    SupabaseApi api;
    AdminProductoAdapter adapter;
    List<Producto> productos;

    String[] categorias = {"Hamburguesas", "Acompañamientos", "Bebidas", "Postres"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        api              = SupabaseClient.getApi();
        etNombre         = findViewById(R.id.etNombreProducto);
        etDesc           = findViewById(R.id.etDescProducto);
        etPrecio         = findViewById(R.id.etPrecioProducto);
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        btnAgregar       = findViewById(R.id.btnAgregarProducto);
        rvProductos      = findViewById(R.id.rvProductosAdmin);

        TextView btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(v -> finish());

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categorias);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(spinnerAdapter);

        cargarProductos();
        btnAgregar.setOnClickListener(v -> agregarProducto());
    }

    private void cargarProductos() {
        api.getTodosProductos("eq.true").enqueue(new Callback<List<Producto>>() {
            @Override
            public void onResponse(Call<List<Producto>> call, Response<List<Producto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    productos = response.body();
                    adapter = new AdminProductoAdapter(AdminActivity.this, productos,
                            (producto, position) -> {
                                new AlertDialog.Builder(AdminActivity.this)
                                        .setTitle("Eliminar producto")
                                        .setMessage("¿Eliminar " + producto.getNombre() + "?")
                                        .setPositiveButton("Eliminar", (dialog, which) -> {
                                            Map<String, Object> body = new HashMap<>();
                                            body.put("disponible", false);
                                            api.eliminarProducto("eq." + producto.getId(), body)
                                                    .enqueue(new Callback<Void>() {
                                                        @Override
                                                        public void onResponse(Call<Void> c, Response<Void> r) {
                                                            productos.remove(position);
                                                            adapter.notifyItemRemoved(position);
                                                            Toast.makeText(AdminActivity.this,
                                                                    "Producto eliminado", Toast.LENGTH_SHORT).show();
                                                        }

                                                        @Override
                                                        public void onFailure(Call<Void> c, Throwable t) {
                                                            Toast.makeText(AdminActivity.this,
                                                                    "Error al eliminar", Toast.LENGTH_SHORT).show();
                                                        }
                                                    });
                                        })
                                        .setNegativeButton("Cancelar", null)
                                        .show();
                            });
                    rvProductos.setLayoutManager(new LinearLayoutManager(AdminActivity.this));
                    rvProductos.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<Producto>> call, Throwable t) {
                Toast.makeText(AdminActivity.this,
                        "Error al cargar productos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void agregarProducto() {
        String nombre    = etNombre.getText().toString().trim();
        String desc      = etDesc.getText().toString().trim();
        String precioStr = etPrecio.getText().toString().trim();
        String categoria = spinnerCategoria.getSelectedItem().toString();

        if (nombre.isEmpty() || precioStr.isEmpty()) {
            Toast.makeText(this, "Nombre y precio son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        double precio = Double.parseDouble(precioStr);

        Map<String, Object> body = new HashMap<>();
        body.put("nombre", nombre);
        body.put("descripcion", desc);
        body.put("precio", precio);
        body.put("categoria", categoria);
        body.put("disponible", true);

        btnAgregar.setEnabled(false);
        btnAgregar.setText("Agregando...");

        api.agregarProducto(body).enqueue(new Callback<List<Producto>>() {
            @Override
            public void onResponse(Call<List<Producto>> call, Response<List<Producto>> response) {
                btnAgregar.setEnabled(true);
                btnAgregar.setText("AGREGAR PRODUCTO");
                if (response.isSuccessful()) {
                    Toast.makeText(AdminActivity.this,
                            "✅ Producto agregado", Toast.LENGTH_SHORT).show();
                    etNombre.setText("");
                    etDesc.setText("");
                    etPrecio.setText("");
                    cargarProductos();
                } else {
                    Toast.makeText(AdminActivity.this,
                            "Error al agregar", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Producto>> call, Throwable t) {
                btnAgregar.setEnabled(true);
                btnAgregar.setText("AGREGAR PRODUCTO");
                Toast.makeText(AdminActivity.this,
                        "Error de conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }
}