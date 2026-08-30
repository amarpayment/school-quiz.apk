package com.example.ui.viewmodel

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AuthState
import com.example.data.firebase.CloudSyncStatus
import com.example.data.firebase.FirebaseAuthManager
import com.example.data.gemini.GeminiSearchService
import com.example.data.gemini.SearchGroundedQuizItem
import com.example.data.gemini.SearchGroundedResult
import com.example.data.gemini.WebChunk
import com.example.data.local.DailyChallengeEntity
import com.example.data.local.QuizHistoryEntity
import com.example.data.model.*
import com.example.data.repository.DefaultQuestionsBank
import com.example.data.repository.GameRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AnsweredQuestionRecord(
    val question: PuzzleQuestion,
    val selectedOptionIndex: Int?,
    val isCorrect: Boolean,
    val timeTakenSeconds: Int
)

data class ActiveGameState(
    val mode: GameMode = GameMode.PRACTICE,
    val selectedCategory: PuzzleCategory? = null,
    val selectedSubject: Subject? = null,
    val questions: List<PuzzleQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isSubmitted: Boolean = false,
    val isCorrect: Boolean = false,
    val showExplanation: Boolean = false,
    val hintUsed: Boolean = false,
    val eliminatedOptions: Set<Int> = emptySet(),
    val comboStreak: Int = 0,
    val sessionScoreXP: Int = 0,
    val sessionCorrectCount: Int = 0,
    val isGameOver: Boolean = false,
    val isCompleted: Boolean = false,
    val timeLeftSeconds: Int = 30,
    val isTimerRunning: Boolean = false,
    val showCelebration: Boolean = false,
    val levelUpEvent: Int? = null,
    val answeredRecords: List<AnsweredQuestionRecord> = emptyList(),
    // Matching Game state
    val matchingLeftSelected: Int? = null,
    val matchingMatchedPairs: Set<Int> = emptySet(),
    // Memory Game state
    val memoryRevealed: Boolean = true,
    val memoryRevealTimer: Int = 3,
    // Word unscramble state
    val wordSelectedLetters: List<String> = emptyList()
) {
    val currentQuestion: PuzzleQuestion?
        get() = if (currentIndex in questions.indices) questions[currentIndex] else null

    val isLastQuestion: Boolean
        get() = currentIndex >= questions.size - 1
}

data class LeaderboardEntry(
    val rank: Int,
    val nickName: String,
    val avatarEmoji: String,
    val xp: Int,
    val isCurrentUser: Boolean = false
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    val repository = GameRepository(application)
    val authManager = FirebaseAuthManager(application)

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _activeGame = MutableStateFlow<ActiveGameState?>(null)
    val activeGame: StateFlow<ActiveGameState?> = _activeGame.asStateFlow()

    val authState: StateFlow<AuthState> = authManager.authState

    private val _cloudSyncStatus = MutableStateFlow(CloudSyncStatus())
    val cloudSyncStatus: StateFlow<CloudSyncStatus> = _cloudSyncStatus.asStateFlow()

    val cloudLeaderboard: StateFlow<List<LeaderboardEntry>> = repository.firestoreSyncManager.getLiveFirestoreLeaderboard()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val subjectStats: StateFlow<List<SubjectStats>> = repository.subjectStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementItem>> = repository.achievements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyChallenge: StateFlow<DailyChallengeEntity?> = repository.getDailyChallenge()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val customQuestions: StateFlow<List<PuzzleQuestion>> = repository.customQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizHistory: StateFlow<List<QuizHistoryEntity>> = repository.quizHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedHistoryItem = MutableStateFlow<QuizHistoryEntity?>(null)
    val selectedHistoryItem: StateFlow<QuizHistoryEntity?> = _selectedHistoryItem.asStateFlow()

    // --- Gemini Search Grounding States ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchGroundedResult = MutableStateFlow<SearchGroundedResult?>(null)
    val searchGroundedResult: StateFlow<SearchGroundedResult?> = _searchGroundedResult.asStateFlow()

    private val _isSearchingLive = MutableStateFlow(false)
    val isSearchingLive: StateFlow<Boolean> = _isSearchingLive.asStateFlow()

    private val _liveSearchQuizzes = MutableStateFlow<List<SearchGroundedQuizItem>>(emptyList())
    val liveSearchQuizzes: StateFlow<List<SearchGroundedQuizItem>> = _liveSearchQuizzes.asStateFlow()

    private val _liveSearchSources = MutableStateFlow<List<WebChunk>>(emptyList())
    val liveSearchSources: StateFlow<List<WebChunk>> = _liveSearchSources.asStateFlow()

    private val _isGeneratingQuiz = MutableStateFlow(false)
    val isGeneratingQuiz: StateFlow<Boolean> = _isGeneratingQuiz.asStateFlow()

    private val _inGameSearchHint = MutableStateFlow<SearchGroundedResult?>(null)
    val inGameSearchHint: StateFlow<SearchGroundedResult?> = _inGameSearchHint.asStateFlow()

    private val _isLoadingInGameHint = MutableStateFlow(false)
    val isLoadingInGameHint: StateFlow<Boolean> = _isLoadingInGameHint.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            val initial = repository.initializeOrGetProfile()
            val updated = repository.updateStreak(initial)
            _userProfile.value = updated

            repository.userProfile.collect { profile ->
                if (profile != null) {
                    _userProfile.value = profile
                }
            }
        }

        // Auto-generate initial Search Grounded Daily Puzzles
        viewModelScope.launch {
            generateSearchGroundedDailyQuiz("সৌরজগৎ ও বিজ্ঞান নতুন আবিষ্কার")
        }
    }

    // --- Firebase Auth & Cloud Sync Actions ---
    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            val result = authManager.signInWithGoogle(activity)
            if (result.isSuccess) {
                val user = result.getOrNull()
                _cloudSyncStatus.value = CloudSyncStatus(isSyncing = true, message = "ক্লাউড থেকে তথ্য সিঙ্ক করা হচ্ছে...")
                val synced = repository.syncWithCloud()
                if (synced != null) {
                    _userProfile.value = synced
                }
                _cloudSyncStatus.value = CloudSyncStatus(
                    isSyncing = false,
                    lastSyncTime = System.currentTimeMillis(),
                    isSuccess = true,
                    message = "গুগল সাইন-ইন এবং ফায়ারবেস সিঙ্ক সম্পন্ন!"
                )
            }
        }
    }

    fun signOut() {
        authManager.signOut()
        _cloudSyncStatus.value = CloudSyncStatus(message = "সাইন আউট সম্পন্ন")
    }

    fun syncWithFirestore() {
        viewModelScope.launch {
            _cloudSyncStatus.value = CloudSyncStatus(isSyncing = true, message = "ফায়ারবেসে সিঙ্ক হচ্ছে...")
            val synced = repository.syncWithCloud()
            if (synced != null) {
                _userProfile.value = synced
                _cloudSyncStatus.value = CloudSyncStatus(
                    isSyncing = false,
                    lastSyncTime = System.currentTimeMillis(),
                    isSuccess = true,
                    message = "ক্লাউড সিঙ্ক সফল হয়েছে!"
                )
            } else {
                _cloudSyncStatus.value = CloudSyncStatus(
                    isSyncing = false,
                    isSuccess = false,
                    message = "সিঙ্ক ব্যর্থ হয়েছে (দয়া করে সাইন-ইন যাচাই করুন)"
                )
            }
        }
    }

    // --- Google Search Grounding with Gemini Actions ---
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun searchFactWithGoogle(query: String) {
        val q = query.trim().ifEmpty { _searchQuery.value.trim() }
        if (q.isBlank()) return

        _isSearchingLive.value = true
        _searchGroundedResult.value = null

        viewModelScope.launch {
            val prompt = """
                Use Google Search to answer this question accurately for school students in Bangladesh:
                Query: "$q"
                
                Provide:
                1. A clear, child-friendly, factual answer in Bengali (and brief English summary).
                2. Key interesting verified facts discovered via Google Search.
                3. A fun "Did You Know? (তুমি কি জানতে?)" fact.
            """.trimIndent()

            val result = GeminiSearchService.queryWithSearchGrounding(prompt)
            _searchGroundedResult.value = result
            _isSearchingLive.value = false
        }
    }

    fun generateSearchGroundedDailyQuiz(topic: String) {
        if (_isGeneratingQuiz.value) return
        _isGeneratingQuiz.value = true

        viewModelScope.launch {
            val grade = _userProfile.value?.grade ?: 4
            val (quizzes, sources) = GeminiSearchService.generateSearchGroundedPuzzles(topic, grade)
            if (quizzes.isNotEmpty()) {
                _liveSearchQuizzes.value = quizzes
                _liveSearchSources.value = sources
            }
            _isGeneratingQuiz.value = false
        }
    }

    fun fetchSearchGroundedHintForCurrentPuzzle() {
        val game = _activeGame.value ?: return
        val currentQ = game.currentQuestion ?: return

        _isLoadingInGameHint.value = true
        _inGameSearchHint.value = null

        viewModelScope.launch {
            val qText = currentQ.questionBn
            val subjectName = currentQ.subject.nameBn
            val result = GeminiSearchService.getSearchGroundedHintAndFact(qText, subjectName)
            _inGameSearchHint.value = result
            _isLoadingInGameHint.value = false
        }
    }

    fun clearInGameSearchHint() {
        _inGameSearchHint.value = null
    }

    fun startSearchGroundedQuizPlay(quizItem: SearchGroundedQuizItem) {
        val question = PuzzleQuestion(
            id = "search_${System.currentTimeMillis()}",
            questionBn = quizItem.questionBn,
            questionEn = quizItem.questionEn,
            category = PuzzleCategory.MULTIPLE_CHOICE,
            subject = Subject.GENERAL_KNOWLEDGE,
            minClass = 1,
            maxClass = 10,
            group = StudentGroup.GENERAL,
            difficulty = DifficultyLevel.MEDIUM,
            optionsBn = quizItem.optionsBn,
            optionsEn = quizItem.optionsEn,
            correctIndex = quizItem.correctIndex,
            explanationBn = "${quizItem.explanationBn}\n\n[তথ্যসূত্র: ${quizItem.sourceTitle ?: "Google Search Grounded"}]",
            explanationEn = "${quizItem.explanationEn}\n\n[Source: ${quizItem.sourceTitle ?: "Google Search Grounded"}]",
            hintBn = "গুগল সার্চ ভিত্তিক সাম্প্রতিক তথ্য বিবেচনা করো।",
            hintEn = "Consider verified facts from recent Google search data.",
            visualEmoji = "🌐"
        )

        _activeGame.value = ActiveGameState(
            mode = GameMode.CHALLENGE,
            selectedCategory = PuzzleCategory.MULTIPLE_CHOICE,
            selectedSubject = Subject.GENERAL_KNOWLEDGE,
            questions = listOf(question),
            currentIndex = 0,
            timeLeftSeconds = 35,
            isTimerRunning = true
        )
        startTimerForCurrentQuestion()
    }

    fun startAllSearchGroundedQuizzesPlay() {
        val list = _liveSearchQuizzes.value
        if (list.isEmpty()) return

        val questions = list.mapIndexed { idx, item ->
            PuzzleQuestion(
                id = "search_set_${idx}_${System.currentTimeMillis()}",
                questionBn = item.questionBn,
                questionEn = item.questionEn,
                category = PuzzleCategory.MULTIPLE_CHOICE,
                subject = Subject.GENERAL_KNOWLEDGE,
                minClass = 1,
                maxClass = 10,
                group = StudentGroup.GENERAL,
                difficulty = DifficultyLevel.MEDIUM,
                optionsBn = item.optionsBn,
                optionsEn = item.optionsEn,
                correctIndex = item.correctIndex,
                explanationBn = "${item.explanationBn}\n\n[গুগল সার্চ যাচাইকৃত: ${item.sourceTitle ?: "Google Search"}]",
                explanationEn = "${item.explanationEn}\n\n[Google Search Grounded: ${item.sourceTitle ?: "Google Search"}]",
                hintBn = "গুগল সার্চ ও বাস্তব তথ্যের সাহায্য নাও।",
                hintEn = "Rely on verified search facts.",
                visualEmoji = "🌐"
            )
        }

        _activeGame.value = ActiveGameState(
            mode = GameMode.CHALLENGE,
            selectedCategory = PuzzleCategory.MULTIPLE_CHOICE,
            selectedSubject = Subject.GENERAL_KNOWLEDGE,
            questions = questions,
            currentIndex = 0,
            timeLeftSeconds = 35,
            isTimerRunning = true
        )
        startTimerForCurrentQuestion()
    }

    // Profile Setup & Update
    fun setupInitialProfile(
        name: String,
        grade: Int,
        group: StudentGroup,
        age: Int,
        favoriteSubject: Subject,
        language: AppLanguage,
        avatarId: String
    ) {
        viewModelScope.launch {
            val current = _userProfile.value ?: repository.initializeOrGetProfile()
            val updated = current.copy(
                name = name.trim().ifEmpty { "Little Genius" },
                grade = grade,
                group = if (grade >= 9) group else StudentGroup.GENERAL,
                age = age,
                favoriteSubject = favoriteSubject,
                language = language,
                avatarId = avatarId,
                lastActiveDate = repository.getTodayKey()
            )
            repository.saveProfile(updated)
            _userProfile.value = updated
        }
    }

    fun updateProfile(
        name: String,
        grade: Int,
        group: StudentGroup,
        age: Int,
        favoriteSubject: Subject,
        avatarId: String
    ) {
        viewModelScope.launch {
            val current = _userProfile.value ?: return@launch
            val updated = current.copy(
                name = name.trim().ifEmpty { current.name },
                grade = grade,
                group = if (grade >= 9) group else StudentGroup.GENERAL,
                age = age,
                favoriteSubject = favoriteSubject,
                avatarId = avatarId
            )
            repository.saveProfile(updated)
            _userProfile.value = updated
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val current = _userProfile.value ?: return@launch
            val nextLang = if (current.language == AppLanguage.BANGLA) AppLanguage.ENGLISH else AppLanguage.BANGLA
            val updated = current.copy(language = nextLang)
            repository.saveProfile(updated)
            _userProfile.value = updated
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val current = _userProfile.value ?: return@launch
            val updated = current.copy(soundEnabled = !current.soundEnabled)
            repository.saveProfile(updated)
            _userProfile.value = updated
        }
    }

    fun selectTheme(themeId: String) {
        viewModelScope.launch {
            val current = _userProfile.value ?: return@launch
            val updated = current.copy(themeId = themeId)
            repository.saveProfile(updated)
            _userProfile.value = updated
        }
    }

    fun setTheme(themeId: String) {
        selectTheme(themeId)
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            val current = _userProfile.value ?: return@launch
            val updated = current.copy(isDarkMode = !current.isDarkMode)
            repository.saveProfile(updated)
            _userProfile.value = updated
        }
    }

    fun buyAvatarOrTheme(itemId: String, type: String, cost: Int) {
        viewModelScope.launch {
            val current = _userProfile.value ?: return@launch
            val updated = repository.buyStoreItem(current, itemId, type, cost)
            if (updated != null) {
                _userProfile.value = updated
            }
        }
    }

    fun refillLives() {
        viewModelScope.launch {
            val current = _userProfile.value ?: return@launch
            val updated = repository.refillLives(current)
            _userProfile.value = updated
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            val current = _userProfile.value ?: return@launch
            val updated = repository.resetAllProgress(current)
            _userProfile.value = updated
        }
    }

    // Start Game Session
    fun startGame(
        mode: GameMode = GameMode.PRACTICE,
        category: PuzzleCategory? = null,
        subject: Subject? = null
    ) {
        viewModelScope.launch {
            val profile = _userProfile.value ?: repository.initializeOrGetProfile()
            var questions = repository.getQuestionsForStudent(profile, category, subject, mode)

            if (mode == GameMode.EXAM) {
                // Exam mode takes up to 20 questions
                questions = questions.take(20)
            } else if (mode == GameMode.QUICK_QUIZ) {
                questions = questions.take(15)
            } else if (mode == GameMode.DAILY_CHALLENGE) {
                questions = questions.take(10)
            }

            if (questions.isEmpty()) {
                questions = DefaultQuestionsBank.questions.shuffled().take(10)
            }

            val initialTime = when (mode) {
                GameMode.PRACTICE -> 0
                GameMode.QUICK_QUIZ -> 60
                GameMode.SURVIVAL -> 20
                GameMode.EXAM -> 30
                else -> questions.firstOrNull()?.difficulty?.timeSeconds ?: 30
            }

            _activeGame.value = ActiveGameState(
                mode = mode,
                selectedCategory = category,
                selectedSubject = subject,
                questions = questions,
                currentIndex = 0,
                timeLeftSeconds = initialTime,
                isTimerRunning = mode != GameMode.PRACTICE
            )

            startTimerForCurrentQuestion()
        }
    }

    private fun startTimerForCurrentQuestion() {
        timerJob?.cancel()
        val game = _activeGame.value ?: return
        if (game.mode == GameMode.PRACTICE) return

        // Memory game reveal countdown
        val question = game.currentQuestion
        if (question?.category == PuzzleCategory.MEMORY_GAME) {
            _activeGame.value = _activeGame.value?.copy(memoryRevealed = true, memoryRevealTimer = 3)
            viewModelScope.launch {
                for (i in 3 downTo 1) {
                    delay(1000)
                    _activeGame.value = _activeGame.value?.copy(memoryRevealTimer = i - 1)
                }
                _activeGame.value = _activeGame.value?.copy(memoryRevealed = false)
            }
        }

        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val current = _activeGame.value ?: break
                if (!current.isTimerRunning || current.isSubmitted || current.isGameOver) break

                val newTime = current.timeLeftSeconds - 1
                if (newTime <= 0) {
                    _activeGame.value = current.copy(timeLeftSeconds = 0)
                    onTimeExpired()
                    break
                } else {
                    _activeGame.value = current.copy(timeLeftSeconds = newTime)
                }
            }
        }
    }

    private fun onTimeExpired() {
        val game = _activeGame.value ?: return
        if (game.mode == GameMode.QUICK_QUIZ) {
            // Quick quiz whole session expired
            _activeGame.value = game.copy(isGameOver = true, isCompleted = true, isTimerRunning = false)
        } else {
            // Single question expired
            submitAnswer(-1)
        }
    }

    fun selectOption(optionIndex: Int) {
        val game = _activeGame.value ?: return
        if (game.isSubmitted) return
        _activeGame.value = game.copy(selectedOptionIndex = optionIndex)
    }

    fun useHint() {
        val game = _activeGame.value ?: return
        val profile = _userProfile.value ?: return
        if (game.isSubmitted || game.hintUsed || profile.hintsLeft <= 0) return

        val q = game.currentQuestion ?: return
        // Eliminate 2 wrong options for MCQ
        val wrongOptions = q.optionsBn.indices.filter { it != q.correctIndex }.shuffled().take(2)

        viewModelScope.launch {
            val updated = repository.useHint(profile)
            if (updated != null) {
                _userProfile.value = updated
                _activeGame.value = game.copy(
                    hintUsed = true,
                    eliminatedOptions = wrongOptions.toSet()
                )
            }
        }
    }

    fun submitAnswer(chosenIndex: Int = _activeGame.value?.selectedOptionIndex ?: -1) {
        val game = _activeGame.value ?: return
        if (game.isSubmitted) return

        val question = game.currentQuestion ?: return
        val isCorrect = chosenIndex == question.correctIndex
        val profile = _userProfile.value ?: return

        val prevLevel = profile.level
        val newCombo = if (isCorrect) game.comboStreak + 1 else 0

        viewModelScope.launch {
            val (updatedProfile, xpEarned) = repository.recordAnswerResult(
                profile = profile,
                question = question,
                isCorrect = isCorrect,
                timeTakenSeconds = (question.difficulty.timeSeconds - game.timeLeftSeconds).coerceAtLeast(1),
                usedHint = game.hintUsed,
                comboStreak = newCombo
            )

            _userProfile.value = updatedProfile
            val levelUp = if (updatedProfile.level > prevLevel) updatedProfile.level else null

            val isSurvivalEnd = game.mode == GameMode.SURVIVAL && !isCorrect
            val isOutOfLives = updatedProfile.lives <= 0 && game.mode != GameMode.PRACTICE

            val newRecord = AnsweredQuestionRecord(
                question = question,
                selectedOptionIndex = chosenIndex,
                isCorrect = isCorrect,
                timeTakenSeconds = (question.difficulty.timeSeconds - game.timeLeftSeconds).coerceAtLeast(1)
            )
            val updatedRecords = game.answeredRecords + newRecord

            val updatedGame = game.copy(
                selectedOptionIndex = chosenIndex,
                isSubmitted = true,
                isCorrect = isCorrect,
                showExplanation = !isCorrect, // immediately show helpful educational explanation on mistake
                comboStreak = newCombo,
                sessionScoreXP = game.sessionScoreXP + xpEarned,
                sessionCorrectCount = game.sessionCorrectCount + (if (isCorrect) 1 else 0),
                showCelebration = isCorrect,
                levelUpEvent = levelUp,
                isGameOver = isSurvivalEnd || isOutOfLives,
                isTimerRunning = false,
                answeredRecords = updatedRecords
            )

            _activeGame.value = updatedGame

            if (updatedGame.isGameOver || (updatedGame.isLastQuestion && updatedGame.isSubmitted)) {
                saveCurrentGameHistory(updatedGame)
            }
        }
    }

    // Matching Game interaction
    fun onMatchingLeftClick(leftIndex: Int) {
        val game = _activeGame.value ?: return
        _activeGame.value = game.copy(matchingLeftSelected = leftIndex)
    }

    fun onMatchingRightClick(rightIndex: Int) {
        val game = _activeGame.value ?: return
        val left = game.matchingLeftSelected ?: return
        val question = game.currentQuestion ?: return

        // In our matching pairs, leftIndex == rightIndex is correct match
        if (left == rightIndex) {
            val matched = game.matchingMatchedPairs + left
            val totalPairs = question.matchingPairsLeft.size.coerceAtLeast(3)
            if (matched.size >= totalPairs) {
                // All pairs matched!
                submitAnswer(question.correctIndex)
            } else {
                _activeGame.value = game.copy(
                    matchingLeftSelected = null,
                    matchingMatchedPairs = matched
                )
            }
        } else {
            // Mismatch
            _activeGame.value = game.copy(matchingLeftSelected = null)
        }
    }

    fun nextQuestion() {
        val game = _activeGame.value ?: return
        if (game.isLastQuestion || game.isGameOver) {
            val completed = game.copy(isCompleted = true, isTimerRunning = false)
            _activeGame.value = completed
            saveCurrentGameHistory(completed)
            return
        }

        val nextIndex = game.currentIndex + 1
        val nextQ = game.questions[nextIndex]
        val timeForNext = when (game.mode) {
            GameMode.PRACTICE -> 0
            GameMode.QUICK_QUIZ -> game.timeLeftSeconds // continue overall countdown
            else -> nextQ.difficulty.timeSeconds
        }

        _activeGame.value = game.copy(
            currentIndex = nextIndex,
            selectedOptionIndex = null,
            isSubmitted = false,
            isCorrect = false,
            showExplanation = false,
            hintUsed = false,
            eliminatedOptions = emptySet(),
            timeLeftSeconds = timeForNext,
            showCelebration = false,
            levelUpEvent = null,
            matchingLeftSelected = null,
            matchingMatchedPairs = emptySet(),
            isTimerRunning = game.mode != GameMode.PRACTICE
        )

        startTimerForCurrentQuestion()
    }

    private fun saveCurrentGameHistory(game: ActiveGameState) {
        if (game.questions.isEmpty()) return
        val total = game.questions.size
        val correct = game.sessionCorrectCount
        val score = game.sessionScoreXP
        val percentage = if (total == 0) 0 else ((correct.toDouble() / total) * 100).toInt()
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val dateStr = sdf.format(Date())

        val answersArray = JSONArray()
        game.questions.forEach { q ->
            val rec = game.answeredRecords.find { it.question.id == q.id }
            val obj = JSONObject().apply {
                put("questionBn", q.questionBn)
                put("questionEn", q.questionEn)
                put("optionsBn", JSONArray(q.optionsBn))
                put("optionsEn", JSONArray(q.optionsEn))
                put("correctIndex", q.correctIndex)
                put("selectedIndex", rec?.selectedOptionIndex ?: -1)
                put("isCorrect", rec?.isCorrect ?: false)
                put("explanationBn", q.explanationBn)
                put("explanationEn", q.explanationEn)
                put("visualEmoji", q.visualEmoji)
            }
            answersArray.put(obj)
        }

        val history = QuizHistoryEntity(
            formattedDate = dateStr,
            modeNameBn = game.mode.titleBn,
            modeNameEn = game.mode.titleEn,
            subjectNameBn = game.selectedSubject?.nameBn ?: "সাধারণ প্রস্তুতি",
            subjectNameEn = game.selectedSubject?.nameEn ?: "General Practice",
            categoryNameBn = game.selectedCategory?.titleBn ?: "পাজল ও কুইজ",
            categoryNameEn = game.selectedCategory?.titleEn ?: "Puzzle & Quiz",
            totalQuestions = total,
            correctCount = correct,
            scoreXP = score,
            coinsEarned = (correct * 5),
            percentage = percentage,
            passed = percentage >= 50,
            answersJson = answersArray.toString()
        )

        viewModelScope.launch {
            repository.saveQuizHistory(history)
        }
    }

    fun selectHistoryForReview(item: QuizHistoryEntity?) {
        _selectedHistoryItem.value = item
    }

    fun clearQuizHistory() {
        viewModelScope.launch {
            repository.clearQuizHistory()
        }
    }

    fun finishGame() {
        timerJob?.cancel()
        _activeGame.value = null
    }

    // Admin Panel
    fun addCustomQuestion(question: PuzzleQuestion) {
        viewModelScope.launch {
            repository.addCustomQuestion(question)
        }
    }

    fun deleteCustomQuestion(id: String) {
        viewModelScope.launch {
            repository.deleteCustomQuestion(id)
        }
    }

    // Kid-Safe Simulated Leaderboard
    fun getLeaderboardEntries(): List<LeaderboardEntry> {
        val profile = _userProfile.value
        val userXP = profile?.xp ?: 2450
        val userName = profile?.name?.ifEmpty { "তুমি (Me)" } ?: "তুমি (Me)"
        val userEmoji = AvatarList.find { it.id == profile?.avatarId }?.emoji ?: "👦"

        val simulated = mutableListOf(
            LeaderboardEntry(1, "সম্রাট রায়হান", "🦸", (userXP * 1.5).toInt().coerceAtLeast(3500)),
            LeaderboardEntry(2, "রোদেলা আক্তার", "👧", (userXP * 1.25).toInt().coerceAtLeast(2900)),
            LeaderboardEntry(3, "নক্ষত্র হাসান", "👨‍🚀", (userXP * 1.1).toInt().coerceAtLeast(2600)),
            LeaderboardEntry(4, userName, userEmoji, userXP, isCurrentUser = true),
            LeaderboardEntry(5, "মেহজাবিন নূর", "🧑‍🎓", (userXP * 0.85).toInt().coerceAtLeast(1800)),
            LeaderboardEntry(6, "তানভীর আহমেদ", "🕵️", (userXP * 0.7).toInt().coerceAtLeast(1400)),
            LeaderboardEntry(7, "অনন্যা রহমান", "👑", (userXP * 0.5).toInt().coerceAtLeast(950))
        )

        simulated.sortByDescending { it.xp }
        return simulated.mapIndexed { index, item ->
            item.copy(rank = index + 1)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
