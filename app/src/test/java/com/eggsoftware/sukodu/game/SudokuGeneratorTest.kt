package com.eggsoftware.sukodu.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SudokuGeneratorTest {

    @Test
    fun cozumTumKurallaraUyar() {
        val puzzle = SudokuGenerator.generate(Difficulty.ORTA, Random(1))
        val solution = puzzle.solution
        for (i in 0 until 81) {
            assertTrue(solution[i] in 1..9)
            assertTrue("hücre $i kuralı bozuyor", SudokuGenerator.isValidPlacement(solution, i, solution[i]))
        }
    }

    @Test
    fun bulmacaCozumleUyumluVeTekCozumlu() {
        for (difficulty in Difficulty.entries) {
            val puzzle = SudokuGenerator.generate(difficulty, Random(difficulty.ordinal + 7))
            for (i in 0 until 81) {
                val value = puzzle.puzzle[i]
                assertTrue(value == 0 || value == puzzle.solution[i])
            }
            assertEquals(1, SudokuGenerator.countSolutions(puzzle.puzzle.copyOf(), limit = 2))
        }
    }

    @Test
    fun basitBulmacadaIstenenSayidaBosHucreVar() {
        val puzzle = SudokuGenerator.generate(Difficulty.BASIT, Random(3))
        assertEquals(Difficulty.BASIT.holes, puzzle.puzzle.count { it == 0 })
    }

    @Test
    fun bosTablonunBirdenFazlaCozumuVar() {
        assertEquals(2, SudokuGenerator.countSolutions(IntArray(81), limit = 2))
    }
}
