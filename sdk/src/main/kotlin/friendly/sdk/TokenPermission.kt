package friendly.sdk

public sealed interface TokenPermission {
    public fun serializable(): TokenPermissionSerializable

    public data object Write : TokenPermission {
        override fun serializable(): TokenPermissionSerializable =
            TokenPermissionSerializable(string = "write")
    }

    public data object Read : TokenPermission {
        override fun serializable(): TokenPermissionSerializable =
            TokenPermissionSerializable(string = "read")
    }
}
