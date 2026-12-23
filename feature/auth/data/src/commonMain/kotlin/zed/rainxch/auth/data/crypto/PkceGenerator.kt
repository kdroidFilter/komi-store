package zed.rainxch.auth.data.crypto

import okio.ByteString.Companion.encodeUtf8
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalEncodingApi::class, ExperimentalUuidApi::class)
object PkceGenerator {
    private val b64 = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT)

    fun generate(): PkceTriplet {
        val state = b64.encode(randomBytes(STATE_UUIDS))
        val codeVerifier = b64.encode(randomBytes(VERIFIER_UUIDS))
        val codeChallenge = b64.encode(codeVerifier.encodeUtf8().sha256().toByteArray())

        return PkceTriplet(
            state = state,
            codeVerifier = codeVerifier,
            codeChallenge = codeChallenge,
        )
    }

    // A UUID is 16 bytes of the platform's secure random, the only common source of it
    private fun randomBytes(uuids: Int): ByteArray =
        List(uuids) { Uuid.random().toByteArray() }.reduce(ByteArray::plus)

    private const val STATE_UUIDS = 2
    private const val VERIFIER_UUIDS = 3
}
