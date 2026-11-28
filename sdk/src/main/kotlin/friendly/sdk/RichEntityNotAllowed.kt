package friendly.sdk

public data class RichEntityNotAllowed(
    val id: RichEntityId,
    val reason: Reason,
) {
    public fun serializable(): RichEntityNotAllowedSerializable =
        RichEntityNotAllowedSerializable(
            id = id.serializable(),
            reason = reason.serializable(),
        )

    public sealed interface Reason {
        public fun serializable(): RichEntityNotAllowedSerializable.Reason
    }

    public sealed interface Mention : Reason {
        override fun serializable(): RichEntityNotAllowedSerializable.Mention

        public data object NotFound : Mention {
            override fun toString(): String =
                "RichEntityNotAllowedSerializable.Mention.NotFound"

            @Suppress("ktlint:standard:max-line-length")
            override fun serializable(): RichEntityNotAllowedSerializable.Mention.NotFound =
                RichEntityNotAllowedSerializable.Mention.NotFound
        }
    }
}
