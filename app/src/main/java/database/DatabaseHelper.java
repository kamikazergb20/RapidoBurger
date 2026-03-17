package com.brayan.rapidoburger.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.brayan.rapidoburger.models.Producto;
import com.brayan.rapidoburger.models.Usuario;
import com.brayan.rapidoburger.models.Pedido;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "rapidoburger.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE usuarios (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nombre TEXT NOT NULL," +
                "email TEXT NOT NULL UNIQUE," +
                "password TEXT NOT NULL," +
                "telefono TEXT," +
                "rol TEXT DEFAULT 'cliente'" +
                ")");

        db.execSQL("CREATE TABLE productos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nombre TEXT NOT NULL," +
                "descripcion TEXT," +
                "precio REAL NOT NULL," +
                "categoria TEXT NOT NULL," +
                "imagen TEXT," +
                "disponible INTEGER DEFAULT 1" +
                ")");

        db.execSQL("CREATE TABLE pedidos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "usuario_id INTEGER NOT NULL," +
                "total REAL NOT NULL," +
                "estado TEXT DEFAULT 'pendiente'," +
                "fecha TEXT NOT NULL," +
                "FOREIGN KEY(usuario_id) REFERENCES usuarios(id)" +
                ")");

        db.execSQL("CREATE TABLE detalle_pedido (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "pedido_id INTEGER NOT NULL," +
                "producto_id INTEGER NOT NULL," +
                "cantidad INTEGER NOT NULL," +
                "precio_unitario REAL NOT NULL," +
                "FOREIGN KEY(pedido_id) REFERENCES pedidos(id)," +
                "FOREIGN KEY(producto_id) REFERENCES productos(id)" +
                ")");

        db.execSQL("INSERT INTO usuarios (nombre, email, password, rol) VALUES " +
                "('Admin', 'admin@rapidoburger.com', 'admin123', 'admin')");

        insertarProductosEjemplo(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS detalle_pedido");
        db.execSQL("DROP TABLE IF EXISTS pedidos");
        db.execSQL("DROP TABLE IF EXISTS productos");
        db.execSQL("DROP TABLE IF EXISTS usuarios");
        onCreate(db);
    }

    private void insertarProductosEjemplo(SQLiteDatabase db) {
        String[][] productos = {
                {"Cheese Burger", "Doble carne, queso derretido, lechuga y tomate", "15.90", "Hamburguesas"},
                {"Doble BBQ", "Doble carne, queso, tocino, cebolla crispy, salsa BBQ", "18.90", "Hamburguesas"},
                {"Pollo Crispy", "Pechuga crocante, lechuga, mayonesa especial", "14.90", "Hamburguesas"},
                {"Papas Fritas", "Papas crocantes con sal y especias", "8.90", "Acompañamientos"},
                {"Aros de Cebolla", "Cebolla rebozada y frita, salsa ranch", "9.90", "Acompañamientos"},
                {"Coca Cola", "Bebida 500ml bien fría", "5.90", "Bebidas"},
                {"Limonada", "Limonada natural 500ml", "6.90", "Bebidas"},
                {"Sundae Chocolate", "Helado con salsa de chocolate", "7.90", "Postres"}
        };

        for (String[] p : productos) {
            ContentValues cv = new ContentValues();
            cv.put("nombre", p[0]);
            cv.put("descripcion", p[1]);
            cv.put("precio", Double.parseDouble(p[2]));
            cv.put("categoria", p[3]);
            db.insert("productos", null, cv);
        }
    }

    // ─── USUARIOS ────────────────────────────────────────────

    public boolean registrarUsuario(String nombre, String email, String password, String telefono) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", nombre);
        cv.put("email", email);
        cv.put("password", password);
        cv.put("telefono", telefono);
        cv.put("rol", "cliente");
        long result = db.insert("usuarios", null, cv);
        return result != -1;
    }

    public Usuario loginUsuario(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM usuarios WHERE email=? AND password=?",
                new String[]{email, password});
        if (c.moveToFirst()) {
            Usuario u = new Usuario(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("nombre")),
                    c.getString(c.getColumnIndexOrThrow("email")),
                    c.getString(c.getColumnIndexOrThrow("password")),
                    c.getString(c.getColumnIndexOrThrow("telefono")),
                    c.getString(c.getColumnIndexOrThrow("rol"))
            );
            c.close();
            return u;
        }
        c.close();
        return null;
    }

    public boolean emailExiste(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM usuarios WHERE email=?", new String[]{email});
        boolean existe = c.moveToFirst();
        c.close();
        return existe;
    }

    // ─── PRODUCTOS ───────────────────────────────────────────

    public List<Producto> getProductosPorCategoria(String categoria) {
        List<Producto> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM productos WHERE categoria=? AND disponible=1",
                new String[]{categoria});
        while (c.moveToNext()) {
            lista.add(new Producto(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("nombre")),
                    c.getString(c.getColumnIndexOrThrow("descripcion")),
                    c.getDouble(c.getColumnIndexOrThrow("precio")),
                    c.getString(c.getColumnIndexOrThrow("categoria")),
                    c.getString(c.getColumnIndexOrThrow("imagen"))
            ));
        }
        c.close();
        return lista;
    }

    public List<Producto> getTodosProductos() {
        List<Producto> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM productos WHERE disponible=1", null);
        while (c.moveToNext()) {
            lista.add(new Producto(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("nombre")),
                    c.getString(c.getColumnIndexOrThrow("descripcion")),
                    c.getDouble(c.getColumnIndexOrThrow("precio")),
                    c.getString(c.getColumnIndexOrThrow("categoria")),
                    c.getString(c.getColumnIndexOrThrow("imagen"))
            ));
        }
        c.close();
        return lista;
    }

    public boolean agregarProducto(String nombre, String desc, double precio, String categoria) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", nombre);
        cv.put("descripcion", desc);
        cv.put("precio", precio);
        cv.put("categoria", categoria);
        long result = db.insert("productos", null, cv);
        return result != -1;
    }

    public boolean eliminarProducto(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("productos", "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    // ─── PEDIDOS ─────────────────────────────────────────────

    public long guardarPedido(int usuarioId, double total, String fecha) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("usuario_id", usuarioId);
        cv.put("total", total);
        cv.put("fecha", fecha);
        cv.put("estado", "pendiente");
        return db.insert("pedidos", null, cv);
    }

    public boolean guardarDetallePedido(long pedidoId, int productoId, int cantidad, double precioUnitario) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("pedido_id", pedidoId);
        cv.put("producto_id", productoId);
        cv.put("cantidad", cantidad);
        cv.put("precio_unitario", precioUnitario);
        return db.insert("detalle_pedido", null, cv) != -1;
    }

    public List<Pedido> getPedidosUsuario(int usuarioId) {
        List<Pedido> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM pedidos WHERE usuario_id=? ORDER BY id DESC",
                new String[]{String.valueOf(usuarioId)});
        while (c.moveToNext()) {
            lista.add(new Pedido(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getInt(c.getColumnIndexOrThrow("usuario_id")),
                    c.getDouble(c.getColumnIndexOrThrow("total")),
                    c.getString(c.getColumnIndexOrThrow("estado")),
                    c.getString(c.getColumnIndexOrThrow("fecha"))
            ));
        }
        c.close();
        return lista;
    }

    // ─── CANCELAR PEDIDO ─────────────────────────────────────

    public boolean cancelarPedido(int pedidoId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("estado", "cancelado");
        return db.update("pedidos", cv, "id=?",
                new String[]{String.valueOf(pedidoId)}) > 0;
    }
}