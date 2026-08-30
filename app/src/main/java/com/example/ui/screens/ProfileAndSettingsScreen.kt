package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.QuizHistoryEntity
import com.example.data.model.*
import com.example.ui.components.QuizDetailedReviewDialog
import com.example.ui.components.QuizHistoryItemCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileAndSettingsScreen(
    viewModel: GameViewModel,
    onNavigateToAdmin: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val subjectStats by viewModel.subjectStats.collectAsState()
    val quizHistory by viewModel.quizHistory.collectAsState()
    val selectedHistoryItem by viewModel.selectedHistoryItem.collectAsState()
    val isBangla = userProfile?.language != AppLanguage.ENGLISH
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showParentMode by remember { mutableStateOf(true) }

    val avatarEmoji = AvatarList.find { it.id == userProfile?.avatarId }?.emoji ?: "👦"

    selectedHistoryItem?.let { historyItem ->
        QuizDetailedReviewDialog(
            history = historyItem,
            isBangla = isBangla,
            onDismiss = { viewModel.selectHistoryForReview(null) }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isBangla) "👤 আমার প্রোফাইল ও সেটিংস" else "👤 Profile & Settings",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Premium Student Profile Showcase Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                        MaterialTheme.colorScheme.surface
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Avatar Badge with glowing circle
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                    .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = avatarEmoji, fontSize = 46.sp)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = userProfile?.name?.ifEmpty { "শিক্ষার্থী" } ?: "শিক্ষার্থী",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "${if (isBangla) "শ্রেণি" else "Class"} ${userProfile?.grade ?: 3} • ${if ((userProfile?.grade ?: 1) >= 9) (userProfile?.group?.titleBn ?: "") + " • " else ""}${userProfile?.getLevelTitle(userProfile?.language ?: AppLanguage.BANGLA)}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // 4 Key Stats Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                StatHighlightTile(icon = Icons.Default.Star, value = "${userProfile?.xp ?: 0}", label = "XP", color = Color(0xFFEA580C))
                                StatHighlightTile(icon = Icons.Default.EmojiEvents, value = "${userProfile?.level ?: 1}", label = if (isBangla) "লেভেল" else "Level", color = PrimaryIndigo)
                                StatHighlightTile(icon = Icons.Default.LocalFireDepartment, value = "${userProfile?.streak ?: 1} ${if (isBangla) "দিন" else "d"}", label = if (isBangla) "স্ট্রিক" else "Streak", color = Color(0xFFD97706))
                                StatHighlightTile(icon = Icons.Default.MonetizationOn, value = "${userProfile?.coins ?: 100}", label = if (isBangla) "কয়েন" else "Coins", color = Color(0xFFCA8A04))
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { showEditProfileDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("btn_edit_profile"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBangla) "প্রোফাইল ও শ্রেণি এডিট করো" else "Edit Profile & Class",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // 2. Settings & Preferences Group (🎨 অ্যাপ রূপরেখা ও নিয়ন্ত্রণ)
            item {
                SettingsSectionCard(
                    title = if (isBangla) "⚙️ সেটিংস ও অপশনসমূহ" else "⚙️ App Preferences",
                    subtitle = if (isBangla) "থিম, ভাষা ও অডিও পছন্দমতো পরিবর্তন করো" else "Customize theme, language & audio settings"
                ) {
                    // Theme Selector Row
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingIconBox(icon = "🎨", bg = Color(0xFFEDE9FE))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isBangla) "অ্যাপ কালার থিম" else "App Color Theme",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (isBangla) "তোমার পছন্দের রঙের থিম বেছে নাও" else "Choose your favorite vibrant style",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Theme Swatches
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AppThemes) { theme ->
                                val isSelected = (userProfile?.themeId ?: "rainbow") == theme.id
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { viewModel.setTheme(theme.id) }
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) Color(theme.primaryColor) else MaterialTheme.colorScheme.outlineVariant,
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    color = if (isSelected) Color(theme.primaryColor).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = theme.icon, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isBangla) theme.nameBn else theme.nameEn,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            color = if (isSelected) Color(theme.primaryColor) else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isSelected) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("✓", color = Color(theme.primaryColor), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    // Dark Mode Toggle
                    SettingActionTile(
                        icon = if (userProfile?.isDarkMode == true) "🌙" else "☀️",
                        iconBg = Color(0xFFE0E7FF),
                        title = if (isBangla) "ডার্ক মোড (Dark Theme)" else "Dark Theme",
                        subtitle = if (isBangla) "রাতের বেলা চোখের আরামের জন্য ডার্ক মোড" else "Easy on the eyes in low light",
                        trailingContent = {
                            Switch(
                                checked = userProfile?.isDarkMode == true,
                                onCheckedChange = { viewModel.toggleDarkMode() },
                                modifier = Modifier.testTag("switch_dark_mode")
                            )
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    // Language Toggle
                    SettingActionTile(
                        icon = "🌐",
                        iconBg = Color(0xFFCCFBF1),
                        title = if (isBangla) "অ্যাপের ভাষা (Language)" else "App Language",
                        subtitle = if (isBangla) "বাংলা ও ইংরেজির মাঝে পরিবর্তন করো" else "Switch between Bangla & English",
                        trailingContent = {
                            FilledTonalButton(
                                onClick = { viewModel.toggleLanguage() },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("btn_settings_lang_toggle")
                            ) {
                                Text(
                                    text = if (isBangla) "🇧🇩 বাংলা" else "🇬🇧 English",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    // Sound Effects
                    SettingActionTile(
                        icon = if (userProfile?.soundEnabled != false) "🔊" else "🔇",
                        iconBg = Color(0xFFDCFCE7),
                        title = if (isBangla) "সাউন্ড ইফেক্ট ও অডিও" else "Sound Effects & Audio",
                        subtitle = if (isBangla) "কুইজের সঠিক/ভুল উত্তরের অডিও ফিডব্যাক" else "Audio feedback on quiz answers",
                        trailingContent = {
                            Switch(
                                checked = userProfile?.soundEnabled != false,
                                onCheckedChange = { viewModel.toggleSound() },
                                modifier = Modifier.testTag("switch_sound_effects")
                            )
                        }
                    )
                }
            }

            // 3. Previous Quiz History & Detailed Review Section
            item {
                SettingsSectionCard(
                    title = if (isBangla) "📋 বিগত কুইজের ফলাফল ও উত্তরমালা" else "📋 Previous Quiz History & Review",
                    subtitle = if (isBangla) "পূর্বে দেওয়া সব কুইজ ও পরীক্ষার প্রশ্ন-উত্তর দেখো" else "View past quiz scores, answers & explanations"
                ) {
                    if (quizHistory.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "📝", fontSize = 28.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isBangla) "কোনো কুইজের রেকর্ড পাওয়া যায়নি। এখনই হোম পেজে গিয়ে কুইজ দেওয়া শুরু করো!" else "No quiz history yet. Start playing a quiz to see your performance here!",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            quizHistory.take(5).forEach { history ->
                                QuizHistoryItemCard(
                                    history = history,
                                    isBangla = isBangla,
                                    onClick = { viewModel.selectHistoryForReview(history) }
                                )
                            }

                            if (quizHistory.size > 5) {
                                Text(
                                    text = if (isBangla) "আরও ${quizHistory.size - 5} টি ফলাফল রয়েছে" else "${quizHistory.size - 5} more quiz records saved",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { viewModel.clearQuizHistory() }) {
                                    Text(
                                        text = if (isBangla) "🗑️ হিস্ট্রি মুছে ফেলো" else "🗑️ Clear History",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Learning Analytics & Subject Breakdown
            item {
                SettingsSectionCard(
                    title = if (isBangla) "📊 পড়াশোনার অগ্রগতি ও অ্যানালিটিক্স" else "📊 Learning Progress & Report",
                    subtitle = if (isBangla) "বিষয়ভিত্তিক দক্ষতা ও পারফরম্যান্স" else "Subject-by-subject mastery analysis"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        subjectStats.forEach { stat ->
                            val percent = stat.accuracyPercent
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${stat.subject.icon} ${if (isBangla) stat.subject.nameBn else stat.subject.nameEn}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "$percent% (${stat.correctCount}/${stat.totalAnswered})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (percent >= 70) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (percent.toFloat() / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (percent >= 70) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 5. Admin & Management Tools
            item {
                SettingsSectionCard(
                    title = if (isBangla) "🛠️ শিক্ষক ও অ্যাডমিন প্যানেল" else "🛠️ Teacher & Admin Tools",
                    subtitle = if (isBangla) "নতুন কাস্টম প্রশ্ন ও কুইজ তৈরি করার সুযোগ" else "Create and manage custom curriculum quizzes"
                ) {
                    SettingActionTile(
                        icon = "✏️",
                        iconBg = Color(0xFFE0F2FE),
                        title = if (isBangla) "প্রশ্ন ও কনটেন্ট ম্যানেজমেন্ট" else "Question & Content Builder",
                        subtitle = if (isBangla) "কাস্টম প্রশ্ন যোগ ও পরিমার্জন করো" else "Add and customize class questions",
                        trailingContent = {
                            Button(
                                onClick = onNavigateToAdmin,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("btn_admin_panel")
                            ) {
                                Text(text = if (isBangla) "প্রবেশ" else "Open", fontSize = 12.sp)
                            }
                        }
                    )
                }
            }

            // 6. Danger Zone & Reset Progress
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "⚠️", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBangla) "ডেটা রিসেট অপশন" else "Reset Progress Data",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isBangla) "সব স্কোর, লেভেল ও আনলক করা আইটেম মুছে আবার শুরু করতে পারো" else "Reset all scores, XP, level and start fresh from Level 1",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showResetConfirmDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("btn_reset_data")
                        ) {
                            Text(text = if (isBangla) "সব ডেটা রিসেট করো" else "Reset All Data", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    // Edit Profile Dialog
    if (showEditProfileDialog && userProfile != null) {
        EditProfileDialog(
            profile = userProfile!!,
            isBangla = isBangla,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, grade, group, age, subject, avatarId ->
                viewModel.updateProfile(name, grade, group, age, subject, avatarId)
                showEditProfileDialog = false
            }
        )
    }

    // Reset Confirm Dialog
    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text(if (isBangla) "তুমি কি নিশ্চিত?" else "Are you sure?") },
            text = { Text(if (isBangla) "এটি তোমার সব অর্জিত XP, লেভেল এবং স্ট্যাটিস্টিক রিসেট করে দেবে।" else "This will reset all your XP, levels, and progress.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAllData()
                        showResetConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(if (isBangla) "হ্যাঁ, রিসেট করো" else "Yes, Reset")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showResetConfirmDialog = false }) {
                    Text(if (isBangla) "বাতিল" else "Cancel")
                }
            }
        )
    }
}

@Composable
fun SettingsSectionCard(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun SettingIconBox(icon: String, bg: Color) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(text = icon, fontSize = 20.sp)
    }
}

@Composable
fun SettingActionTile(
    icon: String,
    iconBg: Color,
    title: String,
    subtitle: String,
    trailingContent: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        ) {
            SettingIconBox(icon = icon, bg = iconBg)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )
            }
        }
        trailingContent()
    }
}

@Composable
fun StatHighlightTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    color: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = color)
            Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileDialog(
    profile: UserProfile,
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, grade: Int, group: StudentGroup, age: Int, subject: Subject, avatarId: String) -> Unit
) {
    var editName by remember { mutableStateOf(profile.name) }
    var editGrade by remember { mutableIntStateOf(profile.grade) }
    var editGroup by remember { mutableStateOf(profile.group) }
    var editAge by remember { mutableIntStateOf(profile.age) }
    var editSubject by remember { mutableStateOf(profile.favoriteSubject) }
    var editAvatarId by remember { mutableStateOf(profile.avatarId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isBangla) "✏️ প্রোফাইল ও শ্রেণি পরিবর্তন" else "✏️ Edit Profile & Class",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text(if (isBangla) "তোমার নাম" else "Your Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Avatar Choice Row
                Text(
                    text = if (isBangla) "অবতার বেছে নাও:" else "Select Avatar:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AvatarList) { av ->
                        val isChosen = editAvatarId == av.id
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isChosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                                .border(
                                    width = if (isChosen) 2.dp else 0.dp,
                                    color = if (isChosen) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { editAvatarId = av.id },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = av.emoji, fontSize = 24.sp)
                        }
                    }
                }

                // Grade Stepper
                Text(
                    text = "${if (isBangla) "শ্রেণি" else "Class"}: Class $editGrade",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = { if (editGrade > 1) editGrade-- },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("➖", fontSize = 14.sp)
                    }
                    Text(
                        text = "Class $editGrade",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FilledTonalButton(
                        onClick = { if (editGrade < 10) editGrade++ },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("➕", fontSize = 14.sp)
                    }
                }

                if (editGrade >= 9) {
                    Text(
                        text = if (isBangla) "গ্রুপ নির্বাচন করো:" else "Select Group:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(StudentGroup.SCIENCE, StudentGroup.COMMERCE, StudentGroup.ARTS).forEach { grp ->
                            FilterChip(
                                selected = editGroup == grp,
                                onClick = { editGroup = grp },
                                label = { Text(if (isBangla) grp.titleBn.split(" ")[0] else grp.titleEn, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(editName, editGrade, editGroup, editAge, editSubject, editAvatarId) },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(if (isBangla) "সংরক্ষণ করো" else "Save")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(if (isBangla) "বাতিল" else "Cancel")
            }
        }
    )
}
