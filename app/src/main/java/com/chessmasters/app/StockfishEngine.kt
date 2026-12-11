package com.chessmasters.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Stockfish UCI bridge. The official Stockfish Android executable is supplied
 * by the CI build and installed under nativeLibraryDir as libstockfish.so.
 */
class StockfishEngine(context: Context) {
    private val executable = File(context.applicationInfo.nativeLibraryDir, "libstockfish.so")

    fun isAvailable(): Boolean = executable.exists() && executable.canExecute()

    suspend fun bestMove(fen: String, requestedElo: Int, moveTimeMs: Int = 900): String? =
        withContext(Dispatchers.IO) {
            if (!isAvailable()) return@withContext null
            var process: Process? = null
            try {
                process = ProcessBuilder(executable.absolutePath)
                    .redirectErrorStream(true)
                    .start()
                val input = process.outputStream.bufferedWriter()
                val output = process.inputStream.bufferedReader()
                fun send(command: String) {
                    input.write(command)
                    input.newLine()
                    input.flush()
                }
                fun waitFor(prefix: String, maxLines: Int = 400): String? {
                    repeat(maxLines) {
                        val line = output.readLine() ?: return null
                        if (line.startsWith(prefix)) return line
                    }
                    return null
                }

                send("uci")
                if (waitFor("uciok") == null) return@withContext null
                val elo = requestedElo.coerceIn(100, 3500)
                val skill = when {
                    elo < 1320 -> ((elo - 100) * 5 / 1220).coerceIn(0, 5)
                    elo < 2000 -> 6 + ((elo - 1320) * 10 / 680).coerceIn(0, 10)
                    else -> 20
                }
                send("setoption name Threads value 1")
                send("setoption name Hash value 64")
                send("setoption name UCI_LimitStrength value true")
                send("setoption name UCI_Elo value ${elo.coerceIn(1320, 3190)}")
                send("setoption name Skill Level value $skill")
                send("isready")
                if (waitFor("readyok") == null) return@withContext null
                send("position fen $fen")
                send("go movetime ${moveTimeMs.coerceIn(250, 2500)}")
                val best = waitFor("bestmove", 10000)?.split(" ")?.getOrNull(1)
                send("quit")
                best?.takeIf { it.matches(Regex("[a-h][1-8][a-h][1-8][qrbn]?")) }
            } catch (_: Exception) {
                null
            } finally {
                try { process?.destroy() } catch (_: Exception) { }
            }
        }
}
