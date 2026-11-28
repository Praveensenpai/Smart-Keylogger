package com.bshu2.androidkeylogger.data

/**
 * Reads the message id out of a Telegram Bot API reply. Pure Kotlin so the
 * parser is unit-tested without Android or network.
 */
object TelegramResponse {
    private val MESSAGE_ID = Regex("\"message_id\"\\s*:\\s*(\\d+)")

    fun messageId(body: String): Long? =
        MESSAGE_ID.find(body)?.groupValues?.getOrNull(1)?.toLongOrNull()
}
