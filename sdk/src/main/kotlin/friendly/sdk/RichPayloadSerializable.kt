package friendly.sdk

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class RichPayloadSerializable(
    val markdown: String,
    val entities: Entities,
) {
    public typealias Entities = Map<RichEntityIdSerializable, Entity>

    @Serializable
    public sealed interface Entity {
        public fun typed(): RichPayload.Entity
    }

    @SerialName("mention")
    @Serializable
    public data class Mention(val userId: UserIdSerializable) : Entity {
        override fun typed(): RichPayload.Mention = RichPayload.Mention(
            userId = userId.typed(),
        )
    }
}
