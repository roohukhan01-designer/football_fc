package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.GameCatalog
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchRoom
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Authenticated user mismatch" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(userId: String, googleDisplayName: String?): Result<UserProfile> {
        val userPath = "users/$userId"
        val lbPath = "leaderboard/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cross-user profile init forbidden" }

            val userRef = db.collection("users").document(uid)
            val existingSnap = userRef.get().await()
            if (existingSnap.exists()) {
                val existing = existingSnap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: UserProfile(userId = uid)
                return Result.success(existing)
            }

            val cleanName = (googleDisplayName ?: "Striker")
                .trim()
                .ifEmpty { "Striker" }
                .take(40)

            val defaultUnlocked = listOf(
                "kit_ar_home", "kit_fr_home", "kit_br_home", "kit_pt_home", "kit_en_home",
                "boot_gold_vapor", "boot_neon_pred",
                "ball_world_gold", "ball_ucl_star",
                "stadium_lusail", "stadium_bernabeu"
            )

            val profilePayload = mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "countryCode" to "AR",
                "favoritePlayerId" to "messi",
                "avatarSkinTone" to "tone_2",
                "avatarHairStyle" to "fade",
                "avatarHairColor" to "dark",
                "jerseyNumber" to 10L,
                "selectedKitId" to "kit_ar_home",
                "selectedBootId" to "boot_gold_vapor",
                "selectedBallId" to "ball_world_gold",
                "selectedStadiumId" to "stadium_lusail",
                "coins" to 500L,
                "trophies" to 0L,
                "totalGoals" to 0L,
                "totalSaves" to 0L,
                "matchesPlayed" to 0L,
                "matchesWon" to 0L,
                "rating" to 1000L,
                "unlockedItems" to defaultUnlocked,
                "worldCupBestStage" to 0L,
                "uclBestStage" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userRef.set(profilePayload).await()

            val leaderboardPayload = mapOf(
                "userId" to uid,
                "seasonId" to "global_s1",
                "displayName" to cleanName,
                "countryCode" to "AR",
                "favoritePlayerId" to "messi",
                "selectedKitId" to "kit_ar_home",
                "rating" to 1000L,
                "trophies" to 0L,
                "totalGoals" to 0L,
                "totalSaves" to 0L,
                "matchesWon" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("leaderboard").document(uid).set(leaderboardPayload).await()

            val createdSnap = userRef.get().await()
            val profile = createdSnap.toObject(
                UserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: UserProfile(userId = uid, displayName = cleanName)
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "$userPath / $lbPath")
            Result.failure(e)
        }
    }

    suspend fun updateProfileCustomization(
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
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Must be signed in"))
        val safeName = displayName.trim().ifEmpty { "Striker" }.take(40)
        val safeNumber = jerseyNumber.coerceIn(1, 99).toLong()
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to safeName,
                    "countryCode" to countryCode,
                    "favoritePlayerId" to favoritePlayerId,
                    "avatarSkinTone" to avatarSkinTone,
                    "avatarHairStyle" to avatarHairStyle,
                    "avatarHairColor" to avatarHairColor,
                    "jerseyNumber" to safeNumber,
                    "selectedKitId" to selectedKitId,
                    "selectedBootId" to selectedBootId,
                    "selectedBallId" to selectedBallId,
                    "selectedStadiumId" to selectedStadiumId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            syncLeaderboardSummary(
                uid = uid,
                displayName = safeName,
                countryCode = countryCode,
                favoritePlayerId = favoritePlayerId,
                selectedKitId = selectedKitId
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun unlockAndEquipItem(
        currentProfile: UserProfile,
        itemId: String,
        cost: Int,
        category: String // "KIT", "BOOT", "BALL", "STADIUM"
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Must be signed in"))
        return try {
            val alreadyUnlocked = itemId in currentProfile.unlockedItems
            if (!alreadyUnlocked && currentProfile.coins < cost) {
                return Result.failure(IllegalStateException("Not enough stadium coins ($cost needed)"))
            }
            val newCoins = if (alreadyUnlocked) currentProfile.coins else currentProfile.coins - cost
            val newUnlocked = if (alreadyUnlocked) currentProfile.unlockedItems else (currentProfile.unlockedItems + itemId).take(100)

            val updates = mutableMapOf<String, Any>(
                "coins" to newCoins,
                "unlockedItems" to newUnlocked,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            when (category) {
                "KIT" -> updates["selectedKitId"] = itemId
                "BOOT" -> updates["selectedBootId"] = itemId
                "BALL" -> updates["selectedBallId"] = itemId
                "STADIUM" -> updates["selectedStadiumId"] = itemId
            }

            db.collection("users").document(uid).update(updates).await()
            if (category == "KIT") {
                syncLeaderboardSummary(
                    uid = uid,
                    displayName = currentProfile.displayName,
                    countryCode = currentProfile.countryCode,
                    favoritePlayerId = currentProfile.favoritePlayerId,
                    selectedKitId = itemId
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun recordMatchResult(
        profile: UserProfile,
        goalsScored: Int,
        savesMade: Int,
        won: Boolean,
        coinsEarned: Int,
        trophyWon: Boolean,
        ratingDelta: Int,
        worldCupStageReached: Int? = null,
        uclStageReached: Int? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Must be signed in"))
        return try {
            val newGoals = profile.totalGoals + goalsScored.coerceAtLeast(0)
            val newSaves = profile.totalSaves + savesMade.coerceAtLeast(0)
            val newPlayed = profile.matchesPlayed + 1L
            val newWon = profile.matchesWon + if (won) 1L else 0L
            val newCoins = (profile.coins + coinsEarned).coerceAtLeast(0L)
            val newTrophies = profile.trophies + if (trophyWon) 1L else 0L
            val newRating = (profile.rating + ratingDelta).coerceIn(100L, 99999L)
            val newWcStage = maxOf(profile.worldCupBestStage, (worldCupStageReached ?: 0).toLong()).coerceIn(0L, 4L)
            val newUclStage = maxOf(profile.uclBestStage, (uclStageReached ?: 0).toLong()).coerceIn(0L, 4L)

            db.collection("users").document(uid).update(
                mapOf(
                    "totalGoals" to newGoals,
                    "totalSaves" to newSaves,
                    "matchesPlayed" to newPlayed,
                    "matchesWon" to newWon,
                    "coins" to newCoins,
                    "trophies" to newTrophies,
                    "rating" to newRating,
                    "worldCupBestStage" to newWcStage,
                    "uclBestStage" to newUclStage,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val lbRef = db.collection("leaderboard").document(uid)
            val lbSnap = lbRef.get().await()
            if (lbSnap.exists()) {
                lbRef.update(
                    mapOf(
                        "displayName" to profile.displayName,
                        "countryCode" to profile.countryCode,
                        "favoritePlayerId" to profile.favoritePlayerId,
                        "selectedKitId" to profile.selectedKitId,
                        "rating" to newRating,
                        "trophies" to newTrophies,
                        "totalGoals" to newGoals,
                        "totalSaves" to newSaves,
                        "matchesWon" to newWon,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                lbRef.set(
                    mapOf(
                        "userId" to uid,
                        "seasonId" to "global_s1",
                        "displayName" to profile.displayName,
                        "countryCode" to profile.countryCode,
                        "favoritePlayerId" to profile.favoritePlayerId,
                        "selectedKitId" to profile.selectedKitId,
                        "rating" to newRating,
                        "trophies" to newTrophies,
                        "totalGoals" to newGoals,
                        "totalSaves" to newSaves,
                        "matchesWon" to newWon,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    private suspend fun syncLeaderboardSummary(
        uid: String,
        displayName: String,
        countryCode: String,
        favoritePlayerId: String,
        selectedKitId: String
    ) {
        val lbRef = db.collection("leaderboard").document(uid)
        val snap = lbRef.get().await()
        if (snap.exists()) {
            lbRef.update(
                mapOf(
                    "displayName" to displayName,
                    "countryCode" to countryCode,
                    "favoritePlayerId" to favoritePlayerId,
                    "selectedKitId" to selectedKitId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .whereEqualTo("seasonId", "global_s1")
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.rating }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePublicLobbies(): Flow<List<MatchRoom>> = flow {
        val uid = requireUserId()
        val path = "matches"
        emitAll(
            db.collection(path)
                .whereEqualTo("status", "WAITING")
                .whereEqualTo("openLobby", true)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MatchRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyMatches(userId: String): Flow<List<MatchRoom>> = flow {
        val uid = requireUserId()
        require(uid == userId)
        val path = "matches"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantUids", userId)
                .limit(20)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MatchRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMatchRoom(matchId: String): Flow<MatchRoom?> = flow {
        val uid = requireUserId()
        val path = "matches/$matchId"
        emitAll(
            db.collection("matches").document(matchId)
                .snapshots()
                .map { snap ->
                    snap.toObject(MatchRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createMatchRoom(profile: UserProfile, openLobby: Boolean): Result<String> {
        return try {
            val uid = requireUserId()
            val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
            val code = buildString {
                repeat(6) { append(chars.random()) }
            }
            val matchId = "RM_$code"
            val payload = mapOf(
                "roomCode" to code,
                "hostUid" to uid,
                "hostName" to profile.displayName.take(40),
                "hostCountry" to profile.countryCode,
                "hostKitId" to profile.selectedKitId,
                "hostBootId" to profile.selectedBootId,
                "hostPlayerId" to profile.favoritePlayerId,
                "guestUid" to "",
                "guestName" to "",
                "guestCountry" to "",
                "guestKitId" to "",
                "guestBootId" to "",
                "guestPlayerId" to "",
                "participantUids" to listOf(uid),
                "stadiumId" to profile.selectedStadiumId,
                "ballId" to profile.selectedBallId,
                "openLobby" to openLobby,
                "status" to "WAITING",
                "roundNumber" to 1L,
                "turnPhase" to "SHOOTER_AIM",
                "currentShooterUid" to uid,
                "hostScore" to 0L,
                "guestScore" to 0L,
                "hostKicks" to 0L,
                "guestKicks" to 0L,
                "lastShotTargetX" to 0.0,
                "lastShotTargetY" to 0.7,
                "lastShotCurve" to 0.0,
                "lastShotPower" to 0.85,
                "lastKeeperDiveX" to 0.0,
                "lastKeeperDiveY" to 0.7,
                "lastOutcome" to "NONE",
                "winnerUid" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("matches").document(matchId).set(payload).await()
            Result.success(matchId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "matches")
            Result.failure(e)
        }
    }

    suspend fun joinMatchRoom(matchIdOrCode: String, profile: UserProfile): Result<String> {
        val clean = matchIdOrCode.trim().uppercase()
        val matchId = if (clean.startsWith("RM_")) clean else "RM_$clean"
        val path = "matches/$matchId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("matches").document(matchId)
            val snap = ref.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("Match room $clean not found."))
            }
            val room = snap.toObject(MatchRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Invalid match room data."))
            if (uid in room.participantUids) {
                return Result.success(matchId)
            }
            if (room.status != "WAITING" || room.guestUid.isNotEmpty()) {
                return Result.failure(IllegalStateException("Room is already full or finished."))
            }
            ref.update(
                mapOf(
                    "guestUid" to uid,
                    "guestName" to profile.displayName.take(40),
                    "guestCountry" to profile.countryCode,
                    "guestKitId" to profile.selectedKitId,
                    "guestBootId" to profile.selectedBootId,
                    "guestPlayerId" to profile.favoritePlayerId,
                    "participantUids" to listOf(room.hostUid, uid),
                    "status" to "ACTIVE",
                    "turnPhase" to "SHOOTER_AIM",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(matchId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitShooterKick(
        matchId: String,
        targetX: Float,
        targetY: Float,
        curve: Float,
        power: Float
    ): Result<Unit> {
        val path = "matches/$matchId"
        return try {
            requireUserId()
            // Normalize coordinates safely within Firestore rule bounds (-2..2)
            val normX = (targetX / 3.66f).toDouble().coerceIn(-1.6, 1.6)
            val normY = (targetY / 2.44f).toDouble().coerceIn(0.0, 1.6)
            db.collection("matches").document(matchId).update(
                mapOf(
                    "turnPhase" to "KEEPER_DIVE",
                    "lastShotTargetX" to normX,
                    "lastShotTargetY" to normY,
                    "lastShotCurve" to curve.toDouble().coerceIn(-1.2, 1.2),
                    "lastShotPower" to power.toDouble().coerceIn(0.2, 1.5),
                    "lastOutcome" to "NONE",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitKeeperDiveAndResolve(
        room: MatchRoom,
        diveX: Float,
        diveY: Float,
        outcome: String // "GOAL", "SAVED", "MISS"
    ): Result<Unit> {
        val path = "matches/${room.id}"
        return try {
            requireUserId()
            val shooterIsHost = room.currentShooterUid == room.hostUid
            val scored = if (outcome == "GOAL") 1L else 0L
            val newHostScore = room.hostScore + if (shooterIsHost) scored else 0L
            val newGuestScore = room.guestScore + if (!shooterIsHost) scored else 0L
            val newHostKicks = room.hostKicks + if (shooterIsHost) 1L else 0L
            val newGuestKicks = room.guestKicks + if (!shooterIsHost) 1L else 0L

            // Check Best-of-5 / Sudden Death shootout completion
            val minKicks = minOf(newHostKicks, newGuestKicks)
            val maxKicks = maxOf(newHostKicks, newGuestKicks)
            val diff = kotlin.math.abs(newHostScore - newGuestScore)
            val matchFinished = when {
                maxKicks <= 5 && newHostKicks == newGuestKicks && diff > (5 - maxKicks) -> true
                maxKicks <= 5 && newHostKicks != newGuestKicks -> {
                    val remainingOther = 5 - minKicks
                    val leaderIsAhead = (newHostScore > newGuestScore && newHostKicks > newGuestKicks && (newHostScore - newGuestScore) > remainingOther) ||
                        (newGuestScore > newHostScore && newGuestKicks > newHostKicks && (newGuestScore - newHostScore) > remainingOther)
                    leaderIsAhead
                }
                newHostKicks >= 5 && newHostKicks == newGuestKicks && newHostScore != newGuestScore -> true
                newHostKicks >= 10 && newHostKicks == newGuestKicks -> true
                else -> false
            }

            val winnerUid = if (matchFinished) {
                if (newHostScore >= newGuestScore) room.hostUid else room.guestUid
            } else ""

            val nextShooter = if (shooterIsHost) room.guestUid else room.hostUid
            val nextRound = if (!shooterIsHost) room.roundNumber + 1L else room.roundNumber

            db.collection("matches").document(room.id).update(
                mapOf(
                    "status" to if (matchFinished) "FINISHED" else "ACTIVE",
                    "turnPhase" to if (matchFinished) "FINISHED" else "SHOOTER_AIM",
                    "roundNumber" to nextRound.coerceAtMost(20L),
                    "currentShooterUid" to nextShooter,
                    "hostScore" to newHostScore,
                    "guestScore" to newGuestScore,
                    "hostKicks" to newHostKicks,
                    "guestKicks" to newGuestKicks,
                    "lastKeeperDiveX" to (diveX / 3.66f).toDouble().coerceIn(-1.6, 1.6),
                    "lastKeeperDiveY" to (diveY / 2.44f).toDouble().coerceIn(0.0, 1.6),
                    "lastOutcome" to outcome,
                    "winnerUid" to winnerUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun forfeitMatch(room: MatchRoom): Result<Unit> {
        val path = "matches/${room.id}"
        return try {
            val uid = requireUserId()
            if (room.status == "WAITING" && room.hostUid == uid) {
                db.collection("matches").document(room.id).delete().await()
                return Result.success(Unit)
            }
            val opponentUid = if (uid == room.hostUid) room.guestUid else room.hostUid
            db.collection("matches").document(room.id).update(
                mapOf(
                    "status" to "FINISHED",
                    "turnPhase" to "FINISHED",
                    "winnerUid" to opponentUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun getSafeCatalogDefaults() = GameCatalog
}
