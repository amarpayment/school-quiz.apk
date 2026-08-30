package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.window.Dialog
import com.example.data.local.QuizHistoryEntity
import com.example.data.model.*
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun AppHeader(
    profile: UserProfile?,
    onAvatarClick: () -> Unit = {},
    onLanguageToggle: () -> Unit = {},
    onSoundToggle: () -> Unit = {}
) {
    val isBangla = profile?.language != AppLanguage.ENGLISH
    val avatarEmoji = AvatarList.find { it.id == profile?.avatarId }?.emoji ?: "👦"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onAvatarClick() }
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = avatarEmoji, fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isBangla) "👋 হ্যালো, ${profile?.name?.ifEmpty { "শিক্ষার্থী" } ?: "শিক্ষার্থী"}!" else "👋 Hello, ${profile?.name?.ifEmpty { "Learner" } ?: "Learner"}!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${if (isBangla) "শ্রেণি" else "Class"} ${profile?.grade ?: 3} • ${profile?.getLevelTitle(profile.language) ?: "বিগিনার"}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Language Toggle Pill
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onLanguageToggle() }
                        .testTag("btn_language_toggle"),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBangla) "🇧🇩 বাংলা" else "🇬🇧 English",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = onSoundToggle,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("btn_sound_toggle")
                ) {
                    Icon(
                        imageVector = if (profile?.soundEnabled != false) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = "Sound Toggle",
                        tint = if (profile?.soundEnabled != false) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

@Composable
fun StatsRibbon(profile: UserProfile?) {
    val isBangla = profile?.language != AppLanguage.ENGLISH
    val xp = profile?.xp ?: 0
    val streak = profile?.streak ?: 1
    val lives = profile?.lives ?: 5
    val coins = profile?.coins ?: 100
    val hints = profile?.hintsLeft ?: 3

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatBadge(
            modifier = Modifier.weight(1f),
            icon = "⭐",
            title = if (isBangla) "XP" else "XP",
            value = "$xp",
            containerColor = Color(0xFFFFD54F).copy(alpha = 0.25f),
            contentColor = Color(0xFFE65100)
        )
        StatBadge(
            modifier = Modifier.weight(1f),
            icon = "🔥",
            title = if (isBangla) "স্ট্রিক" else "Streak",
            value = "$streak ${if (isBangla) "দিন" else "d"}",
            containerColor = Color(0xFFFF8A65).copy(alpha = 0.25f),
            contentColor = Color(0xFFD84315)
        )
        StatBadge(
            modifier = Modifier.weight(1f),
            icon = "❤️",
            title = if (isBangla) "লাইফ" else "Lives",
            value = "$lives/5",
            containerColor = Color(0xFFEF9A9A).copy(alpha = 0.25f),
            contentColor = Color(0xFFC62828)
        )
        StatBadge(
            modifier = Modifier.weight(1f),
            icon = "🪙",
            title = if (isBangla) "কয়েন" else "Coins",
            value = "$coins",
            containerColor = Color(0xFFFFE082).copy(alpha = 0.3f),
            contentColor = Color(0xFFF57F17)
        )
    }
}

@Composable
fun StatBadge(
    modifier: Modifier = Modifier,
    icon: String,
    title: String,
    value: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = icon, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = contentColor
            )
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = contentColor.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun LevelProgressCard(profile: UserProfile?) {
    val isBangla = profile?.language != AppLanguage.ENGLISH
    val level = profile?.level ?: 1
    val currentProgress = profile?.currentLevelProgressXP() ?: 0
    val targetXP = 200
    val progressFloat = (currentProgress.toFloat() / targetXP.toFloat()).coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🏆", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${if (isBangla) "লেভেল" else "Level"} $level: ${profile?.getLevelTitle(profile.language) ?: ""}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Text(
                    text = "$currentProgress / $targetXP XP",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progressFloat },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface
            )
        }
    }
}

@Composable
fun CelebrationOverlay(
    visible: Boolean,
    xpEarned: Int,
    isBangla: Boolean,
    levelUpTo: Int? = null,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.8f),
        exit = fadeOut() + scaleOut()
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "stars")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable { onDismiss() }
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .shadow(16.dp, RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (levelUpTo != null) "🚀" else "🎉",
                        fontSize = 54.sp,
                        modifier = Modifier.scale(scale)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (levelUpTo != null) {
                            if (isBangla) "লেভেল আপ! লেভেল $levelUpTo 🌟" else "Level Up! Level $levelUpTo 🌟"
                        } else {
                            if (isBangla) "অসাধারণ উত্তর! ⭐⭐⭐" else "Awesome Answer! ⭐⭐⭐"
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "+$xpEarned XP & +${(xpEarned / 5).coerceAtLeast(2)} 🪙 ${if (isBangla) "কয়েন অর্জিত হয়েছে!" else "Coins earned!"}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2E7D32)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("btn_celebration_continue")
                    ) {
                        Text(
                            text = if (isBangla) "পরের পাজল ➡️" else "Next Puzzle ➡️",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleSearchTutorDialog(
    isBangla: Boolean,
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    isSearching: Boolean,
    searchResult: com.example.data.gemini.SearchGroundedResult?,
    onGenerateQuizForTopic: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val quickTopics = listOf(
        "সৌরজগতের নতুন আবিষ্কার",
        "সুন্দরবন ও রয়েল বেঙ্গল টাইগার",
        "পদ্মা সেতু ও মেট্রোরেল",
        "মহাকাশ গবেষণা ও রকেট",
        "কৃত্রিম বুদ্ধিমত্তা (AI) কী?",
        "বিশ্বের সবচেয়ে দ্রুততম প্রাণী",
        "২০২৬ ক্রিকেট ও ফুটবল বিশ্বকাপ"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF4285F4).copy(alpha = 0.15f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = Color(0xFF1976D2)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isBangla) "এআই গুগল সার্চ এক্সপ্লোরার" else "AI Google Search Explorer",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = if (isBangla) "Gemini 3.5 Flash • লাইভ তথ্য যাচাই" else "Gemini 3.5 Flash • Live Google Search Grounded",
                                fontSize = 11.sp,
                                color = Color(0xFF1E88E5)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Search Input Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = if (isBangla) "যেকোনো বিষয় বা প্রশ্ন লিখো..." else "Ask any question or topic...",
                            fontSize = 13.sp
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { onSearch(searchQuery) },
                            enabled = !isSearching && searchQuery.isNotBlank(),
                            modifier = Modifier.testTag("btn_do_google_search")
                        ) {
                            if (isSearching) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_google_search"),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Topic Chips
                Text(
                    text = if (isBangla) "জনপ্রিয় বিষয়সমূহ:" else "Popular Topics:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(quickTopics.size) { idx ->
                        val topic = quickTopics[idx]
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onQueryChange(topic)
                                    onSearch(topic)
                                }
                        ) {
                            Text(
                                text = topic,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Result Box
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    if (isSearching) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (isBangla) "গুগল সার্চ থেকে সত্য ও সাম্প্রতিক তথ্য যাচাই করা হচ্ছে..." else "Searching Google & Grounding Facts...",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else if (searchResult != null) {
                        androidx.compose.foundation.lazy.LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Text(
                                    text = searchResult.rawText,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (searchResult.sources.isNotEmpty()) {
                                item {
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                    Text(
                                        text = if (isBangla) "🔍 গুগল সার্চ যাচাইকৃত তথ্যসূত্র (Sources):" else "🔍 Verified Google Search Sources:",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                items(searchResult.sources.size) { sIdx ->
                                    val source = searchResult.sources[sIdx]
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "🌐", fontSize = 14.sp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column {
                                                Text(
                                                    text = source.title ?: "Google Web Result",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1
                                                )
                                                if (!source.uri.isNullOrBlank()) {
                                                    Text(
                                                        text = source.uri,
                                                        fontSize = 10.sp,
                                                        color = Color(0xFF1E88E5),
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                                Text(text = "🔍", fontSize = 36.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isBangla) "উপরে যেকোনো বিষয় লিখে সার্চ করুন বা কুইক বাটনে চাপুন।" else "Search any topic above to get verified search facts & quizzes.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isBangla) "বন্ধ করুন" else "Close")
                    }

                    Button(
                        onClick = {
                            val t = searchQuery.ifBlank { "বিজ্ঞান ও বিশ্ব" }
                            onGenerateQuizForTopic(t)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1.3f).testTag("btn_generate_search_quiz"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
                    ) {
                        Text(if (isBangla) "🎮 এই বিষয়ে পাজল খেলো" else "🎮 Play Quiz on Topic", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SearchGroundedHintBottomSheet(
    isBangla: Boolean,
    hintResult: com.example.data.gemini.SearchGroundedResult?,
    isLoading: Boolean,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDismiss() }
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(top = 80.dp),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .clickable(enabled = false) {}
        ) {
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
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBangla) "গুগল সার্চ ভিত্তিক এআই হিন্ট ও তথ্য" else "Google Search Grounded AI Hint",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isBangla) "গুগল সার্চ থেকে নিখুঁত তথ্য ও হিন্ট তৈরি হচ্ছে..." else "Grounding hint with Google Search...",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (hintResult != null) {
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 350.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = hintResult.rawText,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(14.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    if (hintResult.sources.isNotEmpty()) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBangla) "সার্চ তথ্যসূত্র (Search Citations):" else "Citations:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        items(hintResult.sources.size) { idx ->
                            val src = hintResult.sources[idx]
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Link,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = src.title ?: (src.uri ?: "Google Source"),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = if (isBangla) "তথ্য লোড করা যায়নি।" else "Could not load search grounded hint.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isBangla) "বুঝেছি" else "Got It")
            }
        }
    }
}

@Composable
fun QuizHistoryItemCard(
    history: QuizHistoryEntity,
    isBangla: Boolean,
    onClick: () -> Unit
) {
    val passedColor = if (history.passed) Color(0xFF2E7D32) else Color(0xFFC62828)
    val passedBg = if (history.passed) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("quiz_history_item_${history.id}"),
        shape = RoundedCornerShape(16.dp),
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(passedBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (history.percentage >= 80) "🏆" else if (history.passed) "✅" else "📖",
                        fontSize = 22.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = if (isBangla) "${history.modeNameBn} • ${history.subjectNameBn}" else "${history.modeNameEn} • ${history.subjectNameEn}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "📅 ${history.formattedDate}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFFFF9C4)
                        ) {
                            Text(
                                text = "⭐ +${history.scoreXP} XP",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF57F17),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFE1F5FE)
                        ) {
                            Text(
                                text = "🎯 ${history.correctCount}/${history.totalQuestions} (${history.percentage}%)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0277BD),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = passedBg
                ) {
                    Text(
                        text = if (history.passed) (if (isBangla) "পাস" else "Passed") else (if (isBangla) "অনুশীলন" else "Review"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = passedColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isBangla) "উত্তরমালা 🔍" else "Review 🔍",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizHistoryBottomSheet(
    historyList: List<QuizHistoryEntity>,
    isBangla: Boolean,
    onSelectHistory: (QuizHistoryEntity) -> Unit,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📋", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isBangla) "বিগত কুইজ ও পরীক্ষার ফলাফল" else "Previous Quiz & Exam Results",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isBangla) "মোট ${historyList.size} টি কুইজ সম্পন্ন হয়েছে" else "Total ${historyList.size} quizzes completed",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (historyList.isNotEmpty()) {
                    TextButton(onClick = onClearHistory) {
                        Text(
                            text = if (isBangla) "মুছে ফেলো" else "Clear",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (historyList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📝", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isBangla) "এখনো কোনো কুইজ সম্পন্ন হয়নি!" else "No quiz history yet!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isBangla) "হোম পেজ থেকে কুইজ খেললেই ফলাফল এখানে জমা হবে।" else "Complete a quiz to view your past score reports here.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(historyList) { item ->
                        QuizHistoryItemCard(
                            history = item,
                            isBangla = isBangla,
                            onClick = {
                                onSelectHistory(item)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuizDetailedReviewDialog(
    history: QuizHistoryEntity,
    isBangla: Boolean,
    onDismiss: () -> Unit
) {
    // Parse questions from JSON
    val questionItems = remember(history.answersJson) {
        val list = mutableListOf<ParsedReviewQuestion>()
        try {
            val jsonArray = JSONArray(history.answersJson)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val optionsBnArr = obj.optJSONArray("optionsBn")
                val optionsEnArr = obj.optJSONArray("optionsEn")
                val optsBn = mutableListOf<String>()
                val optsEn = mutableListOf<String>()
                if (optionsBnArr != null) {
                    for (j in 0 until optionsBnArr.length()) optsBn.add(optionsBnArr.getString(j))
                }
                if (optionsEnArr != null) {
                    for (j in 0 until optionsEnArr.length()) optsEn.add(optionsEnArr.getString(j))
                }
                list.add(
                    ParsedReviewQuestion(
                        questionBn = obj.optString("questionBn", ""),
                        questionEn = obj.optString("questionEn", ""),
                        optionsBn = optsBn,
                        optionsEn = optsEn,
                        correctIndex = obj.optInt("correctIndex", 0),
                        selectedIndex = obj.optInt("selectedIndex", -1),
                        isCorrect = obj.optBoolean("isCorrect", false),
                        explanationBn = obj.optString("explanationBn", ""),
                        explanationEn = obj.optString("explanationEn", ""),
                        visualEmoji = obj.optString("visualEmoji", "💡")
                    )
                )
            }
        } catch (_: Exception) {}
        list
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isBangla) "📝 কুইজ ও উত্তরমালা রিভিউ" else "📝 Quiz Answers Review",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${history.formattedDate} • ${history.correctCount}/${history.totalQuestions} (${history.percentage}%)",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(questionItems.size) { index ->
                        val item = questionItems[index]
                        val qText = if (isBangla) item.questionBn else item.questionEn.ifEmpty { item.questionBn }
                        val expl = if (isBangla) item.explanationBn else item.explanationEn.ifEmpty { item.explanationBn }
                        val opts = if (isBangla) item.optionsBn else if (item.optionsEn.isNotEmpty()) item.optionsEn else item.optionsBn

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (item.isCorrect) Color(0xFFF1F8E9) else Color(0xFFFFEBEE)
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${index + 1}. $qText",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = if (item.isCorrect) "✅" else "❌",
                                        fontSize = 18.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                opts.forEachIndexed { optIdx, optText ->
                                    val isUserChoice = item.selectedIndex == optIdx
                                    val isRightChoice = item.correctIndex == optIdx

                                    val rowBg = when {
                                        isRightChoice -> Color(0xFFC8E6C9)
                                        isUserChoice && !item.isCorrect -> Color(0xFFFFCDD2)
                                        else -> Color.Transparent
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        color = rowBg
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = when {
                                                    isRightChoice -> "✓ "
                                                    isUserChoice -> "✗ "
                                                    else -> "• "
                                                },
                                                fontWeight = FontWeight.Bold,
                                                color = if (isRightChoice) Color(0xFF2E7D32) else if (isUserChoice) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = optText,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                if (expl.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "💡 ${if (isBangla) "ব্যাখ্যা: " else "Explanation: "}$expl",
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isBangla) "বন্ধ করো" else "Close")
                }
            }
        }
    }
}

data class ParsedReviewQuestion(
    val questionBn: String,
    val questionEn: String,
    val optionsBn: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val selectedIndex: Int,
    val isCorrect: Boolean,
    val explanationBn: String,
    val explanationEn: String,
    val visualEmoji: String
)
