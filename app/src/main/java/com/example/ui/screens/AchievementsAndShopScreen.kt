package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.AppHeader
import com.example.ui.components.StatsRibbon
import com.example.ui.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsAndShopScreen(
    viewModel: GameViewModel
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val achievements by viewModel.achievements.collectAsState()
    val isBangla = userProfile?.language != AppLanguage.ENGLISH
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Badges, 1: Leaderboard, 2: Coin Store

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AppHeader(
                profile = userProfile,
                onLanguageToggle = { viewModel.toggleLanguage() },
                onSoundToggle = { viewModel.toggleSound() }
            )

            StatsRibbon(profile = userProfile)

            Spacer(modifier = Modifier.height(6.dp))

            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(if (isBangla) "🏅 অর্জনসমূহ" else "🏅 Badges", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(if (isBangla) "🏆 লিডারবোর্ড" else "🏆 Rankings", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text(if (isBangla) "🪙 কয়েন শপ" else "🪙 Store", fontWeight = FontWeight.Bold) }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (selectedTab) {
                0 -> BadgesTabView(achievements = achievements, isBangla = isBangla)
                1 -> LeaderboardTabView(viewModel = viewModel, isBangla = isBangla)
                2 -> ShopTabView(viewModel = viewModel, userProfile = userProfile, isBangla = isBangla)
            }
        }
    }
}

@Composable
private fun BadgesTabView(achievements: List<AchievementItem>, isBangla: Boolean) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(achievements) { badge ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (badge.isUnlocked) Color(0xFFFFF8E1) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (badge.isUnlocked) 2.dp else 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(if (badge.isUnlocked) Color(0xFFFFD54F) else Color.LightGray.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (badge.isUnlocked) badge.iconEmoji else "🔒",
                            fontSize = 26.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isBangla) badge.titleBn else badge.titleEn,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (badge.isUnlocked) Color(0xFFE65100) else MaterialTheme.colorScheme.onSurface
                            )
                            if (badge.isUnlocked) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF4CAF50)
                                ) {
                                    Text(
                                        text = if (isBangla) "আনলকড!" else "UNLOCKED!",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = if (isBangla) badge.descBn else badge.descEn,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "+${badge.xpReward} XP • +${badge.coinReward} Coins",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF57F17)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardTabView(viewModel: GameViewModel, isBangla: Boolean) {
    val entries = viewModel.getLeaderboardEntries()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🛡️", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBangla) "নিরাপদ শিক্ষামূলক র‍্যাঙ্কিং: এখানে কোনো পাবলিক ব্যক্তিগত তথ্য বা চ্যাট নেই।" else "Kid-safe educational rankings: strictly positive learning.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        items(entries) { entry ->
            val rankBg = when (entry.rank) {
                1 -> Color(0xFFFFD700)
                2 -> Color(0xFFC0C0C0)
                3 -> Color(0xFFCD7F32)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        width = if (entry.isCurrentUser) 2.dp else 0.dp,
                        color = if (entry.isCurrentUser) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(16.dp)
                    ),
                color = if (entry.isCurrentUser) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(rankBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${entry.rank}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(text = entry.avatarEmoji, fontSize = 24.sp)

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = entry.nickName,
                        fontWeight = if (entry.isCurrentUser) FontWeight.ExtraBold else FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (entry.isCurrentUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFD54F).copy(alpha = 0.3f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "⭐ ", fontSize = 12.sp)
                            Text(
                                text = "${entry.xp} XP",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFFE65100)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopTabView(
    viewModel: GameViewModel,
    userProfile: UserProfile?,
    isBangla: Boolean
) {
    val coins = userProfile?.coins ?: 100
    val unlockedAvatars = userProfile?.unlockedAvatars ?: emptyList()
    val unlockedThemes = userProfile?.unlockedThemes ?: emptyList()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🪙", fontSize = 28.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isBangla) "তোমার কয়েন ব্যালেন্স" else "Your Coin Balance",
                                fontSize = 12.sp,
                                color = Color(0xFFE65100)
                            )
                            Text(
                                text = "$coins 🪙",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFF57F17)
                            )
                        }
                    }

                    // Refill Lives Button
                    Button(
                        onClick = { viewModel.refillLives() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) {
                        Text(text = if (isBangla) "❤️ ফুল লাইফ" else "❤️ Refill Lives", fontSize = 12.sp)
                    }
                }
            }
        }

        // Avatars Section
        item {
            Text(
                text = if (isBangla) "🧑‍🎓 আনলক করো নতুন অবতার" else "🧑‍🎓 Unlock New Avatars",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        items(AvatarList) { avatar ->
            val isUnlocked = unlockedAvatars.contains(avatar.id) || avatar.coinCost == 0
            val isCurrent = userProfile?.avatarId == avatar.id

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)),
                color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = avatar.emoji, fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBangla) avatar.nameBn else avatar.nameEn,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (avatar.coinCost == 0) (if (isBangla) "ফ্রি" else "Free") else "${avatar.coinCost} 🪙 Coins",
                            fontSize = 12.sp,
                            color = Color(0xFFF57F17),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (isCurrent) {
                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primary) {
                            Text(
                                text = if (isBangla) "ব্যবহৃত" else "Equipped",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    } else if (isUnlocked) {
                        OutlinedButton(
                            onClick = { viewModel.buyAvatarOrTheme(avatar.id, "avatar", 0) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = if (isBangla) "ব্যবহার করো" else "Equip", fontSize = 12.sp)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.buyAvatarOrTheme(avatar.id, "avatar", avatar.coinCost) },
                            enabled = coins >= avatar.coinCost,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = if (isBangla) "আনলক 🔓" else "Unlock 🔓", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Themes Section
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isBangla) "🎨 অ্যাপ থিমস" else "🎨 App Color Themes",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        items(AppThemes) { themeItem ->
            val isUnlocked = unlockedThemes.contains(themeItem.id) || themeItem.id == "rainbow"
            val isCurrent = userProfile?.themeId == themeItem.id

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)),
                color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(themeItem.primaryColor)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = themeItem.icon, fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBangla) themeItem.nameBn else themeItem.nameEn,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (themeItem.id == "rainbow") (if (isBangla) "ফ্রি" else "Free") else "100 🪙 Coins",
                            fontSize = 12.sp,
                            color = Color(0xFFF57F17),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (isCurrent) {
                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primary) {
                            Text(
                                text = if (isBangla) "ব্যবহৃত" else "Active",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    } else if (isUnlocked) {
                        OutlinedButton(
                            onClick = { viewModel.selectTheme(themeItem.id) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = if (isBangla) "প্রয়োগ করো" else "Apply", fontSize = 12.sp)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.buyAvatarOrTheme(themeItem.id, "theme", 100) },
                            enabled = coins >= 100,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = if (isBangla) "আনলক 🔓" else "Unlock 🔓", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}
