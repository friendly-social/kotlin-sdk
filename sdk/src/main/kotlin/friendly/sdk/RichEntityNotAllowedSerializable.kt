package friendly.sdk

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class RichEntityNotAllowedSerializable(
    val id: RichEntityIdSerializable,
    val reason: Reason,
) {
    public fun typed(): RichEntityNotAllowed = RichEntityNotAllowed(
        id = id.typed(),
        reason = reason.typed(),
    )

    @Serializable
    public sealed interface Reason {
        public fun typed(): RichEntityNotAllowed.Reason
    }

    @Serializable
    public sealed interface Mention : Reason {
        override fun typed(): RichEntityNotAllowed.Mention

        @Serializable
        @SerialName("not_found")
        public data object NotFound : Mention {
            override fun toString(): String =
                "RichEntityNotAllowed.Mention.NotFound"

            override fun typed(): RichEntityNotAllowed.Mention.NotFound =
                RichEntityNotAllowed.Mention.NotFound
        }
    }
}
