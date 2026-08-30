package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.firebase.AuthState
import com.example.data.local.QuizHistoryEntity
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.viewmodel.GameViewModel

@Composable
fun HomeScreen(
    viewModel: GameViewModel,
    onNavigateToPlay: (mode: GameMode, category: PuzzleCategory?, subject: Subject?) -> Unit,
    onNavigateToCategory: () -> Unit,
    onNavigateToChallenges: () -> Unit,
    onNavigateToAchievements: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToTextbooks: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val userProfile by viewModel.userProfile.collectAsState()
    val dailyChallenge by viewModel.dailyChallenge.collectAsState()
    val authState by viewModel.authState.collectAsState()
    val cloudSyncStatus by viewModel.cloudSyncStatus.collectAsState()
    val liveSearchQuizzes by viewModel.liveSearchQuizzes.collectAsState()
    val isGeneratingQuiz by viewModel.isGeneratingQuiz.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSearchingLive by viewModel.isSearchingLive.collectAsState()
    val searchGroundedResult by viewModel.searchGroundedResult.collectAsState()
    val quizHistory by viewModel.quizHistory.collectAsState()
    val selectedHistoryItem by viewModel.selectedHistoryItem.collectAsState()

    var showSearchDialog by remember { mutableStateOf(false) }
    var showHistoryBottomSheet by remember { mutableStateOf(false) }
    val isBangla = userProfile?.language != AppLanguage.ENGLISH

    if (showSearchDialog) {
        GoogleSearchTutorDialog(
            isBangla = isBangla,
            searchQuery = searchQuery,
            onQueryChange = { viewModel.setSearchQuery(it) },
            onSearch = { viewModel.searchFactWithGoogle(it) },
            isSearching = isSearchingLive,
            searchResult = searchGroundedResult,
            onGenerateQuizForTopic = { topic ->
                viewModel.generateSearchGroundedDailyQuiz(topic)
                onNavigateToChallenges()
            },
            onDismiss = { showSearchDialog = false }
        )
    }

    if (showHistoryBottomSheet) {
        QuizHistoryBottomSheet(
            historyList = quizHistory,
            isBangla = isBangla,
            onSelectHistory = { item ->
                viewModel.selectHistoryForReview(item)
            },
            onClearHistory = { viewModel.clearQuizHistory() },
            onDismiss = { showHistoryBottomSheet = false }
        )
    }

    selectedHistoryItem?.let { historyItem ->
        QuizDetailedReviewDialog(
            history = historyItem,
            isBangla = isBangla,
            onDismiss = { viewModel.selectHistoryForReview(null) }
        )
    }

    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AppHeader(
                    profile = userProfile,
                    onAvatarClick = onNavigateToProfile,
                    onLanguageToggle = { viewModel.toggleLanguage() },
                    onSoundToggle = { viewModel.toggleSound() }
                )
            }

            // Google Auth & Cloud Sync Status Banner
            item {
                CloudSyncHeaderBanner(
                    authState = authState,
                    isBangla = isBangla,
                    onSignIn = { activity?.let { viewModel.signInWithGoogle(it) } },
                    onSync = { viewModel.syncWithFirestore() },
                    onProfile = onNavigateToProfile
                )
            }

            item {
                StatsRibbon(profile = userProfile)
            }

            item {
                LevelProgressCard(profile = userProfile)
            }

            // Google Search Grounding Live AI Banner
            item {
                GoogleSearchGroundedBanner(
                    isBangla = isBangla,
                    quizzesCount = liveSearchQuizzes.size,
                    isLoading = isGeneratingQuiz,
                    onOpenSearchExplorer = { showSearchDialog = true },
                    onPlaySearchQuizzes = {
                        if (liveSearchQuizzes.isNotEmpty()) {
                            viewModel.startAllSearchGroundedQuizzesPlay()
                            onNavigateToPlay(GameMode.CHALLENGE, null, null)
                        } else {
                            viewModel.generateSearchGroundedDailyQuiz("সৌরজগৎ ও বিজ্ঞান")
                            showSearchDialog = true
                        }
                    }
                )
            }

            // Class 1-10 Textbooks & Chapters Hub Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onNavigateToTextbooks() }
                        .testTag("card_textbooks_hub"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBangla) "📚 ক্লাস ১ থেকে ১০ এর পাঠ্যবই ও অধ্যায়" else "📚 Class 1-10 Textbooks & Chapters",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isBangla) "সকল বিষয়ের অধ্যায়, পৃষ্ঠাভিত্তিক পাঠ এবং কুইজ প্র্যাকটিস" else "All subjects, chapter details, page notes & quiz practice",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Daily Challenge Banner Card
            item {
                DailyChallengeBanner(
                    isBangla = isBangla,
                    solvedCount = dailyChallenge?.solvedCount ?: 0,
                    targetCount = dailyChallenge?.targetCount ?: 10,
                    onPlay = {
                        viewModel.startGame(mode = GameMode.DAILY_CHALLENGE)
                        onNavigateToPlay(GameMode.DAILY_CHALLENGE, null, null)
                    }
                )
            }

            // Previous Quiz & Exam History Quick Action Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { showHistoryBottomSheet = true }
                        .testTag("card_previous_quiz_history"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFE8EAF6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📋", fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isBangla) "বিগত কুইজ ও পরীক্ষার হিস্ট্রি (Previous Results)" else "Previous Quiz & Exam Results",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (quizHistory.isEmpty()) {
                                        if (isBangla) "তোমার পূর্বের সকল কুইজের রেজাল্ট ও উত্তরমালা দেখো" else "View all your past quiz scores & review answers"
                                    } else {
                                        val latest = quizHistory.first()
                                        if (isBangla) "সর্বশেষ: ${latest.modeNameBn} (${latest.correctCount}/${latest.totalQuestions} সঠিক)" else "Latest: ${latest.modeNameEn} (${latest.correctCount}/${latest.totalQuestions} correct)"
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = if (quizHistory.isEmpty()) (if (isBangla) "দেখো" else "View") else "${quizHistory.size} টি",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Quick Subject Practice Row
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = if (isBangla) "📚 বিষয়ভিত্তিক অনুশীলন (Practice)" else "📚 Subject Practice",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val availableSubjects = when {
                            (userProfile?.grade ?: 1) >= 9 -> listOf(Subject.MATH, Subject.PHYSICS, Subject.CHEMISTRY, Subject.BIOLOGY, Subject.ICT, Subject.BANGLA, Subject.ENGLISH)
                            (userProfile?.grade ?: 1) >= 6 -> listOf(Subject.MATH, Subject.SCIENCE, Subject.ICT, Subject.BANGLA, Subject.ENGLISH, Subject.GEOGRAPHY)
                            else -> listOf(Subject.MATH, Subject.SCIENCE, Subject.BANGLA, Subject.ENGLISH, Subject.ENVIRONMENT, Subject.LOGIC_BRAIN)
                        }

                        items(availableSubjects) { subject ->
                            SubjectQuickChip(
                                subject = subject,
                                isBangla = isBangla,
                                onClick = {
                                    viewModel.startGame(mode = GameMode.PRACTICE, subject = subject)
                                    onNavigateToPlay(GameMode.PRACTICE, null, subject)
                                }
                            )
                        }
                    }
                }
            }

            // Big Game Mode Cards Grid
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isBangla) "🎮 গেম মোড ও চ্যালেঞ্জ" else "🎮 Game Modes & Challenges",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // 1. Play Puzzle (Smart Adaptive)
                    BigActionGameCard(
                        title = if (isBangla) "🧩 Play Puzzle (স্মার্ট পাজল)" else "🧩 Play Puzzle (Smart Adaptive)",
                        desc = if (isBangla) "তোমার শ্রেণির সেরা পাজলগুলো সমাধান করো ও লেভেল আপ হও!" else "Solve smart puzzles for your class & level up!",
                        tag = if (isBangla) "মূল গেম" else "Main Game",
                        gradientColors = listOf(Color(0xFF673AB7), Color(0xFF512DA8)),
                        testTag = "card_play_puzzle",
                        onClick = {
                            viewModel.startGame(mode = GameMode.PRACTICE)
                            onNavigateToPlay(GameMode.PRACTICE, null, null)
                        }
                    )

                    // 2. Quick Quiz & Brain Challenge in a Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MediumGameCard(
                            modifier = Modifier.weight(1f),
                            icon = "⚡",
                            title = if (isBangla) "কুইক কুইজ" else "Quick Quiz",
                            subtitle = if (isBangla) "৬০ সেকেন্ড গতি পরীক্ষা" else "60s Speed Test",
                            bgColor = Color(0xFFFFF3E0),
                            iconBg = Color(0xFFFF9800),
                            testTag = "card_quick_quiz",
                            onClick = {
                                viewModel.startGame(mode = GameMode.QUICK_QUIZ)
                                onNavigateToPlay(GameMode.QUICK_QUIZ, null, null)
                            }
                        )

                        MediumGameCard(
                            modifier = Modifier.weight(1f),
                            icon = "🧠",
                            title = if (isBangla) "ব্রেন টেস্ট" else "Brain Test",
                            subtitle = if (isBangla) "যুক্তি ও মেমোরি গেম" else "Logic & Memory",
                            bgColor = Color(0xFFEDE7F6),
                            iconBg = Color(0xFF7E57C2),
                            testTag = "card_brain_test",
                            onClick = {
                                viewModel.startGame(mode = GameMode.BRAIN_TEST, category = PuzzleCategory.LOGIC_PUZZLE)
                                onNavigateToPlay(GameMode.BRAIN_TEST, PuzzleCategory.LOGIC_PUZZLE, null)
                            }
                        )
                    }

                    // 3. Class Exam Mode & Survival Mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MediumGameCard(
                            modifier = Modifier.weight(1f),
                            icon = "📝",
                            title = if (isBangla) "মিনি এক্সাম" else "Class Exam",
                            subtitle = if (isBangla) "২০ প্রশ্নে রিপোর্ট কার্ড" else "20 Qs Report Card",
                            bgColor = Color(0xFFE8F5E9),
                            iconBg = Color(0xFF43A047),
                            testTag = "card_exam_mode",
                            onClick = {
                                viewModel.startGame(mode = GameMode.EXAM)
                                onNavigateToPlay(GameMode.EXAM, null, null)
                            }
                        )

                        MediumGameCard(
                            modifier = Modifier.weight(1f),
                            icon = "🔥",
                            title = if (isBangla) "সারভাইভাল মোড" else "Survival Mode",
                            subtitle = if (isBangla) "১ ভুলের চ্যালেঞ্জ" else "1 Mistake = Out",
                            bgColor = Color(0xFFFFEBEE),
                            iconBg = Color(0xFFE53935),
                            testTag = "card_survival_mode",
                            onClick = {
                                viewModel.startGame(mode = GameMode.SURVIVAL)
                                onNavigateToPlay(GameMode.SURVIVAL, null, null)
                            }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun CloudSyncHeaderBanner(
    authState: AuthState,
    isBangla: Boolean,
    onSignIn: () -> Unit,
    onSync: () -> Unit,
    onProfile: () -> Unit
) {
    val firebaseUser = (authState as? AuthState.Authenticated)?.user

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (firebaseUser != null) Color(0xFFE8F5E9) else Color(0xFFE3F2FD)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (firebaseUser != null) "☁️" else "🔐",
                    fontSize = 20.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (firebaseUser != null) {
                            if (isBangla) "ফায়ারবেস ক্লাউড সিঙ্ক সক্রিয়" else "Firebase Cloud Synced"
                        } else {
                            if (isBangla) "গুগল সাইন-ইন করে ক্লাউড ব্যাকআপ নাও" else "Sign in with Google to Sync"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (firebaseUser != null) Color(0xFF2E7D32) else Color(0xFF1565C0)
                    )
                    Text(
                        text = firebaseUser?.email ?: if (isBangla) "স্কোর ও প্রগ্রেস অনলাইনে সংরক্ষিত থাকবে" else "Keep progress safe across devices",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (firebaseUser != null) {
                IconButton(onClick = onSync, modifier = Modifier.testTag("btn_quick_sync")) {
                    Icon(Icons.Default.CloudDone, contentDescription = "Sync", tint = Color(0xFF2E7D32))
                }
            } else {
                Button(
                    onClick = onSignIn,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("btn_home_google_signin")
                ) {
                    Text(text = if (isBangla) "সাইন-ইন" else "Sign In", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GoogleSearchGroundedBanner(
    isBangla: Boolean,
    quizzesCount: Int,
    isLoading: Boolean,
    onOpenSearchExplorer: () -> Unit,
    onPlaySearchQuizzes: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D47A1)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isBangla) "গুগল সার্চ লাইভ এআই পাজল" else "Google Search Grounded AI",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Text(
                            text = if (isBangla) "Gemini 3.5 Flash • রিয়েল-টাইম তথ্যভিত্তিক" else "Gemini 3.5 Flash • Real-time verified facts",
                            color = Color(0xFF90CAF9),
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFFD54F)
                ) {
                    Text(
                        text = "LIVE SEARCH",
                        color = Color.Black,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isBangla) {
                    "গুগল সার্চের সর্বশেষ তথ্য ও আবিষ্কার থেকে তৈরি জীবন্ত পাজল সমাধান করো এবং যেকোনো বিষয়ের তথ্য জানো!"
                } else {
                    "Solve dynamic puzzles generated from up-to-date Google search knowledge and explore any topic!"
                },
                color = Color(0xFFE3F2FD),
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenSearchExplorer,
                    modifier = Modifier.weight(1f).testTag("btn_open_search_explorer"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF90CAF9))
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = if (isBangla) "সার্চ টিউটর" else "Search Tutor", fontSize = 12.sp)
                }

                Button(
                    onClick = onPlaySearchQuizzes,
                    modifier = Modifier.weight(1.3f).testTag("btn_play_search_grounded"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.Black, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = if (isBangla) "🎮 লাইভ পাজল খেলো" else "🎮 Play Live Quizzes",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun DailyChallengeBanner(
    isBangla: Boolean,
    solvedCount: Int,
    targetCount: Int,
    onPlay: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onPlay() }
            .testTag("banner_daily_challenge"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF334155)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🎯", fontSize = 28.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isBangla) "🎯 আজকের চ্যালেঞ্জ" else "🎯 Daily Challenge",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF59E0B)
                    ) {
                        Text(
                            text = "+100 XP",
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (isBangla) "আজকের ১০টি পাজল সমাধান করো ($solvedCount/$targetCount)" else "Solve 10 daily puzzles ($solvedCount/$targetCount)",
                    color = Color(0xFFCBD5E1),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { (solvedCount.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFF10B981),
                    trackColor = Color(0xFF475569)
                )
            }
        }
    }
}

@Composable
fun SubjectQuickChip(
    subject: Subject,
    isBangla: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = subject.icon, fontSize = 18.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isBangla) subject.nameBn else subject.nameEn,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun BigActionGameCard(
    title: String,
    desc: String,
    tag: String,
    gradientColors: List<Color>,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(gradientColors))
                .padding(20.dp)
        ) {
            Column {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = tag,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = desc,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun MediumGameCard(
    modifier: Modifier = Modifier,
    icon: String,
    title: String,
    subtitle: String,
    bgColor: Color,
    iconBg: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.Black.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = Color.Black.copy(alpha = 0.6f)
            )
        }
    }
}
