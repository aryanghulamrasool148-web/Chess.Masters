package com.chessmasters.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class ChessComProfile(
    val username: String,
    val name: String,
    val title: String,
    val avatar: String,
    val profileUrl: String,
    val fideRating: Int?,
    val followers: Int?,
    val lastOnline: Long?
)

object ChessComApi {
    suspend fun profile(username: String): Result<ChessComProfile> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = username.trim().lowercase()
            require(clean.matches(Regex("[a-z0-9_-]{2,30}"))) { "Enter a valid Chess.com username." }
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val connection = (URL("https://api.chess.com/pub/player/$encoded").openConnection() as HttpURLConnection)
            try {
                connection.requestMethod = "GET"
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("User-Agent", "Chess.Masters/0.1 (https://github.com/aryanghulamrasool148-web/Chess.Masters)")
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val body = stream.bufferedReader().use { it.readText() }
                require(code in 200..299) {
                    if (code == 404) "Chess.com username not found." else "Chess.com returned HTTP $code."
                }
                val json = JSONObject(body)
                ChessComProfile(
                    username = json.optString("username", clean),
                    name = json.optString("name", ""),
                    title = json.optString("title", ""),
                    avatar = json.optString("avatar", ""),
                    profileUrl = json.optString("url", "https://www.chess.com/member/$clean"),
                    fideRating = json.takeIf { it.has("fide") && !it.isNull("fide") }?.optInt("fide"),
                    followers = json.takeIf { it.has("followers") && !it.isNull("followers") }?.optInt("followers"),
                    lastOnline = json.takeIf { it.has("last_online") && !it.isNull("last_online") }?.optLong("last_online")
                )
            } finally {
                connection.disconnect()
            }
        }
    }
}
