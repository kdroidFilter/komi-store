package zed.rainxch.core.presentation.utils

import zed.rainxch.core.presentation.texts.Texts
import kotlinx.coroutines.runBlocking
import zed.rainxch.core.domain.model.error.RateLimitException
import zed.rainxch.core.domain.model.error.RateLimitInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ErrorMessagesTest {
    @Test
    fun a_rate_limit_shows_the_rate_limit_message() {
        val error = RateLimitException(RateLimitInfo(limit = 60, remaining = 0, resetTimestamp = 0))

        assertEquals(Texts.rate_limit_try_again, error.userMessageResource(Texts.failed_to_load))
    }

    @Test
    fun an_error_with_a_message_keeps_it() =
        runBlocking {
            val error = Exception("Not Found")

            assertNull(error.userMessageResource(Texts.failed_to_load))
            assertEquals("Not Found", error.toUserMessage(Texts.failed_to_load))
        }

    @Test
    fun an_error_without_a_message_falls_back() {
        assertEquals(Texts.failed_to_load, Exception().userMessageResource(Texts.failed_to_load))
    }
}
