package com.eggsoftware.sukodu.game

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val MAX_MISTAKES = 3

enum class GameStatus { PLAYING, WON, LOST }

data class CellState(
    val value: Int = 0,
    /** Bulmacanın verdiği rakam: değiştirilemez, silinemez. */
    val given: Boolean = false,
)

data class GameState(
    val cells: List<CellState> = List(81) { CellState() },
    val solution: List<Int> = List(81) { 0 },
    val difficulty: Difficulty = Difficulty.BASIT,
    val selected: Int? = null,
    val mistakes: Int = 0,
    val elapsedSeconds: Int = 0,
    val paused: Boolean = false,
    val loading: Boolean = true,
    val status: GameStatus = GameStatus.PLAYING,
    /** Oyun kazanıldıysa ve kategorideki en hızlı süreyse true. */
    val newRecord: Boolean = false,
) {
    fun isWrong(index: Int): Boolean = cells[index].value != 0 && cells[index].value != solution[index]

    /** Tahtada doğru yere 9 kez konmuş rakamlar artık rakam listesinde gösterilmez. */
    fun remainingDigits(): List<Int> =
        (1..9).filter { digit -> cells.indices.count { cells[it].value == digit && solution[it] == digit } < 9 }

    val isActive: Boolean get() = !loading && !paused && status == GameStatus.PLAYING
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val stats = StatsStore(application)
    private val savedGame = SavedGameStore(application)

    var state by mutableStateOf(GameState())
        private set

    var statistics by mutableStateOf(stats.all())
        private set

    /** Uygulama açılışında yarım kalmış oyun bulunduysa "devam et?" sorusu gösterilir. */
    var askResume by mutableStateOf(false)
        private set

    private val history = ArrayDeque<List<CellState>>()
    private var generation: Job? = null

    init {
        val saved = savedGame.load()
        if (saved != null) {
            state = saved
            askResume = true
        } else {
            newGame(Difficulty.BASIT)
        }
    }

    fun resumeSavedGame() {
        askResume = false
        state = state.copy(paused = false)
    }

    fun discardSavedGame() {
        askResume = false
        newGame(state.difficulty)
    }

    fun newGame(difficulty: Difficulty = state.difficulty) {
        // Yarıda bırakılan oyun istatistiklere yazılmaz.
        generation?.cancel()
        history.clear()
        state = GameState(difficulty = difficulty, loading = true)
        generation = viewModelScope.launch {
            val puzzle = withContext(Dispatchers.Default) { SudokuGenerator.generate(difficulty) }
            state = GameState(
                cells = puzzle.puzzle.map { CellState(value = it, given = it != 0) },
                solution = puzzle.solution.toList(),
                difficulty = difficulty,
                loading = false,
            )
            savedGame.save(state)
        }
    }

    fun select(index: Int) {
        if (!state.isActive) return
        state = state.copy(selected = index)
    }

    fun tick() {
        if (!state.isActive) return
        state = state.copy(elapsedSeconds = state.elapsedSeconds + 1)
        if (state.elapsedSeconds % 10 == 0) savedGame.save(state)
    }

    fun togglePause() {
        val s = state
        if (s.loading || s.status != GameStatus.PLAYING) return
        state = s.copy(paused = !s.paused)
    }

    /** Uygulama arka plana geçince süre işlemesin diye oyunu duraklatır. */
    fun pause() {
        if (!state.loading && state.status == GameStatus.PLAYING) state = state.copy(paused = true)
        savedGame.save(state)
    }

    fun enterDigit(digit: Int) {
        val s = state
        val index = s.selected ?: return
        if (!s.isActive) return
        val cell = s.cells[index]
        if (cell.given || cell.value == digit) return

        pushHistory()
        val cells = s.cells.replaceAt(index, CellState(value = digit))
        val correct = s.solution[index] == digit
        val mistakes = if (correct) s.mistakes else s.mistakes + 1
        val status = when {
            mistakes >= MAX_MISTAKES -> GameStatus.LOST
            cells.indices.all { cells[it].value == s.solution[it] } -> GameStatus.WON
            else -> GameStatus.PLAYING
        }
        state = s.copy(cells = cells, mistakes = mistakes, status = status)
        if (status != GameStatus.PLAYING) finish(status) else savedGame.save(state)
    }

    fun erase() {
        val s = state
        val index = s.selected ?: return
        if (!s.isActive) return
        val cell = s.cells[index]
        if (cell.given || cell.value == 0) return
        pushHistory()
        state = s.copy(cells = s.cells.replaceAt(index, CellState()))
        savedGame.save(state)
    }

    /** Son rakam girişini ya da silmeyi geri alır. Hata sayısı geri alınmaz. */
    fun undo() {
        if (!state.isActive) return
        val previous = history.removeLastOrNull() ?: return
        state = state.copy(cells = previous)
        savedGame.save(state)
    }

    private fun finish(status: GameStatus) {
        val s = state
        val newRecord = stats.record(s.difficulty, won = status == GameStatus.WON, seconds = s.elapsedSeconds)
        statistics = stats.all()
        savedGame.clear()
        state = s.copy(newRecord = newRecord, selected = null)
    }

    private fun pushHistory() {
        history.addLast(state.cells)
        if (history.size > 200) history.removeFirst()
    }

    private fun <T> List<T>.replaceAt(index: Int, item: T): List<T> =
        toMutableList().also { it[index] = item }
}
