package com.example.coffeeshop20.Modelo.AxelModels

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive

object EstadoApiSerializer : KSerializer<String> {
    override val descriptor = PrimitiveSerialDescriptor("EstadoApi", PrimitiveKind.STRING)
    override fun deserialize(decoder: Decoder): String {
        val valor =
            if (decoder is JsonDecoder) (decoder.decodeJsonElement() as JsonPrimitive).content else decoder.decodeString()
        return if (valor == "true" || valor == "1" || valor == "success") "success" else valor
    }

    override fun serialize(encoder: Encoder, value: String) {
        encoder.encodeString(value)
    }
}
