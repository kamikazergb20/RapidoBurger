package com.brayan.rapidoburger.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.brayan.rapidoburger.R;
import com.brayan.rapidoburger.models.Usuario;
import com.brayan.rapidoburger.network.SupabaseApi;
import com.brayan.rapidoburger.network.SupabaseClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistroActivity extends AppCompatActivity {

    EditText etNombre, etEmail, etTelefono, etPassword, etConfirmarPassword;
    Button btnRegistrar;
    TextView tvIrLogin;
    SupabaseApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        api                 = SupabaseClient.getApi();
        etNombre            = findViewById(R.id.etNombre);
        etEmail             = findViewById(R.id.etEmail);
        etTelefono          = findViewById(R.id.etTelefono);
        etPassword          = findViewById(R.id.etPassword);
        etConfirmarPassword = findViewById(R.id.etConfirmarPassword);
        btnRegistrar        = findViewById(R.id.btnRegistrar);
        tvIrLogin           = findViewById(R.id.tvIrLogin);

        btnRegistrar.setOnClickListener(v -> {
            String nombre    = etNombre.getText().toString().trim();
            String email     = etEmail.getText().toString().trim();
            String telefono  = etTelefono.getText().toString().trim();
            String password  = etPassword.getText().toString().trim();
            String confirmar = etConfirmarPassword.getText().toString().trim();

            if (nombre.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Completa los campos obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.length() < 6) {
                Toast.makeText(this, "La contraseña debe tener mínimo 6 caracteres", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!password.equals(confirmar)) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
                return;
            }

            btnRegistrar.setEnabled(false);
            btnRegistrar.setText("Creando cuenta...");

            Map<String, Object> body = new HashMap<>();
            body.put("nombre", nombre);
            body.put("email", email);
            body.put("password", password);
            body.put("telefono", telefono);
            body.put("rol", "cliente");

            api.registrarUsuario(body).enqueue(new Callback<List<Usuario>>() {
                @Override
                public void onResponse(Call<List<Usuario>> call, Response<List<Usuario>> response) {
                    btnRegistrar.setEnabled(true);
                    btnRegistrar.setText("CREAR CUENTA");

                    if (response.isSuccessful()) {
                        Toast.makeText(RegistroActivity.this,
                                "¡Cuenta creada! Ya puedes iniciar sesión", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(RegistroActivity.this, LoginActivity.class));
                        finish();
                    } else {
                        Toast.makeText(RegistroActivity.this,
                                "Error: el email ya está registrado", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<List<Usuario>> call, Throwable t) {
                    btnRegistrar.setEnabled(true);
                    btnRegistrar.setText("CREAR CUENTA");
                    Toast.makeText(RegistroActivity.this,
                            "Error de conexión", Toast.LENGTH_SHORT).show();
                }
            });
        });

        tvIrLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}