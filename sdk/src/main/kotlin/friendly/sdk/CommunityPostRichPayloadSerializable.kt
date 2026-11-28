package friendly.sdk

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException

@Serializable
public data class CommunityPostRichPayloadSerializable(
    val markdown: String,
    val entities: RichPayloadSerializable.Entities,
) {
    public fun typed(): CommunityPostRichPayload {
        val entities = entities.entries.associate { (key, value) ->
            key.typed() to value.typed()
        }
        return when (
            val of = CommunityPostRichPayload.of(markdown, entities)
        ) {
            is Ok -> of.payload
            is Fail -> throw SerializationException(of.message)
        }
    }
}
