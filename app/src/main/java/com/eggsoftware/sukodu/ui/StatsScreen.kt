package com.eggsoftware.sukodu.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eggsoftware.sukodu.game.CategoryStats
import com.eggsoftware.sukodu.game.Difficulty
import com.eggsoftware.sukodu.game.formatTime

@Composable
fun StatsScreen(stats: Map<Difficulty, CategoryStats>, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Box(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 14.dp)) {
            TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Text("‹ Oyun", color = SudokuColors.Accent, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
            Text(
                text = "İSTATİSTİK",
                modifier = Modifier.align(Alignment.Center),
                color = SudokuColors.Ink,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
        }

        Text(
            "Kategorilerdeki en hızlı çözümlerin",
            color = SudokuColors.Muted,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 12.dp),
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (difficulty in Difficulty.entries) {
                StatCard(difficulty, stats[difficulty] ?: CategoryStats())
            }
        }
    }
}

@Composable
private fun StatCard(difficulty: Difficulty, stats: CategoryStats) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SudokuColors.AccentSoft)
            .padding(horizontal = 18.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                difficulty.label,
                color = SudokuColors.Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Column(horizontalAlignment = Alignment.End) {
                Text("EN HIZLI", color = SudokuColors.Muted, fontSize = 11.sp, letterSpacing = 0.6.sp)
                Text(
                    stats.bestSeconds?.let(::formatTime) ?: "--:--",
                    color = SudokuColors.Accent,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Oynanan ${stats.played} · Kazanılan ${stats.won}",
            color = SudokuColors.Muted,
            fontSize = 13.sp,
        )
    }
}
