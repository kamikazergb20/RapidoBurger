package com.brayan.rapidoburger.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.brayan.rapidoburger.R;
import com.brayan.rapidoburger.models.Usuario;
import com.brayan.rapidoburger.network.SupabaseApi;
import com.brayan.rapidoburger.network.SupabaseClient;
import com.bumptech.glide.Glide;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegistrar;
    ImageView imgLogo;
    SupabaseApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        api         = SupabaseClient.getApi();
        etEmail     = findViewById(R.id.etEmail);
        etPassword  = findViewById(R.id.etPassword);
        btnLogin    = findViewById(R.id.btnLogin);
        tvRegistrar = findViewById(R.id.tvRegistrar);
        imgLogo     = findViewById(R.id.imgLogo);

        Glide.with(this)
                .load("https://i.pinimg.com/736x/b5/0d/22/b50d22aed638664f17fe53e43680d7c8.jpg")
                .circleCrop()
                .into(imgLogo);

        btnLogin.setOnClickListener(v -> {
            String email    = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            btnLogin.setEnabled(false);
            btnLogin.setText("Ingresando...");

            api.loginUsuario("eq." + email, "eq." + password, "*")
                    .enqueue(new Callback<List<Usuario>>() {
                        @Override
                        public void onResponse(Call<List<Usuario>> call, Response<List<Usuario>> response) {
                            btnLogin.setEnabled(true);
                            btnLogin.setText("INGRESAR");

                            if (response.isSuccessful() && response.body() != null
                                    && !response.body().isEmpty()) {
                                Usuario usuario = response.body().get(0);

                                SharedPreferences prefs = getSharedPreferences("sesion", MODE_PRIVATE);
                                prefs.edit()
                                        .putInt("id", usuario.getId())
                                        .putString("nombre", usuario.getNombre())
                                        .putString("email", usuario.getEmail())
                                        .putString("telefono", usuario.getTelefono() != null ? usuario.getTelefono() : "")
                                        .putString("rol", usuario.getRol())
                                        .apply();

                                Toast.makeText(LoginActivity.this,
                                        "¡Bienvenido " + usuario.getNombre() + "!", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(LoginActivity.this, MenuActivity.class));
                                finish();
                            } else {
                                Toast.makeText(LoginActivity.this,
                                        "Email o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<List<Usuario>> call, Throwable t) {
                            btnLogin.setEnabled(true);
                            btnLogin.setText("INGRESAR");
                            Toast.makeText(LoginActivity.this,
                                    "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        tvRegistrar.setOnClickListener(v ->
                startActivity(new Intent(this, RegistroActivity.class)));
    }
}