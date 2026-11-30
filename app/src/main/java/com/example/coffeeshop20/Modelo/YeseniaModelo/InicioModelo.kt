package com.example.coffeeshop20.Modelo.YeseniaModelo

import com.google.gson.annotations.SerializedName

data class CategoriaItem(
    @SerializedName("id_categoria") val idCategoria: Int = 0,
    val nombre: String = ""
)

data class ProductoItem(
    @SerializedName("id_producto") val idProducto: Int = 0,
    val nombre: String = "",
    val descripcion: String? = null,
    val precio: Double = 0.0,
    @SerializedName("imagen_url") val imagenUrl: String? = null,
    @SerializedName("id_categoria") val idCategoria: Int = 0,
    val destacado: Int = 0,
    val disponible: Int = 1,
    @SerializedName("es_favorito") var esFavorito: Int = 0
)

data class InicioRespuesta(
    val success: Boolean = false,
    val categorias: List<CategoriaItem> = emptyList(),
    val destacados: List<ProductoItem> = emptyList(),
    @SerializedName("menu_completo") val menuCompleto: List<ProductoItem> = emptyList(),
    val error: String? = null
)

data class CategoriaRespuesta(
    val success: Boolean = false,
    val productos: List<ProductoItem> = emptyList(),
    val error: String? = null
)

data class FavoritoToggleRequest(
    @SerializedName("id_usuario") val idUsuario: Int,
    @SerializedName("id_producto") val idProducto: Int
)

data class FavoritoToggleRespuesta(
    val success: Boolean = false,
    val accion: String? = null
)

data class CarritoPostRequest(
    @SerializedName("id_usuario") val idUsuario: Int,
    @SerializedName("id_producto") val idProducto: Int,
    val cantidad: Int = 1
)

data class CarritoPostRespuesta(
    val success: Boolean = false,
    val mensaje: String? = null
)

data class CarritoGetRespuesta(
    val success: Boolean = false,
    @SerializedName("cantidad_badge") val cantidadBadge: Int = 0,
    @SerializedName("total_pagar") val totalPagar: Double = 0.0
)