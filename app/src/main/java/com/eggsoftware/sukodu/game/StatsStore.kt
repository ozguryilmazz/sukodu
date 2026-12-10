package com.eggsoftware.sukodu.game

import android.content.Context

/** Bir kategorideki istatistikler. [bestSeconds] null ise o kategoride hiç kazanılmamıştır. */
data class CategoryStats(
    val played: Int = 0,
    val won: Int = 0,
    val bestSeconds: Int? = null,
)

/** İstatistikleri telefonda (SharedPreferences) saklar. */
class StatsStore(context: Context) {
    private val prefs = context.getSharedPreferences("istatistik", Context.MODE_PRIVATE)

    fun get(difficulty: Difficulty): CategoryStats {
        val best = prefs.getInt(key(difficulty, "best"), -1)
        return CategoryStats(
            played = prefs.getInt(key(difficulty, "played"), 0),
            won = prefs.getInt(key(difficulty, "won"), 0),
            bestSeconds = best.takeIf { it >= 0 },
        )
    }

    fun all(): Map<Difficulty, CategoryStats> = Difficulty.entries.associateWith { get(it) }

    /** Biten oyunu kaydeder. Kazanılan oyun yeni rekorsa true döner. */
    fun record(difficulty: Difficulty, won: Boolean, seconds: Int): Boolean {
        val old = get(difficulty)
        val newRecord = won && (old.bestSeconds == null || seconds < old.bestSeconds)
        prefs.edit().apply {
            putInt(key(difficulty, "played"), old.played + 1)
            if (won) putInt(key(difficulty, "won"), old.won + 1)
            if (newRecord) putInt(key(difficulty, "best"), seconds)
        }.apply()
        return newRecord
    }

    private fun key(difficulty: Difficulty, name: String) = "${difficulty.name}_$name"
}

fun formatTime(seconds: Int): String = "%02d:%02d".format(seconds / 60, seconds % 60)
