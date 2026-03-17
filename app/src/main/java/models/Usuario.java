package com.brayan.rapidoburger.models;

import com.google.gson.annotations.SerializedName;

public class Usuario {
    @SerializedName("id")
    private int id;
    @SerializedName("nombre")
    private String nombre;
    @SerializedName("email")
    private String email;
    @SerializedName("password")
    private String password;
    @SerializedName("telefono")
    private String telefono;
    @SerializedName("rol")
    private String rol;

    public Usuario(int id, String nombre, String email,
                   String password, String telefono, String rol) {
        this.id = id; this.nombre = nombre; this.email = email;
        this.password = password; this.telefono = telefono; this.rol = rol;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public String getRol() { return rol; }
}
