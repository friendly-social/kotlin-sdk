package friendly.sdk

import kotlinx.serialization.Serializable

@Serializable
@JvmInline
public value class RichEntityIdSerializable(public val long: Long) {
    public fun typed(): RichEntityId = RichEntityId(long)
}
