package com.squidmath.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squidmath.domain.AbilityManager
import com.squidmath.domain.BoardCell
import com.squidmath.domain.BoardManager
import com.squidmath.domain.Difficulty
import com.squidmath.domain.GameController
import com.squidmath.domain.LevelManager
import com.squidmath.domain.MoveFinder
import com.squidmath.domain.Position
import com.squidmath.domain.Swap
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
    val board: List<MutableList<BoardCell?>> = emptyList(),
    val selected: Position? = null,
    val suggestedSwap: Swap? = null,
    val timeLeft: Int = 120,
    val hearts: Int = 3,
    val helps: Int = 3,
    val coins: Int = 0,
    val equationsFound: Int = 0,
    val targetEquations: Int = 5,
    val objectivesCleared: Int = 0,
    val objectiveTotal: Int = 5,
    val difficulty: Difficulty = Difficulty.EASY,
    val invalidSwapPulse: Boolean = false,
)

class GameViewModel : ViewModel() {
    private val level = LevelManager().level(1)
    private var abilityManager = AbilityManager()
    private var boardManager = BoardManager(size = level.boardSize, seed = 42L, difficulty = Difficulty.EASY, moveFinder = MoveFinder())
    private var controller = GameController(boardManager)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        restart(Difficulty.EASY)
    }

    fun restart(difficulty: Difficulty = _uiState.value.difficulty) {
        boardManager = BoardManager(size = level.boardSize, seed = 42L, difficulty = difficulty, moveFinder = MoveFinder())
        boardManager.generate(level.objectiveCells)
        controller = GameController(boardManager)
        _uiState.update {
            it.copy(
                board = boardManager.grid,
                selected = null,
                suggestedSwap = null,
                timeLeft = difficulty.timeSeconds,
                difficulty = difficulty,
                equationsFound = 0,
                targetEquations = level.targetEquations,
                objectivesCleared = 0,
                objectiveTotal = level.objectiveCells.size,
                helps = abilityManager.helps,
            )
        }
        startTimer()
    }

    private fun startTimer() = viewModelScope.launch {
        while (_uiState.value.timeLeft > 0) {
            delay(1000)
            _uiState.update { s -> s.copy(timeLeft = s.timeLeft - 1) }
        }
        if (_uiState.value.objectivesCleared < _uiState.value.objectiveTotal) {
            _uiState.update { it.copy(hearts = (it.hearts - 1).coerceAtLeast(0)) }
            restart(_uiState.value.difficulty)
        }
    }

    fun onCellTapped(pos: Position) {
        val selected = _uiState.value.selected
        if (selected == null) {
            _uiState.update { it.copy(selected = pos) }
            return
        }
        val result = controller.processSwap(selected, pos)
        if (result.valid) {
            _uiState.update {
                it.copy(
                    selected = null,
                    board = boardManager.grid,
                    equationsFound = it.equationsFound + result.comboCount,
                    objectivesCleared = (it.objectivesCleared + result.clearedObjectives).coerceAtMost(it.objectiveTotal),
                    coins = it.coins + result.gainedCoins,
                    invalidSwapPulse = false,
                )
            }
        } else {
            _uiState.update { it.copy(selected = null, invalidSwapPulse = true) }
            viewModelScope.launch {
                delay(250)
                _uiState.update { it.copy(invalidSwapPulse = false) }
            }
        }
    }

    fun onHelp() {
        if (!abilityManager.consumeHelp()) return
        val swap = MoveFinder().findAnyValidSwap(boardManager.grid)
        _uiState.update { it.copy(suggestedSwap = swap, helps = abilityManager.helps) }
        viewModelScope.launch {
            delay(2000)
            _uiState.update { it.copy(suggestedSwap = null) }
        }
    }
}
