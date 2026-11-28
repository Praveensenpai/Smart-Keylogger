package com.bshu2.androidkeylogger

import com.bshu2.androidkeylogger.data.TelegramResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TelegramResponseTest {

    @Test
    fun readsMessageIdFromSendDocumentReply() {
        val body = """{"ok":true,"result":{"message_id":4242,"date":1795860000}}"""
        assertEquals(4242L, TelegramResponse.messageId(body))
    }

    @Test
    fun missingMessageIdIsNull() {
        assertNull(TelegramResponse.messageId("""{"ok":false,"description":"Bad Request"}"""))
    }

    @Test
    fun malformedBodyIsNull() {
        assertNull(TelegramResponse.messageId("not json"))
    }
}
