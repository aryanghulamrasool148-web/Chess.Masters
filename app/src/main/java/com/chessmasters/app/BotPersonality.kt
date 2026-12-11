package com.chessmasters.app

import kotlin.random.Random

/** Distinct move-selection profiles layered over Stockfish's top candidate lines. */
internal object BotPersonality {
    internal fun choose(candidates: List<EngineCandidate>, bot: Bot): String? {
        if (candidates.isEmpty()) return null
        if (candidates.size == 1) return candidates.first().uci
        val style = bot.style.lowercase()
        val index = when {
            bot.name == "Mittens" -> Random.nextInt(1, candidates.size)
            "aggressive" in style || "attacking" in style || "tactical" in style || "tricky" in style -> weighted(candidates.size, listOf(62,25,10,3))
            "defensive" in style -> weighted(candidates.size, listOf(78,16,5,1))
            "positional" in style || "strategic" in style || "technical" in style -> weighted(candidates.size, listOf(88,9,2,1))
            "teaching" in style || "educational" in style -> 0
            "adaptive" in style || "mixed" in style -> Random.nextInt(candidates.size)
            else -> weighted(candidates.size, listOf(72,18,7,3))
        }
        return candidates[index.coerceIn(candidates.indices)].uci
    }

    internal fun line(bot: Bot, move: String): String {
        if (bot.name == "Mittens") return listOf(
            "Meow. I let you have that square. 🐾",
            "A tiny paw-step. Your turn, human.",
            "Purr-haps you should protect that piece.",
            "I was only warming up. 🐱"
        ).random()
        return when {
            "aggressive" in bot.style.lowercase() -> "I chose an active move: $move. Watch the threats."
            "defensive" in bot.style.lowercase() -> "Solid first. I played $move."
            "positional" in bot.style.lowercase() -> "Improving my position with $move."
            "teaching" in bot.style.lowercase() -> "I played $move. Look at the squares it controls."
            else -> "I played $move. Your move!"
        }
    }

    private fun weighted(size: Int, weights: List<Int>): Int {
        val usable = weights.take(size)
        var pick = Random.nextInt(usable.sum())
        usable.forEachIndexed { index, weight -> pick -= weight; if (pick < 0) return index }
        return 0
    }
}
