package com.eggsoftware.sukodu.ui

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.eggsoftware.sukodu.game.Difficulty
import com.eggsoftware.sukodu.game.GameState
import com.eggsoftware.sukodu.game.GameStatus
import com.eggsoftware.sukodu.game.GameViewModel
import com.eggsoftware.sukodu.game.MAX_MISTAKES
import com.eggsoftware.sukodu.game.formatTime
import kotlinx.coroutines.delay

@Composable
fun GameScreen(vm: GameViewModel, onOpenStats: () -> Unit, modifier: Modifier = Modifier) {
    val state = vm.state
    var choosingCategory by remember { mutableStateOf(false) }

    // Uygulama arka plana geçerse oyun duraklar; süre yalnızca oynanırken işler.
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val resumed = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
    LaunchedEffect(resumed) { if (!resumed) vm.pause() }
    LaunchedEffect(state.isActive, resumed) {
        while (state.isActive && resumed) {
            delay(1000)
            vm.tick()
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Header(onOpenStats)
        InfoBar(
            state = state,
            onCategoryClick = { choosingCategory = true },
            onPauseClick = vm::togglePause,
        )
        Spacer(Modifier.height(4.dp))

        Box(Modifier.fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
            when {
                state.loading -> CircularProgressIndicator(color = SudokuColors.Accent)
                else -> {
                    val blurred = state.paused
                    // Bulanıklık Android 12 ve üstünde çalışır; daha eskilerde rakamlar gizlenir.
                    val hideValues = blurred && Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                    Board(
                        state = state,
                        hideValues = hideValues,
                        onSelect = vm::select,
                        modifier = if (blurred) Modifier.blur(10.dp) else Modifier,
                    )
                    if (blurred) PausedOverlay(onResume = vm::togglePause)
                }
            }
        }

        val controlsAlpha = if (state.isActive) 1f else 0.35f
        Row(
            modifier = Modifier.padding(top = 24.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(56.dp),
        ) {
            ActionButton("Geri al", enabled = state.isActive, alpha = controlsAlpha, onClick = vm::undo) { UndoIcon(it) }
            ActionButton("Sil", enabled = state.isActive, alpha = controlsAlpha, onClick = vm::erase) { EraseIcon(it) }
        }

        DigitRow(
            digits = if (state.loading) emptyList() else state.remainingDigits(),
            enabled = state.isActive,
            alpha = controlsAlpha,
            onDigit = vm::enterDigit,
        )
    }

    if (choosingCategory) {
        CategoryDialog(
            current = state.difficulty,
            onDismiss = { choosingCategory = false },
            onChoose = {
                choosingCategory = false
                vm.newGame(it)
            },
        )
    }

    if (state.status != GameStatus.PLAYING && !state.loading) {
        GameOverDialog(state = state, onNewGame = { vm.newGame() }, onOpenStats = onOpenStats)
    }

    if (vm.askResume) {
        ResumeDialog(state = state, onResume = vm::resumeSavedGame, onNewGame = vm::discardSavedGame)
    }
}

@Composable
private fun ResumeDialog(state: GameState, onResume: () -> Unit, onNewGame: () -> Unit) {
    AlertDialog(
        onDismissRequest = onResume,
        title = { Text("Yarım kalan oyun") },
        text = {
            Text(
                "Kaldığın yerden devam etmek ister misin?\n\n" +
                    "${state.difficulty.label} · Hata ${state.mistakes}/$MAX_MISTAKES · ${formatTime(state.elapsedSeconds)}",
            )
        },
        confirmButton = { Button(onClick = onResume) { Text("Devam et") } },
        dismissButton = { TextButton(onClick = onNewGame) { Text("Yeni oyun") } },
    )
}

@Composable
private fun Header(onOpenStats: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 14.dp)) {
        Text(
            text = "SUDOKU",
            modifier = Modifier.align(Alignment.Center),
            color = SudokuColors.Ink,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
        TextButton(onClick = onOpenStats, modifier = Modifier.align(Alignment.CenterEnd)) {
            Text("İstatistik", color = SudokuColors.Accent, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun InfoBar(state: GameState, onCategoryClick: () -> Unit, onPauseClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        InfoItem("KATEGORİ", "${state.difficulty.label} ▾", modifier = Modifier.clickable(onClick = onCategoryClick))
        InfoItem(
            "HATA",
            "${state.mistakes}/$MAX_MISTAKES",
            valueColor = if (state.mistakes > 0) SudokuColors.Error else SudokuColors.Ink,
        )
        InfoItem("SÜRE", formatTime(state.elapsedSeconds))
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(SudokuColors.AccentSoft)
                .clickable(onClick = onPauseClick),
            contentAlignment = Alignment.Center,
        ) {
            if (state.paused) PlayIcon() else PauseIcon()
        }
    }
}

@Composable
private fun InfoItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = SudokuColors.Ink,
) {
    Column(modifier.width(84.dp).padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = SudokuColors.Muted, fontSize = 11.sp, letterSpacing = 0.6.sp)
        Text(value, color = valueColor, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Board(
    state: GameState,
    hideValues: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = state.selected
    val selectedValue = selected?.let { state.cells[it].value } ?: 0

    Box(
        modifier
            .fillMaxSize()
            .background(Color.White)
            .border(2.5.dp, SudokuColors.Ink),
    ) {
        Column(Modifier.fillMaxSize()) {
            for (row in 0 until 9) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    for (col in 0 until 9) {
                        val index = row * 9 + col
                        val cell = state.cells[index]
                        val background = when {
                            hideValues -> Color.White
                            index == selected -> SudokuColors.Selected
                            state.isWrong(index) -> SudokuColors.ErrorSoft
                            selectedValue != 0 && cell.value == selectedValue -> SudokuColors.SameDigit
                            selected != null && isRelated(index, selected) -> SudokuColors.Related
                            else -> Color.White
                        }
                        val textColor = when {
                            cell.given -> SudokuColors.Ink
                            state.isWrong(index) -> SudokuColors.Error
                            else -> SudokuColors.Accent
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(background)
                                .clickable { onSelect(index) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (cell.value != 0 && !hideValues) {
                                Text(
                                    text = cell.value.toString(),
                                    color = textColor,
                                    fontSize = 22.sp,
                                    fontWeight = if (cell.given) FontWeight.SemiBold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
        }
        // Izgara çizgileri hücrelerin üstüne çizilir; dokunmaları engellemez.
        Canvas(Modifier.fillMaxSize()) {
            val step = size.width / 9f
            for (k in 1 until 9) {
                val thick = k % 3 == 0
                val color = if (thick) SudokuColors.Ink else SudokuColors.ThinLine
                val width = if (thick) 2.5.dp.toPx() else 1.dp.toPx()
                val p = step * k
                drawLine(color, Offset(p, 0f), Offset(p, size.height), width)
                drawLine(color, Offset(0f, p), Offset(size.width, p), width)
            }
        }
    }
}

private fun isRelated(a: Int, b: Int): Boolean {
    val ra = a / 9
    val ca = a % 9
    val rb = b / 9
    val cb = b % 9
    return ra == rb || ca == cb || (ra / 3 == rb / 3 && ca / 3 == cb / 3)
}

@Composable
private fun PausedOverlay(onResume: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Oyun duraklatıldı", color = SudokuColors.Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onResume, shape = RoundedCornerShape(26.dp)) {
            Text("▶  Devam et", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ActionButton(
    label: String,
    enabled: Boolean,
    alpha: Float,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit,
) {
    val color = SudokuColors.Accent.copy(alpha = alpha)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(enabled = enabled, onClick = onClick).padding(4.dp),
    ) {
        Box(
            Modifier.size(54.dp).clip(CircleShape).background(SudokuColors.AccentSoft.copy(alpha = alpha)),
            contentAlignment = Alignment.Center,
        ) { icon(color) }
        Spacer(Modifier.height(6.dp))
        Text(label, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DigitRow(digits: List<Int>, enabled: Boolean, alpha: Float, onDigit: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(60.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        for (digit in digits) {
            Box(
                modifier = Modifier
                    .width(38.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = enabled) { onDigit(digit) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = digit.toString(),
                    color = SudokuColors.Accent.copy(alpha = alpha),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun CategoryDialog(current: Difficulty, onDismiss: () -> Unit, onChoose: (Difficulty) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kategori seç") },
        text = {
            Column {
                Text(
                    "Yeni kategoride yeni bir oyun başlar; şu anki oyun kaydedilmez.",
                    color = SudokuColors.Muted,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(8.dp))
                for (difficulty in Difficulty.entries) {
                    TextButton(onClick = { onChoose(difficulty) }, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = difficulty.label,
                            fontSize = 17.sp,
                            fontWeight = if (difficulty == current) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start,
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } },
    )
}

@Composable
private fun GameOverDialog(state: GameState, onNewGame: () -> Unit, onOpenStats: () -> Unit) {
    val won = state.status == GameStatus.WON
    AlertDialog(
        // Oyun bittiğinde pencere kapatılınca da aynı kategoride yeni oyun başlar.
        onDismissRequest = onNewGame,
        title = { Text(if (won) "Tebrikler!" else "Oyun bitti") },
        text = {
            Column {
                if (won) {
                    Text("${state.difficulty.label} sudokuyu ${formatTime(state.elapsedSeconds)} sürede çözdün.")
                    if (state.newRecord) {
                        Spacer(Modifier.height(8.dp))
                        Text("Bu kategoride yeni rekor!", color = SudokuColors.Accent, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text("$MAX_MISTAKES hata yaptın. Aynı kategoride yeni bir sudoku seni bekliyor.")
                }
            }
        },
        confirmButton = { Button(onClick = onNewGame) { Text("Yeni oyun") } },
        dismissButton = { TextButton(onClick = onOpenStats) { Text("İstatistik") } },
    )
}

// --- Basit çizim simgeleri (ek simge kütüphanesine gerek kalmasın diye) ---

@Composable
private fun PauseIcon() {
    Canvas(Modifier.size(18.dp)) {
        val barWidth = size.width * 0.28f
        val radius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
        drawRoundRect(SudokuColors.Accent, Offset(size.width * 0.12f, 0f), Size(barWidth, size.height), radius)
        drawRoundRect(SudokuColors.Accent, Offset(size.width * 0.60f, 0f), Size(barWidth, size.height), radius)
    }
}

@Composable
private fun PlayIcon() {
    Canvas(Modifier.size(18.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.2f, 0f)
            lineTo(size.width, size.height / 2f)
            lineTo(size.width * 0.2f, size.height)
            close()
        }
        drawPath(path, SudokuColors.Accent)
    }
}

@Composable
private fun UndoIcon(color: Color) {
    Canvas(Modifier.size(26.dp)) {
        val stroke = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height
        // Saat yönünün tersine dönen ok.
        drawArc(
            color = color,
            startAngle = 200f,
            sweepAngle = 250f,
            useCenter = false,
            topLeft = Offset(w * 0.18f, h * 0.18f),
            size = Size(w * 0.64f, h * 0.64f),
            style = stroke,
        )
        val tip = Offset(w * 0.20f, h * 0.38f)
        val arrow = Path().apply {
            moveTo(tip.x - w * 0.13f, tip.y - h * 0.10f)
            lineTo(tip.x, tip.y)
            lineTo(tip.x + w * 0.10f, tip.y - h * 0.13f)
        }
        drawPath(arrow, color, style = stroke)
    }
}

@Composable
private fun EraseIcon(color: Color) {
    Canvas(Modifier.size(28.dp)) {
        val stroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height
        val body = Rect(w * 0.08f, h * 0.22f, w * 0.94f, h * 0.78f)
        val shape = Path().apply {
            moveTo(body.left, body.center.y)
            lineTo(body.left + w * 0.24f, body.top)
            lineTo(body.right, body.top)
            lineTo(body.right, body.bottom)
            lineTo(body.left + w * 0.24f, body.bottom)
            close()
        }
        drawPath(shape, color, style = stroke)
        val cx = w * 0.60f
        val cy = body.center.y
        val d = h * 0.12f
        drawLine(color, Offset(cx - d, cy - d), Offset(cx + d, cy + d), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(cx - d, cy + d), Offset(cx + d, cy - d), stroke.width, StrokeCap.Round)
    }
}
