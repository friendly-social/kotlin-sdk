package friendly.sdk

public data class RichDetails(val markdown: String, val entities: Entities) {
    public typealias Entities = Map<RichEntityId, Entity>

    public fun serializable(): RichDetailsSerializable =
        RichDetailsSerializable(
            markdown = markdown,
            entities = entities.entries.associate { (key, value) ->
                key.serializable() to value.serializable()
            },
        )

    public sealed interface Entity {
        public fun serializable(): RichDetailsSerializable.Entity
    }

    public data class Mention(val user: UserDetails) : Entity {
        override fun serializable(): RichDetailsSerializable.Mention =
            RichDetailsSerializable.Mention(
                user = user.serializable(),
            )
    }
}
