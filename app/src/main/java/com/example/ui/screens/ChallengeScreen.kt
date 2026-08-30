package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.gemini.SearchGroundedQuizItem
import com.example.data.model.*
import com.example.ui.components.AppHeader
import com.example.ui.components.StatsRibbon
import com.example.ui.viewmodel.GameViewModel

@Composable
fun ChallengeScreen(
    viewModel: GameViewModel,
    onNavigateToPlay: (mode: GameMode, category: PuzzleCategory?, subject: Subject?) -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val dailyChallenge by viewModel.dailyChallenge.collectAsState()
    val liveSearchQuizzes by viewModel.liveSearchQuizzes.collectAsState()
    val isGeneratingQuiz by viewModel.isGeneratingQuiz.collectAsState()
    val cloudLeaderboard by viewModel.cloudLeaderboard.collectAsState()
    val isBangla = userProfile?.language != AppLanguage.ENGLISH

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabTitles = if (isBangla) {
        listOf("গেম মোড", "গুগল সার্চ লাইভ", "লিডারবোর্ড")
    } else {
        listOf("Game Modes", "Google Search Live", "Leaderboard")
    }
    val tabIcons = listOf(Icons.Default.SportsEsports, Icons.Default.Public, Icons.Default.EmojiEvents)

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

            // Segmented Tabs
            TabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(14.dp)),
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        icon = {
                            Icon(
                                imageVector = tabIcons[index],
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("tab_challenge_$index")
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> GameModesTab(
                    isBangla = isBangla,
                    dailySolved = dailyChallenge?.solvedCount ?: 0,
                    onNavigateToPlay = onNavigateToPlay,
                    viewModel = viewModel
                )
                1 -> GoogleSearchLiveQuizzesTab(
                    isBangla = isBangla,
                    quizzes = liveSearchQuizzes,
                    isLoading = isGeneratingQuiz,
                    onRefreshTopic = { topic -> viewModel.generateSearchGroundedDailyQuiz(topic) },
                    onPlayQuiz = { quiz ->
                        viewModel.startSearchGroundedQuizPlay(quiz)
                        onNavigateToPlay(GameMode.CHALLENGE, null, null)
                    },
                    onPlayAll = {
                        viewModel.startAllSearchGroundedQuizzesPlay()
                        onNavigateToPlay(GameMode.CHALLENGE, null, null)
                    }
                )
                2 -> CloudLeaderboardTab(
                    isBangla = isBangla,
                    leaderboard = if (cloudLeaderboard.isNotEmpty()) cloudLeaderboard else viewModel.getLeaderboardEntries(),
                    onSync = { viewModel.syncWithFirestore() }
                )
            }
        }
    }
}

@Composable
private fun GameModesTab(
    isBangla: Boolean,
    dailySolved: Int,
    onNavigateToPlay: (mode: GameMode, category: PuzzleCategory?, subject: Subject?) -> Unit,
    viewModel: GameViewModel
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 20.dp, top = 8.dp)
    ) {
        // 1. Daily Challenge
        item {
            ChallengeBannerItem(
                icon = "🎯",
                title = if (isBangla) "আজকের চ্যালেঞ্জ (Daily Challenge)" else "Daily Challenge",
                desc = if (isBangla) "আজ ১০টি পাজল সফলভাবে সমাধান করে +১০০ XP ও কয়েন বোনাস পাও!" else "Solve 10 puzzles today to claim +100 XP & coin bonus!",
                progressText = "$dailySolved / 10 ${if (isBangla) "টি সম্পন্ন" else "completed"}",
                progressRatio = (dailySolved.toFloat() / 10f).coerceIn(0f, 1f),
                badgeText = "+100 XP",
                badgeColor = Color(0xFFF59E0B),
                gradientColors = listOf(Color(0xFF0F172A), Color(0xFF1E293B)),
                testTag = "challenge_daily",
                onPlay = {
                    viewModel.startGame(mode = GameMode.DAILY_CHALLENGE)
                    onNavigateToPlay(GameMode.DAILY_CHALLENGE, null, null)
                }
            )
        }

        // 2. Class Mini Exam (20 questions)
        item {
            ChallengeBannerItem(
                icon = "📝",
                title = if (isBangla) "শ্রেণিভিত্তিক মিনি এক্সাম (Class Mini Exam)" else "Class Mini Exam (20 Qs)",
                desc = if (isBangla) "তোমার শ্রেণির সব বিষয়ের ২০টি প্রশ্নে পরীক্ষা দাও এবং পূর্ণাঙ্গ রিপোর্ট কার্ড পাও।" else "Take a 20-question test across all subjects and get your full report card.",
                progressText = if (isBangla) "২০টি প্রশ্ন • গ্রেড ও দুর্বল বিষয় বিশ্লেষণ" else "20 Questions • Grade & Weakness Analysis",
                progressRatio = 1f,
                badgeText = "GRADE & REPORT",
                badgeColor = Color(0xFF10B981),
                gradientColors = listOf(Color(0xFF1B5E20), Color(0xFF2E7D32)),
                testTag = "challenge_exam",
                onPlay = {
                    viewModel.startGame(mode = GameMode.EXAM)
                    onNavigateToPlay(GameMode.EXAM, null, null)
                }
            )
        }

        // 3. Quick 60s Quiz
        item {
            ChallengeBannerItem(
                icon = "⚡",
                title = if (isBangla) "কুইক কুইজ (৬০ সেকেন্ড স্পিড টেস্ট)" else "Quick Quiz (60s Speed Test)",
                desc = if (isBangla) "সময় সীমিত! ৬০ সেকেন্ডে যতগুলো পারো সঠিক উত্তর দিয়ে সর্বোচ্চ স্কোর বানাও!" else "Time is ticking! Answer as many questions as you can in 60 seconds!",
                progressText = if (isBangla) "৬০ সেকেন্ড চ্যালেঞ্জ" else "60 Seconds Challenge",
                progressRatio = 1f,
                badgeText = "SPEED TEST",
                badgeColor = Color(0xFFFF9800),
                gradientColors = listOf(Color(0xFFE65100), Color(0xFFF57C00)),
                testTag = "challenge_quick_quiz",
                onPlay = {
                    viewModel.startGame(mode = GameMode.QUICK_QUIZ)
                    onNavigateToPlay(GameMode.QUICK_QUIZ, null, null)
                }
            )
        }

        // 4. Survival Mode
        item {
            ChallengeBannerItem(
                icon = "🔥",
                title = if (isBangla) "সারভাইভাল মোড (Survival Mode)" else "Survival Mode (1-Life)",
                desc = if (isBangla) "একটি মাত্র ভুল উত্তর দিলেই গেম ওভার! দেখি তুমি কতদূর যেতে পারো!" else "One single mistake and game is over! How far can you survive?",
                progressText = if (isBangla) "১টি জীবন • আনলিমিটেড পাজল" else "1 Life • Unlimited Puzzles",
                progressRatio = 1f,
                badgeText = "HARDCORE",
                badgeColor = Color(0xFFE53935),
                gradientColors = listOf(Color(0xFFB71C1C), Color(0xFFD32F2F)),
                testTag = "challenge_survival",
                onPlay = {
                    viewModel.startGame(mode = GameMode.SURVIVAL)
                    onNavigateToPlay(GameMode.SURVIVAL, null, null)
                }
            )
        }

        // 5. Endless Mode
        item {
            ChallengeBannerItem(
                icon = "♾️",
                title = if (isBangla) "আনলিমিটেড পাজল (Endless Puzzle)" else "Endless Puzzles",
                desc = if (isBangla) "কখনোই প্রশ্ন শেষ হবে না! রেন্ডম প্রশ্ন সমাধান করে XP বাড়াও।" else "Infinite questions generated dynamically to keep practicing!",
                progressText = if (isBangla) "অফুরন্ত জ্ঞান ও আনন্দ" else "Infinite practice",
                progressRatio = 1f,
                badgeText = "ENDLESS",
                badgeColor = Color(0xFF8E24AA),
                gradientColors = listOf(Color(0xFF4A148C), Color(0xFF6A1B9A)),
                testTag = "challenge_endless",
                onPlay = {
                    viewModel.startGame(mode = GameMode.ENDLESS)
                    onNavigateToPlay(GameMode.ENDLESS, null, null)
                }
            )
        }
    }
}

@Composable
private fun GoogleSearchLiveQuizzesTab(
    isBangla: Boolean,
    quizzes: List<SearchGroundedQuizItem>,
    isLoading: Boolean,
    onRefreshTopic: (String) -> Unit,
    onPlayQuiz: (SearchGroundedQuizItem) -> Unit,
    onPlayAll: () -> Unit
) {
    val searchTopics = listOf(
        "সৌরজগৎ ও মহাকাশ",
        "বিজ্ঞান ও নতুন প্রযুক্তি",
        "বাংলাদেশ ও মুক্তিযুদ্ধের ইতিহাস",
        "জলবায়ু ও পরিবেশ সুরক্ষা",
        "বিশ্বের প্রাণী ও মহাসাগর",
        "আন্তর্জাতিক সাধারণ জ্ঞান"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 20.dp, top = 8.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0D47A1))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isBangla) "গুগল সার্চ গ্রাউন্ডেড লাইভ পাজল" else "Google Search Live Grounded",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = if (isBangla) "Gemini 3.5 Flash • রিয়েল-টাইম তথ্য" else "Gemini 3.5 Flash • Real-time search data",
                                    color = Color(0xFF90CAF9),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isBangla) "গুগল সার্চ থেকে সরাসরি যাচাইকৃত তথ্যের ওপর ভিত্তি করে তৈরি পাজল।" else "Puzzles generated with real-time web facts grounded through Google Search.",
                        color = Color(0xFFE3F2FD),
                        fontSize = 12.sp
                    )

                    if (quizzes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onPlayAll,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                            modifier = Modifier.fillMaxWidth().testTag("btn_play_all_live_search")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.Black)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBangla) "সবগুলো লাইভ পাজল একসাথে খেলো (${quizzes.size} টি)" else "Play All Search Puzzles (${quizzes.size} Qs)",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Topic chips row
        item {
            Column {
                Text(
                    text = if (isBangla) "🔍 বিষয় পরিবর্তন করো:" else "🔍 Change Search Topic:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(searchTopics) { topic ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onRefreshTopic(topic) }
                        ) {
                            Text(
                                text = topic,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }

        if (isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isBangla) "গুগল সার্চ ও জেমিনাই ৩.৫ ফ্ল্যাশ দিয়ে নতুন প্রশ্ন তৈরি হচ্ছে..." else "Searching Google & Generating Puzzles...",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            itemsIndexed(quizzes) { index, quiz ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF1E88E5).copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "${if (isBangla) "পাজল" else "Quiz"} ${index + 1}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E88E5),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }

                            if (!quiz.sourceTitle.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF4CAF50).copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "🔍 ${quiz.sourceTitle}",
                                        fontSize = 10.sp,
                                        color = Color(0xFF2E7D32),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (isBangla) quiz.questionBn else quiz.questionEn,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { onPlayQuiz(quiz) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("btn_play_live_search_$index"),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            Text(text = if (isBangla) "▶️ সমাধান করো" else "▶️ Solve Now", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CloudLeaderboardTab(
    isBangla: Boolean,
    leaderboard: List<com.example.ui.viewmodel.LeaderboardEntry>,
    onSync: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 20.dp, top = 8.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B5E20))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🔥", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isBangla) "ফায়ারবেস ক্লাউড লিডারবোর্ড" else "Firebase Cloud Leaderboard",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = if (isBangla) "সারা দেশের শিক্ষার্থীদের সাথে লাইভ র‍্যাঙ্ক" else "Real-time leaderboard with Firestore",
                                color = Color(0xFFA5D6A7),
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(onClick = onSync) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sync", tint = Color.White)
                    }
                }
            }
        }

        items(leaderboard) { entry ->
            val isUser = entry.isCurrentUser
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isUser) 4.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                when (entry.rank) {
                                    1 -> Color(0xFFFFD700)
                                    2 -> Color(0xFFC0C0C0)
                                    3 -> Color(0xFFCD7F32)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${entry.rank}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (entry.rank <= 3) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(text = entry.avatarEmoji, fontSize = 22.sp)

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.nickName + if (isUser) " (তুমি)" else "",
                            fontWeight = if (isUser) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }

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

@Composable
private fun ChallengeBannerItem(
    icon: String,
    title: String,
    desc: String,
    progressText: String,
    progressRatio: Float,
    badgeText: String,
    badgeColor: Color,
    gradientColors: List<Color>,
    testTag: String,
    onPlay: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlay() }
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(gradientColors))
                .padding(18.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = icon, fontSize = 24.sp)
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeColor
                    ) {
                        Text(
                            text = badgeText,
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = desc,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = progressText,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                if (progressRatio < 1f) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFF10B981),
                        trackColor = Color.White.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}
