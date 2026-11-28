package friendly.sdk

public data class RichEntityId(val long: Long) {
    public fun serializable(): RichEntityIdSerializable =
        RichEntityIdSerializable(long)
}
