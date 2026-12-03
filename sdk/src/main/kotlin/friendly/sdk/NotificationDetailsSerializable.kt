package friendly.sdk

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public sealed interface NotificationDetailsSerializable {
    public fun typed(): NotificationDetails

    @Serializable
    @SerialName("new_request")
    public data class NewRequest(
        val from: UserDetailsSerializable,
        val isMutual: Boolean,
    ) : NotificationDetailsSerializable {
        override fun typed(): NotificationDetails =
            NotificationDetails.NewRequest(
                from = from.typed(),
                isMutual = isMutual,
            )
    }

    @Serializable
    @SerialName("new_reply")
    public data class NewReply(
        val post: CommunityPostDetailsSerializable.Plain,
    ) : NotificationDetailsSerializable {
        override fun typed(): NotificationDetails.NewReply =
            NotificationDetails.NewReply(
                post = post.typed(),
            )
    }

    @Serializable
    @SerialName("mention")
    public data class Mention(
        val post: CommunityPostDetailsSerializable.Plain,
    ) : NotificationDetailsSerializable {
        override fun typed(): NotificationDetails.Mention =
            NotificationDetails.Mention(
                post = post.typed(),
            )
    }
}
