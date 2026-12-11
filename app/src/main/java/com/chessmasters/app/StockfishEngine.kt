package com.chessmasters.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class EngineCandidate(val uci: String, val scoreCp: Int, val rank: Int)

/** Stockfish UCI bridge. CI packages the official Android ARM64 executable. */
class StockfishEngine(context: Context) {
    private val executable = File(context.applicationInfo.nativeLibraryDir, "libstockfish.so")

    fun isAvailable(): Boolean = executable.exists() && executable.canExecute()

    suspend fun bestMove(fen: String, requestedElo: Int, moveTimeMs: Int = 900): String? =
        candidateMoves(fen, requestedElo, moveTimeMs).firstOrNull()?.uci

    suspend fun candidateMoves(fen: String, requestedElo: Int, moveTimeMs: Int = 900): List<EngineCandidate> =
        withContext(Dispatchers.IO) {
            if (!isAvailable()) return@withContext emptyList()
            var process: Process? = null
            try {
                process = ProcessBuilder(executable.absolutePath).redirectErrorStream(true).start()
                val input = process.outputStream.bufferedWriter()
                val output = process.inputStream.bufferedReader()
                fun send(command: String) { input.write(command); input.newLine(); input.flush() }
                fun waitFor(prefix: String): Boolean {
                    while (true) {
                        val line = output.readLine() ?: return false
                        if (line.startsWith(prefix)) return true
                    }
                }
                send("uci")
                if (!waitFor("uciok")) return@withContext emptyList()
                val elo = requestedElo.coerceIn(100, 3500)
                send("setoption name Threads value 1")
                send("setoption name Hash value 48")
                send("setoption name MultiPV value 4")
                val skill = when {
                    elo < 1320 -> ((elo - 100) * 5 / 1220).coerceIn(0, 5)
                    elo < 2000 -> 6 + ((elo - 1320) * 10 / 680).coerceIn(0, 10)
                    else -> 20
                }
                send("setoption name UCI_LimitStrength value true")
                send("setoption name UCI_Elo value ${elo.coerceIn(1320, 3190)}")
                send("setoption name Skill Level value $skill")
                send("isready")
                if (!waitFor("readyok")) return@withContext emptyList()
                send("position fen $fen")
                send("go movetime ${moveTimeMs.coerceIn(300, 3500)}")
                val infos = mutableListOf<String>()
                var bestLine: String? = null
                while (true) {
                    val line = output.readLine() ?: break
                    if (line.startsWith("info ") && " pv " in line && " score " in line) infos.add(line)
                    if (line.startsWith("bestmove")) { bestLine = line; break }
                }
                send("quit")
                val parsed = infos.mapNotNull { line ->
                    val pv = Regex("""\spv\s+([a-h][1-8][a-h][1-8][qrbn]?)""").find(line)?.groupValues?.get(1)
                    val rank = Regex("""\smultipv\s+(\d+)""").find(line)?.groupValues?.get(1)?.toIntOrNull() ?: 1
                    val cp = Regex("""\sscore\s+cp\s+(-?\d+)""").find(line)?.groupValues?.get(1)?.toIntOrNull()
                        ?: Regex("""\sscore\s+mate\s+(-?\d+)""").find(line)?.groupValues?.get(1)?.toIntOrNull()?.let { if (it > 0) 100000 else -100000 }
                    if (pv == null || cp == null) null else EngineCandidate(pv, cp, rank)
                }.distinctBy { it.uci }.sortedBy { it.rank }
                if (parsed.isNotEmpty()) parsed else {
                    val fallback = bestLine?.split(" ")?.getOrNull(1)
                    if (fallback != null && fallback.matches(Regex("[a-h][1-8][a-h][1-8][qrbn]?")))
                        listOf(EngineCandidate(fallback, 0, 1)) else emptyList()
                }
            } catch (_: Exception) {
                emptyList()
            } finally {
                try { process?.destroy() } catch (_: Exception) { }
            }
        }
}
