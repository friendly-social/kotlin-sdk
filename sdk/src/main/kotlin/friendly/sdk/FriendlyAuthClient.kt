package friendly.sdk

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.setBody
import kotlinx.serialization.Serializable

public class FriendlyAuthClient(
    endpoint: FriendlyEndpoint,
    private val httpClient: HttpClient,
) {
    private val endpoint: FriendlyEndpoint = endpoint / "auth"

    @Serializable
    private data class GenerateRequestBody(
        val nickname: NicknameSerializable,
        val description: UserDescriptionSerializable,
        val interests: InterestListSerializable,
        val avatar: FilePreuploadDescriptorSerializable?,
        val socialLink: SocialLinkSerializable?,
    )

    @Serializable
    private data class GenerateResponseBody(
        val token: TokenSerializable,
        val id: UserIdSerializable,
        val accessHash: UserAccessHashSerializable,
    )

    public sealed interface GenerateResult {
        public fun orThrow(): Authorization

        public data class IOError(val cause: Exception) : GenerateResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : GenerateResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data class Success(val authorization: Authorization) :
            GenerateResult {
            override fun orThrow(): Authorization = authorization
        }
    }

    public suspend fun generate(
        nickname: Nickname,
        description: UserDescription,
        interests: InterestList,
        avatar: FilePreuploadDescriptor?,
        socialLink: SocialLink?,
    ): GenerateResult {
        val endpoint = endpoint / "generate"
        val requestBody = GenerateRequestBody(
            nickname = nickname.serializable(),
            description = description.serializable(),
            interests = interests.serializable(),
            avatar = avatar?.serializable(),
            socialLink = socialLink?.serializable(),
        )
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Post
            setBody(requestBody)
        }
        val response = when (request) {
            is IOError -> return GenerateResult.IOError(request.cause)
            is ServerError -> return GenerateResult.ServerError
            is Success -> request.response
        }
        val responseBody = when (response.status) {
            OK -> response.body<GenerateResponseBody>()
            else -> error("Unknown status")
        }
        val authorization = responseBody.toAuthorization()
        return GenerateResult.Success(authorization)
    }

    private fun GenerateResponseBody.toAuthorization(): Authorization =
        Authorization(
            id = id.typed(),
            accessHash = accessHash.typed(),
            token = token.typed(),
        )

    @Serializable
    private data class FirebaseRequestBody(
        val firebaseToken: FirebaseTokenSerializable,
    )

    @Serializable
    private data object FirebaseResponseBody

    public sealed interface FirebaseResult {
        public fun orThrow()

        public data class IOError(val cause: Exception) : FirebaseResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : FirebaseResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Success : FirebaseResult {
            override fun orThrow() {}
        }
    }

    public suspend fun firebase(
        authorization: Authorization,
        firebaseToken: FirebaseToken,
    ): FirebaseResult {
        val endpoint = endpoint / "firebase"
        val requestBody = FirebaseRequestBody(
            firebaseToken = firebaseToken.serializable(),
        )
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Post
            authorization(authorization)
            setBody(requestBody)
        }
        val response = when (request) {
            is IOError -> return FirebaseResult.IOError(request.cause)
            is ServerError -> return FirebaseResult.ServerError
            is Success -> request.response
        }
        when (response.status) {
            OK -> response.body<FirebaseResponseBody>()
            else -> error("Unknown status")
        }
        return FirebaseResult.Success
    }

    @Serializable
    private data object LogoutResponseBody

    public sealed interface LogoutResult {
        public fun orThrow()

        public data class IOError(val cause: Exception) : LogoutResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : LogoutResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Success : LogoutResult {
            override fun orThrow() {}
        }
    }

    @Serializable
    private data class EmailRequestBody(
        val email: EmailSerializable,
        val permission: TokenPermissionSerializable =
            TokenPermission.Write.serializable(),
    )

    public sealed interface EmailResult {
        public fun orThrow()

        public data class IOError(val cause: Exception) : EmailResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : EmailResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object UnknownEmail : EmailResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object Success : EmailResult {
            override fun orThrow() {}
        }
    }

    public suspend fun email(
        email: Email,
        localeCode: LocaleCode,
        permission: TokenPermission = Write,
    ): EmailResult {
        val endpoint = endpoint / "email"
        val requestBody = EmailRequestBody(
            email = email.serializable(),
            permission = permission.serializable(),
        )
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Post
            localeCode(localeCode)
            setBody(requestBody)
        }
        val response = when (request) {
            is IOError -> return EmailResult.IOError(request.cause)
            is ServerError -> return EmailResult.ServerError
            is Success -> request.response
        }
        return when (response.status) {
            Unauthorized -> UnknownEmail
            OK -> Success
            else -> error("Unknown status")
        }
    }

    @Serializable
    private class LoginRequestBody(
        val email: EmailSerializable,
        val code: LoginCodeSerializable,
        val permission: TokenPermissionSerializable =
            TokenPermission.Write.serializable(),
    )

    @Serializable
    private data class LoginResponseBody(
        val token: TokenSerializable,
        val id: UserIdSerializable,
        val accessHash: UserAccessHashSerializable,
    )

    public sealed interface LoginResult {
        public fun orThrow(): Authorization

        public data class IOError(val cause: Exception) : LoginResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object ServerError : LoginResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data object InvalidCode : LoginResult {
            override fun orThrow(): Nothing = error("$this")
        }
        public data class Success(val authorization: Authorization) :
            LoginResult {
            override fun orThrow(): Authorization = this.authorization
        }
    }

    public suspend fun login(
        email: Email,
        code: LoginCode,
        permission: TokenPermission = Write,
    ): LoginResult {
        val endpoint = endpoint / "login"
        val requestBody = LoginRequestBody(
            email = email.serializable(),
            code = code.serializable(),
            permission = permission.serializable(),
        )
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Post
            setBody(requestBody)
        }
        val response = when (request) {
            is IOError -> return LoginResult.IOError(request.cause)
            is ServerError -> return LoginResult.ServerError
            is Success -> request.response
        }
        val responseBody = when (response.status) {
            Forbidden -> return InvalidCode
            OK -> response.body<LoginResponseBody>()
            else -> error("Unknown status")
        }
        return LoginResult.Success(
            authorization = Authorization(
                token = responseBody.token.typed(),
                id = responseBody.id.typed(),
                accessHash = responseBody.accessHash.typed(),
            ),
        )
    }

    public suspend fun logout(authorization: Authorization): LogoutResult {
        val endpoint = endpoint / "logout"
        val request = httpClient.safeHttpRequest(endpoint.string) {
            method = Post
            authorization(authorization)
        }
        val response = when (request) {
            is IOError -> return LogoutResult.IOError(request.cause)
            is ServerError -> return LogoutResult.ServerError
            is Success -> request.response
        }
        when (response.status) {
            OK -> response.body<LogoutResponseBody>()
            else -> error("Unknown status")
        }
        return LogoutResult.Success
    }
}
