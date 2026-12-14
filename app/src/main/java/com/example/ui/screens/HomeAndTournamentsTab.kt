package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GameCatalog
import com.example.data.model.TournamentType
import com.example.data.model.UserProfile
import com.example.ui.components.AvatarPreviewCanvas
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ChampionsBlue
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.PitchCard
import com.example.ui.theme.PitchElevated
import com.example.ui.theme.StadiumNight
import com.example.ui.viewmodel.MatchMode

@Composable
fun HomeTabContent(
    profile: UserProfile,
    onStartMatch: (MatchMode, String?) -> Unit,
    onOpenLocker: () -> Unit,
    onOpenTournaments: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nation = GameCatalog.nationByCode(profile.countryCode)
    val star = GameCatalog.playerById(profile.favoritePlayerId)
    val kit = GameCatalog.kitById(profile.selectedKitId)
    val boot = GameCatalog.bootById(profile.selectedBootId)
    val ball = GameCatalog.ballById(profile.selectedBallId)
    val stadium = GameCatalog.stadiumById(profile.selectedStadiumId)
    val skin = GameCatalog.skinById(profile.avatarSkinTone)
    val hairColor = GameCatalog.hairColorById(profile.avatarHairColor)

    var selectedOpponentCode by remember {
        mutableStateOf(
            GameCatalog.nations.firstOrNull { !it.code.equals(profile.countryCode, ignoreCase = true) }?.code ?: "FR"
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Hero Stadium Banner + Quick Kick Off
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = PitchCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            ) {
                Box(modifier = Modifier.height(210.dp).fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_stadium_hero),
                        contentDescription = "Stadium hero backdrop",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        StadiumNight.copy(alpha = 0.94f),
                                        StadiumNight.copy(alpha = 0.65f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ElectricLime.copy(alpha = 0.16f),
                                modifier = Modifier.border(1.dp, ElectricLime.copy(alpha = 0.5f), RoundedCornerShape(50))
                            ) {
                                Text(
                                    text = "${stadium.name.uppercase()} • LIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricLime,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "STEP UP TO THE SPOT",
                                style = MaterialTheme.typography.displayMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Swipe to bend curlers with ${star.name} (#${profile.jerseyNumber})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onStartMatch(MatchMode.QUICK_SHOOTOUT, selectedOpponentCode) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricLime,
                                    contentColor = StadiumNight
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("quick_shootout_button")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Quick Shootout", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = { onStartMatch(MatchMode.PHYSICS_LAB, null) },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("physics_lab_button")
                            ) {
                                Icon(Icons.Default.Science, contentDescription = null, tint = ChampionshipGold)
                                Spacer(Modifier.width(6.dp))
                                Text("Physics Lab", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // 2. Active Player Loadout Preview Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = PitchCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 112.dp, height = 148.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .border(1.dp, ElectricLime.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
                    ) {
                        AvatarPreviewCanvas(
                            kit = kit,
                            boot = boot,
                            ball = ball,
                            stadium = stadium,
                            skinColor = skin.color,
                            hairColor = hairColor.color,
                            hairStyle = profile.avatarHairStyle,
                            jerseyNumber = profile.jerseyNumber.toInt()
                        )
                    }

                    Spacer(Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${nation.flagEmoji} ${profile.displayName}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Star: ${star.name} (${star.clubTag})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricLime
                        )
                        Spacer(Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatPill("PWR ${star.powerRating + boot.powerBonus}", ElectricLime)
                            StatPill("CRV ${star.curveRating + boot.curveBonus}", ChampionsBlue)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${kit.name} • ${boot.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onOpenLocker,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("customize_loadout_button")
                        ) {
                            Icon(Icons.Default.Stadium, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Customize Kit & Avatar")
                        }
                    }
                }
            }
        }

        // 3. Pick Opponent Country for Quick Match
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                Text(
                    text = "CHOOSE RIVAL NATION FOR QUICK MATCH",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(GameCatalog.nations) { opp ->
                        val selected = opp.code == selectedOpponentCode
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) PitchElevated else PitchCard,
                            modifier = Modifier
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) ElectricLime else MaterialTheme.colorScheme.outline,
                                    shape = MaterialTheme.shapes.medium
                                )
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { selectedOpponentCode = opp.code }
                                .testTag("rival_nation_${opp.code}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = opp.flagEmoji, style = MaterialTheme.typography.headlineMedium)
                                Text(
                                    text = opp.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) ElectricLime else Color.White
                                )
                                val gk = GameCatalog.goalkeeperForNation(opp.code)
                                Text(
                                    text = "GK: ${gk.name.substringAfterLast(' ')}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Career Summary + Tournament Teaser
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = PitchCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("CAREER RECORD", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Text(
                            text = "OVR ${profile.rating}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampionshipGold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CareerMetric("${profile.matchesWon}/${profile.matchesPlayed}", "Wins")
                        CareerMetric("${profile.totalGoals}", "Goals")
                        CareerMetric("${profile.totalSaves}", "Saves")
                        CareerMetric("${profile.trophies}", "Trophies")
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onOpenTournaments,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampionshipGold,
                            contentColor = StadiumNight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_tournaments_cta")
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Enter World Cup & Champions League", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun TournamentsTabContent(
    profile: UserProfile,
    onStartTournament: (TournamentType, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)) {
                Text(
                    text = "TOURNAMENT ARENAS",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                Text(
                    text = "Conquer knockout rounds to claim trophies and stadium coins.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(TournamentType.entries) { type ->
            val bestStage = when (type) {
                TournamentType.WORLD_CUP -> profile.worldCupBestStage.toInt()
                TournamentType.CHAMPIONS_LEAGUE -> profile.uclBestStage.toInt()
                else -> 0
            }
            val nextStage = bestStage.coerceAtMost(type.stages.lastIndex)
            val bannerRes = when (type) {
                TournamentType.WORLD_CUP, TournamentType.COPA_CONTINENTAL -> R.drawable.img_world_cup_banner
                TournamentType.CHAMPIONS_LEAGUE, TournamentType.SUDDEN_DEATH -> R.drawable.img_ucl_banner
            }
            val accent = when (type) {
                TournamentType.WORLD_CUP -> ChampionshipGold
                TournamentType.CHAMPIONS_LEAGUE -> ChampionsBlue
                TournamentType.COPA_CONTINENTAL -> ElectricLime
                TournamentType.SUDDEN_DEATH -> Color(0xFFFF4D6A)
            }

            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = PitchCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .border(1.dp, accent.copy(alpha = 0.5f), MaterialTheme.shapes.large)
            ) {
                Column {
                    Box(modifier = Modifier.height(136.dp).fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = bannerRes),
                            contentDescription = "${type.title} arena",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, StadiumNight.copy(alpha = 0.92f))
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(type.title.uppercase(), style = MaterialTheme.typography.headlineLarge, color = Color.White)
                                Text(type.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = accent.copy(alpha = 0.2f),
                                modifier = Modifier.border(1.dp, accent, RoundedCornerShape(10.dp))
                            ) {
                                Text(
                                    text = "+${type.rewardCoins}🪙",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        // Bracket stage progression chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            type.stages.forEachIndexed { idx, stageName ->
                                val cleared = idx < bestStage
                                val current = idx == nextStage
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = when {
                                        cleared -> ElectricLime.copy(alpha = 0.16f)
                                        current -> accent.copy(alpha = 0.22f)
                                        else -> StadiumNight
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            1.dp,
                                            if (current) accent else MaterialTheme.colorScheme.outline,
                                            RoundedCornerShape(8.dp)
                                        )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        if (cleared) {
                                            Icon(
                                                Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = ElectricLime,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                        }
                                        Text(
                                            text = stageName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (current || cleared) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onStartTournament(type, nextStage) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = if (accent == ChampionsBlue) Color.White else StadiumNight
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("play_tournament_${type.name}")
                            ) {
                                Icon(Icons.Default.Bolt, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Play ${type.stages[nextStage]}", style = MaterialTheme.typography.labelLarge)
                            }
                            if (bestStage > 0) {
                                OutlinedButton(
                                    onClick = { onStartTournament(type, 0) },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("restart_tournament_${type.name}")
                                ) {
                                    Text("Restart")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        modifier = Modifier.border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun CareerMetric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = ElectricLime)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
