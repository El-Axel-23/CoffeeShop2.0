package com.example.coffeeshop20.Modelo.YeseniaModelo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoriaItem(
    @SerialName("id_categoria") val idCategoria: Int = 0,
    val nombre: String = ""
)

@Serializable
data class ProductoItem(
    @SerialName("id_producto") val idProducto: Int = 0,
    val nombre: String = "",
    val descripcion: String? = null,
    val precio: Double = 0.0,
    @SerialName("imagen_url") val imagenUrl: String? = null,
    @SerialName("id_categoria") val idCategoria: Int = 0,
    val destacado: Int = 0,
    val disponible: Int = 1,
    @SerialName("es_favorito") var esFavorito: Int = 0
)

@Serializable
data class InicioRespuesta(
    val success: Boolean = false,
    val categorias: List<CategoriaItem> = emptyList(),
    val destacados: List<ProductoItem> = emptyList(),
    @SerialName("menu_completo") val menuCompleto: List<ProductoItem> = emptyList(),
    val error: String? = null
)

@Serializable
data class CategoriaRespuesta(
    val success: Boolean = false,
    val productos: List<ProductoItem> = emptyList(),
    val error: String? = null
)

@Serializable
data class FavoritoToggleRequest(
    @SerialName("id_usuario") val idUsuario: Int,
    @SerialName("id_producto") val idProducto: Int
)

@Serializable
data class FavoritoToggleRespuesta(
    val success: Boolean = false,
    val accion: String? = null
)

@Serializable
data class CarritoPostRequest(
    @SerialName("id_usuario") val idUsuario: Int,
    @SerialName("id_producto") val idProducto: Int,
    val cantidad: Int = 1
)

@Serializable
data class CarritoPostRespuesta(
    val success: Boolean = false,
    val mensaje: String? = null
)

@Serializable
data class CarritoGetRespuesta(
    val success: Boolean = false,
    @SerialName("cantidad_badge") val cantidadBadge: Int = 0,
    @SerialName("total_pagar") val totalPagar: Double = 0.0
)