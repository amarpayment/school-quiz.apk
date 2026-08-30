package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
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
import com.example.data.model.*
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.SearchGroundedHintBottomSheet
import com.example.ui.viewmodel.ActiveGameState
import com.example.ui.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuzzlePlayScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val activeGame by viewModel.activeGame.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val inGameSearchHint by viewModel.inGameSearchHint.collectAsState()
    val isLoadingInGameHint by viewModel.isLoadingInGameHint.collectAsState()
    val isBangla = userProfile?.language != AppLanguage.ENGLISH

    val game = activeGame
    if (game == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    if (game.isCompleted || game.isGameOver) {
        GameResultView(
            game = game,
            isBangla = isBangla,
            onRestart = { viewModel.startGame(game.mode, game.selectedCategory, game.selectedSubject) },
            onFinish = {
                viewModel.finishGame()
                onBack()
            }
        )
        return
    }

    val question = game.currentQuestion
    if (question == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(if (isBangla) "কোনো প্রশ্ন পাওয়া যায়নি" else "No questions found")
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isBangla) question.subject.nameBn else question.subject.nameEn,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "${if (isBangla) "প্রশ্ন" else "Question"} ${game.currentIndex + 1}/${game.questions.size} • ${if (isBangla) question.difficulty.nameBn else question.difficulty.nameEn}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            viewModel.finishGame()
                            onBack()
                        },
                        modifier = Modifier.testTag("btn_puzzle_back")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Google Search Grounded Hint Button
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                viewModel.fetchSearchGroundedHintForCurrentPuzzle()
                            }
                            .padding(end = 6.dp)
                            .testTag("btn_search_grounded_hint"),
                        color = Color(0xFF1E88E5).copy(alpha = 0.18f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color(0xFF1565C0)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBangla) "এআই তথ্য" else "AI Fact",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color(0xFF1565C0)
                            )
                        }
                    }

                    // Standard Hint Button
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !game.isSubmitted && !game.hintUsed && (userProfile?.hintsLeft ?: 0) > 0) {
                                viewModel.useHint()
                            }
                            .padding(end = 12.dp)
                            .testTag("btn_use_hint"),
                        color = if (game.hintUsed) Color(0xFFFFB74D).copy(alpha = 0.3f) else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (game.hintUsed) (if (isBangla) "ব্যবহৃত" else "Used") else "${userProfile?.hintsLeft ?: 3}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    // Top Progress & Status bar
                    GameTopStatusRow(game = game, isBangla = isBangla)
                }

                // Combo banner if active
                if (game.comboStreak >= 2) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFF5722).copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = Color(0xFFD84315)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${game.comboStreak}x Combo Bonus! (+${game.comboStreak * 5} XP)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFFD84315)
                                )
                            }
                        }
                    }
                }

                item {
                    // Question Card
                    QuestionHeaderCard(question = question, isBangla = isBangla, game = game)
                }

                // Interactive Puzzle Area based on Category
                when (question.category) {
                    PuzzleCategory.MATCHING_PUZZLE -> {
                        item {
                            MatchingPuzzleView(
                                question = question,
                                isBangla = isBangla,
                                game = game,
                                onLeftSelect = { viewModel.onMatchingLeftClick(it) },
                                onRightSelect = { viewModel.onMatchingRightClick(it) }
                            )
                        }
                    }
                    PuzzleCategory.MEMORY_GAME -> {
                        item {
                            MemoryGameView(
                                question = question,
                                isBangla = isBangla,
                                game = game,
                                onSelectOption = { viewModel.selectOption(it) },
                                onSubmit = { viewModel.submitAnswer(it) }
                            )
                        }
                    }
                    else -> {
                        item {
                            OptionsListView(
                                question = question,
                                isBangla = isBangla,
                                game = game,
                                onSelect = { viewModel.selectOption(it) },
                                onSubmit = { viewModel.submitAnswer(it) }
                            )
                        }
                    }
                }

                // Educational Explanation Card (Appears immediately on wrong answer or after submitting)
                if (game.isSubmitted) {
                    item {
                        EducationalExplanationCard(
                            question = question,
                            isCorrect = game.isCorrect,
                            isBangla = isBangla,
                            onNext = { viewModel.nextQuestion() }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }

            // Confetti / Celebration popup on correct answer
            CelebrationOverlay(
                visible = game.showCelebration,
                xpEarned = question.difficulty.baseXP,
                isBangla = isBangla,
                levelUpTo = game.levelUpEvent,
                onDismiss = { viewModel.nextQuestion() }
            )

            // Google Search Grounded Hint Bottom Sheet
            if (isLoadingInGameHint || inGameSearchHint != null) {
                SearchGroundedHintBottomSheet(
                    isBangla = isBangla,
                    hintResult = inGameSearchHint,
                    isLoading = isLoadingInGameHint,
                    onDismiss = { viewModel.clearInGameSearchHint() }
                )
            }
        }
    }
}

@Composable
fun GameTopStatusRow(game: ActiveGameState, isBangla: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Linear Progress
        val progress = (game.currentIndex.toFloat() / game.questions.size.toFloat()).coerceIn(0f, 1f)
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        // Timer Badge (if applicable)
        if (game.mode != GameMode.PRACTICE) {
            val timerColor = if (game.timeLeftSeconds <= 5) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = timerColor.copy(alpha = 0.15f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "⏱️", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${game.timeLeftSeconds}s",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = timerColor
                    )
                }
            }
        }
    }
}

@Composable
fun QuestionHeaderCard(
    question: PuzzleQuestion,
    isBangla: Boolean,
    game: ActiveGameState
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Visual Emoji / Category Tag
            if (question.visualEmoji.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = question.visualEmoji, fontSize = 36.sp)
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Text(
                text = if (isBangla) question.questionBn else question.questionEn,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 26.sp
            )

            // Hint Text if used
            if (game.hintUsed) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFF9C4)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFFF57F17)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBangla) question.hintBn else question.hintEn,
                            fontSize = 12.sp,
                            color = Color(0xFFF57F17),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OptionsListView(
    question: PuzzleQuestion,
    isBangla: Boolean,
    game: ActiveGameState,
    onSelect: (Int) -> Unit,
    onSubmit: (Int) -> Unit
) {
    val options = if (isBangla) question.optionsBn else question.optionsEn

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEachIndexed { index, optionText ->
            val isSelected = game.selectedOptionIndex == index
            val isCorrectOption = index == question.correctIndex
            val isEliminated = game.eliminatedOptions.contains(index)

            val backgroundColor = when {
                game.isSubmitted && isCorrectOption -> Color(0xFFC8E6C9)
                game.isSubmitted && isSelected && !game.isCorrect -> Color(0xFFFFCDD2)
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                isEliminated -> Color.LightGray.copy(alpha = 0.3f)
                else -> MaterialTheme.colorScheme.surface
            }

            val borderColor = when {
                game.isSubmitted && isCorrectOption -> Color(0xFF2E7D32)
                game.isSubmitted && isSelected && !game.isCorrect -> Color(0xFFC62828)
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outlineVariant
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                    .clickable(enabled = !game.isSubmitted && !isEliminated) {
                        onSelect(index)
                        if (game.mode == GameMode.QUICK_QUIZ || game.mode == GameMode.PRACTICE) {
                            onSubmit(index)
                        }
                    }
                    .testTag("option_item_$index"),
                color = backgroundColor,
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${('A'.code + index).toChar()}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = optionText,
                        fontSize = 15.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isEliminated) Color.Gray else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    if (game.isSubmitted) {
                        if (isCorrectOption) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = Color(0xFF2E7D32)
                            )
                        } else if (isSelected && !game.isCorrect) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = Color(0xFFC62828)
                            )
                        }
                    }
                }
            }
        }

        // Submit Button if manual confirmation mode
        if (!game.isSubmitted && game.mode != GameMode.QUICK_QUIZ && game.mode != GameMode.PRACTICE) {
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = { onSubmit(game.selectedOptionIndex ?: -1) },
                enabled = game.selectedOptionIndex != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("btn_submit_answer"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RocketLaunch,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBangla) "উত্তর জমা দাও" else "Submit Answer",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
fun MatchingPuzzleView(
    question: PuzzleQuestion,
    isBangla: Boolean,
    game: ActiveGameState,
    onLeftSelect: (Int) -> Unit,
    onRightSelect: (Int) -> Unit
) {
    val leftItems = question.matchingPairsLeft
    val rightItems = question.matchingPairsRight

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (isBangla) "👆 বাম পাশের সাথে ডান পাশের সঠিকটি মেলাও:" else "👆 Match each left item with its right pair:",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left Column
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                leftItems.forEachIndexed { index, text ->
                    val isMatched = game.matchingMatchedPairs.contains(index)
                    val isSelected = game.matchingLeftSelected == index

                    val bg = when {
                        isMatched -> Color(0xFFC8E6C9)
                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surface
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray, RoundedCornerShape(12.dp))
                            .clickable(enabled = !isMatched && !game.isSubmitted) {
                                onLeftSelect(index)
                            },
                        color = bg,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = text,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Right Column
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rightItems.forEachIndexed { index, text ->
                    val isMatched = game.matchingMatchedPairs.contains(index)

                    val bg = when {
                        isMatched -> Color(0xFFC8E6C9)
                        else -> MaterialTheme.colorScheme.surface
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, if (isMatched) Color(0xFF2E7D32) else Color.LightGray, RoundedCornerShape(12.dp))
                            .clickable(enabled = !isMatched && !game.isSubmitted && game.matchingLeftSelected != null) {
                                onRightSelect(index)
                            },
                        color = bg,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = text,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MemoryGameView(
    question: PuzzleQuestion,
    isBangla: Boolean,
    game: ActiveGameState,
    onSelectOption: (Int) -> Unit,
    onSubmit: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (game.memoryRevealed) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFFF3E0),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = Color(0xFFE65100)
                        )
                        Text(
                            text = if (isBangla) "মনোযোগ দিয়ে ছবিগুলো দেখো! (${game.memoryRevealTimer}s)" else "Memorize these items! (${game.memoryRevealTimer}s)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFFE65100)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        question.memoryItems.forEach { emoji ->
                            Text(text = emoji, fontSize = 36.sp)
                        }
                    }
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isBangla) "এবার বলো, কোন ছবিটি আগে দেখেছিলে?" else "Which item did you see earlier?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OptionsListView(
                question = question,
                isBangla = isBangla,
                game = game,
                onSelect = onSelectOption,
                onSubmit = onSubmit
            )
        }
    }
}

@Composable
fun EducationalExplanationCard(
    question: PuzzleQuestion,
    isCorrect: Boolean,
    isBangla: Boolean,
    onNext: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isCorrect) Icons.Default.Celebration else Icons.Default.Lightbulb,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isCorrect) {
                        if (isBangla) "দারুণ! সঠিক উত্তর" else "Great! Correct Answer"
                    } else {
                        if (isBangla) "ভুল উত্তর! কিন্তু চলো শিখে নিই:" else "Incorrect! Let's learn why:"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isBangla) question.explanationBn else question.explanationEn,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_next_puzzle"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCorrect) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = if (isBangla) "পরবর্তী পাজল ➡️" else "Next Puzzle ➡️",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
fun GameResultView(
    game: ActiveGameState,
    isBangla: Boolean,
    onRestart: () -> Unit,
    onFinish: () -> Unit
) {
    val total = game.questions.size
    val correct = game.sessionCorrectCount
    val accuracy = if (total == 0) 0 else ((correct.toDouble() / total) * 100).toInt()
    var showReviewList by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (accuracy >= 80) "🏆" else if (accuracy >= 50) "🌟" else "💪",
                        fontSize = 52.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isBangla) "পাজল সেশন সমাপ্ত!" else "Puzzle Session Complete!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (accuracy >= 80) {
                            if (isBangla) "তুমি অসাধারণ খেলেছো!" else "Outstanding performance!"
                        } else {
                            if (isBangla) "ভালো চেষ্টা! নিয়মিত চর্চা চালিয়ে যাও!" else "Good effort! Keep practicing daily!"
                        },
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Stats Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFE8F5E9)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "🎯", fontSize = 18.sp)
                                Text(text = "$correct / $total", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF2E7D32))
                                Text(text = if (isBangla) "সঠিক" else "Correct", fontSize = 11.sp, color = Color(0xFF2E7D32))
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFE1F5FE)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "📊", fontSize = 18.sp)
                                Text(text = "$accuracy%", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0277BD))
                                Text(text = if (isBangla) "নির্ভুলতা" else "Accuracy", fontSize = 11.sp, color = Color(0xFF0277BD))
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFFFF9C4)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "⭐", fontSize = 18.sp)
                                Text(text = "+${game.sessionScoreXP}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFFF57F17))
                                Text(text = if (isBangla) "XP অর্জিত" else "XP Earned", fontSize = 11.sp, color = Color(0xFFF57F17))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Review Answers button
                    FilledTonalButton(
                        onClick = { showReviewList = true },
                        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("btn_review_answers"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isBangla) "📝 সকল প্রশ্ন ও উত্তরমালা দেখো" else "📝 Review Questions & Answers",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRestart,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = if (isBangla) "আবার খেলো" else "Play Again")
                        }

                        Button(
                            onClick = onFinish,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_finish_session"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = if (isBangla) "হোম পেজ" else "Home", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showReviewList) {
        AlertDialog(
            onDismissRequest = { showReviewList = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Default.ListAlt,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isBangla) "কুইজের প্রশ্ন ও উত্তরমালা" else "Quiz Review",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(game.questions.size) { idx ->
                        val q = game.questions[idx]
                        val rec = game.answeredRecords.find { it.question.id == q.id }
                        val isAnsCorrect = rec?.isCorrect == true
                        val qText = if (isBangla) q.questionBn else q.questionEn.ifEmpty { q.questionBn }
                        val expl = if (isBangla) q.explanationBn else q.explanationEn.ifEmpty { q.explanationBn }
                        val opts = if (isBangla) q.optionsBn else if (q.optionsEn.isNotEmpty()) q.optionsEn else q.optionsBn

                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isAnsCorrect) Color(0xFFF1F8E9) else Color(0xFFFFEBEE)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${idx + 1}. $qText",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = if (isAnsCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = if (isAnsCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                opts.forEachIndexed { optIdx, optStr ->
                                    val isRight = optIdx == q.correctIndex
                                    val isPicked = optIdx == rec?.selectedOptionIndex
                                    if (isRight || isPicked) {
                                        Text(
                                            text = "${if (isRight) "✓ " else "✗ "}$optStr",
                                            fontSize = 12.sp,
                                            fontWeight = if (isRight) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isRight) Color(0xFF2E7D32) else Color(0xFFC62828)
                                        )
                                    }
                                }
                                if (expl.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(
                                            imageVector = Icons.Default.Lightbulb,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = Color(0xFFF57F17)
                                        )
                                        Text(
                                            text = expl,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showReviewList = false }) {
                    Text(if (isBangla) "ঠিক আছে" else "OK")
                }
            }
        )
    }
}
