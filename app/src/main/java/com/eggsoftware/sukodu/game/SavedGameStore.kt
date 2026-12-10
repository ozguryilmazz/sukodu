package com.eggsoftware.sukodu.game

import android.content.Context

/**
 * Yarım kalan oyunu telefona kaydeder ki uygulama kapanıp açılınca
 * kaldığı yerden devam edilebilsin. Geri al geçmişi kaydedilmez.
 */
class SavedGameStore(context: Context) {
    private val prefs = context.getSharedPreferences("yarim_oyun", Context.MODE_PRIVATE)

    fun save(state: GameState) {
        if (state.loading || state.status != GameStatus.PLAYING) {
            clear()
            return
        }
        prefs.edit()
            .putString("difficulty", state.difficulty.name)
            .putString("values", state.cells.joinToString("") { it.value.toString() })
            .putString("given", state.cells.joinToString("") { if (it.given) "1" else "0" })
            .putString("solution", state.solution.joinToString(""))
            .putInt("mistakes", state.mistakes)
            .putInt("elapsed", state.elapsedSeconds)
            .apply()
    }

    fun load(): GameState? {
        val difficulty = prefs.getString("difficulty", null)
            ?.let { name -> Difficulty.entries.firstOrNull { it.name == name } } ?: return null
        val values = prefs.getString("values", null) ?: return null
        val given = prefs.getString("given", null) ?: return null
        val solution = prefs.getString("solution", null) ?: return null
        if (values.length != 81 || given.length != 81 || solution.length != 81) return null
        return GameState(
            cells = List(81) { CellState(value = values[it].digitToInt(), given = given[it] == '1') },
            solution = solution.map { it.digitToInt() },
            difficulty = difficulty,
            mistakes = prefs.getInt("mistakes", 0),
            elapsedSeconds = prefs.getInt("elapsed", 0),
            paused = true,
            loading = false,
        )
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
