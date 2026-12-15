package friendly.sdk

import kotlin.time.Instant

public sealed interface CommunityPostDetails {
    public val id: CommunityPostId
    public val accessHash: CommunityPostAccessHash
    public val instant: Instant
    public val private: Boolean
    public val replyPreviews: List<UserDetails>
    public val sharedBy: List<UserDetails>
    public val newUnreadId: CommunityPostId?

    public val descriptor: CommunityPostDescriptor get() =
        CommunityPostDescriptor(id, accessHash)

    public fun serializable(): CommunityPostDetailsSerializable

    public data class Plain(
        override val id: CommunityPostId,
        override val accessHash: CommunityPostAccessHash,
        override val instant: Instant,
        override val private: Boolean,
        override val replyPreviews: List<UserDetails>,
        override val sharedBy: List<UserDetails>,
        override val newUnreadId: CommunityPostId?,
        val rich: RichDetails,
        val owner: UserDetails,
        val edited: Boolean,
    ) : CommunityPostDetails {

        override fun serializable(): CommunityPostDetailsSerializable.Plain =
            CommunityPostDetailsSerializable.Plain(
                id = id.serializable(),
                accessHash = accessHash.serializable(),
                instant = instant,
                private = private,
                replyPreviews = replyPreviews.map { preview ->
                    preview.serializable()
                },
                sharedBy = sharedBy.map { user ->
                    user.serializable()
                },
                newUnreadId = newUnreadId?.serializable(),
                rich = rich.serializable(),
                owner = owner.serializable(),
                edited = edited,
            )
    }

    public data class Deleted(
        override val id: CommunityPostId,
        override val accessHash: CommunityPostAccessHash,
        override val instant: Instant,
        override val private: Boolean,
        override val replyPreviews: List<UserDetails>,
        override val sharedBy: List<UserDetails>,
        override val newUnreadId: CommunityPostId?,
    ) : CommunityPostDetails {
        override fun serializable(): CommunityPostDetailsSerializable.Deleted =
            CommunityPostDetailsSerializable.Deleted(
                id = id.serializable(),
                accessHash = accessHash.serializable(),
                instant = instant,
                private = private,
                replyPreviews = replyPreviews.map { preview ->
                    preview.serializable()
                },
                sharedBy = sharedBy.map { user ->
                    user.serializable()
                },
                newUnreadId = newUnreadId?.serializable(),
            )
    }
}
