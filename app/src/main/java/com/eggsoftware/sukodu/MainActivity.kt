package com.eggsoftware.sukodu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eggsoftware.sukodu.game.GameViewModel
import com.eggsoftware.sukodu.ui.GameScreen
import com.eggsoftware.sukodu.ui.StatsScreen
import com.eggsoftware.sukodu.ui.SudokuColors
import com.eggsoftware.sukodu.ui.SudokuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SudokuTheme {
                val vm: GameViewModel = viewModel()
                var showStats by rememberSaveable { mutableStateOf(false) }
                BackHandler(enabled = showStats) { showStats = false }

                Box(Modifier.fillMaxSize().background(SudokuColors.Background).safeDrawingPadding()) {
                    if (showStats) {
                        StatsScreen(stats = vm.statistics, onBack = { showStats = false })
                    } else {
                        GameScreen(vm = vm, onOpenStats = {
                            vm.pause()
                            showStats = true
                        })
                    }
                }
            }
        }
    }
}
