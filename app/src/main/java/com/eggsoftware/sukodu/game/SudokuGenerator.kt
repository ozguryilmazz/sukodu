package com.eggsoftware.sukodu.game

import kotlin.random.Random

/** Zorluk, tablodan kaç hücrenin boşaltılacağını belirler (81 hücreden). */
enum class Difficulty(val label: String, val holes: Int) {
    BASIT("Basit", 38),
    ORTA("Orta", 46),
    ZOR("Zor", 52),
    COK_ZOR("Çok Zor", 58),
}

/** Tablolar 81 elemanlı dizidir; indeks = satır * 9 + sütun, 0 = boş hücre. */
class Puzzle(val puzzle: IntArray, val solution: IntArray)

object SudokuGenerator {

    /**
     * Önce rastgele, tamamen dolu geçerli bir tablo üretir, sonra hücreleri
     * rastgele sırayla boşaltır. Bir hücreyi boşaltmak bulmacaya ikinci bir
     * çözüm kazandırıyorsa o hücre geri doldurulur; böylece bulmacanın her
     * zaman tek bir çözümü olur.
     */
    fun generate(difficulty: Difficulty, random: Random = Random.Default): Puzzle {
        val solution = IntArray(81)
        fillGrid(solution, random)
        val puzzle = solution.copyOf()
        var removed = 0
        for (index in (0 until 81).shuffled(random)) {
            if (removed >= difficulty.holes) break
            val backup = puzzle[index]
            puzzle[index] = 0
            if (countSolutions(puzzle.copyOf(), limit = 2) == 1) {
                removed++
            } else {
                puzzle[index] = backup
            }
        }
        return Puzzle(puzzle, solution)
    }

    /** [value] değeri [index] hücresine satır, sütun ve 3x3 kutu kurallarını bozmadan konabilir mi? */
    fun isValidPlacement(grid: IntArray, index: Int, value: Int): Boolean {
        val row = index / 9
        val col = index % 9
        for (i in 0 until 9) {
            val inRow = row * 9 + i
            val inCol = i * 9 + col
            if (inRow != index && grid[inRow] == value) return false
            if (inCol != index && grid[inCol] == value) return false
        }
        val boxRow = row / 3 * 3
        val boxCol = col / 3 * 3
        for (r in boxRow until boxRow + 3) {
            for (c in boxCol until boxCol + 3) {
                val k = r * 9 + c
                if (k != index && grid[k] == value) return false
            }
        }
        return true
    }

    /** Çözüm sayısını en fazla [limit]'e kadar sayar. [grid] işlem sonunda eski hâline döner. */
    fun countSolutions(grid: IntArray, limit: Int): Int {
        // En az adayı olan boş hücreden başlamak aramayı çok hızlandırır.
        var best = -1
        var bestCount = 10
        for (i in 0 until 81) {
            if (grid[i] != 0) continue
            var count = 0
            for (v in 1..9) if (isValidPlacement(grid, i, v)) count++
            if (count < bestCount) {
                best = i
                bestCount = count
                if (count <= 1) break
            }
        }
        if (best == -1) return 1
        if (bestCount == 0) return 0

        var total = 0
        for (v in 1..9) {
            if (!isValidPlacement(grid, best, v)) continue
            grid[best] = v
            total += countSolutions(grid, limit - total)
            grid[best] = 0
            if (total >= limit) break
        }
        return total
    }

    private fun fillGrid(grid: IntArray, random: Random): Boolean {
        val index = grid.indexOfFirst { it == 0 }
        if (index == -1) return true
        for (v in (1..9).shuffled(random)) {
            if (isValidPlacement(grid, index, v)) {
                grid[index] = v
                if (fillGrid(grid, random)) return true
                grid[index] = 0
            }
        }
        return false
    }
}
