package friendly.sdk

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class RichDetailsSerializable(
    val markdown: String,
    val entities: Entities,
) {
    public typealias Entities = Map<RichEntityIdSerializable, Entity>

    public fun typed(): RichDetails = RichDetails(
        markdown = markdown,
        entities = entities.entries.associate { (key, value) ->
            key.typed() to value.typed()
        },
    )

    @Serializable
    public sealed interface Entity {
        public fun typed(): RichDetails.Entity
    }

    @SerialName("mention")
    @Serializable
    public data class Mention(val user: UserDetailsSerializable) : Entity {
        override fun typed(): RichDetails.Mention = RichDetails.Mention(
            user = user.typed(),
        )
    }
}
