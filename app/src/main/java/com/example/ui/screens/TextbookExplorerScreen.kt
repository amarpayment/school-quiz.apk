package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.data.repository.TextbookRepository
import com.example.ui.components.AppHeader
import com.example.ui.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextbookExplorerScreen(
    viewModel: GameViewModel,
    onNavigateToPlay: (mode: GameMode, category: PuzzleCategory?, subject: Subject?) -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val isBangla = userProfile?.language != AppLanguage.ENGLISH

    var selectedGrade by remember { mutableIntStateOf(userProfile?.grade ?: 5) }
    var selectedTextbook by remember { mutableStateOf<Textbook?>(null) }
    var selectedChapter by remember { mutableStateOf<TextbookChapter?>(null) }

    val textbooks = TextbookRepository.getTextbooksForClass(selectedGrade)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isBangla) "📚 ক্লাস ১-১০ পাঠ্যবই ও অধ্যায়সমূহ" else "📚 Class 1-10 Textbooks & Chapters",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    if (selectedChapter != null) {
                        IconButton(onClick = { selectedChapter = null }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back to Chapters")
                        }
                    } else if (selectedTextbook != null) {
                        IconButton(onClick = { selectedTextbook = null }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back to Textbooks")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Chapter Detail View
            if (selectedChapter != null && selectedTextbook != null) {
                ChapterDetailView(
                    textbook = selectedTextbook!!,
                    chapter = selectedChapter!!,
                    isBangla = isBangla,
                    onStartPractice = {
                        viewModel.startGame(mode = GameMode.PRACTICE, subject = selectedTextbook!!.subject)
                        onNavigateToPlay(GameMode.PRACTICE, null, selectedTextbook!!.subject)
                    }
                )
            } 
            // Textbook Chapters View
            else if (selectedTextbook != null) {
                TextbookChaptersView(
                    textbook = selectedTextbook!!,
                    isBangla = isBangla,
                    onSelectChapter = { chapter -> selectedChapter = chapter }
                )
            } 
            // Main Grade & Textbook List View
            else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Class Selector Row
                    Text(
                        text = if (isBangla) "✨ আপনার শ্রেণি নির্বাচন করুন (Class 1 - 10):" else "✨ Select Your Class (1 - 10):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items((1..10).toList()) { grade ->
                            val isSelected = grade == selectedGrade
                            FilterChip(
                                selected = isSelected,
                                onClick = { 
                                    selectedGrade = grade
                                    selectedTextbook = null
                                },
                                label = {
                                    Text(text = if (isBangla) "শ্রেণি $grade" else "Class $grade", fontWeight = FontWeight.Bold)
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Default.Check else Icons.Default.MenuBook,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Textbooks List
                    Text(
                        text = if (isBangla) "📖 শ্রেণি $selectedGrade এর উপলব্ধ পাঠ্যবইসমূহ:" else "📖 Available Textbooks for Class $selectedGrade:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(16.dp)
                    )

                    if (textbooks.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.LibraryBooks, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (isBangla) "এই শ্রেণির জন্য পাঠ্যবই প্রস্তুত করা হচ্ছে। আপনি যেকোনো বিষয় নিয়ে পাজল অনুশীলন করতে পারেন।" else "Textbooks for this class are being updated. You can practice any subject puzzles.",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(textbooks) { book ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { selectedTextbook = book }
                                        .testTag("book_${book.subject.id}"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(RoundedCornerShape(12.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = book.subject.icon, fontSize = 28.sp)
                                        }
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isBangla) book.titleBn else book.titleEn,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (isBangla) "${book.chapters.size} টি অধ্যায় • মোট পৃষ্ঠা: ${book.totalPages}" else "${book.chapters.size} Chapters • Total Pages: ${book.totalPages}",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = if (isBangla) book.authorOrBoardBn else book.authorOrBoardEn,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TextbookChaptersView(
    textbook: Textbook,
    isBangla: Boolean,
    onSelectChapter: (TextbookChapter) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isBangla) textbook.titleBn else textbook.titleEn,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isBangla) "বোর্ডের বই • ${textbook.authorOrBoardBn}" else "Board Book • ${textbook.authorOrBoardEn}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isBangla) "📑 পাঠ্যবইয়ের অধ্যায়সমূহ ও পৃষ্ঠাভিত্তিক বিবরণ:" else "📑 Chapters & Page Details:",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(textbook.chapters) { ch ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectChapter(ch) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBangla) ch.titleBn else ch.titleEn,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Badge(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ) {
                                Text(
                                    text = if (isBangla) "পৃষ্ঠা ${ch.startPage}-${ch.endPage}" else "P. ${ch.startPage}-${ch.endPage}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isBangla) ch.summaryBn else ch.summaryEn,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChapterDetailView(
    textbook: Textbook,
    chapter: TextbookChapter,
    isBangla: Boolean,
    onStartPractice: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBangla) textbook.titleBn else textbook.titleEn,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isBangla) chapter.titleBn else chapter.titleEn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (isBangla) "পৃষ্ঠা পরিসীমা: ${chapter.startPage} - ${chapter.endPage}" else "Page Range: ${chapter.startPage} - ${chapter.endPage}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Text(
                            text = if (isBangla) "অধ্যায়ের মূল সারাংশ" else "Chapter Summary",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isBangla) chapter.summaryBn else chapter.summaryEn,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        item {
            Text(
                text = if (isBangla) "📖 পৃষ্ঠাভিত্তিক পাঠ ও বিস্তারিত নোট:" else "📖 Page-by-Page Lesson Notes:",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        val pages = if (isBangla) chapter.pageContentsBn else chapter.pageContentsEn
        items(pages.size) { index ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(
                            text = "P.${chapter.startPage + index}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = pages[index],
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f),
                        lineHeight = 20.sp
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onStartPractice,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.SportsEsports, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBangla) "🚀 এই অধ্যায়ের পাজল কুইজ প্র্যাকটিস করো" else "🚀 Practice Chapter Quiz",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
