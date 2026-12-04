package com.example.coffeeshop20.Redes

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object Imagenes {
    fun urls(ruta: String?): List<String> {
        val texto = ruta?.trim()?.replace('\\', '/') ?: return emptyList()
        if (texto.isBlank()) return emptyList()
        val base = RetrofitCliente.BASE_URL.toHttpUrl()
        val absoluta = texto.toHttpUrlOrNull()
        if (absoluta != null) {
            // Las URL de desarrollo local se resuelven en el hosting.
            val host = absoluta.host
            if (host == "localhost" || host == "10.0.2.2" || host.startsWith("192.168.")) {
                val nueva = base.resolve(absoluta.encodedPath + (absoluta.encodedQuery?.let { "?$it" } ?: ""))
                return listOfNotNull(nueva?.toString())
            }
            if (absoluta.scheme == "https") return listOf(absoluta.toString())
            return listOf(absoluta.newBuilder().scheme("https").build().toString())
        }
        if (texto.startsWith("//")) return urls("https:$texto")
        val directa = base.resolve(texto)
        val raiz = base.resolve("/" + texto.removePrefix("./").trimStart('/'))
        return listOfNotNull(directa?.toString(), raiz?.toString()).distinct().filter { it.startsWith("https://") }
    }

    fun cargar(vista: android.widget.ImageView, ruta: String?) {
        val gestor = com.bumptech.glide.Glide.with(vista)
        val direcciones = urls(ruta)
        val solicitud = gestor.load(direcciones.firstOrNull()).centerCrop()
            .placeholder(com.example.coffeeshop20.R.drawable.placeholder_producto)
            .error(com.example.coffeeshop20.R.drawable.placeholder_producto)
        if (direcciones.size > 1) {
            solicitud.error(gestor.load(direcciones[1]).centerCrop()
                .error(com.example.coffeeshop20.R.drawable.placeholder_producto))
        }
        solicitud.into(vista)
    }
}
