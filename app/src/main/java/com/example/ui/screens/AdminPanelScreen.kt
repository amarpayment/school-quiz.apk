package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.viewmodel.GameViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val customQuestions by viewModel.customQuestions.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🛠️ শিক্ষক ও অ্যাডমিন প্যানেল", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("btn_admin_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("fab_add_question")
            ) {
                Text(text = "➕ নতুন প্রশ্ন যোগ করো", fontWeight = FontWeight.Bold)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "📚 কাস্টম প্রশ্ন ভাণ্ডার", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        text = "এখানে আপনি শিক্ষার্থীদের জন্য শ্রেণিকক্ষের নতুন প্রশ্ন ও ধাঁধা যোগ করতে পারেন। মোট সংরক্ষিত প্রশ্ন: ${customQuestions.size}টি",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (customQuestions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "কোনো কাস্টম প্রশ্ন এখনো যোগ করা হয়নি।\nনিচের বাটনে চাপ দিয়ে নতুন প্রশ্ন যোগ করুন!",
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(customQuestions) { q ->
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
                                    Text(
                                        text = "${q.subject.nameBn} • Class ${q.minClass}-${q.maxClass}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(
                                        onClick = { viewModel.deleteCustomQuestion(q.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(text = q.questionBn, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "সঠিক উত্তর: ${q.optionsBn.getOrNull(q.correctIndex) ?: ""}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "ব্যাখ্যা: ${q.explanationBn}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddQuestionDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { newQuestion ->
                viewModel.addCustomQuestion(newQuestion)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AddQuestionDialog(
    onDismiss: () -> Unit,
    onAdd: (PuzzleQuestion) -> Unit
) {
    var qBn by remember { mutableStateOf("") }
    var qEn by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIndex by remember { mutableIntStateOf(0) }
    var explanationBn by remember { mutableStateOf("") }
    var hintBn by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf(Subject.MATH) }
    var selectedGrade by remember { mutableIntStateOf(5) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("➕ নতুন পাজল প্রশ্ন যোগ") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = qBn,
                    onValueChange = { qBn = it },
                    label = { Text("প্রশ্ন (বাংলা)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = qEn,
                    onValueChange = { qEn = it },
                    label = { Text("Question (English)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("বিষয় ও শ্রেণি নির্বাচন:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(Subject.MATH, Subject.SCIENCE, Subject.BANGLA, Subject.ENGLISH).forEach { sub ->
                        FilterChip(
                            selected = selectedSubject == sub,
                            onClick = { selectedSubject = sub },
                            label = { Text(sub.nameBn, fontSize = 11.sp) }
                        )
                    }
                }

                Text("অপশনসমূহ:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, modifier = Modifier.fillMaxWidth())

                Text("সঠিক অপশন নির্বাচন:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("A", "B", "C", "D").forEachIndexed { index, optLabel ->
                        FilterChip(
                            selected = correctIndex == index,
                            onClick = { correctIndex = index },
                            label = { Text(optLabel) }
                        )
                    }
                }

                OutlinedTextField(
                    value = explanationBn,
                    onValueChange = { explanationBn = it },
                    label = { Text("কেন ভুল হয়েছে? (সহজ ব্যাখ্যা)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = hintBn,
                    onValueChange = { hintBn = it },
                    label = { Text("ইঙ্গিত / Hint") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (qBn.isNotBlank() && optA.isNotBlank()) {
                        val question = PuzzleQuestion(
                            id = "custom_${UUID.randomUUID()}",
                            questionBn = qBn,
                            questionEn = qEn.ifEmpty { qBn },
                            category = PuzzleCategory.MULTIPLE_CHOICE,
                            subject = selectedSubject,
                            minClass = (selectedGrade - 1).coerceAtLeast(1),
                            maxClass = (selectedGrade + 1).coerceAtMost(10),
                            difficulty = DifficultyLevel.MEDIUM,
                            optionsBn = listOf(optA, optB, optC, optD),
                            optionsEn = listOf(optA, optB, optC, optD),
                            correctIndex = correctIndex,
                            explanationBn = explanationBn.ifEmpty { "সঠিক উত্তর নির্বাচন করা হয়েছে।" },
                            explanationEn = "Correct answer selected.",
                            hintBn = hintBn.ifEmpty { "প্রশ্নের মূল শব্দগুলো খেয়াল করো!" },
                            hintEn = "Focus on the key terms!",
                            visualEmoji = selectedSubject.icon
                        )
                        onAdd(question)
                    }
                }
            ) {
                Text("যোগ করো")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
