package friendly.sdk

public data class CommunityPostPayload(
    val rich: CommunityPostRichPayload,
    val replyTo: ReplyTo? = null,
) {
    public fun serializable(): CommunityPostPayloadSerializable =
        CommunityPostPayloadSerializable(
            rich = rich.serializable(),
            replyTo = replyTo?.serializable(),
        )

    public data class ReplyTo(
        val post: CommunityPostDescriptor,
        /**
         * True when client thinks it is about to continue thread.
         *
         * Client may have stale data, and thread could have gone further
         * without it received updates. In that case, if client says it wants to
         * continue thread, it will be continued as if client saw these updates
         * and appended their message as last.
         *
         * If thread was split into multiple threads, message is sent as a
         * direct ancestor of [replyTo].
         */
        val continueThread: Boolean,
    ) {
        public fun serializable(): CommunityPostPayloadSerializable.ReplyTo =
            CommunityPostPayloadSerializable.ReplyTo(
                post = post.serializable(),
                continueThread = continueThread,
            )
    }
}
