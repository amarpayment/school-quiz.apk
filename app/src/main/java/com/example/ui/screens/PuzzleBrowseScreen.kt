package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.AppHeader
import com.example.ui.components.StatsRibbon
import com.example.ui.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuzzleBrowseScreen(
    viewModel: GameViewModel,
    onNavigateToPlay: (mode: GameMode, category: PuzzleCategory?, subject: Subject?) -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val isBangla = userProfile?.language != AppLanguage.ENGLISH
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Categories, 1: Subjects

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

            Spacer(modifier = Modifier.height(8.dp))

            // Tab Switcher
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(if (isBangla) "🧩 পাজল ক্যাটাগরি" else "🧩 Categories", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(if (isBangla) "📚 বিষয়ভিত্তিক" else "📚 By Subject", fontWeight = FontWeight.Bold) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTab == 0) {
                // Categories Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(PuzzleCategory.entries) { cat ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    viewModel.startGame(mode = GameMode.PRACTICE, category = cat)
                                    onNavigateToPlay(GameMode.PRACTICE, cat, null)
                                }
                                .testTag("cat_${cat.id}"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = cat.icon, fontSize = 32.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isBangla) cat.titleBn else cat.titleEn,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isBangla) "পাজল খেলো" else "Play Puzzles",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            } else {
                // Subjects Grid
                val currentGrade = userProfile?.grade ?: 3
                val subjects = Subject.entries.filter { sub ->
                    if (currentGrade <= 5) {
                        sub in listOf(Subject.BANGLA, Subject.ENGLISH, Subject.MATH, Subject.SCIENCE, Subject.GENERAL_KNOWLEDGE, Subject.ENVIRONMENT, Subject.LOGIC_BRAIN)
                    } else if (currentGrade <= 8) {
                        sub in listOf(Subject.BANGLA, Subject.ENGLISH, Subject.MATH, Subject.SCIENCE, Subject.ICT, Subject.GENERAL_KNOWLEDGE, Subject.GEOGRAPHY, Subject.HISTORY, Subject.LOGIC_BRAIN)
                    } else {
                        // Class 9-10
                        when (userProfile?.group) {
                            StudentGroup.SCIENCE -> sub in listOf(Subject.PHYSICS, Subject.CHEMISTRY, Subject.BIOLOGY, Subject.HIGHER_MATH, Subject.MATH, Subject.ICT, Subject.BANGLA, Subject.ENGLISH)
                            StudentGroup.COMMERCE -> sub in listOf(Subject.ACCOUNTING, Subject.FINANCE, Subject.BUSINESS, Subject.ECONOMICS, Subject.ICT, Subject.BANGLA, Subject.ENGLISH)
                            StudentGroup.ARTS -> sub in listOf(Subject.HISTORY, Subject.GEOGRAPHY, Subject.CIVICS, Subject.ECONOMICS, Subject.ICT, Subject.BANGLA, Subject.ENGLISH)
                            else -> true
                        }
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(subjects) { sub ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    viewModel.startGame(mode = GameMode.PRACTICE, subject = sub)
                                    onNavigateToPlay(GameMode.PRACTICE, null, sub)
                                }
                                .testTag("subject_${sub.id}"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = sub.icon, fontSize = 32.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isBangla) sub.nameBn else sub.nameEn,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isBangla) "অনুশীলন করো" else "Practice",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
