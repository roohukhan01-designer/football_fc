package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.FootballNation
import com.example.data.model.GameCatalog
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchRoom
import com.example.data.model.PlayerRole
import com.example.data.model.RealFootballPlayer
import com.example.data.model.TournamentType
import com.example.data.model.UserProfile
import com.example.data.repository.GameRepository
import com.example.engine.KickOutcome
import com.example.engine.PenaltyPhysicsEngine
import com.example.engine.PenaltySimulationResult
import com.example.engine.ShotInput
import com.example.engine.SimulationFrame
import com.example.engine.Vec3
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MatchMode {
    QUICK_SHOOTOUT,
    PHYSICS_LAB,
    TOURNAMENT,
    MULTIPLAYER
}

data class ActiveMatchState(
    val mode: MatchMode,
    val tournamentType: TournamentType? = null,
    val tournamentStageIndex: Int = 0,
    val opponentNation: FootballNation,
    val opponentStriker: RealFootballPlayer,
    val opponentKeeper: RealFootballPlayer,
    val stadiumId: String,
    val ballId: String,
    val roundNumber: Int = 1,
    val maxRounds: Int = 5,
    val isUserShooting: Boolean = true,
    val userScore: Int = 0,
    val opponentScore: Int = 0,
    val userKicks: List<Boolean?> = emptyList(),
    val opponentKicks: List<Boolean?> = emptyList(),
    val isAnimating: Boolean = false,
    val currentFrame: SimulationFrame? = null,
    val trailPoints: List<Vec3> = emptyList(),
    val pendingAiShot: ShotInput? = null,
    val lastOutcome: KickOutcome = KickOutcome.NONE,
    val lastSpeedKmh: Int = 0,
    val lastSpinRpm: Int = 0,
    val bannerMessage: String = "SWIPE UP & CURVE TO SHOOT",
    val isMatchFinished: Boolean = false,
    val didUserWin: Boolean = false,
    val coinsEarned: Int = 0,
    val ratingDelta: Int = 0,
    val trophyEarned: Boolean = false,
    val multiplayerRoomId: String? = null
)

class PenaltyViewModel(
    private val repository: GameRepository,
    val currentUserId: String,
    initialDisplayName: String?
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            if (profile != null) UiState.Success(profile) else UiState.Loading
        }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Profile observation error", root)
            emit(UiState.Error(root.message ?: "Failed to load player profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = repository.observeLeaderboard()
        .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Leaderboard observation error", root)
            emit(UiState.Error(root.message ?: "Failed to load leaderboard"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val publicLobbiesState: StateFlow<UiState<List<MatchRoom>>> = repository.observePublicLobbies()
        .map<List<MatchRoom>, UiState<List<MatchRoom>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Lobbies observation error", root)
            emit(UiState.Error(root.message ?: "Failed to load lobbies"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val myMatchesState: StateFlow<UiState<List<MatchRoom>>> = repository.observeMyMatches(currentUserId)
        .map<List<MatchRoom>, UiState<List<MatchRoom>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "My matches observation error", root)
            emit(UiState.Error(root.message ?: "Failed to load your matches"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _selectedMultiplayerRoomId = MutableStateFlow<String?>(null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeRoomState: StateFlow<MatchRoom?> = _selectedMultiplayerRoomId
        .flatMapLatest { roomId ->
            if (roomId == null) flowOf(null)
            else repository.observeMatchRoom(roomId)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    Log.w(TAG, "Active room observation error", fsError ?: error)
                    emit(null)
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    private val _activeMatch = MutableStateFlow<ActiveMatchState?>(null)
    val activeMatch: StateFlow<ActiveMatchState?> = _activeMatch.asStateFlow()

    private val _statusToast = MutableStateFlow<String?>(null)
    val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

    private var animationJob: Job? = null
    private var lastSyncedMultiplayerStamp: String = ""

    init {
        viewModelScope.launch {
            val res = repository.ensureUserProfile(currentUserId, initialDisplayName)
            res.onFailure { e ->
                _statusToast.value = e.localizedMessage ?: "Could not sync profile"
            }
        }

        // Observe live multiplayer room changes to drive 3D pitch state & replay animations
        viewModelScope.launch {
            activeRoomState.collect { room ->
                if (room != null) {
                    syncMultiplayerMatchState(room)
                }
            }
        }
    }

    fun clearStatusToast() {
        _statusToast.value = null
    }

    fun saveCustomization(
        displayName: String,
        countryCode: String,
        favoritePlayerId: String,
        avatarSkinTone: String,
        avatarHairStyle: String,
        avatarHairColor: String,
        jerseyNumber: Int,
        selectedKitId: String,
        selectedBootId: String,
        selectedBallId: String,
        selectedStadiumId: String
    ) {
        viewModelScope.launch {
            val result = repository.updateProfileCustomization(
                displayName = displayName,
                countryCode = countryCode,
                favoritePlayerId = favoritePlayerId,
                avatarSkinTone = avatarSkinTone,
                avatarHairStyle = avatarHairStyle,
                avatarHairColor = avatarHairColor,
                jerseyNumber = jerseyNumber,
                selectedKitId = selectedKitId,
                selectedBootId = selectedBootId,
                selectedBallId = selectedBallId,
                selectedStadiumId = selectedStadiumId
            )
            result.onSuccess {
                _statusToast.value = "Loadout saved to cloud!"
            }.onFailure { e ->
                _statusToast.value = e.localizedMessage ?: "Failed to save customization"
            }
        }
    }

    fun unlockOrEquip(itemId: String, cost: Int, category: String) {
        val current = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.unlockAndEquipItem(current, itemId, cost, category)
            res.onSuccess {
                val action = if (itemId in current.unlockedItems) "Equipped" else "Unlocked & Equipped"
                _statusToast.value = "$action!"
            }.onFailure { e ->
                _statusToast.value = e.localizedMessage ?: "Cannot equip item"
            }
        }
    }

    fun startQuickMatch(mode: MatchMode, opponentNationCode: String? = null) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val oppNation = if (opponentNationCode != null) {
            GameCatalog.nationByCode(opponentNationCode)
        } else {
            GameCatalog.nations.filter { !it.code.equals(profile.countryCode, ignoreCase = true) }.random()
        }
        val oppPlayers = GameCatalog.playersForNation(oppNation.code)
        val oppStriker = oppPlayers.firstOrNull { it.role != PlayerRole.GOALKEEPER } ?: oppPlayers.first()
        val oppKeeper = GameCatalog.goalkeeperForNation(oppNation.code)

        _selectedMultiplayerRoomId.value = null
        animationJob?.cancel()

        _activeMatch.value = ActiveMatchState(
            mode = mode,
            opponentNation = oppNation,
            opponentStriker = oppStriker,
            opponentKeeper = oppKeeper,
            stadiumId = profile.selectedStadiumId,
            ballId = profile.selectedBallId,
            maxRounds = if (mode == MatchMode.PHYSICS_LAB) 99 else 5,
            isUserShooting = true,
            bannerMessage = if (mode == MatchMode.PHYSICS_LAB)
                "FREE KICK LAB • SWIPE TO TEST CURVE & POWER"
            else
                "SWIPE UP & CURVE TO SHOOT"
        )
    }

    fun startTournamentMatch(type: TournamentType, stageIndex: Int) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val candidates = GameCatalog.nations.filter { !it.code.equals(profile.countryCode, ignoreCase = true) }
        val oppNation = candidates[(stageIndex * 3 + type.ordinal) % candidates.size]
        val oppPlayers = GameCatalog.playersForNation(oppNation.code)
        val oppStriker = oppPlayers.firstOrNull { it.role != PlayerRole.GOALKEEPER } ?: oppPlayers.first()
        val oppKeeper = GameCatalog.goalkeeperForNation(oppNation.code)

        val stadiumId = when (type) {
            TournamentType.WORLD_CUP -> "stadium_lusail"
            TournamentType.CHAMPIONS_LEAGUE -> "stadium_bernabeu"
            TournamentType.COPA_CONTINENTAL -> "stadium_maracana"
            TournamentType.SUDDEN_DEATH -> profile.selectedStadiumId
        }
        val ballId = when (type) {
            TournamentType.WORLD_CUP -> "ball_world_gold"
            TournamentType.CHAMPIONS_LEAGUE -> "ball_ucl_star"
            else -> profile.selectedBallId
        }

        _selectedMultiplayerRoomId.value = null
        animationJob?.cancel()

        _activeMatch.value = ActiveMatchState(
            mode = MatchMode.TOURNAMENT,
            tournamentType = type,
            tournamentStageIndex = stageIndex,
            opponentNation = oppNation,
            opponentStriker = oppStriker,
            opponentKeeper = oppKeeper,
            stadiumId = stadiumId,
            ballId = ballId,
            maxRounds = if (type == TournamentType.SUDDEN_DEATH) 1 else 5,
            isUserShooting = true,
            bannerMessage = "${type.stages.getOrElse(stageIndex) { "FINAL" }.uppercase()} • SWIPE TO SHOOT"
        )
    }

    fun createMultiplayerRoom(openLobby: Boolean) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.createMatchRoom(profile, openLobby)
            res.onSuccess { matchId ->
                openMultiplayerRoom(matchId)
            }.onFailure { e ->
                _statusToast.value = e.localizedMessage ?: "Failed to create room"
            }
        }
    }

    fun joinMultiplayerRoom(codeOrId: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        if (codeOrId.isBlank()) {
            _statusToast.value = "Enter a room code first"
            return
        }
        viewModelScope.launch {
            val res = repository.joinMatchRoom(codeOrId, profile)
            res.onSuccess { matchId ->
                openMultiplayerRoom(matchId)
            }.onFailure { e ->
                _statusToast.value = e.localizedMessage ?: "Could not join room"
            }
        }
    }

    fun openMultiplayerRoom(matchId: String) {
        lastSyncedMultiplayerStamp = ""
        _selectedMultiplayerRoomId.value = matchId
    }

    fun exitActiveMatch() {
        animationJob?.cancel()
        _activeMatch.value = null
        _selectedMultiplayerRoomId.value = null
        lastSyncedMultiplayerStamp = ""
    }

    fun forfeitActiveMultiplayer() {
        val room = activeRoomState.value
        if (room != null && room.status != "FINISHED") {
            viewModelScope.launch {
                repository.forfeitMatch(room)
            }
        }
        exitActiveMatch()
    }

    fun onUserSwipeShot(shot: ShotInput) {
        val match = _activeMatch.value ?: return
        if (match.isAnimating || match.isMatchFinished) return
        val profile = (profileState.value as? UiState.Success)?.data ?: return

        if (match.mode == MatchMode.MULTIPLAYER) {
            val room = activeRoomState.value ?: return
            if (room.status != "ACTIVE" || room.turnPhase != "SHOOTER_AIM" || room.currentShooterUid != currentUserId) {
                return
            }
            viewModelScope.launch {
                _activeMatch.update { it?.copy(bannerMessage = "SHOT LOCKED! WAITING FOR KEEPER...") }
                repository.submitShooterKick(
                    matchId = room.id,
                    targetX = shot.targetX,
                    targetY = shot.targetY,
                    curve = shot.curveAmount,
                    power = shot.powerNormalized
                ).onFailure { e ->
                    _statusToast.value = e.localizedMessage ?: "Failed to submit shot"
                }
            }
            return
        }

        // Offline AI / Physics Lab Shoot
        val star = GameCatalog.playerById(profile.favoritePlayerId)
        val boot = GameCatalog.bootById(profile.selectedBootId)
        val difficulty = (match.tournamentStageIndex + 2).coerceIn(1, 5)
        val (diveX, diveY) = PenaltyPhysicsEngine.chooseAiKeeperDive(
            shot = shot,
            difficultyLevel = difficulty,
            keeperReflexStat = match.opponentKeeper.reflexRating
        )

        val sim = PenaltyPhysicsEngine.simulateKick(
            shot = shot,
            keeperTargetX = diveX,
            keeperTargetY = diveY,
            shooterPowerStat = star.powerRating + boot.powerBonus,
            shooterCurveStat = star.curveRating + boot.curveBonus
        )
        playSimulationAndAdvance(sim, wasUserShooter = true)
    }

    fun onUserSwipeKeeperDive(diveX: Float, diveY: Float) {
        val match = _activeMatch.value ?: return
        if (match.isAnimating || match.isMatchFinished) return

        if (match.mode == MatchMode.MULTIPLAYER) {
            val room = activeRoomState.value ?: return
            if (room.status != "ACTIVE" || room.turnPhase != "KEEPER_DIVE" || room.currentShooterUid == currentUserId) {
                return
            }
            val shooterStar = GameCatalog.playerById(
                if (room.currentShooterUid == room.hostUid) room.hostPlayerId else room.guestPlayerId
            )
            val shooterBoot = GameCatalog.bootById(
                if (room.currentShooterUid == room.hostUid) room.hostBootId else room.guestBootId
            )
            val shot = ShotInput(
                targetX = (room.lastShotTargetX * 3.66).toFloat(),
                targetY = (room.lastShotTargetY * 2.44).toFloat(),
                curveAmount = room.lastShotCurve.toFloat(),
                powerNormalized = room.lastShotPower.toFloat()
            )
            val sim = PenaltyPhysicsEngine.simulateKick(
                shot = shot,
                keeperTargetX = diveX,
                keeperTargetY = diveY,
                shooterPowerStat = shooterStar.powerRating + shooterBoot.powerBonus,
                shooterCurveStat = shooterStar.curveRating + shooterBoot.curveBonus,
                keeperReactionDelaySec = 0.08f
            )
            val outcomeStr = when (sim.outcome) {
                KickOutcome.GOAL -> "GOAL"
                KickOutcome.SAVED -> "SAVED"
                else -> "MISS"
            }
            playMultiplayerSimulation(sim, onComplete = {
                viewModelScope.launch {
                    repository.submitKeeperDiveAndResolve(room, diveX, diveY, outcomeStr)
                }
            })
            return
        }

        // Offline AI Shooter vs User Keeper
        val pendingShot = match.pendingAiShot ?: return
        val sim = PenaltyPhysicsEngine.simulateKick(
            shot = pendingShot,
            keeperTargetX = diveX,
            keeperTargetY = diveY,
            shooterPowerStat = match.opponentStriker.powerRating,
            shooterCurveStat = match.opponentStriker.curveRating,
            keeperReactionDelaySec = 0.08f
        )
        playSimulationAndAdvance(sim, wasUserShooter = false)
    }

    private fun playSimulationAndAdvance(
        sim: PenaltySimulationResult,
        wasUserShooter: Boolean
    ) {
        animationJob?.cancel()
        animationJob = viewModelScope.launch {
            _activeMatch.update {
                it?.copy(
                    isAnimating = true,
                    trailPoints = emptyList(),
                    lastSpeedKmh = sim.peakSpeedKmh,
                    lastSpinRpm = sim.spinRpm,
                    bannerMessage = "BALL IN FLIGHT..."
                )
            }

            val trail = mutableListOf<Vec3>()
            for (frame in sim.frames) {
                trail.add(frame.ballPos)
                if (trail.size > 24) trail.removeAt(0)
                _activeMatch.update {
                    it?.copy(
                        currentFrame = frame,
                        trailPoints = trail.toList()
                    )
                }
                delay(16L)
            }

            val isGoal = sim.outcome == KickOutcome.GOAL
            val banner = when (sim.outcome) {
                KickOutcome.GOAL -> if (wasUserShooter) "GOAL! UNSTOPPABLE STRIKE!" else "OPPONENT SCORES!"
                KickOutcome.SAVED -> if (wasUserShooter) "SAVED BY THE KEEPER!" else "WHAT A SAVE! YOU STOPPED IT!"
                KickOutcome.POST_MISS -> "CLANG! OFF THE WOODWORK!"
                KickOutcome.WIDE_MISS -> "WIDE OF THE TARGET!"
                KickOutcome.NONE -> ""
            }

            _activeMatch.update { current ->
                current?.copy(
                    lastOutcome = sim.outcome,
                    bannerMessage = banner
                )
            }
            delay(1050L)

            advanceOfflineTurn(wasUserShooter = wasUserShooter, outcome = sim.outcome)
        }
    }

    private fun advanceOfflineTurn(wasUserShooter: Boolean, outcome: KickOutcome) {
        val m = _activeMatch.value ?: return
        if (m.mode == MatchMode.PHYSICS_LAB) {
            _activeMatch.update {
                it?.copy(
                    isAnimating = false,
                    currentFrame = null,
                    trailPoints = emptyList(),
                    userScore = it.userScore + if (outcome == KickOutcome.GOAL) 1 else 0,
                    roundNumber = it.roundNumber + 1,
                    bannerMessage = "FREE KICK LAB • SWIPE FOR NEXT STRIKE"
                )
            }
            return
        }

        val scored = outcome == KickOutcome.GOAL
        val newUserKicks = if (wasUserShooter) m.userKicks + scored else m.userKicks
        val newOppKicks = if (!wasUserShooter) m.opponentKicks + scored else m.opponentKicks
        val newUserScore = newUserKicks.count { it == true }
        val newOppScore = newOppKicks.count { it == true }

        val targetRounds = m.maxRounds
        val maxTaken = maxOf(newUserKicks.size, newOppKicks.size)
        val minTaken = minOf(newUserKicks.size, newOppKicks.size)
        val diff = abs(newUserScore - newOppScore)

        val finished = when {
            maxTaken <= targetRounds && newUserKicks.size == newOppKicks.size && diff > (targetRounds - maxTaken) -> true
            maxTaken <= targetRounds && newUserKicks.size != newOppKicks.size -> {
                val remaining = targetRounds - minTaken
                (newUserScore > newOppScore && newUserKicks.size > newOppKicks.size && (newUserScore - newOppScore) > remaining) ||
                    (newOppScore > newUserScore && newOppKicks.size > newUserKicks.size && (newOppScore - newUserScore) > remaining)
            }
            newUserKicks.size >= targetRounds && newUserKicks.size == newOppKicks.size && newUserScore != newOppScore -> true
            else -> false
        }

        if (finished) {
            val won = newUserScore > newOppScore
            val saves = newOppKicks.count { it == false }
            val isTournamentFinal = m.mode == MatchMode.TOURNAMENT &&
                m.tournamentType != null &&
                m.tournamentStageIndex >= m.tournamentType.stages.lastIndex
            val trophyEarned = won && isTournamentFinal
            val coins = when {
                trophyEarned -> m.tournamentType.rewardCoins
                won -> 160 + m.tournamentStageIndex * 55
                else -> 45
            }
            val ratingDelta = if (won) 28 + m.tournamentStageIndex * 6 else -12

            _activeMatch.update {
                it?.copy(
                    isAnimating = false,
                    currentFrame = null,
                    trailPoints = emptyList(),
                    userKicks = newUserKicks,
                    opponentKicks = newOppKicks,
                    userScore = newUserScore,
                    opponentScore = newOppScore,
                    isMatchFinished = true,
                    didUserWin = won,
                    coinsEarned = coins,
                    ratingDelta = ratingDelta,
                    trophyEarned = trophyEarned,
                    bannerMessage = if (trophyEarned) "CHAMPIONS! TROPHY WON!" else if (won) "VICTORY!" else "DEFEATED ON PENALTIES"
                )
            }

            val profile = (profileState.value as? UiState.Success)?.data
            if (profile != null) {
                viewModelScope.launch {
                    val stageReached = if (won) m.tournamentStageIndex + 1 else m.tournamentStageIndex
                    repository.recordMatchResult(
                        profile = profile,
                        goalsScored = newUserScore,
                        savesMade = saves,
                        won = won,
                        coinsEarned = coins,
                        trophyWon = trophyEarned,
                        ratingDelta = ratingDelta,
                        worldCupStageReached = if (m.tournamentType == TournamentType.WORLD_CUP) stageReached else null,
                        uclStageReached = if (m.tournamentType == TournamentType.CHAMPIONS_LEAGUE) stageReached else null
                    )
                }
            }
            return
        }

        // Next turn alternates between user shooting and user keeping
        val nextUserShooting = !wasUserShooter
        val nextRound = if (!wasUserShooter) m.roundNumber + 1 else m.roundNumber
        val aiShot = if (!nextUserShooting) {
            PenaltyPhysicsEngine.generateAiShot((m.tournamentStageIndex + 2).coerceIn(1, 5))
        } else null

        _activeMatch.update {
            it?.copy(
                isAnimating = false,
                currentFrame = null,
                trailPoints = emptyList(),
                userKicks = newUserKicks,
                opponentKicks = newOppKicks,
                userScore = newUserScore,
                opponentScore = newOppScore,
                roundNumber = nextRound,
                isUserShooting = nextUserShooting,
                pendingAiShot = aiShot,
                bannerMessage = if (nextUserShooting) "YOUR KICK • SWIPE UP & CURVE" else "DEFEND GOAL • SWIPE TO DIVE!"
            )
        }
    }

    private fun syncMultiplayerMatchState(room: MatchRoom) {
        val isHost = room.hostUid == currentUserId
        val oppNationCode = if (isHost) room.guestCountry.ifEmpty { "FR" } else room.hostCountry
        val oppNation = GameCatalog.nationByCode(oppNationCode)
        val oppPlayerId = if (isHost) room.guestPlayerId.ifEmpty { "mbappe" } else room.hostPlayerId
        val oppPlayer = GameCatalog.playerById(oppPlayerId)
        val oppKeeper = GameCatalog.goalkeeperForNation(oppNation.code)

        val userScore = if (isHost) room.hostScore.toInt() else room.guestScore.toInt()
        val oppScore = if (isHost) room.guestScore.toInt() else room.hostScore.toInt()
        val isUserShooting = room.currentShooterUid == currentUserId
        val stamp = "${room.status}_${room.turnPhase}_${room.hostKicks}_${room.guestKicks}_${room.lastOutcome}"

        val banner = when {
            room.status == "WAITING" -> "ROOM CODE: ${room.roomCode} • WAITING FOR CHALLENGER..."
            room.status == "FINISHED" -> if (room.winnerUid == currentUserId) "ONLINE VICTORY!" else "OPPONENT WINS THE DUEL"
            room.turnPhase == "SHOOTER_AIM" && isUserShooting -> "YOUR KICK • SWIPE UP & CURVE"
            room.turnPhase == "SHOOTER_AIM" && !isUserShooting -> "OPPONENT IS LINING UP..."
            room.turnPhase == "KEEPER_DIVE" && !isUserShooting -> "SHOT INCOMING! SWIPE TO DIVE!"
            room.turnPhase == "KEEPER_DIVE" && isUserShooting -> "WAITING FOR KEEPER DIVE..."
            else -> "PENALTY DUEL"
        }

        val wasAlreadyFinished = _activeMatch.value?.isMatchFinished == true
        val nowFinished = room.status == "FINISHED"
        val won = nowFinished && room.winnerUid == currentUserId

        val pendingShot = if (room.status == "ACTIVE" && room.turnPhase == "KEEPER_DIVE" && !isUserShooting) {
            ShotInput(
                targetX = (room.lastShotTargetX * 3.66).toFloat(),
                targetY = (room.lastShotTargetY * 2.44).toFloat(),
                curveAmount = room.lastShotCurve.toFloat(),
                powerNormalized = room.lastShotPower.toFloat()
            )
        } else null

        val userKicksList = List(if (isHost) room.hostKicks.toInt() else room.guestKicks.toInt()) { idx ->
            idx < userScore
        }
        val oppKicksList = List(if (isHost) room.guestKicks.toInt() else room.hostKicks.toInt()) { idx ->
            idx < oppScore
        }

        // Play replay on shooter side when turn resolves
        if (stamp != lastSyncedMultiplayerStamp && room.lastOutcome != "NONE" && (room.hostKicks + room.guestKicks) > 0) {
            lastSyncedMultiplayerStamp = stamp
            val wasJustUserShooting = (isHost && room.turnPhase == "SHOOTER_AIM" && room.currentShooterUid != room.hostUid) ||
                (!isHost && room.turnPhase == "SHOOTER_AIM" && room.currentShooterUid != room.guestUid) ||
                nowFinished
            if (wasJustUserShooting) {
                val replaySim = PenaltyPhysicsEngine.simulateKick(
                    shot = ShotInput(
                        targetX = (room.lastShotTargetX * 3.66).toFloat(),
                        targetY = (room.lastShotTargetY * 2.44).toFloat(),
                        curveAmount = room.lastShotCurve.toFloat(),
                        powerNormalized = room.lastShotPower.toFloat()
                    ),
                    keeperTargetX = (room.lastKeeperDiveX * 3.66).toFloat(),
                    keeperTargetY = (room.lastKeeperDiveY * 2.44).toFloat(),
                    keeperReactionDelaySec = 0.08f
                )
                playMultiplayerSimulation(replaySim, onComplete = {})
            }
        } else {
            lastSyncedMultiplayerStamp = stamp
        }

        if (nowFinished && !wasAlreadyFinished && (room.hostKicks + room.guestKicks) > 0) {
            val profile = (profileState.value as? UiState.Success)?.data
            if (profile != null) {
                viewModelScope.launch {
                    repository.recordMatchResult(
                        profile = profile,
                        goalsScored = userScore,
                        savesMade = (oppKicksList.size - oppScore).coerceAtLeast(0),
                        won = won,
                        coinsEarned = if (won) 320 else 75,
                        trophyWon = false,
                        ratingDelta = if (won) 42 else -18
                    )
                }
            }
        }

        _activeMatch.update { prev ->
            ActiveMatchState(
                mode = MatchMode.MULTIPLAYER,
                opponentNation = oppNation,
                opponentStriker = oppPlayer,
                opponentKeeper = oppKeeper,
                stadiumId = room.stadiumId,
                ballId = room.ballId,
                roundNumber = room.roundNumber.toInt(),
                maxRounds = 5,
                isUserShooting = isUserShooting,
                userScore = userScore,
                opponentScore = oppScore,
                userKicks = userKicksList,
                opponentKicks = oppKicksList,
                isAnimating = prev?.isAnimating ?: false,
                currentFrame = prev?.currentFrame,
                trailPoints = prev?.trailPoints ?: emptyList(),
                pendingAiShot = pendingShot,
                lastOutcome = when (room.lastOutcome) {
                    "GOAL" -> KickOutcome.GOAL
                    "SAVED" -> KickOutcome.SAVED
                    "MISS" -> KickOutcome.WIDE_MISS
                    else -> KickOutcome.NONE
                },
                lastSpeedKmh = prev?.lastSpeedKmh ?: 0,
                lastSpinRpm = prev?.lastSpinRpm ?: 0,
                bannerMessage = banner,
                isMatchFinished = nowFinished,
                didUserWin = won,
                coinsEarned = if (won) 320 else 75,
                ratingDelta = if (won) 42 else -18,
                multiplayerRoomId = room.id
            )
        }
    }

    private fun playMultiplayerSimulation(
        sim: PenaltySimulationResult,
        onComplete: () -> Unit
    ) {
        animationJob?.cancel()
        animationJob = viewModelScope.launch {
            _activeMatch.update {
                it?.copy(
                    isAnimating = true,
                    trailPoints = emptyList(),
                    lastSpeedKmh = sim.peakSpeedKmh,
                    lastSpinRpm = sim.spinRpm,
                    bannerMessage = "SHOT FIRED!"
                )
            }
            val trail = mutableListOf<Vec3>()
            for (frame in sim.frames) {
                trail.add(frame.ballPos)
                if (trail.size > 24) trail.removeAt(0)
                _activeMatch.update {
                    it?.copy(currentFrame = frame, trailPoints = trail.toList())
                }
                delay(16L)
            }
            _activeMatch.update {
                it?.copy(
                    lastOutcome = sim.outcome,
                    bannerMessage = when (sim.outcome) {
                        KickOutcome.GOAL -> "GOAL!"
                        KickOutcome.SAVED -> "SAVED!"
                        else -> "MISSED!"
                    }
                )
            }
            delay(850L)
            _activeMatch.update {
                it?.copy(isAnimating = false, currentFrame = null, trailPoints = emptyList())
            }
            onComplete()
        }
    }

    private companion object {
        const val TAG = "PenaltyViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
