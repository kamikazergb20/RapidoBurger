package com.brayan.rapidoburger.models;

import com.google.gson.annotations.SerializedName;

public class Pedido {
    @SerializedName("id")
    private int id;
    @SerializedName("usuario_id")
    private int usuarioId;
    @SerializedName("total")
    private double total;
    @SerializedName("estado")
    private String estado;
    @SerializedName("fecha")
    private String fecha;

    public Pedido(int id, int usuarioId, double total, String estado, String fecha) {
        this.id = id; this.usuarioId = usuarioId; this.total = total;
        this.estado = estado; this.fecha = fecha;
    }

    public int getId() { return id; }
    public int getUsuarioId() { return usuarioId; }
    public double getTotal() { return total; }
    public String getEstado() { return estado; }
    public String getFecha() { return fecha; }
}