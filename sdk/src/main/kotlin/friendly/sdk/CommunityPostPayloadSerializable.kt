package friendly.sdk

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException

@Serializable
public data class CommunityPostPayloadSerializable(
    val rich: CommunityPostRichPayloadSerializable,
    val replyTo: ReplyTo? = null,
    val private: Boolean = false,
) {
    public fun typed(): CommunityPostPayload = when (
        val of = CommunityPostPayload.of(
            rich = rich.typed(),
            replyTo = replyTo?.typed(),
            private = private,
        )
    ) {
        is Fail -> throw SerializationException(of.message)
        is Ok -> of.payload
    }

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
