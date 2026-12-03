package friendly.sdk

public sealed interface NotificationDetails {
    public fun serializable(): NotificationDetailsSerializable

    public data class NewRequest(val from: UserDetails, val isMutual: Boolean) :
        NotificationDetails {
        @Suppress("ktlint:standard:max-line-length")
        override fun serializable(): NotificationDetailsSerializable.NewRequest =
            NotificationDetailsSerializable.NewRequest(
                from = from.serializable(),
                isMutual = isMutual,
            )
    }

    public data class NewReply(val post: CommunityPostDetails.Plain) :
        NotificationDetails {
        override fun serializable(): NotificationDetailsSerializable.NewReply =
            NotificationDetailsSerializable.NewReply(
                post = post.serializable(),
            )
    }

    public data class Mention(val post: CommunityPostDetails.Plain) :
        NotificationDetails {
        override fun serializable(): NotificationDetailsSerializable.Mention =
            NotificationDetailsSerializable.Mention(
                post = post.serializable(),
            )
    }
}
