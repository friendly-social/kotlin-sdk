package friendly.sdk

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.setBody
import kotlinx.serialization.Serializable

public class FriendlyCommunityClient(
    endpoint: FriendlyEndpoint,
    private val httpClient: HttpClient,
) {
    private val endpoint: FriendlyEndpoint = endpoint / "community"

    public sealed interface ShareResult {
        public fun orThrow()

        public data class IOError(val cause: Exception) : ShareResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : ShareResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Unauthorized : ShareResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object NotFound : ShareResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Forbidden : ShareResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Ok : ShareResult {
            override fun orThrow() {}
        }
    }

    public suspend fun share(
        authorization: Authorization,
        post: CommunityPostDescriptor,
    ): ShareResult {
        val endpoint = endpoint /
            post.id.long.toString() /
            post.accessHash.string /
            "share"
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Post
            authorization(authorization)
        }
        val response = when (request) {
            is IOError -> return ShareResult.IOError(request.cause)
            is ServerError -> return ShareResult.ServerError
            is Success -> request.response
        }
        return when (response.status) {
            NotFound -> ShareResult.NotFound
            Unauthorized -> ShareResult.Unauthorized
            Forbidden -> ShareResult.Forbidden
            OK -> ShareResult.Ok
            else -> error("Unknown status code")
        }
    }

    public sealed interface UnshareResult {
        public fun orThrow()

        public data class IOError(val cause: Exception) : UnshareResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : UnshareResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Unauthorized : UnshareResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object NotFound : UnshareResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Ok : UnshareResult {
            override fun orThrow() {}
        }
    }

    public suspend fun unshare(
        authorization: Authorization,
        post: CommunityPostDescriptor,
    ): UnshareResult {
        val endpoint = endpoint /
            post.id.long.toString() /
            post.accessHash.string /
            "unshare"
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Post
            authorization(authorization)
        }
        val response = when (request) {
            is IOError -> return UnshareResult.IOError(request.cause)
            is ServerError -> return UnshareResult.ServerError
            is Success -> request.response
        }
        return when (response.status) {
            NotFound -> UnshareResult.NotFound
            Unauthorized -> UnshareResult.Unauthorized
            OK -> UnshareResult.Ok
            else -> error("Unknown status code")
        }
    }

    public sealed interface PostResult {
        public fun orThrow(): CommunityPostDetails.Plain

        public data class IOError(val cause: Exception) : PostResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : PostResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Unauthorized : PostResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object NotFound : PostResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data class EntityNotAllowed(
            val notAllowed: RichEntityNotAllowed,
        ) : PostResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data class Success(val details: CommunityPostDetails.Plain) :
            PostResult {
            override fun orThrow(): CommunityPostDetails.Plain = details
        }
    }

    public suspend fun post(
        authorization: Authorization,
        payload: CommunityPostPayload,
    ): PostResult {
        val requestBody = payload.serializable()
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Post
            authorization(authorization)
            setBody(requestBody)
        }
        val response = when (request) {
            is IOError -> return PostResult.IOError(request.cause)
            is ServerError -> return PostResult.ServerError
            is Success -> request.response
        }
        return when (response.status) {
            NotFound -> PostResult.NotFound
            Unauthorized -> PostResult.Unauthorized
            Conflict -> {
                val responseBody =
                    response.body<RichEntityNotAllowedSerializable>()
                PostResult.EntityNotAllowed(responseBody.typed())
            }
            OK -> {
                val responseBody =
                    response.body<CommunityPostDetailsSerializable.Plain>()
                PostResult.Success(responseBody.typed())
            }
            else -> error("Unknown status code")
        }
    }

    public sealed interface Details2Result {
        public fun orThrow(): Success

        public data class IOError(val cause: Exception) : Details2Result {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : Details2Result {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Unauthorized : Details2Result {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object NotFound : Details2Result {
            override fun orThrow(): Nothing = error("$this")
        }
        public data class Success(
            val post: CommunityPostDetails,
            val replies: Cursor<CommunityPostReply>,
            val upstream: List<CommunityPostDetails>,
        ) : Details2Result {
            override fun orThrow(): Success = this
        }
    }

    public suspend fun details2(
        authorization: Authorization,
        descriptor: CommunityPostDescriptor,
    ): Details2Result {
        val endpoint = endpoint / "2" /
            descriptor.id.long.toString() /
            descriptor.accessHash.string
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Get
            authorization(authorization)
        }
        val response = when (request) {
            is IOError -> return Details2Result.IOError(request.cause)
            is ServerError -> return Details2Result.ServerError
            is Success -> request.response
        }
        val responseBody = when (response.status) {
            Unauthorized -> return Details2Result.Unauthorized
            NotFound -> return Details2Result.NotFound
            OK -> response.body<Details2ResponseBody>()
            else -> error("Unknown status code")
        }
        return responseBody.typed()
    }

    @Serializable
    private data class Details2ResponseBody(
        val post: CommunityPostDetailsSerializable,
        val replies: CursorSerializable<CommunityPostReplySerializable>,
        val upstream: List<CommunityPostDetailsSerializable>,
    )

    private fun Details2ResponseBody.typed(): Details2Result.Success =
        Details2Result.Success(
            post = post.typed(),
            replies = replies.typed { post -> post.typed() },
            upstream = upstream.map { post -> post.typed() },
        )

    public sealed interface DetailsResult {
        public fun orThrow(): Success

        public data class IOError(val cause: Exception) : DetailsResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : DetailsResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Unauthorized : DetailsResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data class Success(
            val post: CommunityPostDetails,
            val replies: Cursor<CommunityPostDetails>,
            val upstream: List<CommunityPostDetails>,
        ) : DetailsResult {
            override fun orThrow(): Success = this
        }
    }

    public suspend fun details(
        authorization: Authorization,
        descriptor: CommunityPostDescriptor,
    ): DetailsResult {
        val endpoint = endpoint /
            descriptor.id.long.toString() /
            descriptor.accessHash.string
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Get
            authorization(authorization)
        }
        val response = when (request) {
            is IOError -> return DetailsResult.IOError(request.cause)
            is ServerError -> return DetailsResult.ServerError
            is Success -> request.response
        }
        val responseBody = when (response.status) {
            Unauthorized -> return DetailsResult.Unauthorized
            OK -> response.body<DetailsResponseBody>()
            else -> error("Unknown status code")
        }
        return responseBody.typed()
    }

    @Serializable
    private data class DetailsResponseBody(
        val post: CommunityPostDetailsSerializable,
        val replies: CursorSerializable<CommunityPostDetailsSerializable>,
        val upstream: List<CommunityPostDetailsSerializable>,
    )

    private fun DetailsResponseBody.typed(): DetailsResult.Success =
        DetailsResult.Success(
            post = post.typed(),
            replies = replies.typed { post -> post.typed() },
            upstream = upstream.map { post -> post.typed() },
        )

    public sealed interface ListResult {
        public fun orThrow(): Cursor<CommunityPostDetails.Plain>

        public data class IOError(val cause: Exception) : ListResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : ListResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Unauthorized : ListResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data class Success(
            val cursor: Cursor<CommunityPostDetails.Plain>,
        ) : ListResult {
            override fun orThrow(): Cursor<CommunityPostDetails.Plain> = cursor
        }
    }

    public suspend fun list(
        authorization: Authorization,
        cursorId: CursorId?,
    ): ListResult {
        var endpoint = endpoint / "list"
        if (cursorId != null) {
            endpoint = endpoint / cursorId.string
        }
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Get
            authorization(authorization)
        }
        val response = when (request) {
            is IOError -> return ListResult.IOError(request.cause)
            is ServerError -> return ListResult.ServerError
            is Success -> request.response
        }
        val responseBody = when (response.status) {
            Unauthorized -> return ListResult.Unauthorized
            OK -> response.body<
                CursorSerializable<CommunityPostDetailsSerializable.Plain>,
                >()
            else -> error("Unknown status code")
        }
        val cursor = responseBody.typed { post -> post.typed() }
        return ListResult.Success(cursor)
    }

    public sealed interface FromResult {
        public fun orThrow(): Cursor<CommunityPostDetails>

        public data class IOError(val cause: Exception) : FromResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : FromResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Unauthorized : FromResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object NotFound : FromResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data class Success(val cursor: Cursor<CommunityPostDetails>) :
            FromResult {
            override fun orThrow(): Cursor<CommunityPostDetails> = cursor
        }
    }

    public suspend fun from(
        authorization: Authorization,
        userDescriptor: UserDescriptor,
        cursorId: CursorId?,
    ): FromResult {
        var endpoint = endpoint / "from" /
            userDescriptor.id.long.toString() /
            userDescriptor.accessHash.string
        if (cursorId != null) {
            endpoint = endpoint / cursorId.string
        }
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Get
            authorization(authorization)
        }
        val response = when (request) {
            is IOError -> return FromResult.IOError(request.cause)
            is ServerError -> return FromResult.ServerError
            is Success -> request.response
        }
        val responseBody = when (response.status) {
            Unauthorized -> return FromResult.Unauthorized
            NotFound -> return FromResult.NotFound
            OK -> response.body<
                CursorSerializable<CommunityPostDetailsSerializable>,
                >()
            else -> error("Unknown status code")
        }
        val cursor = responseBody.typed { post -> post.typed() }
        return FromResult.Success(cursor)
    }

    public sealed interface Replies2Result {
        public fun orThrow(): Cursor<CommunityPostDetails>

        public data class IOError(val cause: Exception) : Replies2Result {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : Replies2Result {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Unauthorized : Replies2Result {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object NotFound : Replies2Result {
            override fun orThrow(): Nothing = error("$this")
        }
        public data class Success(val cursor: Cursor<CommunityPostDetails>) :
            Replies2Result {
            override fun orThrow(): Cursor<CommunityPostDetails> = cursor
        }
    }

    public suspend fun replies2(
        authorization: Authorization,
        replyTo: CommunityPostDescriptor,
        cursorId: CursorId?,
    ): Replies2Result {
        var endpoint = endpoint /
            replyTo.id.long.toString() /
            replyTo.accessHash.string /
            "replies2"
        if (cursorId != null) {
            endpoint = endpoint / cursorId.string
        }
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Get
            authorization(authorization)
        }
        val response = when (request) {
            is IOError -> return Replies2Result.IOError(request.cause)
            is ServerError -> return Replies2Result.ServerError
            is Success -> request.response
        }
        val responseBody = when (response.status) {
            Unauthorized -> return Replies2Result.Unauthorized
            NotFound -> return Replies2Result.NotFound
            OK -> response.body<
                CursorSerializable<CommunityPostDetailsSerializable>,
                >()
            else -> error("Unknown status code")
        }
        val cursor = responseBody.typed { post -> post.typed() }
        return Replies2Result.Success(cursor)
    }

    public sealed interface RepliesResult {
        public fun orThrow(): Cursor<CommunityPostDetails>

        public data class IOError(val cause: Exception) : RepliesResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : RepliesResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Unauthorized : RepliesResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object NotFound : RepliesResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data class Success(val cursor: Cursor<CommunityPostDetails>) :
            RepliesResult {
            override fun orThrow(): Cursor<CommunityPostDetails> = cursor
        }
    }

    public suspend fun replies(
        authorization: Authorization,
        replyTo: CommunityPostDescriptor,
        cursorId: CursorId?,
    ): RepliesResult {
        var endpoint = endpoint /
            replyTo.id.long.toString() /
            replyTo.accessHash.string /
            "replies"
        if (cursorId != null) {
            endpoint = endpoint / cursorId.string
        }
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Get
            authorization(authorization)
        }
        val response = when (request) {
            is IOError -> return RepliesResult.IOError(request.cause)
            is ServerError -> return RepliesResult.ServerError
            is Success -> request.response
        }
        val responseBody = when (response.status) {
            Unauthorized -> return RepliesResult.Unauthorized
            NotFound -> return RepliesResult.NotFound
            OK -> response.body<
                CursorSerializable<CommunityPostDetailsSerializable>,
                >()
            else -> error("Unknown status code")
        }
        val cursor = responseBody.typed { post -> post.typed() }
        return RepliesResult.Success(cursor)
    }

    @Serializable
    private data class EditRequestBody(
        val rich: FieldSerializable<CommunityPostRichPayloadSerializable>?,
    )

    public sealed interface EditResult {
        public fun orThrow()

        public data class IOError(val cause: Exception) : EditResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : EditResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Unauthorized : EditResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object NotFound : EditResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data class Ok(val details: CommunityPostDetails) : EditResult {
            override fun orThrow() {}
        }
    }

    public suspend fun edit(
        authorization: Authorization,
        id: CommunityPostId,
        rich: Field<CommunityPostRichPayload>?,
    ): EditResult {
        val endpoint = endpoint / id.long.toString() / "edit"
        val requestBody = EditRequestBody(
            rich = rich?.serializable { value -> value.serializable() },
        )
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Post
            authorization(authorization)
            setBody(requestBody)
        }
        val response = when (request) {
            is IOError -> return EditResult.IOError(request.cause)
            is ServerError -> return EditResult.ServerError
            is Success -> request.response
        }
        val responseBody = when (response.status) {
            OK -> response.body<CommunityPostDetailsSerializable.Plain>()
            Unauthorized -> return EditResult.Unauthorized
            NotFound -> return EditResult.NotFound
            else -> error("Unknown status code")
        }
        return EditResult.Ok(responseBody.typed())
    }

    public sealed interface DeleteResult {
        public fun orThrow()

        public data class IOError(val cause: Exception) : DeleteResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : DeleteResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Unauthorized : DeleteResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object NotFound : DeleteResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Success : DeleteResult {
            override fun orThrow() {}
        }
    }

    public suspend fun delete(
        authorization: Authorization,
        id: CommunityPostId,
    ): DeleteResult {
        val endpoint = endpoint / id.long.toString() / "delete"
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Post
            authorization(authorization)
        }
        val response = when (request) {
            is IOError -> return DeleteResult.IOError(request.cause)
            is ServerError -> return DeleteResult.ServerError
            is Success -> request.response
        }
        return when (response.status) {
            OK -> DeleteResult.Success
            Unauthorized -> DeleteResult.Unauthorized
            NotFound -> DeleteResult.NotFound
            else -> error("Unknown status code")
        }
    }

    public sealed interface ReadResult {
        public fun orThrow()

        public data class IOError(val cause: Exception) : ReadResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : ReadResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Unauthorized : ReadResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object NotFound : ReadResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Success : ReadResult {
            override fun orThrow() {}
        }
    }

    public suspend fun read(
        authorization: Authorization,
        descriptor: CommunityPostDescriptor,
    ): ReadResult {
        val endpoint = endpoint /
            descriptor.id.long.toString() /
            descriptor.accessHash.string /
            "read"
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Post
            authorization(authorization)
        }
        val response = when (request) {
            is IOError -> return ReadResult.IOError(request.cause)
            is ServerError -> return ReadResult.ServerError
            is Success -> request.response
        }
        return when (response.status) {
            OK -> ReadResult.Success
            Unauthorized -> ReadResult.Unauthorized
            NotFound -> ReadResult.NotFound
            else -> error("Unknown status code")
        }
    }
}
