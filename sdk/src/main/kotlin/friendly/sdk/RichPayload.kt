package friendly.sdk

public data class RichPayload private constructor(
    val markdown: String,
    val entities: Map<RichEntityId, Entity>,
) {
    public typealias Entities = Map<RichEntityId, Entity>

    public sealed interface Entity {
        public fun serializable(): RichPayloadSerializable.Entity
    }

    public data class Mention(val userId: UserId) : Entity {
        override fun serializable(): RichPayloadSerializable.Mention =
            RichPayloadSerializable.Mention(
                userId = userId.serializable(),
            )
    }

    public sealed interface Of {
        public data class Fail(val message: String) : Of
        public data class Ok(val payload: RichPayload) : Of
    }

    public companion object {
        public fun of(markdown: String, entities: Entities): Of {
            val markdownEntities = when (
                val result = RichCommonmark.extractEntities(markdown)
            ) {
                is Fail -> return Of.Fail(result.message)
                is Ok -> result.entities.toSet()
            }
            val missingEntities =
                entities.keys.filter { entity -> entity !in markdownEntities } +
                    markdownEntities.filter { entity -> entity !in entities }
            if (missingEntities.isNotEmpty()) {
                return Of.Fail(
                    "Markdown entities and map of entities are not consistent. Missing entities: $missingEntities",
                )
            }
            val payload = RichPayload(markdown, entities)
            return Of.Ok(payload)
        }
    }
}
