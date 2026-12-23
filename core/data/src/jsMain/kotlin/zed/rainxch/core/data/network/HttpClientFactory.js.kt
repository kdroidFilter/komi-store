package zed.rainxch.core.data.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import io.ktor.client.plugins.HttpResponseValidator
import kotlinx.io.IOException
import zed.rainxch.core.domain.model.settings.ProxyConfig

/** The browser chooses its own proxy. */
actual fun createPlatformHttpClient(proxyConfig: ProxyConfig): HttpClient =
    HttpClient(Js) {
        // A request that fails throws an `Error` here, which nothing in the common code catches
        HttpResponseValidator {
            handleResponseExceptionWithRequest { cause, _ -> if (cause is Error) throw IOException(cause.message, cause) }
        }
    }
