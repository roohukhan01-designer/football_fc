package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SwipeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.GameCatalog
import com.example.data.model.TournamentType
import com.example.data.model.UserProfile
import com.example.engine.KickOutcome
import com.example.engine.ShotInput
import com.example.ui.components.CameraViewMode
import com.example.ui.components.Penalty3DCanvas
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ChampionsBlue
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.PitchCard
import com.example.ui.theme.StadiumNight
import com.example.ui.viewmodel.ActiveMatchState
import com.example.ui.viewmodel.MatchMode

@Composable
fun MatchGameplayScreen(
    profile: UserProfile,
    match: ActiveMatchState,
    onSwipeShot: (ShotInput) -> Unit,
    onSwipeKeeperDive: (Float, Float) -> Unit,
    onAdvanceTournamentStage: (TournamentType, Int) -> Unit,
    onExitMatch: () -> Unit
) {
    val context = LocalContext.current

    BackHandler {
        onExitMatch()
    }

    // Trigger subtle haptic feedback on goal, save, or post clang
    LaunchedEffect(match.lastOutcome, match.isAnimating) {
        if (match.isAnimating && match.lastOutcome != KickOutcome.NONE) {
            triggerHaptic(context, heavy = match.lastOutcome == KickOutcome.GOAL || match.lastOutcome == KickOutcome.POST_MISS)
        }
    }

    val userNation = GameCatalog.nationByCode(profile.countryCode)
    val userKit = GameCatalog.kitById(profile.selectedKitId)
    val userBoot = GameCatalog.bootById(profile.selectedBootId)
    val stadium = GameCatalog.stadiumById(match.stadiumId)
    val ball = GameCatalog.ballById(match.ballId)
    val oppKit = GameCatalog.kitById(match.opponentNation.defaultKitId)
    val skin = GameCatalog.skinById(profile.avatarSkinTone)
    val hair = GameCatalog.hairColorById(profile.avatarHairColor)

    val strikerKit = if (match.isUserShooting) userKit else oppKit
    val keeperKit = if (match.isUserShooting) oppKit else userKit
    val cameraMode = if (match.isUserShooting) CameraViewMode.SHOOTER_BEHIND_BALL else CameraViewMode.KEEPER_BEHIND_LINE

    val canInput = when (match.mode) {
        MatchMode.MULTIPLAYER -> {
            !match.isAnimating && !match.isMatchFinished &&
                ((match.isUserShooting && match.bannerMessage.contains("YOUR KICK")) ||
                    (!match.isUserShooting && match.bannerMessage.contains("SWIPE TO DIVE")))
        }
        else -> !match.isAnimating && !match.isMatchFinished
    }

    Box(modifier = Modifier.fillMaxSize().background(StadiumNight)) {
        // 3D Interactive Pitch Canvas
        Penalty3DCanvas(
            stadium = stadium,
            ball = ball,
            strikerKit = strikerKit,
            strikerBoot = userBoot,
            strikerSkinColor = skin.color,
            strikerHairColor = hair.color,
            strikerHairStyle = profile.avatarHairStyle,
            keeperKit = keeperKit,
            currentFrame = match.currentFrame,
            trailPoints = match.trailPoints,
            cameraMode = cameraMode,
            inputEnabled = canInput,
            showDiveHintTarget = match.pendingAiShot,
            onSwipeShot = onSwipeShot,
            onSwipeKeeperDive = onSwipeKeeperDive
        )

        // Top Broadcast Scoreboard HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onExitMatch,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(StadiumNight.copy(alpha = 0.78f))
                        .testTag("exit_match_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Exit match",
                        tint = Color.White
                    )
                }

                // Scoreboard Bug
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StadiumNight.copy(alpha = 0.88f),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val headerText = when {
                            match.mode == MatchMode.PHYSICS_LAB -> "FREE KICK PHYSICS LAB"
                            match.tournamentType != null -> "${match.tournamentType.title.uppercase()} • ${match.tournamentType.stages.getOrElse(match.tournamentStageIndex) { "" }.uppercase()}"
                            match.mode == MatchMode.MULTIPLAYER -> "ONLINE PVP • ROUND ${match.roundNumber}"
                            else -> "PENALTY SHOOTOUT • R${match.roundNumber}"
                        }
                        Text(headerText, style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                        Spacer(Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // User Team
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text(userNation.flagEmoji, style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.width(6.dp))
                                Column {
                                    Text(userNation.code, style = MaterialTheme.typography.labelLarge, color = ElectricLime)
                                    if (match.mode != MatchMode.PHYSICS_LAB) {
                                        KickDotsRow(match.userKicks, match.maxRounds.coerceAtMost(5))
                                    }
                                }
                            }

                            // Score
                            Text(
                                text = if (match.mode == MatchMode.PHYSICS_LAB) "${match.userScore} G"
                                else "${match.userScore}  -  ${match.opponentScore}",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )

                            // Opponent Team
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(match.opponentNation.code, style = MaterialTheme.typography.labelLarge, color = Color.White)
                                    if (match.mode != MatchMode.PHYSICS_LAB) {
                                        KickDotsRow(match.opponentKicks, match.maxRounds.coerceAtMost(5))
                                    }
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(match.opponentNation.flagEmoji, style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }
            }

            // Shot Telemetry Pill (Speed & Magnus Spin)
            if (match.lastSpeedKmh > 0) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = StadiumNight.copy(alpha = 0.80f),
                    modifier = Modifier.border(1.dp, ChampionsBlue.copy(alpha = 0.55f), RoundedCornerShape(50))
                ) {
                    Text(
                        text = "⚡ ${match.lastSpeedKmh} KM/H   •   🌀 ${match.lastSpinRpm} RPM",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Bottom Interactive Turn Prompt Pill
        if (!match.isMatchFinished) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StadiumNight.copy(alpha = 0.86f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
                    .border(
                        1.dp,
                        if (match.isUserShooting) ElectricLime.copy(alpha = 0.65f) else ChampionshipGold.copy(alpha = 0.65f),
                        RoundedCornerShape(18.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (canInput) Icons.Default.SwipeUp else Icons.Default.SportsSoccer,
                        contentDescription = null,
                        tint = if (match.isUserShooting) ElectricLime else ChampionshipGold
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = match.bannerMessage,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }

        // Post-Match / Tournament Summary Overlay
        AnimatedVisibility(
            visible = match.isMatchFinished,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = PitchCard.copy(alpha = 0.96f)),
                modifier = Modifier
                    .padding(24.dp)
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .border(
                        2.dp,
                        if (match.didUserWin) ElectricLime else PenaltyCrimson,
                        MaterialTheme.shapes.large
                    )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = if (match.trophyEarned) ChampionshipGold else if (match.didUserWin) ElectricLime else PenaltyCrimson,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = match.bannerMessage,
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${userNation.flagEmoji} ${match.userScore}  -  ${match.opponentScore} ${match.opponentNation.flagEmoji}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ElectricLime
                    )
                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("+${match.coinsEarned} 🪙", style = MaterialTheme.typography.titleLarge, color = ChampionshipGold)
                            Text("Coins", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val sign = if (match.ratingDelta >= 0) "+" else ""
                            Text(
                                text = "$sign${match.ratingDelta} OVR",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (match.ratingDelta >= 0) ElectricLime else PenaltyCrimson
                            )
                            Text("Rank Points", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    val tType = match.tournamentType
                    if (match.didUserWin && tType != null && match.tournamentStageIndex < tType.stages.lastIndex) {
                        val nextStage = match.tournamentStageIndex + 1
                        Button(
                            onClick = { onAdvanceTournamentStage(tType, nextStage) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = StadiumNight),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("next_tournament_stage_button")
                        ) {
                            Text("Advance to ${tType.stages[nextStage]}", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    OutlinedButton(
                        onClick = onExitMatch,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("return_to_hub_button")
                    ) {
                        Text("Return to Stadium Hub", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun KickDotsRow(kicks: List<Boolean?>, totalSlots: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (i in 0 until totalSlots) {
            val result = kicks.getOrNull(i)
            val dotColor = when (result) {
                true -> ElectricLime
                false -> PenaltyCrimson
                null -> Color.White.copy(alpha = 0.25f)
            }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

private fun triggerHaptic(context: Context, heavy: Boolean) {
    try {
        val ms = if (heavy) 65L else 30L
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v?.vibrate(ms)
            }
        }
    } catch (_: Exception) {
    }
}
