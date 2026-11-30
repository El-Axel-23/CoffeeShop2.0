package com.example.coffeeshop20.Redes

import java.util.Locale

object Formato {

    // 103.0 -> "$103"   |   45.5 -> "$45.50"
    fun precio(valor: Double): String {
        return if (valor % 1.0 == 0.0) {
            "\$" + valor.toInt()
        } else {
            "\$" + String.format(Locale.US, "%.2f", valor)
        }
    }
}
