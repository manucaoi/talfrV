package com.example

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EmulatorSettingsEntity
import com.example.data.FlatVrDatabase
import com.example.data.FlatVrRepository
import com.example.data.VrGameEntity
import com.example.engine.ApkImportResult
import com.example.engine.ApkInspector
import com.example.engine.GyroTracker
import com.example.engine.UdpInputBridge
import com.example.model.ControlLayoutMode
import com.example.model.DeviceDiagnostics
import com.example.model.VrControllerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiMessage(
    val text: String,
    val isError: Boolean = false
)

data class PlayerSession(
    val gameId: Long?,
    val title: String,
    val packageName: String,
    val engineBadge: String,
    val isSandbox: Boolean
)

class FlatVrViewModel(application: Application) : AndroidViewModel(application) {

    private val database = FlatVrDatabase.getInstance(application)
    private val repository = FlatVrRepository(database.vrGameDao(), database.emulatorSettingsDao())
    val udpBridge = UdpInputBridge()

    val games: StateFlow<List<VrGameEntity>> = repository.allGames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<EmulatorSettingsEntity> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EmulatorSettingsEntity())

    val diagnostics: DeviceDiagnostics = GyroTracker.queryDeviceDiagnostics(application)

    private val _isImporting = MutableStateFlow(false)
    val isImporting: StateFlow<Boolean> = _isImporting.asStateFlow()

    private val _uiMessage = MutableStateFlow<MainUiMessage?>(null)
    val uiMessage: StateFlow<MainUiMessage?> = _uiMessage.asStateFlow()

    private val _activeSession = MutableStateFlow<PlayerSession?>(null)
    val activeSession: StateFlow<PlayerSession?> = _activeSession.asStateFlow()

    private val _udpPacketsCount = MutableStateFlow(0L)
    val udpPacketsCount: StateFlow<Long> = _udpPacketsCount.asStateFlow()

    private val _udpStatusMessage = MutableStateFlow<String?>(null)
    val udpStatusMessage: StateFlow<String?> = _udpStatusMessage.asStateFlow()

    fun importApk(uri: Uri) {
        if (_isImporting.value) return
        viewModelScope.launch {
            _isImporting.value = true
            val defaultMode = ControlLayoutMode.fromStorageKey(settings.value.defaultMode)
            when (val result = ApkInspector.inspectAndBuildEntity(getApplication(), uri, defaultMode)) {
                is ApkImportResult.Success -> {
                    repository.insertGame(result.game)
                    _uiMessage.value = MainUiMessage(
                        text = "${result.game.displayName} (${result.game.detectedEngines}) importado!"
                    )
                }
                is ApkImportResult.Error -> {
                    _uiMessage.value = MainUiMessage(
                        text = result.message,
                        isError = true
                    )
                }
            }
            _isImporting.value = false
        }
    }

    fun deleteGame(game: VrGameEntity) {
        viewModelScope.launch {
            repository.deleteGame(game)
            _uiMessage.value = MainUiMessage("${game.displayName} removido da biblioteca.")
        }
    }

    fun updateGameMode(gameId: Long, mode: ControlLayoutMode) {
        viewModelScope.launch {
            repository.updateGamePreferredMode(gameId, mode)
        }
    }

    fun updateSettings(transform: (EmulatorSettingsEntity) -> EmulatorSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(transform(settings.value))
        }
    }

    fun startSandboxSession(preferredMode: ControlLayoutMode? = null) {
        preferredMode?.let { mode ->
            updateSettings { it.copy(defaultMode = mode.storageKey) }
        }
        _activeSession.value = PlayerSession(
            gameId = null,
            title = "Arena Sandbox 6DoF",
            packageName = "com.aistudio.flatvr.sandbox",
            engineBadge = "Viewport Flat-Screen",
            isSandbox = true
        )
    }

    fun startGameSession(game: VrGameEntity) {
        _activeSession.value = PlayerSession(
            gameId = game.id,
            title = game.displayName,
            packageName = game.packageName,
            engineBadge = game.detectedEngines.split(",").firstOrNull()?.trim().orEmpty()
                .ifBlank { "APK VR" },
            isSandbox = false
        )
    }

    fun closeSession() {
        _activeSession.value = null
    }

    fun tryLaunchInstalledPackage(packageName: String): Boolean {
        val ctx = getApplication<Application>()
        val launchIntent: Intent? = ctx.packageManager.getLaunchIntentForPackage(packageName)
        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(launchIntent)
            true
        } else {
            _uiMessage.value = MainUiMessage(
                text = "Pacote não instalado neste aparelho. Use o Viewport Flat-Screen ou a Ponte UDP.",
                isError = false
            )
            false
        }
    }

    fun sendUdpPacketIfEnabled(state: VrControllerState, mode: ControlLayoutMode, packageName: String) {
        val s = settings.value
        if (!s.udpEnabled) return
        viewModelScope.launch {
            val ok = udpBridge.sendState(s.udpHost, s.udpPort, mode, state, packageName)
            if (ok) {
                _udpPacketsCount.value = udpBridge.packetsSent
                _udpStatusMessage.value = null
            } else {
                _udpStatusMessage.value = udpBridge.lastError
            }
        }
    }

    fun sendUdpTestPacket() {
        val s = settings.value
        viewModelScope.launch {
            val ok = udpBridge.sendState(
                host = s.udpHost,
                port = s.udpPort,
                mode = ControlLayoutMode.fromStorageKey(s.defaultMode),
                state = VrControllerState(),
                packageName = "com.aistudio.flatvr.test"
            )
            if (ok) {
                _udpPacketsCount.value = udpBridge.packetsSent
                _udpStatusMessage.value = "Pacote de teste enviado para ${s.udpHost}:${s.udpPort}"
            } else {
                _udpStatusMessage.value = udpBridge.lastError ?: "Falha no envio"
            }
        }
    }

    fun consumeMessage() {
        _uiMessage.update { null }
    }

    override fun onCleared() {
        super.onCleared()
        udpBridge.close()
    }
}
