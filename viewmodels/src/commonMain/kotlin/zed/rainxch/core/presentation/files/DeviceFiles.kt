package zed.rainxch.core.presentation.files

/** The files of the device; a browser has none. */
expect object DeviceFiles {
    fun exists(path: String): Boolean

    fun length(path: String): Long

    fun delete(path: String): Boolean
}
