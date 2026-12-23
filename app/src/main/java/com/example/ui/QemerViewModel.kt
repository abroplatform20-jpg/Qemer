package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.audio.AudioSequencer
import com.example.core.engine.BoardSkin
import com.example.core.engine.BoardStateMachine
import com.example.core.engine.GamePhase
import com.example.core.engine.GameSessionState
import com.example.core.engine.MasteryStamp
import com.example.core.engine.PuzzleGenerator
import com.example.core.engine.SoundPack
import com.example.core.engine.TapResult
import com.example.data.local.BoardHistoryEntity
import com.example.data.local.PlayerProgressEntity
import com.example.data.local.QemerDatabase
import com.example.data.local.SaveRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    PLAY,
    SHRINE,
    STAMPS,
    CRAFT,
}

data class QemerUiState(
    val showLanding: Boolean = true,
    val selectedTab: AppTab = AppTab.PLAY,
    val session: GameSessionState = BoardStateMachine.createSession(
        puzzle = PuzzleGenerator.generate(level = 1),
        currentStreak = 0,
    ),
    val toastMessage: String? = null,
    val activeChapterPreviewIndex: Int = 0,
)

class QemerViewModel(application: Application) : AndroidViewModel(application) {

    private val database = QemerDatabase.getInstance(application)
    private val repository = SaveRepository(database.qemerDao())
    private val audio = AudioSequencer(application)

    val progress: StateFlow<PlayerProgressEntity> = repository.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlayerProgressEntity(),
    )

    val history: StateFlow<List<BoardHistoryEntity>> = repository.recentHistoryFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList(),
    )

    private val _uiState = MutableStateFlow(QemerUiState())
    val uiState: StateFlow<QemerUiState> = _uiState.asStateFlow()

    private var telegraphJob: Job? = null
    private var recoveryJob: Job? = null
    private var timerJob: Job? = null
    private var boardActiveStartedAtMs: Long = 0L

    init {
        viewModelScope.launch {
            val saved = repository.ensureInitialized()
            syncAudioPreferences(saved)
            val initialPuzzle = PuzzleGenerator.generate(saved.currentLevel)
            _uiState.update {
                it.copy(
                    session = BoardStateMachine.createSession(initialPuzzle, saved.currentStreak)
                        .copy(phase = GamePhase.IDLE)
                )
            }
        }
        viewModelScope.launch {
            repository.progressFlow.collect { saved ->
                syncAudioPreferences(saved)
            }
        }
    }

    private fun syncAudioPreferences(saved: PlayerProgressEntity) {
        audio.audioEnabled = saved.audioEnabled
        audio.hapticsEnabled = saved.hapticsEnabled
        audio.soundPack = SoundPack.byId(saved.selectedPackId)
    }

    fun startJourney() {
        val currentProgress = progress.value
        val puzzle = PuzzleGenerator.generate(currentProgress.currentLevel)
        _uiState.update {
            it.copy(
                showLanding = false,
                selectedTab = AppTab.PLAY,
                session = BoardStateMachine.createSession(puzzle, currentProgress.currentStreak),
            )
        }
        runTelegraphSequence()
    }

    fun returnToLanding() {
        cancelBoardLoops()
        _uiState.update { it.copy(showLanding = true) }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
        if (tab != AppTab.PLAY) {
            timerJob?.cancel()
        } else if (_uiState.value.session.phase == GamePhase.SOLVE && !progress.value.relaxedPacing) {
            startTimerLoop()
        }
    }

    fun launchSpecificChapterLevel(minLevel: Int) {
        val puzzle = PuzzleGenerator.generate(minLevel)
        _uiState.update {
            it.copy(
                showLanding = false,
                selectedTab = AppTab.PLAY,
                session = BoardStateMachine.createSession(puzzle, progress.value.currentStreak),
            )
        }
        runTelegraphSequence()
    }

    fun replayPattern() {
        val phase = _uiState.value.session.phase
        if (phase != GamePhase.SOLVE && phase != GamePhase.FRACTURE_RECOVER && phase != GamePhase.IDLE) {
            return
        }
        _uiState.update { state ->
            state.copy(
                session = state.session.copy(
                    phase = GamePhase.TELEGRAPH,
                    solvedTileIndices = emptyList(),
                    inputCursor = 0,
                    fracturedTileIndex = null,
                    hintedTileIndex = null,
                    calloutText = null,
                )
            )
        }
        runTelegraphSequence()
    }

    fun requestHint() {
        val session = _uiState.value.session
        if (session.phase != GamePhase.SOLVE) return
        val updated = BoardStateMachine.requestHint(session)
        _uiState.update { it.copy(session = updated) }
        updated.hintedTileIndex?.let { idx ->
            val pitch = updated.puzzle.tiles[idx].pitchIndex
            audio.playTelegraphPulse(pitch)
        }
    }

    fun onTileTapped(tileIndex: Int) {
        val currentSession = _uiState.value.session
        if (currentSession.phase != GamePhase.SOLVE) return
        val currentProgress = progress.value
        val elapsedMs = (System.currentTimeMillis() - boardActiveStartedAtMs).coerceAtLeast(400L)

        when (
            val result = BoardStateMachine.onTileTapped(
                state = currentSession,
                tappedIndex = tileIndex,
                currentStreak = currentProgress.currentStreak,
                elapsedBoardMs = elapsedMs,
            )
        ) {
            is TapResult.Correct -> {
                audio.playTilePluck(currentSession.puzzle.tiles[tileIndex].pitchIndex)
                _uiState.update { it.copy(session = result.nextState) }
            }

            is TapResult.Fractured -> {
                audio.playFracturedEcho()
                _uiState.update { it.copy(session = result.nextState) }
                viewModelScope.launch { repository.recordFracturedEcho() }
                recoveryJob?.cancel()
                recoveryJob = viewModelScope.launch {
                    delay(680L)
                    _uiState.update { state ->
                        state.copy(session = BoardStateMachine.recoverFromFracture(state.session))
                    }
                }
            }

            is TapResult.BoardCleared -> {
                timerJob?.cancel()
                audio.playBoardCleared()
                _uiState.update { it.copy(session = result.nextState) }
                viewModelScope.launch {
                    val unlocked = repository.recordBoardClear(
                        puzzle = currentSession.puzzle,
                        shardsEarned = result.shardsEarned,
                        clearTimeMs = elapsedMs,
                        perfectRecall = result.nextState.perfectRecall,
                        hintsUsed = result.nextState.hintsUsedThisBoard,
                    )
                    if (unlocked.isNotEmpty()) {
                        audio.playStampUnlocked()
                        _uiState.update { state ->
                            state.copy(
                                session = state.session.copy(newlyUnlockedStamps = unlocked),
                                toastMessage = "Stamp Earned: ${unlocked.first().title}",
                            )
                        }
                    }
                }
            }

            TapResult.Ignored -> Unit
        }
    }

    fun nextBoard() {
        cancelBoardLoops()
        val nextLevel = _uiState.value.session.puzzle.level + 1
        val nextPuzzle = PuzzleGenerator.generate(nextLevel)
        _uiState.update {
            it.copy(
                session = BoardStateMachine.createSession(nextPuzzle, progress.value.currentStreak),
            )
        }
        runTelegraphSequence()
    }

    fun toggleAudio() {
        val next = !progress.value.audioEnabled
        viewModelScope.launch {
            repository.updateAccessibility { it.copy(audioEnabled = next) }
        }
    }

    fun toggleHaptics() {
        val next = !progress.value.hapticsEnabled
        viewModelScope.launch {
            repository.updateAccessibility { it.copy(hapticsEnabled = next) }
        }
    }

    fun toggleHighContrast() {
        val next = !progress.value.highContrast
        viewModelScope.launch {
            repository.updateAccessibility { it.copy(highContrast = next) }
        }
    }

    fun toggleRelaxedPacing() {
        val next = !progress.value.relaxedPacing
        viewModelScope.launch {
            repository.updateAccessibility { it.copy(relaxedPacing = next) }
        }
        if (next) {
            timerJob?.cancel()
        } else if (_uiState.value.session.phase == GamePhase.SOLVE) {
            startTimerLoop()
        }
    }

    fun toggleAssistCues() {
        val next = !progress.value.assistCues
        viewModelScope.launch {
            repository.updateAccessibility { it.copy(assistCues = next) }
        }
    }

    fun toggleLargeType() {
        val next = !progress.value.largeType
        viewModelScope.launch {
            repository.updateAccessibility { it.copy(largeType = next) }
        }
    }

    fun selectOrBuySkin(skin: BoardSkin) {
        viewModelScope.launch {
            val ok = repository.selectOrPurchaseSkin(skin)
            if (ok) {
                audio.playTilePluck(4, accent = true)
                showToast("Equipped ${skin.title}")
            } else {
                audio.playFracturedEcho()
                showToast("Need ${skin.costShards} Shards for ${skin.title}")
            }
        }
    }

    fun selectOrBuySoundPack(pack: SoundPack) {
        viewModelScope.launch {
            val ok = repository.selectOrPurchaseSoundPack(pack)
            if (ok) {
                audio.soundPack = pack
                audio.playTilePluck(2, accent = true)
                delay(120L)
                audio.playTilePluck(5, accent = true)
                showToast("Tuned to ${pack.title}")
            } else {
                audio.playFracturedEcho()
                showToast("Need ${pack.costShards} Shards for ${pack.title}")
            }
        }
    }

    fun previewSoundPack(pack: SoundPack) {
        val previous = audio.soundPack
        audio.soundPack = pack
        viewModelScope.launch {
            listOf(0, 2, 4).forEach { i ->
                audio.playTilePluck(i)
                delay(130L)
            }
            if (progress.value.selectedPackId != pack.id) {
                audio.soundPack = previous
            }
        }
    }

    fun resetJourneyToLevelOne() {
        cancelBoardLoops()
        viewModelScope.launch {
            repository.resetJourneyProgress()
            val puzzle = PuzzleGenerator.generate(1)
            _uiState.update {
                it.copy(
                    session = BoardStateMachine.createSession(puzzle, 0),
                    selectedTab = AppTab.PLAY,
                    toastMessage = "Journey reset to Axum Level 1",
                )
            }
            runTelegraphSequence()
        }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    private fun runTelegraphSequence() {
        telegraphJob?.cancel()
        timerJob?.cancel()
        telegraphJob = viewModelScope.launch {
            delay(220L)
            audio.playKeberoStart()
            delay(180L)
            val seq = _uiState.value.session.puzzle.telegraphSequence
            val tiles = _uiState.value.session.puzzle.tiles
            val stepMs = _uiState.value.session.puzzle.telegraphStepMs

            seq.forEachIndexed { pos, tileIdx ->
                _uiState.update { state ->
                    state.copy(
                        session = state.session.copy(
                            phase = GamePhase.TELEGRAPH,
                            activeTelegraphIndex = tileIdx,
                            telegraphStepPosition = pos,
                        )
                    )
                }
                audio.playTelegraphPulse(tiles[tileIdx].pitchIndex)
                delay((stepMs * 0.72f).toLong())
                _uiState.update { state ->
                    state.copy(
                        session = state.session.copy(
                            activeTelegraphIndex = -1,
                            telegraphStepPosition = -1,
                        )
                    )
                }
                delay((stepMs * 0.28f).toLong())
            }

            boardActiveStartedAtMs = System.currentTimeMillis()
            _uiState.update { state ->
                state.copy(
                    session = state.session.copy(
                        phase = GamePhase.SOLVE,
                        activeTelegraphIndex = -1,
                        telegraphStepPosition = -1,
                    )
                )
            }
            if (!progress.value.relaxedPacing) {
                startTimerLoop()
            }
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.session.phase == GamePhase.SOLVE) {
                delay(100L)
                _uiState.update { state ->
                    val remaining = (state.session.timerRemainingSec - 0.1f).coerceAtLeast(0f)
                    state.copy(session = state.session.copy(timerRemainingSec = remaining))
                }
            }
        }
    }

    private fun cancelBoardLoops() {
        telegraphJob?.cancel()
        recoveryJob?.cancel()
        timerJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        cancelBoardLoops()
    }
}
