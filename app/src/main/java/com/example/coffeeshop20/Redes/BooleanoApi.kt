package com.example.coffeeshop20.Redes

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive

object BooleanoApi : KSerializer<Boolean> {
    override val descriptor = PrimitiveSerialDescriptor("BooleanoApi", PrimitiveKind.BOOLEAN)
    override fun deserialize(decoder: Decoder): Boolean {
        if (decoder !is JsonDecoder) return decoder.decodeBoolean()
        return when ((decoder.decodeJsonElement() as? JsonPrimitive)?.content) {
            "1", "true" -> true
            "0", "false" -> false
            else -> throw SerializationException("Valor booleano inválido")
        }
    }
    override fun serialize(encoder: Encoder, value: Boolean) { encoder.encodeBoolean(value) }
}
