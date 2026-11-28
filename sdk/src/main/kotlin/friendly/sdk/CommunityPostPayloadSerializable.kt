package friendly.sdk

import kotlinx.serialization.Serializable

@Serializable
public data class CommunityPostPayloadSerializable(
    val rich: CommunityPostRichPayloadSerializable,
    val replyTo: ReplyTo? = null,
) {
    public fun typed(): CommunityPostPayload = CommunityPostPayload(
        rich = rich.typed(),
        replyTo = replyTo?.typed(),
    )

    @Serializable
    public data class ReplyTo(
        val post: CommunityPostDescriptorSerializable,
        val continueThread: Boolean,
    ) {
        public fun typed(): CommunityPostPayload.ReplyTo =
            CommunityPostPayload.ReplyTo(
                post = post.typed(),
                continueThread = continueThread,
            )
    }
}
