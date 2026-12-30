package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DrawnPairEntity
import com.example.data.KrisKringleRepository
import com.example.data.PairingEngine
import com.example.data.PairingResult
import com.example.data.ParticipantEntity
import com.example.data.PreferencesRepository
import com.example.data.RoundWithPairs
import com.example.data.UserPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab { DRAW, FRIENDS, HISTORY }

enum class DrawStage {
    IDLE,
    SHUFFLING,
    PASS_TO_GIVER,
    REVEALED,
}

data class ActiveRevealState(
    val stage: DrawStage = DrawStage.IDLE,
    val currentPair: DrawnPairEntity? = null,
    val receiverLiveWishlist: String = "",
    val receiverColorIndex: Int = 0,
    val giverColorIndex: Int = 0,
    val shufflingName: String = "",
    val isRealNamePeeked: Boolean = false,
    val burstTrigger: Int = 0,
)

data class KrisKringleUiState(
    val participants: List<ParticipantEntity> = emptyList(),
    val rounds: List<RoundWithPairs> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val activeRound: RoundWithPairs? = null,
    val unrevealedPairs: List<DrawnPairEntity> = emptyList(),
    val revealedCountInActiveRound: Int = 0,
    val totalPairsInActiveRound: Int = 0,
    val usedUniquePairsCount: Int = 0,
    val maxPossiblePairsCount: Int = 0,
    val exhaustedInfo: PairingResult.Exhausted? = null,
    val revealState: ActiveRevealState = ActiveRevealState(),
    val friendFormError: String? = null,
    val isLoaded: Boolean = false,
) {
    val canStartRound: Boolean get() = participants.size >= 2
    val isActiveRoundComplete: Boolean
        get() = activeRound != null && totalPairsInActiveRound > 0 && unrevealedPairs.isEmpty()
}

class KrisKringleViewModel(
    private val repository: KrisKringleRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val revealState = MutableStateFlow(ActiveRevealState())
    private val exhaustedInfo = MutableStateFlow<PairingResult.Exhausted?>(null)
    private val friendFormError = MutableStateFlow<String?>(null)
    private val pendingDeletedFriend = MutableStateFlow<ParticipantEntity?>(null)

    val uiState: StateFlow<KrisKringleUiState> = combine(
        repository.participants,
        repository.roundsWithPairs,
        preferencesRepository.preferences,
        revealState,
        exhaustedInfo,
    ) { participants, rounds, prefs, reveal, exhausted ->
        val allHistoryPairs = rounds.flatMap { it.pairs }
        val activeRound = rounds.firstOrNull()
        val unrevealed = activeRound?.pairs?.filter { !it.isRevealed } ?: emptyList()
        val revealedCount = activeRound?.pairs?.count { it.isRevealed } ?: 0
        val totalCount = activeRound?.pairs?.size ?: 0
        val usedUnique = PairingEngine.countUsedPairsForParticipants(participants, allHistoryPairs)
        val maxPossible = PairingEngine.maxPossibleDirectedPairs(participants.size)

        // Keep wishlist live if receiver updated their hints after the round was generated
        val enrichedReveal = reveal.currentPair?.let { pair ->
            val liveReceiver = participants.find { it.id == pair.receiverId }
            val liveGiver = participants.find { it.id == pair.giverId }
            reveal.copy(
                receiverLiveWishlist = liveReceiver?.wishlist ?: pair.receiverWishlistSnapshot,
                receiverColorIndex = liveReceiver?.colorIndex ?: reveal.receiverColorIndex,
                giverColorIndex = liveGiver?.colorIndex ?: reveal.giverColorIndex,
            )
        } ?: reveal

        KrisKringleUiState(
            participants = participants,
            rounds = rounds,
            preferences = prefs,
            activeRound = activeRound,
            unrevealedPairs = unrevealed,
            revealedCountInActiveRound = revealedCount,
            totalPairsInActiveRound = totalCount,
            usedUniquePairsCount = usedUnique,
            maxPossiblePairsCount = maxPossible,
            exhaustedInfo = exhausted,
            revealState = enrichedReveal,
            friendFormError = friendFormError.value,
            isLoaded = true,
        )
    }.combine(friendFormError) { state, error ->
        state.copy(friendFormError = error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KrisKringleUiState(),
    )

    fun clearFormError() {
        friendFormError.value = null
    }

    fun addParticipant(nameInput: String, wishlistInput: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val trimmed = nameInput.trim()
            if (trimmed.isEmpty()) {
                friendFormError.value = "EMPTY_NAME"
                return@launch
            }
            val result = repository.addParticipant(trimmed, wishlistInput)
            result.onSuccess {
                friendFormError.value = null
                exhaustedInfo.value = null
                onSuccess()
            }.onFailure { err ->
                friendFormError.value = err.message ?: "EMPTY_NAME"
            }
        }
    }

    fun updateParticipant(
        participant: ParticipantEntity,
        newName: String,
        newWishlist: String,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            val result = repository.updateParticipant(participant, newName, newWishlist)
            result.onSuccess {
                friendFormError.value = null
                onSuccess()
            }.onFailure { err ->
                friendFormError.value = err.message ?: "EMPTY_NAME"
            }
        }
    }

    fun deleteParticipant(participant: ParticipantEntity) {
        viewModelScope.launch {
            pendingDeletedFriend.value = participant
            repository.deleteParticipant(participant.id)
            exhaustedInfo.value = null
        }
    }

    fun undoDeleteParticipant() {
        viewModelScope.launch {
            pendingDeletedFriend.value?.let {
                repository.restoreParticipant(it)
                pendingDeletedFriend.value = null
            }
        }
    }

    fun clearAllParticipants() {
        viewModelScope.launch {
            repository.clearAllParticipants()
            revealState.value = ActiveRevealState()
            exhaustedInfo.value = null
        }
    }

    fun setAnonymousMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAnonymousMode(enabled)
            if (enabled) {
                revealState.value = revealState.value.copy(isRealNamePeeked = false)
            }
        }
    }

    fun setPassPhoneMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setPassPhoneMode(enabled)
        }
    }

    fun setAvoidReversePairs(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAvoidReversePairs(enabled)
        }
    }

    fun toggleRealNamePeek() {
        revealState.value = revealState.value.copy(
            isRealNamePeeked = !revealState.value.isRealNamePeeked,
        )
    }

    fun startNewRound() {
        val state = uiState.value
        if (state.participants.size < 2) return
        viewModelScope.launch {
            exhaustedInfo.value = null
            val (result, _) = repository.createNewRound(state.preferences.avoidReversePairs)
            when (result) {
                is PairingResult.Success -> {
                    revealState.value = ActiveRevealState(stage = DrawStage.IDLE)
                }
                is PairingResult.Exhausted -> {
                    exhaustedInfo.value = result
                }
                is PairingResult.NotEnoughParticipants -> Unit
            }
        }
    }

    fun drawNextPair(specificPair: DrawnPairEntity? = null) {
        val state = uiState.value
        if (state.revealState.stage == DrawStage.SHUFFLING) return

        viewModelScope.launch {
            var activeUnrevealed = state.unrevealedPairs
            var selectedPair = specificPair

            // Auto-create a fresh non-repeating round if none exists or previous completed
            if (selectedPair == null && activeUnrevealed.isEmpty()) {
                if (state.participants.size < 2) return@launch
                val (created, persistedPairs) = repository.createNewRound(state.preferences.avoidReversePairs)
                when (created) {
                    is PairingResult.Success -> {
                        activeUnrevealed = persistedPairs
                        selectedPair = activeUnrevealed.randomOrNull()
                    }
                    is PairingResult.Exhausted -> {
                        exhaustedInfo.value = created
                        return@launch
                    }
                    is PairingResult.NotEnoughParticipants -> return@launch
                }
            }

            if (selectedPair == null) {
                selectedPair = activeUnrevealed.randomOrNull() ?: return@launch
            }

            val latestState = uiState.value
            val namesPool = latestState.participants.map {
                if (latestState.preferences.anonymousMode) it.alias else it.name
            }.ifEmpty { listOf(selectedPair.receiverAlias, selectedPair.giverAlias) }

            val liveReceiver = latestState.participants.find { it.id == selectedPair.receiverId }
            val liveGiver = latestState.participants.find { it.id == selectedPair.giverId }
            val wishlistText = liveReceiver?.wishlist ?: selectedPair.receiverWishlistSnapshot

            // Animated name roulette shimmer
            revealState.value = ActiveRevealState(
                stage = DrawStage.SHUFFLING,
                currentPair = selectedPair,
                receiverLiveWishlist = wishlistText,
                receiverColorIndex = liveReceiver?.colorIndex ?: 0,
                giverColorIndex = liveGiver?.colorIndex ?: 0,
                shufflingName = namesPool.random(),
                isRealNamePeeked = false,
                burstTrigger = latestState.revealState.burstTrigger,
            )

            val steps = 11
            for (step in 0 until steps) {
                delay(55L + step * 14L)
                revealState.value = revealState.value.copy(
                    shufflingName = namesPool.random(),
                )
            }

            if (latestState.preferences.passPhoneMode) {
                revealState.value = revealState.value.copy(
                    stage = DrawStage.PASS_TO_GIVER,
                    isRealNamePeeked = false,
                )
            } else {
                val isLast = latestState.unrevealedPairs.size <= 1
                repository.markPairRevealed(selectedPair.id, selectedPair.roundId, isLast)
                revealState.value = revealState.value.copy(
                    stage = DrawStage.REVEALED,
                    isRealNamePeeked = false,
                    burstTrigger = latestState.revealState.burstTrigger + 1,
                )
            }
        }
    }

    fun unwrapCurrentPair() {
        val current = revealState.value.currentPair ?: return
        if (revealState.value.stage != DrawStage.PASS_TO_GIVER) return

        viewModelScope.launch {
            val isLast = uiState.value.unrevealedPairs.count { it.id != current.id } == 0
            repository.markPairRevealed(current.id, current.roundId, isLast)
            revealState.value = revealState.value.copy(
                stage = DrawStage.REVEALED,
                isRealNamePeeked = false,
                burstTrigger = revealState.value.burstTrigger + 1,
            )
        }
    }

    fun dismissReveal() {
        revealState.value = ActiveRevealState(
            stage = DrawStage.IDLE,
            burstTrigger = revealState.value.burstTrigger,
        )
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
            exhaustedInfo.value = null
            revealState.value = ActiveRevealState(stage = DrawStage.IDLE)
        }
    }

    fun revealAllInRound(roundId: Long) {
        viewModelScope.launch {
            repository.revealAllInRound(roundId)
        }
    }

    fun buildShareableRoundText(round: RoundWithPairs, anonymousMode: Boolean): String {
        val header = "Kris Kringle — Round ${round.round.roundNumber}\n"
        val body = round.pairs.joinToString("\n") { pair ->
            val from = if (anonymousMode) pair.giverAlias else pair.giverName
            val to = if (anonymousMode) pair.receiverAlias else pair.receiverName
            val liveWishlist = uiState.value.participants.find { it.id == pair.receiverId }?.wishlist
                ?: pair.receiverWishlistSnapshot
            val hint = if (liveWishlist.isNotBlank()) " (Hints: $liveWishlist)" else ""
            "• $from → $to$hint"
        }
        return header + body
    }

    class Factory(
        private val repository: KrisKringleRepository,
        private val preferencesRepository: PreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KrisKringleViewModel(repository, preferencesRepository) as T
        }
    }
}
