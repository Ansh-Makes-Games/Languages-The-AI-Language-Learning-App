package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.engine.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class LanguageViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val userDao = db.userDao()
    private val lessonDao = db.lessonDao()
    private val srsDao = db.srsDao()
    private val projectDao = db.projectDao()
    private val questDao = db.questDao()
    private val achievementDao = db.achievementDao()
    private val leaderboardDao = db.leaderboardDao()

    // --- RECTIVE STATE CONVERSIONS CORRESPONDING TO ROOM SOURCES ---
    val userConfig: StateFlow<UserConfig> = userDao.getUserConfigFlow()
        .map { it ?: UserConfig() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserConfig())

    val allLessons: StateFlow<List<LessonState>> = userConfig
        .flatMapLatest { config ->
            lessonDao.getLessonsByCourseFlow("human_${config.selectedHumanLang}")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProgLessons: StateFlow<List<LessonState>> = userConfig
        .flatMapLatest { config ->
            lessonDao.getLessonsByCourseFlow("prog_${config.selectedProgLang}")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val srsCards: StateFlow<List<SrsCard>> = userConfig
        .flatMapLatest { config ->
            srsDao.getCardsForLanguageFlow(config.selectedHumanLang)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedProjects: StateFlow<List<SavedProject>> = projectDao.getProjectsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quests: StateFlow<List<Quest>> = questDao.getQuestsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<Achievement>> = achievementDao.getAchievementsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaderboard: StateFlow<List<LeaderboardUser>> = leaderboardDao.getLeaderboardFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- INTERACTIVE LESSON STEP-BY-STEP PLAYER STATE ---
    private val _activeLesson = MutableStateFlow<CourseLesson?>(null)
    val activeLesson: StateFlow<CourseLesson?> = _activeLesson.asStateFlow()

    private val _exerciseIndex = MutableStateFlow(0)
    val exerciseIndex: StateFlow<Int> = _exerciseIndex.asStateFlow()

    private val _userAnswers = MutableStateFlow<List<String>>(emptyList())
    val userAnswers: StateFlow<List<String>> = _userAnswers.asStateFlow()

    private val _selectedWordOrderList = MutableStateFlow<List<String>>(emptyList())
    val selectedWordOrderList: StateFlow<List<String>> = _selectedWordOrderList.asStateFlow()

    private val _lessonScore = MutableStateFlow(0)
    val lessonScore: StateFlow<Int> = _lessonScore.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isAnswerChecked = MutableStateFlow(false)
    val isAnswerChecked: StateFlow<Boolean> = _isAnswerChecked.asStateFlow()

    // --- SEEDS AND INITS ---
    init {
        viewModelScope.launch {
            // Seed user config if none exists
            val existingConfig = userDao.getUserConfig()
            val defaultKey = try {
                com.example.BuildConfig.GEMINI_API_KEY
            } catch (e: java.lang.Exception) {
                ""
            }
            if (existingConfig == null) {
                userDao.saveUserConfig(UserConfig(
                    geminiApiKey = defaultKey,
                    isGeminiEnabled = defaultKey.isNotBlank()
                ))
            } else if (existingConfig.geminiApiKey.isBlank() && defaultKey.isNotBlank()) {
                userDao.saveUserConfig(existingConfig.copy(
                    geminiApiKey = defaultKey,
                    isGeminiEnabled = true
                ))
            }

            // Seed Quests
            questDao.getQuestsFlow().first().ifEmpty {
                questDao.saveQuests(
                    listOf(
                        Quest("quest_lessons", "Active Scholar", "Complete 1 dynamic lesson", 1, 0, false, 25, "lessons"),
                        Quest("quest_xp", "XP Accumulator", "Earn 50 XP points today", 50, 0, false, 35, "xp"),
                        Quest("quest_code", "Code Wizard", "Save or Run 1 script in code playground", 1, 0, false, 30, "code")
                    )
                )
            }

            // Seed Achievements
            achievementDao.getAchievementsFlow().first().ifEmpty {
                achievementDao.saveAchievements(
                    listOf(
                        Achievement("linguist_basics", "Polyglot Apprentice", "Selected your first human conversational course", false),
                        Achievement("coder_basics", "Binary Genesis", "Engaged your first programming language path", false),
                        Achievement("streak_star", "Unstoppable Streak", "Engaged lessons continuously across multiple days", false),
                        Achievement("playground_pioneer", "Code Architect", "Created and simulated a script program offline", false)
                    )
                )
            }

            // Seed Local Leaderboard Users
            leaderboardDao.getLeaderboardFlow().first().ifEmpty {
                leaderboardDao.saveLeaderboard(
                    listOf(
                        LeaderboardUser("DuolingoOwl 🦉", 1240, 12, 18),
                        LeaderboardUser("AdaLovelace 💻", 980, 9, 21),
                        LeaderboardUser("GuidoVanRossum 🐍", 850, 8, 14),
                        LeaderboardUser("You (Learner)", 0, 1, 0, isUser = true),
                        LeaderboardUser("GraceHopper 🐜", 720, 7, 5)
                    )
                )
            }

            // Ensure starter Spaced Repetition deck exists
            checkAndSeedSrsDeck("Spanish")
        }
    }

    // --- HUMAN & CODING COURSE SELECTION ACTIONS ---

    fun changeHumanLanguage(newLang: String) {
        viewModelScope.launch {
            val current = userConfig.value
            userDao.saveUserConfig(current.copy(selectedHumanLang = newLang))
            checkAndSeedSrsDeck(newLang)
            unlockAchievement("linguist_basics")
        }
    }

    fun changeProgrammingLanguage(newLang: String) {
        viewModelScope.launch {
            val current = userConfig.value
            userDao.saveUserConfig(current.copy(selectedProgLang = newLang))
            unlockAchievement("coder_basics")
        }
    }

    fun updateTheme(themeName: String) {
        viewModelScope.launch {
            val current = userConfig.value
            userDao.saveUserConfig(current.copy(selectedTheme = themeName))
        }
    }

    fun toggleDyslexicMode(enabled: Boolean) {
        viewModelScope.launch {
            val current = userConfig.value
            userDao.saveUserConfig(current.copy(isDyslexicMode = enabled))
        }
    }

    fun toggleHighContrast(enabled: Boolean) {
        viewModelScope.launch {
            val current = userConfig.value
            userDao.saveUserConfig(current.copy(highContrast = enabled))
        }
    }

    fun setTextScale(scale: Float) {
        viewModelScope.launch {
            val current = userConfig.value
            userDao.saveUserConfig(current.copy(textScale = scale))
        }
    }

    private suspend fun checkAndSeedSrsDeck(lang: String) {
        val existingCards = srsDao.getCardsForLanguageFlow(lang).first()
        if (existingCards.isEmpty()) {
            val templates = SpacedRepetitionEngine.generateStarterCards(lang)
            val cards = templates.map {
                SrsCard(
                    language = lang,
                    prompt = it.prompt,
                    answer = it.answer,
                    info = it.info
                )
            }
            srsDao.insertCards(cards)
        }
    }

    // --- INTERACTIVE LESSON CONTROL PLAYER ---

    fun startLesson(lesson: CourseLesson) {
        _activeLesson.value = lesson
        _exerciseIndex.value = 0
        _userAnswers.value = emptyList()
        _selectedWordOrderList.value = emptyList()
        _lessonScore.value = 0
        _feedbackMessage.value = null
        _isAnswerChecked.value = false
    }

    fun selectUserAnswer(choice: String) {
        _userAnswers.value = listOf(choice)
    }

    fun selectFillWord(word: String) {
        val current = _userAnswers.value.toMutableList()
        if (current.contains(word)) {
            current.remove(word)
        } else {
            current.add(word)
        }
        _userAnswers.value = current
    }

    fun toggleWordInOrder(word: String) {
        val current = _selectedWordOrderList.value.toMutableList()
        if (current.contains(word)) {
            current.remove(word)
        } else {
            current.add(word)
        }
        _selectedWordOrderList.value = current
    }

    fun checkExerciseAnswer() {
        val lesson = _activeLesson.value ?: return
        val currentIdx = _exerciseIndex.value
        if (currentIdx >= lesson.exercises.size) return

        val exercise = lesson.exercises[currentIdx]
        
        val isCorrect = when (exercise.type) {
            ExerciseType.WORD_ORDER -> {
                // List match order
                _selectedWordOrderList.value == exercise.correctAnswers
            }
            else -> {
                // Standard answer text check
                _userAnswers.value.any { answer ->
                    exercise.correctAnswers.any { correct ->
                        answer.trim().lowercase() == correct.trim().lowercase()
                    }
                }
            }
        }

        if (isCorrect) {
            _lessonScore.value += 1
            _feedbackMessage.value = "Correct! Well done. ✨\n${exercise.explanation}"
        } else {
            val correctDisplay = exercise.correctAnswers.joinToString(", ")
            _feedbackMessage.value = "Incorrect. The correct answer is: $correctDisplay.\n\n${exercise.explanation}"
        }
        _isAnswerChecked.value = true
    }

    fun progressNextExercise(onComplete: () -> Unit) {
        _isAnswerChecked.value = false
        _feedbackMessage.value = null
        _userAnswers.value = emptyList()
        _selectedWordOrderList.value = emptyList()

        val lesson = _activeLesson.value ?: return
        val nextIdx = _exerciseIndex.value + 1
        if (nextIdx >= lesson.exercises.size) {
            // Completed whole lesson!
            completeLesson(onComplete)
        } else {
            _exerciseIndex.value = nextIdx
        }
    }

    private fun completeLesson(onComplete: () -> Unit) {
        val lesson = _activeLesson.value ?: return
        viewModelScope.launch {
            val scoreGained = _lessonScore.value
            val totalXPToGrant = scoreGained * 15

            // Track completion to user history DB
            val coursePrefix = if (lesson.id.startsWith("l")) "human_${userConfig.value.selectedHumanLang}" else "prog_${userConfig.value.selectedProgLang}"
            val lessonState = LessonState(
                courseId = coursePrefix,
                unitId = "unit1", // default unit ID for simpler grouping
                lessonId = lesson.id,
                completed = true,
                score = scoreGained
            )
            lessonDao.saveLessonState(lessonState)

            // Grant XP and compute level ups
            val user = userConfig.value
            val currentXP = user.xp + totalXPToGrant
            // simple level progression: 100 XP per level
            val computedLevel = (currentXP / 100) + 1
            
            // Check streak increments
            val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            var newStreak = user.streak
            if (user.lastActiveDate.isEmpty()) {
                newStreak = 1
            } else if (user.lastActiveDate != currentDate) {
                // if active yesterday, increment streak. Else if older, keep streak or reset.
                // Keeping streak simple - daily progression increments
                newStreak = user.streak + 1
            }

            val updatedUser = user.copy(
                xp = currentXP,
                level = computedLevel,
                streak = newStreak,
                lastActiveDate = currentDate
            )
            userDao.saveUserConfig(updatedUser)

            // Sync user back inside the friends leaderboard
            val board = leaderboardDao.getLeaderboardFlow().first()
            val updatedBoard = board.map {
                if (it.isUser) {
                    it.copy(xp = currentXP, level = computedLevel, streak = newStreak)
                } else {
                    it
                }
            }
            leaderboardDao.saveLeaderboard(updatedBoard)

            // Progress active Quests
            progressQuest("lessons", 1)
            progressQuest("xp", totalXPToGrant)

            // Streak achievements checks
            if (newStreak >= 3) {
                unlockAchievement("streak_star")
            }

            _activeLesson.value = null
            onComplete()
        }
    }

    // --- SPACED REPETITION STUDY AND SUBMIT CARD ---

    fun saveUserConfig(config: UserConfig) {
        viewModelScope.launch {
            userDao.saveUserConfig(config)
        }
    }

    fun rateSrsCard(card: SrsCard, qualityScore: Int) {
        viewModelScope.launch {
            val update = SpacedRepetitionEngine.calculateNextReview(
                quality = qualityScore,
                prevInterval = card.interval,
                prevRepetitions = card.repetitions,
                prevEasinessFactor = card.easinessFactor
            )
            val updatedCard = card.copy(
                interval = update.interval,
                repetitions = update.repetitions,
                easinessFactor = update.easinessFactor,
                nextReviewMs = update.nextReviewMs
            )
            srsDao.insertCard(updatedCard)
        }
    }

    // --- CODE PLAYGROUND ACTIONS ---

    fun executeCodeInPlayground(language: String, code: String, onCompleted: (CodeSimulator.ExecutionResult) -> Unit) {
        viewModelScope.launch {
            val result = CodeSimulator.evaluateCode(language, code)
            progressQuest("code", 1)
            onCompleted(result)
        }
    }

    fun saveProject(title: String, code: String, language: String) {
        viewModelScope.launch {
            val proj = SavedProject(
                projectName = title,
                language = language,
                code = code,
                lastSavedMs = System.currentTimeMillis()
            )
            projectDao.saveProject(proj)
            unlockAchievement("playground_pioneer")
        }
    }

    fun deleteProject(id: Int) {
        viewModelScope.launch {
            projectDao.deleteProject(id)
        }
    }

    // --- QUESTS PROGRESS UPDATE ENGINE ---

    private fun progressQuest(type: String, addition: Int) {
        viewModelScope.launch {
            val currentQuests = questDao.getQuestsFlow().first()
            val updated = currentQuests.map { q ->
                if (q.questType == type && !q.completed) {
                    val newVal = q.currentValue + addition
                    val target = q.targetValue
                    val isDone = newVal >= target
                    val actualVal = if (isDone) target else newVal
                    
                    if (isDone) {
                        // Grant extra reward XP point
                        val user = userConfig.value
                        val bonusXP = user.xp + q.xpReward
                        val level = (bonusXP / 100) + 1
                        val updatedUser = user.copy(xp = bonusXP, level = level)
                        userDao.saveUserConfig(updatedUser)
                    }
                    q.copy(currentValue = actualVal, completed = isDone)
                } else {
                    q
                }
            }
            questDao.saveQuests(updated)
        }
    }

    fun resetDailyQuests() {
        viewModelScope.launch {
            questDao.saveQuests(
                listOf(
                    Quest("quest_lessons", "Active Scholar", "Complete 1 dynamic lesson", 1, 0, false, 25, "lessons"),
                    Quest("quest_xp", "XP Accumulator", "Earn 50 XP points today", 50, 0, false, 35, "xp"),
                    Quest("quest_code", "Code Wizard", "Save or Run 1 script in code playground", 1, 0, false, 30, "code")
                )
            )
        }
    }

    // --- UNLOCK ACHIEVEMENTS HANDLER ---

    private suspend fun unlockAchievement(id: String) {
        val currTime = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date())
        achievementDao.unlockAchievement(id, currTime)
    }

    // --- RESTORE DATA / IMPORTS EXPORTS RESET UTILITIES ---

    fun resetProgressData() {
        viewModelScope.launch {
            db.clearAllTables()
            userDao.saveUserConfig(UserConfig())
            resetDailyQuests()
            // clear and re-seed
            srsDao.clearAllCards()
            checkAndSeedSrsDeck("Spanish")
            // Seed Local Leaderboard Users again
            leaderboardDao.saveLeaderboard(
                listOf(
                    LeaderboardUser("DuolingoOwl 🦉", 1240, 12, 18),
                    LeaderboardUser("AdaLovelace 💻", 980, 9, 21),
                    LeaderboardUser("GuidoVanRossum 🐍", 850, 8, 14),
                    LeaderboardUser("You (Learner)", 0, 1, 0, isUser = true),
                    LeaderboardUser("GraceHopper 🐜", 720, 7, 5)
                )
            )
            achievementDao.saveAchievements(
                listOf(
                    Achievement("linguist_basics", "Polyglot Apprentice", "Selected your first human conversational course", false),
                    Achievement("coder_basics", "Binary Genesis", "Engaged your first programming language path", false),
                    Achievement("streak_star", "Unstoppable Streak", "Engaged lessons continuously across multiple days", false),
                    Achievement("playground_pioneer", "Code Architect", "Created and simulated a script program offline", false)
                )
            )
        }
    }
}
