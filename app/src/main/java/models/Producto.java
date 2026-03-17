package com.brayan.rapidoburger.models;

import android.os.Parcel;
import android.os.Parcelable;
import com.google.gson.annotations.SerializedName;

public class Producto implements Parcelable {
    @SerializedName("id")
    private int id;
    @SerializedName("nombre")
    private String nombre;
    @SerializedName("descripcion")
    private String descripcion;
    @SerializedName("categoria")
    private String categoria;
    @SerializedName("imagen")
    private String imagen;
    @SerializedName("precio")
    private double precio;
    private int cantidad = 1;

    public Producto(int id, String nombre, String descripcion,
                    double precio, String categoria, String imagen) {
        this.id = id; this.nombre = nombre; this.descripcion = descripcion;
        this.precio = precio; this.categoria = categoria; this.imagen = imagen;
    }

    protected Producto(Parcel in) {
        id          = in.readInt();
        nombre      = in.readString();
        descripcion = in.readString();
        categoria   = in.readString();
        imagen      = in.readString();
        precio      = in.readDouble();
        cantidad    = in.readInt();
    }

    public static final Creator<Producto> CREATOR = new Creator<Producto>() {
        @Override
        public Producto createFromParcel(Parcel in) { return new Producto(in); }
        @Override
        public Producto[] newArray(int size) { return new Producto[size]; }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(nombre);
        dest.writeString(descripcion);
        dest.writeString(categoria);
        dest.writeString(imagen);
        dest.writeDouble(precio);
        dest.writeInt(cantidad);
    }

    @Override
    public int describeContents() { return 0; }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public double getPrecio() { return precio; }
    public String getCategoria() { return categoria; }
    public String getImagen() { return imagen; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public double getSubtotal() { return precio * cantidad; }
}