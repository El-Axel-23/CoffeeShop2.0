package com.example.coffeeshop20.Modelo.MadisonModel

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

class clsSesionModelo : CookieJar {
    private val listaCookies = ArrayList<Cookie>()
    @Synchronized fun limpiar() { listaCookies.clear() }
    // Guardar las cookies del servidor
    @Synchronized
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        for (cookie in cookies) {
            val iterador = listaCookies.iterator()
            while (iterador.hasNext()) {
                val anterior = iterador.next()
                if (
                    anterior.name == cookie.name &&
                    anterior.domain == cookie.domain &&
                    anterior.path == cookie.path
                ) {
                    iterador.remove()
                }
            }
            if (cookie.expiresAt > System.currentTimeMillis()) {
                listaCookies.add(cookie)
            }
        }
    }
    // Enviar las cookies al servidor
    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val cookies = ArrayList<Cookie>()
        val iterador = listaCookies.iterator()
        while (iterador.hasNext()) {
            val cookie = iterador.next()
            if (cookie.expiresAt <= System.currentTimeMillis()) {
                iterador.remove()
            } else if (cookie.matches(url)) {
                cookies.add(cookie)
            }
        }
        return cookies
    }
}