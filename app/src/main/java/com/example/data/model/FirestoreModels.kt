package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Striker",
    val countryCode: String = "AR",
    val favoritePlayerId: String = "messi",
    val avatarSkinTone: String = "tone_2",
    val avatarHairStyle: String = "fade",
    val avatarHairColor: String = "dark",
    val jerseyNumber: Long = 10L,
    val selectedKitId: String = "kit_ar_home",
    val selectedBootId: String = "boot_gold_vapor",
    val selectedBallId: String = "ball_world_gold",
    val selectedStadiumId: String = "stadium_lusail",
    val coins: Long = 500L,
    val trophies: Long = 0L,
    val totalGoals: Long = 0L,
    val totalSaves: Long = 0L,
    val matchesPlayed: Long = 0L,
    val matchesWon: Long = 0L,
    val rating: Long = 1000L,
    val unlockedItems: List<String> = listOf(
        "kit_ar_home", "kit_fr_home", "kit_br_home", "kit_pt_home", "kit_en_home",
        "boot_gold_vapor", "boot_neon_pred",
        "ball_world_gold", "ball_ucl_star",
        "stadium_lusail", "stadium_bernabeu"
    ),
    val worldCupBestStage: Long = 0L,
    val uclBestStage: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val seasonId: String = "global_s1",
    val displayName: String = "Striker",
    val countryCode: String = "AR",
    val favoritePlayerId: String = "messi",
    val selectedKitId: String = "kit_ar_home",
    val rating: Long = 1000L,
    val trophies: Long = 0L,
    val totalGoals: Long = 0L,
    val totalSaves: Long = 0L,
    val matchesWon: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchRoom(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val hostCountry: String = "AR",
    val hostKitId: String = "kit_ar_home",
    val hostBootId: String = "boot_gold_vapor",
    val hostPlayerId: String = "messi",
    val guestUid: String = "",
    val guestName: String = "",
    val guestCountry: String = "",
    val guestKitId: String = "",
    val guestBootId: String = "",
    val guestPlayerId: String = "",
    val participantUids: List<String> = emptyList(),
    val stadiumId: String = "stadium_lusail",
    val ballId: String = "ball_world_gold",
    val openLobby: Boolean = true,
    val status: String = "WAITING",
    val roundNumber: Long = 1L,
    val turnPhase: String = "SHOOTER_AIM",
    val currentShooterUid: String = "",
    val hostScore: Long = 0L,
    val guestScore: Long = 0L,
    val hostKicks: Long = 0L,
    val guestKicks: Long = 0L,
    val lastShotTargetX: Double = 0.0,
    val lastShotTargetY: Double = 0.7,
    val lastShotCurve: Double = 0.0,
    val lastShotPower: Double = 0.85,
    val lastKeeperDiveX: Double = 0.0,
    val lastKeeperDiveY: Double = 0.7,
    val lastOutcome: String = "NONE",
    val winnerUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
