package com.brayan.rapidoburger.network;

import com.brayan.rapidoburger.models.Pedido;
import com.brayan.rapidoburger.models.Producto;
import com.brayan.rapidoburger.models.Usuario;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Query;
import retrofit2.http.Headers;

public interface SupabaseApi {

    // USUARIOS
    @GET("usuarios")
    Call<List<Usuario>> loginUsuario(
            @Query("email") String email,
            @Query("password") String password,
            @Query("select") String select
    );

    @POST("usuarios")
    Call<List<Usuario>> registrarUsuario(@Body Map<String, Object> body);

    @GET("usuarios")
    Call<List<Usuario>> verificarEmail(@Query("email") String email);

    // PRODUCTOS
    @GET("productos")
    Call<List<Producto>> getTodosProductos(@Query("disponible") String disponible);

    @GET("productos")
    Call<List<Producto>> getProductosPorCategoria(
            @Query("categoria") String categoria,
            @Query("disponible") String disponible
    );

    @POST("productos")
    Call<List<Producto>> agregarProducto(@Body Map<String, Object> body);

    @PATCH("productos")
    Call<Void> eliminarProducto(@Query("id") String id, @Body Map<String, Object> body);

    // PEDIDOS
    @POST("pedidos")
    Call<List<Pedido>> guardarPedido(@Body Map<String, Object> body);

    @GET("pedidos")
    Call<List<Pedido>> getPedidosUsuario(@Query("usuario_id") String usuarioId);

    @PATCH("pedidos")
    Call<Void> cancelarPedido(@Query("id") String id, @Body Map<String, Object> body);

    // DETALLE PEDIDO
    @POST("detalle_pedido")
    Call<Void> guardarDetalle(@Body Map<String, Object> body);
}
