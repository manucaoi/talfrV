package com.example.data

import com.example.model.ControlLayoutMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

class FlatVrRepository(
    private val gameDao: VrGameDao,
    private val settingsDao: EmulatorSettingsDao
) {
    val allGames: Flow<List<VrGameEntity>> = gameDao.observeAllGames()

    val settings: Flow<EmulatorSettingsEntity> = settingsDao.observeSettings()
        .map { it ?: EmulatorSettingsEntity() }

    suspend fun insertGame(game: VrGameEntity): Long {
        return gameDao.insertGame(game)
    }

    suspend fun updateGamePreferredMode(gameId: Long, mode: ControlLayoutMode) {
        gameDao.updatePreferredMode(gameId, mode.storageKey)
    }

    suspend fun deleteGame(game: VrGameEntity) {
        game.iconPath?.let { path ->
            runCatching { File(path).delete() }
        }
        gameDao.deleteGameById(game.id)
    }

    suspend fun saveSettings(settings: EmulatorSettingsEntity) {
        settingsDao.upsertSettings(settings.copy(id = 1))
    }
}
