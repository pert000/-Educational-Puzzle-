package com.squidmath.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squidmath.domain.Difficulty
import com.squidmath.domain.LevelConfig
import com.squidmath.domain.LevelManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameStore by preferencesDataStore("squid_math_store")

class EconomyRepository(private val context: Context) {
    private val keyCoins = intPreferencesKey("coins")
    private val keyHearts = intPreferencesKey("hearts")

    val coins: Flow<Int> = context.gameStore.data.map { it[keyCoins] ?: 0 }
    val hearts: Flow<Int> = context.gameStore.data.map { it[keyHearts] ?: 3 }

    suspend fun setCoins(value: Int) = context.gameStore.edit { it[keyCoins] = value }
    suspend fun setHearts(value: Int) = context.gameStore.edit { it[keyHearts] = value }
}

class AbilityRepository(private val context: Context) {
    private val keyHelps = intPreferencesKey("helps")
    private val keyFreeze = intPreferencesKey("freeze")

    val helps: Flow<Int> = context.gameStore.data.map { it[keyHelps] ?: 3 }
    val freezeSeconds: Flow<Int> = context.gameStore.data.map { it[keyFreeze] ?: 10 }

    suspend fun setHelps(value: Int) = context.gameStore.edit { it[keyHelps] = value }
    suspend fun setFreeze(value: Int) = context.gameStore.edit { it[keyFreeze] = value }
}

class LevelRepository(private val levelManager: LevelManager = LevelManager()) {
    fun getLevel(levelId: Int, difficulty: Difficulty): LevelConfig = levelManager.level(levelId).copy(levelId = levelId)
}
