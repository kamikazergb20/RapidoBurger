package com.brayan.rapidoburger.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.brayan.rapidoburger.R;

public class PerfilActivity extends AppCompatActivity {

    TextView tvNombrePerfil, tvEmailPerfil;
    TextView tvNombreInfo, tvEmailInfo, tvTelefonoInfo, tvRolInfo;
    Button btnCerrarSesion, btnAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        tvNombrePerfil  = findViewById(R.id.tvNombrePerfil);
        tvEmailPerfil   = findViewById(R.id.tvEmailPerfil);
        tvNombreInfo    = findViewById(R.id.tvNombreInfo);
        tvEmailInfo     = findViewById(R.id.tvEmailInfo);
        tvTelefonoInfo  = findViewById(R.id.tvTelefonoInfo);
        tvRolInfo       = findViewById(R.id.tvRolInfo);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnAdmin        = findViewById(R.id.btnAdmin);

        // Cargar datos de sesión
        SharedPreferences prefs = getSharedPreferences("sesion", MODE_PRIVATE);
        String nombre   = prefs.getString("nombre", "Usuario");
        String email    = prefs.getString("email", "");
        String telefono = prefs.getString("telefono", "No registrado");
        String rol      = prefs.getString("rol", "cliente");

        tvNombrePerfil.setText(nombre);
        tvEmailPerfil.setText(email);
        tvNombreInfo.setText(nombre);
        tvEmailInfo.setText(email);
        tvTelefonoInfo.setText(telefono != null && !telefono.isEmpty() ? telefono : "No registrado");
        tvRolInfo.setText(rol.equals("admin") ? "Administrador" : "Cliente");

        // Mostrar botón admin solo si es admin
        if (rol.equals("admin")) {
            btnAdmin.setVisibility(View.VISIBLE);
            btnAdmin.setOnClickListener(v ->
                    startActivity(new Intent(this, AdminActivity.class)));
        }

        btnCerrarSesion.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}