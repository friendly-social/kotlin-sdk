package friendly.sdk

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
public sealed interface CommunityPostDetailsSerializable {
    public val id: CommunityPostIdSerializable
    public val accessHash: CommunityPostAccessHashSerializable
    public val instant: Instant
    public val private: Boolean
    public val replyPreviews: List<UserDetailsSerializable>
    public val sharedBy: List<UserDetailsSerializable>
    public val newUnreadId: CommunityPostIdSerializable?

    public fun typed(): CommunityPostDetails

    @Serializable
    @SerialName("plain")
    public data class Plain(
        override val id: CommunityPostIdSerializable,
        override val accessHash: CommunityPostAccessHashSerializable,
        override val instant: Instant,
        override val private: Boolean,
        override val replyPreviews: List<UserDetailsSerializable>,
        override val sharedBy: List<UserDetailsSerializable>,
        override val newUnreadId: CommunityPostIdSerializable?,
        val rich: RichDetailsSerializable,
        val owner: UserDetailsSerializable,
        val edited: Boolean,
    ) : CommunityPostDetailsSerializable {
        override fun typed(): CommunityPostDetails.Plain =
            CommunityPostDetails.Plain(
                id = id.typed(),
                accessHash = accessHash.typed(),
                instant = instant,
                private = private,
                replyPreviews = replyPreviews.map { preview ->
                    preview.typed()
                },
                sharedBy = sharedBy.map { user ->
                    user.typed()
                },
                newUnreadId = newUnreadId?.typed(),
                rich = rich.typed(),
                owner = owner.typed(),
                edited = edited,
            )
    }

    @Serializable
    @SerialName("deleted")
    public data class Deleted(
        override val id: CommunityPostIdSerializable,
        override val accessHash: CommunityPostAccessHashSerializable,
        override val instant: Instant,
        override val private: Boolean,
        override val replyPreviews: List<UserDetailsSerializable>,
        override val sharedBy: List<UserDetailsSerializable>,
        override val newUnreadId: CommunityPostIdSerializable?,
    ) : CommunityPostDetailsSerializable {
        override fun typed(): CommunityPostDetails.Deleted =
            CommunityPostDetails.Deleted(
                id = id.typed(),
                accessHash = accessHash.typed(),
                instant = instant,
                private = private,
                replyPreviews = replyPreviews.map { preview ->
                    preview.typed()
                },
                sharedBy = sharedBy.map { user ->
                    user.typed()
                },
                newUnreadId = newUnreadId?.typed(),
            )
    }
}
