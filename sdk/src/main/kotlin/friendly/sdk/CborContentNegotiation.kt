package friendly.sdk

import io.ktor.http.ContentType
import io.ktor.http.content.ByteArrayContent
import io.ktor.http.content.OutgoingContent
import io.ktor.serialization.Configuration
import io.ktor.serialization.ContentConverter
import io.ktor.serialization.kotlinx.serializerForTypeInfo
import io.ktor.util.reflect.TypeInfo
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.charsets.Charset
import io.ktor.utils.io.toByteArray
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.long
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import tools.jackson.databind.JsonNode
import tools.jackson.databind.node.ArrayNode
import tools.jackson.databind.node.BooleanNode
import tools.jackson.databind.node.DoubleNode
import tools.jackson.databind.node.FloatNode
import tools.jackson.databind.node.IntNode
import tools.jackson.databind.node.LongNode
import tools.jackson.databind.node.NullNode
import tools.jackson.databind.node.ObjectNode
import tools.jackson.databind.node.ShortNode
import tools.jackson.databind.node.StringNode
import tools.jackson.dataformat.cbor.CBORMapper

internal fun Configuration.cbor(json: Json) {
    register(ContentType.Application.Cbor, CborContentConverter(json))
}

// We will have bugs with it. I suspect that node mapping may be wrong and we
// will explore more edge-cases with it. But builtin cbor is shit and it doesn't
// implement CBOR spec.
@OptIn(InternalSerializationApi::class, ExperimentalSerializationApi::class)
private class CborContentConverter(private val json: Json) : ContentConverter {
    val mapper = CBORMapper()

    override suspend fun serialize(
        contentType: ContentType,
        charset: Charset,
        typeInfo: TypeInfo,
        value: Any?,
    ): OutgoingContent? {
        val serializer = json.serializersModule.serializerForTypeInfo(typeInfo)
        val element = castEncode(serializer, value)
        val jackson = element.mapToJackson(mapper)
        val data = mapper.writeValueAsBytes(jackson)
        return object : OutgoingContent.ByteArrayContent() {
            override fun bytes() = data
            override val contentType = ContentType.Application.Cbor
            override val contentLength = data.size.toLong()
        }
    }

    private fun <T> castEncode(
        serializer: KSerializer<T>,
        value: Any?,
    ): JsonElement {
        @Suppress("UNCHECKED_CAST")
        return json.encodeToJsonElement(
            serializer,
            value as T,
        )
    }

    override suspend fun deserialize(
        charset: Charset,
        typeInfo: TypeInfo,
        content: ByteReadChannel,
    ): Any? {
        val bytes = content.toByteArray()
        val decoded = mapper.readTree(bytes)
        val kotlinx = decoded.mapToKotlinx()
        val serializer = json.serializersModule.serializerForTypeInfo(typeInfo)
        return json.decodeFromJsonElement(serializer, kotlinx)
    }
}

private fun JsonElement.mapToJackson(mapper: CBORMapper): JsonNode =
    when (this) {
        is JsonNull -> NullNode.instance
        is JsonPrimitive -> when {
            isString -> StringNode(content)
            booleanOrNull != null -> BooleanNode.valueOf(boolean)
            longOrNull != null -> LongNode(long)
            doubleOrNull != null -> DoubleNode(double)
            else -> throw SerializationException("Unsupported primitive $this")
        }
        is JsonObject -> {
            val node = mapper.createObjectNode()
            for ((key, element) in this.entries) {
                node.set(key, element.mapToJackson(mapper))
            }
            node
        }
        is JsonArray -> {
            val node = mapper.createArrayNode()
            for (element in this) {
                node.add(element.mapToJackson(mapper))
            }
            node
        }
    }

private fun JsonNode.mapToKotlinx(): JsonElement = when (this) {
    NullNode.instance -> JsonNull
    is StringNode -> JsonPrimitive(stringValue())
    is BooleanNode -> JsonPrimitive(booleanValue())
    is ShortNode -> JsonPrimitive(shortValue())
    is IntNode -> JsonPrimitive(intValue())
    is LongNode -> JsonPrimitive(longValue())
    is FloatNode -> JsonPrimitive(floatValue())
    is DoubleNode -> JsonPrimitive(doubleValue())
    is ObjectNode -> buildJsonObject {
        for ((property, node) in properties()) {
            put(property, node.mapToKotlinx())
        }
    }
    is ArrayNode -> buildJsonArray {
        for (value in values()) {
            add(value.mapToKotlinx())
        }
    }
    else -> throw SerializationException("Unsupported primitive $this")
}
