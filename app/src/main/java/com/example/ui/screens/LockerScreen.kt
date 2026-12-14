package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.GameCatalog
import com.example.data.model.UserProfile
import com.example.ui.components.AvatarPreviewCanvas
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ChampionsBlue
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.PitchCard
import com.example.ui.theme.PitchElevated
import com.example.ui.theme.StadiumNight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LockerTabContent(
    profile: UserProfile,
    onSaveCustomization: (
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
    ) -> Unit,
    onUnlockOrEquip: (itemId: String, cost: Int, category: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var displayName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var countryCode by remember(profile.countryCode) { mutableStateOf(profile.countryCode) }
    var playerId by remember(profile.favoritePlayerId) { mutableStateOf(profile.favoritePlayerId) }
    var skinTone by remember(profile.avatarSkinTone) { mutableStateOf(profile.avatarSkinTone) }
    var hairStyle by remember(profile.avatarHairStyle) { mutableStateOf(profile.avatarHairStyle) }
    var hairColor by remember(profile.avatarHairColor) { mutableStateOf(profile.avatarHairColor) }
    var jerseyNumber by remember(profile.jerseyNumber) { mutableIntStateOf(profile.jerseyNumber.toInt()) }

    val kit = GameCatalog.kitById(profile.selectedKitId)
    val boot = GameCatalog.bootById(profile.selectedBootId)
    val ball = GameCatalog.ballById(profile.selectedBallId)
    val stadium = GameCatalog.stadiumById(profile.selectedStadiumId)
    val skin = GameCatalog.skinById(skinTone)
    val hair = GameCatalog.hairColorById(hairColor)

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Live 3D Locker Preview Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .height(190.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(MaterialTheme.shapes.large)
                .border(1.dp, ElectricLime.copy(alpha = 0.45f), MaterialTheme.shapes.large)
        ) {
            AvatarPreviewCanvas(
                kit = kit,
                boot = boot,
                ball = ball,
                stadium = stadium,
                skinColor = skin.color,
                hairColor = hair.color,
                hairStyle = hairStyle,
                jerseyNumber = jerseyNumber
            )

            // Info Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
            ) {
                val nation = GameCatalog.nationByCode(countryCode)
                val star = GameCatalog.playerById(playerId)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StadiumNight.copy(alpha = 0.78f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(
                            text = "${nation.flagEmoji} ${nation.name}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricLime
                        )
                        Text(
                            text = "${star.name} • #$jerseyNumber",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = StadiumNight.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .border(1.dp, ChampionshipGold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = "🪙 ${profile.coins} COINS",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampionshipGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        val tabs = listOf("Nations & Stars", "Avatar", "Kits & Boots", "Balls & Arenas")
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = PitchCard,
            contentColor = ElectricLime,
            modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedSubTab == idx,
                    onClick = { selectedSubTab = idx },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("locker_tab_$idx")
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedSubTab) {
                0 -> {
                    item {
                        Text("SELECT COUNTRY", style = MaterialTheme.typography.labelMedium, color = ElectricLime)
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(GameCatalog.nations) { nation ->
                                val selected = nation.code == countryCode
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        countryCode = nation.code
                                        val stars = GameCatalog.playersForNation(nation.code)
                                        if (stars.isNotEmpty()) {
                                            val first = stars.first()
                                            playerId = first.id
                                            jerseyNumber = first.defaultNumber
                                            skinTone = first.skinToneId
                                            hairStyle = first.hairStyleId
                                            hairColor = first.hairColorId
                                        }
                                    },
                                    label = { Text("${nation.flagEmoji} ${nation.name}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricLime,
                                        selectedLabelColor = StadiumNight
                                    ),
                                    modifier = Modifier.testTag("locker_nation_${nation.code}")
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "REAL FOOTBALL STARS (${GameCatalog.nationByCode(countryCode).name.uppercase()})",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampionshipGold
                        )
                    }

                    items(GameCatalog.playersForNation(countryCode)) { star ->
                        val isSelected = star.id == playerId
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) PitchElevated else PitchCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) ElectricLime else MaterialTheme.colorScheme.outline,
                                    shape = MaterialTheme.shapes.medium
                                )
                                .clip(MaterialTheme.shapes.medium)
                                .clickable {
                                    playerId = star.id
                                    jerseyNumber = star.defaultNumber
                                    skinTone = star.skinToneId
                                    hairStyle = star.hairStyleId
                                    hairColor = star.hairColorId
                                }
                                .testTag("locker_player_${star.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) ElectricLime else StadiumNight,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "#${star.defaultNumber}",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = if (isSelected) StadiumNight else Color.White
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(star.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                    Text(
                                        text = "${star.clubTag} • ${star.role.name}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "PWR ${star.powerRating}  CRV ${star.curveRating}  ACC ${star.accuracyRating}  REF ${star.reflexRating}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricLime
                                    )
                                }
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = "Selected", tint = ElectricLime)
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                onSaveCustomization(
                                    displayName, countryCode, playerId, skinTone,
                                    hairStyle, hairColor, jerseyNumber,
                                    profile.selectedKitId, profile.selectedBootId,
                                    profile.selectedBallId, profile.selectedStadiumId
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = StadiumNight),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_nation_star_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Save Country & Star Loadout", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                1 -> {
                    item {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { if (it.length <= 32) displayName = it },
                            label = { Text("Player Broadcast Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("avatar_name_input")
                        )
                    }

                    item {
                        Text("JERSEY NUMBER: #$jerseyNumber", style = MaterialTheme.typography.labelMedium, color = ElectricLime)
                        Slider(
                            value = jerseyNumber.toFloat(),
                            onValueChange = { jerseyNumber = it.toInt().coerceIn(1, 99) },
                            valueRange = 1f..99f,
                            colors = SliderDefaults.colors(thumbColor = ElectricLime, activeTrackColor = ElectricLime)
                        )
                    }

                    item {
                        Text("SKIN TONE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            GameCatalog.skinTones.forEach { preset ->
                                val selected = preset.id == skinTone
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(preset.color)
                                        .border(if (selected) 3.dp else 1.dp, if (selected) ElectricLime else Color.White.copy(alpha = 0.3f), CircleShape)
                                        .clickable { skinTone = preset.id }
                                )
                            }
                        }
                    }

                    item {
                        Text("HAIRSTYLE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GameCatalog.hairStyles.forEach { style ->
                                FilterChip(
                                    selected = style.id == hairStyle,
                                    onClick = { hairStyle = style.id },
                                    label = { Text(style.label) }
                                )
                            }
                        }
                    }

                    item {
                        Text("HAIR COLOR", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            GameCatalog.hairColors.forEach { hc ->
                                val selected = hc.id == hairColor
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(hc.color)
                                        .border(if (selected) 3.dp else 1.dp, if (selected) ElectricLime else Color.White.copy(alpha = 0.3f), CircleShape)
                                        .clickable { hairColor = hc.id }
                                )
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                onSaveCustomization(
                                    displayName, countryCode, playerId, skinTone,
                                    hairStyle, hairColor, jerseyNumber,
                                    profile.selectedKitId, profile.selectedBootId,
                                    profile.selectedBallId, profile.selectedStadiumId
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = StadiumNight),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_avatar_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Save Avatar Profile", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                2 -> {
                    item {
                        Text("JERSEYS & KITS", style = MaterialTheme.typography.labelMedium, color = ElectricLime)
                    }
                    items(GameCatalog.kits) { item ->
                        val unlocked = item.id in profile.unlockedItems || item.unlockCost == 0
                        val equipped = item.id == profile.selectedKitId
                        GearRowCard(
                            title = item.name,
                            subtitle = item.subtitle,
                            swatchPrimary = item.primaryColor,
                            swatchSecondary = item.secondaryColor,
                            unlocked = unlocked,
                            equipped = equipped,
                            cost = item.unlockCost,
                            onAction = { onUnlockOrEquip(item.id, item.unlockCost, "KIT") },
                            tag = "kit_${item.id}"
                        )
                    }
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text("FOOTBALL BOOTS", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                    }
                    items(GameCatalog.boots) { item ->
                        val unlocked = item.id in profile.unlockedItems || item.unlockCost == 0
                        val equipped = item.id == profile.selectedBootId
                        GearRowCard(
                            title = item.name,
                            subtitle = "${item.brandTag} • +${item.powerBonus} PWR / +${item.curveBonus} CRV",
                            swatchPrimary = item.primaryColor,
                            swatchSecondary = item.soleColor,
                            unlocked = unlocked,
                            equipped = equipped,
                            cost = item.unlockCost,
                            onAction = { onUnlockOrEquip(item.id, item.unlockCost, "BOOT") },
                            tag = "boot_${item.id}"
                        )
                    }
                }

                3 -> {
                    item {
                        Text("CUSTOM MATCH BALLS", style = MaterialTheme.typography.labelMedium, color = ElectricLime)
                    }
                    items(GameCatalog.balls) { item ->
                        val unlocked = item.id in profile.unlockedItems || item.unlockCost == 0
                        val equipped = item.id == profile.selectedBallId
                        GearRowCard(
                            title = item.name,
                            subtitle = item.subtitle,
                            swatchPrimary = item.baseColor,
                            swatchSecondary = item.trailColor,
                            unlocked = unlocked,
                            equipped = equipped,
                            cost = item.unlockCost,
                            onAction = { onUnlockOrEquip(item.id, item.unlockCost, "BALL") },
                            tag = "ball_${item.id}"
                        )
                    }
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text("STADIUMS", style = MaterialTheme.typography.labelMedium, color = ChampionsBlue)
                    }
                    items(GameCatalog.stadiums) { item ->
                        val unlocked = item.id in profile.unlockedItems || item.unlockCost == 0
                        val equipped = item.id == profile.selectedStadiumId
                        GearRowCard(
                            title = item.name,
                            subtitle = "${item.city} • Cap ${item.capacity}",
                            swatchPrimary = item.turfLight,
                            swatchSecondary = item.floodlightColor,
                            unlocked = unlocked,
                            equipped = equipped,
                            cost = item.unlockCost,
                            onAction = { onUnlockOrEquip(item.id, item.unlockCost, "STADIUM") },
                            tag = "stadium_${item.id}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GearRowCard(
    title: String,
    subtitle: String,
    swatchPrimary: Color,
    swatchSecondary: Color,
    unlocked: Boolean,
    equipped: Boolean,
    cost: Int,
    onAction: () -> Unit,
    tag: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (equipped) PitchElevated else PitchCard),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (equipped) ElectricLime else MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(swatchPrimary)
                    .border(3.dp, swatchSecondary, CircleShape)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        equipped -> ElectricLime
                        unlocked -> PitchElevated
                        else -> ChampionshipGold
                    },
                    contentColor = if (equipped || !unlocked) StadiumNight else Color.White
                ),
                modifier = Modifier.height(48.dp).testTag(tag)
            ) {
                if (equipped) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Equipped")
                } else if (unlocked) {
                    Text("Equip")
                } else {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("$cost 🪙")
                }
            }
        }
    }
}
