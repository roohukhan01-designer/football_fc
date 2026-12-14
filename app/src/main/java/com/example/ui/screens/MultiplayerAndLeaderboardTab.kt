package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.GameCatalog
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchRoom
import com.example.data.model.UserProfile
import com.example.ui.theme.BronzeMedal
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ChampionsBlue
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.PitchCard
import com.example.ui.theme.PitchElevated
import com.example.ui.theme.SilverMedal
import com.example.ui.theme.StadiumNight
import com.example.ui.viewmodel.UiState

@Composable
fun MultiplayerTabContent(
    profile: UserProfile,
    publicLobbiesState: UiState<List<MatchRoom>>,
    myMatchesState: UiState<List<MatchRoom>>,
    onCreateRoom: (openLobby: Boolean) -> Unit,
    onJoinByCode: (String) -> Unit,
    onOpenRoom: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var roomCodeInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = PitchCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .border(1.dp, ChampionsBlue.copy(alpha = 0.55f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Public, contentDescription = null, tint = ChampionsBlue)
                        Spacer(Modifier.width(8.dp))
                        Text("ONLINE PENALTY DUELS", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    }
                    Text(
                        text = "Challenge real players turn-by-turn. Take shots and dive live to climb the global leaderboard.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onCreateRoom(true) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = StadiumNight),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("host_public_room_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Public Match")
                        }
                        OutlinedButton(
                            onClick = { onCreateRoom(false) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("host_private_room_button")
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Private Code")
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = roomCodeInput,
                            onValueChange = { if (it.length <= 10) roomCodeInput = it.uppercase() },
                            label = { Text("Enter Room Code (e.g. KICK99)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("room_code_input")
                        )
                        Button(
                            onClick = { onJoinByCode(roomCodeInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = ChampionsBlue, contentColor = Color.White),
                            modifier = Modifier.height(54.dp).testTag("join_room_code_button")
                        ) {
                            Text("Join")
                        }
                    }
                }
            }
        }

        // My Active / Recent Rooms
        item {
            Text(
                text = "YOUR ACTIVE DUELS",
                style = MaterialTheme.typography.labelMedium,
                color = ElectricLime,
                modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)
            )
        }

        when (myMatchesState) {
            is UiState.Loading -> item {
                CircularProgressIndicator(color = ElectricLime, modifier = Modifier.size(28.dp))
            }
            is UiState.Error -> item {
                Text(myMatchesState.message, color = PenaltyCrimson, style = MaterialTheme.typography.bodyMedium)
            }
            is UiState.Success -> {
                val activeList = myMatchesState.data.filter { it.status != "FINISHED" }
                if (activeList.isEmpty()) {
                    item {
                        EmptyStateCard("No active duels yet. Host a public match or join a lobby below!")
                    }
                } else {
                    items(activeList) { room ->
                        MatchRoomCard(
                            room = room,
                            currentUid = profile.userId,
                            actionLabel = if (room.status == "WAITING") "Open Lobby" else "Resume Pitch",
                            onClick = { onOpenRoom(room.id) }
                        )
                    }
                }
            }
        }

        // Open Public Lobbies
        item {
            Text(
                text = "OPEN PUBLIC LOBBIES",
                style = MaterialTheme.typography.labelMedium,
                color = ChampionshipGold,
                modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)
            )
        }

        when (publicLobbiesState) {
            is UiState.Loading -> item {
                CircularProgressIndicator(color = ChampionshipGold, modifier = Modifier.size(28.dp))
            }
            is UiState.Error -> item {
                Text(publicLobbiesState.message, color = PenaltyCrimson, style = MaterialTheme.typography.bodyMedium)
            }
            is UiState.Success -> {
                val openLobbies = publicLobbiesState.data.filter { it.hostUid != profile.userId }
                if (openLobbies.isEmpty()) {
                    item {
                        EmptyStateCard("No open challengers waiting right now. Tap Public Match above to host one!")
                    }
                } else {
                    items(openLobbies) { room ->
                        MatchRoomCard(
                            room = room,
                            currentUid = profile.userId,
                            actionLabel = "Challenge",
                            onClick = { onJoinByCode(room.roomCode) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchRoomCard(
    room: MatchRoom,
    currentUid: String,
    actionLabel: String,
    onClick: () -> Unit
) {
    val hostNation = GameCatalog.nationByCode(room.hostCountry)
    val stadium = GameCatalog.stadiumById(room.stadiumId)

    Card(
        colors = CardDefaults.cardColors(containerColor = PitchCard),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = PitchElevated,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(hostNation.flagEmoji, style = MaterialTheme.typography.headlineMedium)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (room.guestName.isNotEmpty()) "${room.hostName} vs ${room.guestName}" else "${room.hostName}'s Room",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Code: ${room.roomCode} • ${stadium.name} • ${room.status}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = StadiumNight),
                modifier = Modifier.height(48.dp).testTag("room_action_${room.roomCode}")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun LeaderboardTabContent(
    currentUid: String,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)) {
                Text("GLOBAL LEADERBOARD", style = MaterialTheme.typography.displayMedium, color = Color.White)
                Text(
                    text = "Season 1 • Ranked by competitive OVR rating across tournaments & online duels.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when (leaderboardState) {
            is UiState.Loading -> item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ElectricLime)
                }
            }
            is UiState.Error -> item {
                EmptyStateCard(leaderboardState.message)
            }
            is UiState.Success -> {
                val entries = leaderboardState.data
                if (entries.isEmpty()) {
                    item {
                        EmptyStateCard("No ranked players yet. Complete a shootout to claim #1!")
                    }
                } else {
                    itemsIndexed(entries) { idx, entry ->
                        val rank = idx + 1
                        val isMe = entry.userId == currentUid
                        val nation = GameCatalog.nationByCode(entry.countryCode)
                        val kit = GameCatalog.kitById(entry.selectedKitId)
                        val star = GameCatalog.playerById(entry.favoritePlayerId)
                        val medalColor = when (rank) {
                            1 -> ChampionshipGold
                            2 -> SilverMedal
                            3 -> BronzeMedal
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMe) PitchElevated else PitchCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 720.dp)
                                .border(
                                    width = if (isMe) 2.dp else 1.dp,
                                    color = if (isMe) ElectricLime else MaterialTheme.colorScheme.outline,
                                    shape = MaterialTheme.shapes.medium
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#$rank",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = medalColor,
                                    modifier = Modifier.width(42.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(kit.primaryColor)
                                        .border(2.dp, kit.secondaryColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(nation.flagEmoji)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isMe) "${entry.displayName} (You)" else entry.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isMe) ElectricLime else Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${star.name} • ${entry.matchesWon}W • ${entry.totalGoals}G • ${entry.totalSaves}SV",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${entry.rating}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = medalColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (entry.trophies > 0) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text("${entry.trophies}", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                                        }
                                    }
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
private fun EmptyStateCard(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PitchCard),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.SportsSoccer, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(12.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
