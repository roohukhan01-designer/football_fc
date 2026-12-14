package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.repository.signOutUser
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.PitchCard
import com.example.ui.theme.PitchElevated
import com.example.ui.theme.StadiumNight
import com.example.ui.viewmodel.MatchMode
import com.example.ui.viewmodel.PenaltyViewModel
import com.example.ui.viewmodel.UiState

private data class HubTab(
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val hubTabs = listOf(
    HubTab(R.string.nav_home, Icons.Filled.SportsSoccer, Icons.Outlined.SportsSoccer, "tab_home"),
    HubTab(R.string.nav_tournaments, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "tab_tournaments"),
    HubTab(R.string.nav_multiplayer, Icons.Filled.Public, Icons.Outlined.Public, "tab_multiplayer"),
    HubTab(R.string.nav_locker, Icons.Filled.Checkroom, Icons.Outlined.Checkroom, "tab_locker"),
    HubTab(R.string.nav_leaderboard, Icons.Filled.Leaderboard, Icons.Outlined.Leaderboard, "tab_leaderboard")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainHubScreen(
    viewModel: PenaltyViewModel
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val publicLobbiesState by viewModel.publicLobbiesState.collectAsStateWithLifecycle()
    val myMatchesState by viewModel.myMatchesState.collectAsStateWithLifecycle()
    val activeMatch by viewModel.activeMatch.collectAsStateWithLifecycle()
    val statusToast by viewModel.statusToast.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(statusToast) {
        val msg = statusToast
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusToast()
        }
    }

    val currentMatch = activeMatch
    val loadedProfile = (profileState as? UiState.Success)?.data

    // Full-screen 3D Pitch Mode when a match is active
    if (currentMatch != null && loadedProfile != null) {
        MatchGameplayScreen(
            profile = loadedProfile,
            match = currentMatch,
            onSwipeShot = viewModel::onUserSwipeShot,
            onSwipeKeeperDive = viewModel::onUserSwipeKeeperDive,
            onAdvanceTournamentStage = viewModel::startTournamentMatch,
            onExitMatch = {
                if (currentMatch.mode == MatchMode.MULTIPLAYER) {
                    viewModel.forfeitActiveMultiplayer()
                } else {
                    viewModel.exitActiveMatch()
                }
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(StadiumNight)) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = StadiumNight,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = PitchCard,
                        titleContentColor = Color.White
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.SportsSoccer, contentDescription = null, tint = ElectricLime)
                            Spacer(Modifier.width(8.dp))
                            Text("PENALTY PRO", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        }
                    },
                    actions = {
                        if (loadedProfile != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = StadiumNight,
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .border(1.dp, ChampionshipGold.copy(alpha = 0.5f), RoundedCornerShape(50))
                            ) {
                                Text(
                                    text = "🪙 ${loadedProfile.coins}  •  🏆 ${loadedProfile.trophies}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampionshipGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { signOutUser(credentialManager, scope) },
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = stringResource(R.string.sign_out),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = PitchCard,
                        windowInsets = WindowInsets(0)
                    ) {
                        hubTabs.forEachIndexed { idx, tab ->
                            val selected = selectedTab == idx
                            val label = stringResource(tab.titleRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = StadiumNight,
                                    selectedTextColor = ElectricLime,
                                    indicatorColor = ElectricLime,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = PitchCard,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        hubTabs.forEachIndexed { idx, tab ->
                            val selected = selectedTab == idx
                            val label = stringResource(tab.titleRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = StadiumNight,
                                    selectedTextColor = ElectricLime,
                                    indicatorColor = ElectricLime,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val state = profileState) {
                        is UiState.Loading -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = ElectricLime)
                                Spacer(Modifier.height(12.dp))
                                Text("Entering Stadium...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        is UiState.Error -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(state.message, color = PenaltyCrimson, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                        is UiState.Success -> {
                            val profile = state.data
                            when (selectedTab) {
                                0 -> HomeTabContent(
                                    profile = profile,
                                    onStartMatch = viewModel::startQuickMatch,
                                    onOpenLocker = { selectedTab = 3 },
                                    onOpenTournaments = { selectedTab = 1 }
                                )
                                1 -> TournamentsTabContent(
                                    profile = profile,
                                    onStartTournament = viewModel::startTournamentMatch
                                )
                                2 -> MultiplayerTabContent(
                                    profile = profile,
                                    publicLobbiesState = publicLobbiesState,
                                    myMatchesState = myMatchesState,
                                    onCreateRoom = viewModel::createMultiplayerRoom,
                                    onJoinByCode = viewModel::joinMultiplayerRoom,
                                    onOpenRoom = viewModel::openMultiplayerRoom
                                )
                                3 -> LockerTabContent(
                                    profile = profile,
                                    onSaveCustomization = viewModel::saveCustomization,
                                    onUnlockOrEquip = viewModel::unlockOrEquip
                                )
                                4 -> LeaderboardTabContent(
                                    currentUid = profile.userId,
                                    leaderboardState = leaderboardState
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
