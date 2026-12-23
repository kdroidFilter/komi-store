package zed.rainxch.core.data.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import zed.rainxch.core.domain.model.settings.ProxyConfig

/** The browser chooses its own proxy. */
actual fun createPlatformHttpClient(proxyConfig: ProxyConfig): HttpClient = HttpClient(Js)
