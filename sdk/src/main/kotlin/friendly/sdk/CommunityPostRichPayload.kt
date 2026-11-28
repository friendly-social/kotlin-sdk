package friendly.sdk

public data class CommunityPostRichPayload private constructor(
    val asRichPayload: RichPayload,
) {
    public val markdown: String get() = asRichPayload.markdown
    public val entities: RichPayload.Entities get() = asRichPayload.entities

    public fun serializable(): CommunityPostRichPayloadSerializable {
        val entities =
            entities.entries.associate { (key, value) ->
                key.serializable() to value.serializable()
            }
        return CommunityPostRichPayloadSerializable(
            markdown = markdown,
            entities = entities,
        )
    }

    public sealed interface Of {
        public data class Fail(val message: String) : Of
        public data class Ok(val payload: CommunityPostRichPayload) : Of
    }

    public sealed interface OfRichPayload {
        public data class Fail(val message: String) : OfRichPayload
        public data class Ok(val payload: CommunityPostRichPayload) :
            OfRichPayload
    }

    public companion object {
        public val MaxLength: Int = 10_240
        public val MaxEntities: Int = 1_000

        public fun ofRichPayload(asRichPayload: RichPayload): OfRichPayload {
            if (asRichPayload.markdown.length > MaxLength) {
                return OfRichPayload.Fail(
                    message = "Post can't be longer than $MaxLength",
                )
            }
            if (asRichPayload.entities.keys.size > MaxEntities) {
                return OfRichPayload.Fail(
                    message = "Can't have more entities than $MaxEntities",
                )
            }
            val payload = CommunityPostRichPayload(asRichPayload)
            return OfRichPayload.Ok(payload)
        }

        // Avoids parsing markdown that is out of limits anyways
        public fun of(
            markdown: String,
            entities: RichPayload.Entities = emptyMap(),
        ): Of {
            if (markdown.length > MaxLength) {
                return Of.Fail("Post can't be longer than $MaxLength")
            }
            if (entities.keys.size > MaxEntities) {
                return Of.Fail("Can't have more entities than $MaxEntities")
            }
            return when (val of = RichPayload.of(markdown, entities)) {
                is Fail -> Of.Fail(of.message)
                is Ok -> Of.Ok(
                    payload = CommunityPostRichPayload(
                        asRichPayload = of.payload,
                    ),
                )
            }
        }

        public fun orThrow(
            markdown: String,
            entities: RichPayload.Entities = emptyMap(),
        ): CommunityPostRichPayload = when (val of = of(markdown, entities)) {
            is Ok -> of.payload
            is Fail -> error(of.message)
        }
    }
}
