package com.squidmath.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: GameViewModel = viewModel()
            SquidMathApp(vm)
        }
    }
}

val BgColor = Color(0xFF0A0A0F)
val NeonPink = Color(0xFFFF3CB3)
val NeonGreen = Color(0xFF5DFF9A)
val NeonCyan = Color(0xFF41E8FF)

@Composable
fun SquidMathApp(vm: GameViewModel) = AppNav(vm)
