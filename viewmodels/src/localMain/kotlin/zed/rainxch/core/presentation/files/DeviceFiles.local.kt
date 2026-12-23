package zed.rainxch.core.presentation.files

import java.io.File

actual object DeviceFiles {
    actual fun exists(path: String): Boolean = File(path).exists()

    actual fun length(path: String): Long = File(path).length()

    actual fun delete(path: String): Boolean = File(path).delete()
}
