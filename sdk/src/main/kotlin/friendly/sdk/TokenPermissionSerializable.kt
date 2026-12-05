package friendly.sdk

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException

@Serializable
@JvmInline
public value class TokenPermissionSerializable(public val string: String) {
    init {
        typedOr { string ->
            throw SerializationException("Unknown token permission '$string'")
        }
    }

    public inline fun typedOr(
        block: (String) -> TokenPermission,
    ): TokenPermission = when (string) {
        "write" -> Write
        "read" -> Read
        else -> block(string)
    }

    public fun typed(): TokenPermission = typedOr { string ->
        error("Unknown token permission '$string'")
    }
}
