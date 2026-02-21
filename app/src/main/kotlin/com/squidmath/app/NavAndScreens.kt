package com.squidmath.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.squidmath.domain.Difficulty
import com.squidmath.domain.Position

@Composable
fun AppNav(vm: GameViewModel) {
    val nav = rememberNavController()
    MaterialTheme {
        NavHost(navController = nav, startDestination = "menu") {
            composable("menu") { MainMenuScreen(nav, vm) }
            composable("levels") { LevelSelectScreen(nav, vm) }
            composable("game") { GameScreen(nav, vm) }
            composable("shop") { ShopScreen(nav) }
        }
    }
}

@Composable
fun MainMenuScreen(nav: NavHostController, vm: GameViewModel) {
    val state by vm.uiState.collectAsState()
    Column(Modifier.fillMaxSize().background(BgColor).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Squid Math: Equation Swap", color = NeonPink, fontWeight = FontWeight.Bold)
        Text("Coins: ${state.coins} | Hearts: ${"❤️".repeat(state.hearts)}", color = Color.White)
        Button(onClick = { nav.navigate("levels") }) { Text("Play") }
        Button(onClick = { nav.navigate("shop") }) { Text("Shop") }
        Button(onClick = {}) { Text("Settings") }
    }
}

@Composable
fun LevelSelectScreen(nav: NavHostController, vm: GameViewModel) {
    Column(Modifier.fillMaxSize().background(BgColor).padding(20.dp)) {
        Text("Select Level", color = NeonCyan)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items((1..5).toList()) { level ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Level $level", color = Color.White, modifier = Modifier.weight(1f))
                    Difficulty.entries.forEach { diff ->
                        Button(onClick = {
                            vm.restart(diff)
                            nav.navigate("game")
                        }) { Text(diff.name.lowercase().replaceFirstChar { it.uppercase() }) }
                    }
                }
            }
        }
    }
}

@Composable
fun GameScreen(nav: NavHostController, vm: GameViewModel) {
    val state by vm.uiState.collectAsState()
    Column(Modifier.fillMaxSize().background(BgColor).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Squid Math: Equation Swap", color = NeonPink, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Time: ${state.timeLeft / 60}:${(state.timeLeft % 60).toString().padStart(2, '0')}", color = NeonGreen)
            Text("Hearts: ${"❤️".repeat(state.hearts)}", color = Color.White)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Equations found: ${state.equationsFound}/${state.targetEquations}", color = Color.White)
            Text("Helps: ${state.helps}", color = Color.White)
            Text("Level: ${state.difficulty.name.lowercase().replaceFirstChar { it.uppercase() }}", color = Color.White)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.restart(state.difficulty) }) { Text("Refresh Board") }
            Button(onClick = { vm.onHelp() }) { Text("Help") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Difficulty.entries.forEach { diff ->
                Button(onClick = { vm.restart(diff) }) { Text(diff.name.lowercase().replaceFirstChar { it.uppercase() }) }
            }
        }
        BoardGrid(state = state, onTap = vm::onCellTapped)
        TutorialOverlay()
        Button(onClick = { nav.popBackStack() }) { Text("Back") }
    }
}

@Composable
private fun BoardGrid(state: GameUiState, onTap: (Position) -> Unit) {
    val board = state.board
    if (board.isEmpty()) return
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        board.forEachIndexed { r, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                row.forEachIndexed { c, cell ->
                    val pos = Position(r, c)
                    val selected = state.selected == pos
                    val suggested = state.suggestedSwap?.from == pos || state.suggestedSwap?.to == pos
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .aspectRatio(1f)
                            .background(
                                when {
                                    cell?.objective == true -> Color(0xFF253040)
                                    else -> Color(0xFF171A22)
                                }
                            )
                            .border(if (selected) 2.dp else 1.dp, if (suggested) NeonCyan else Color.Gray)
                            .clickable { onTap(pos) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(cell?.symbol?.toToken() ?: "", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ShopScreen(nav: NavHostController) {
    Column(Modifier.fillMaxSize().background(BgColor).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Shop", color = NeonGreen)
        Text("- Freeze Timer +5s", color = Color.White)
        Text("- Extra Helps", color = Color.White)
        Text("- Extra Hearts", color = Color.White)
        Button(onClick = { nav.popBackStack() }) { Text("Back") }
    }
}

@Composable
fun TutorialOverlay() {
    Text(
        "Tutorial: Swap adjacent symbols to create valid equations. Use Help for hints. Clear shaded cells before timer ends.",
        color = Color.LightGray,
        modifier = Modifier.padding(top = 8.dp),
    )
}
