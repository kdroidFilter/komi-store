package zed.rainxch.core.domain

import kotlinx.browser.window
import zed.rainxch.core.domain.model.system.Platform

private val userAgent get() = window.navigator.userAgent

/** The visitor's system: its files are the ones to offer. */
actual fun getPlatform(): Platform =
    when {
        "Android" in userAgent || "iPhone" in userAgent || "iPad" in userAgent -> Platform.ANDROID
        "Windows" in userAgent -> Platform.WINDOWS
        "Mac OS" in userAgent -> Platform.MACOS
        else -> Platform.LINUX
    }

actual fun getOsVersion(): String = "unknown"

actual fun getSystemLocaleTag(): String = window.navigator.language.ifBlank { "und" }
