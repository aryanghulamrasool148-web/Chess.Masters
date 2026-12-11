package com.chessmasters.app

import android.content.Context
import android.media.MediaPlayer
import kotlin.math.abs

/**
 * Original ElevenLabs-generated Chess.Masters sound effects bundled in res/raw.
 * Short effects are loaded from the APK itself, so playback works offline.
 */
object ChessSound {
    fun classify(rules: ChessRules, uci: String): String {
        if (uci.length < 4) return "move"
        val from = uci.substring(0, 2)
        val to = uci.substring(2, 4)
        val piece = rules.pieceAt(from)
        val target = rules.pieceAt(to)
        val isKing = piece == "♔" || piece == "♚"
        val isPawn = piece == "♙" || piece == "♟"
        return when {
            uci.length > 4 -> "promotion"
            isKing && abs(from[0] - to[0]) == 2 -> "castling"
            target.isNotEmpty() || (isPawn && from[0] != to[0]) -> "capture"
            else -> "move"
        }
    }

    fun playAfterMove(context: Context, rules: ChessRules, moveSound: String) {
        val result = when {
            rules.isCheckmate() -> "checkmate"
            rules.isCheck() -> "check"
            else -> moveSound
        }
        play(context, result)
    }

    fun play(context: Context, sound: String) {
        val resource = when (sound) {
            "capture" -> R.raw.chess_capture
            "check" -> R.raw.chess_check
            "castling" -> R.raw.chess_castling
            "promotion" -> R.raw.chess_promotion
            "checkmate" -> R.raw.chess_checkmate
            "game_start" -> R.raw.chess_game_start
            else -> R.raw.chess_move
        }
        runCatching {
            MediaPlayer.create(context.applicationContext, resource)?.let { player ->
                player.setOnCompletionListener { it.release() }
                player.setOnErrorListener { mediaPlayer, _, _ ->
                    mediaPlayer.release()
                    true
                }
                player.start()
            }
        }
    }
}
