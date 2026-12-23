package zed.rainxch.core.presentation.files

actual object DeviceFiles {
    actual fun exists(path: String): Boolean = false

    actual fun length(path: String): Long = 0

    actual fun delete(path: String): Boolean = false
}
