package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiGeneratedQuizItem
import com.example.ai.BacAiService
import com.example.ai.InteractiveAnswerEvaluation
import com.example.ai.TeacherResearchResult
import com.example.ai.WorkshopDiffProposal
import com.example.data.AvatarAccessory
import com.example.data.AvatarHairStyle
import com.example.data.AvatarOutfitColor
import com.example.data.AvatarSkinTone
import com.example.data.BacBadge
import com.example.data.BacDataStore
import com.example.data.BacStream
import com.example.data.CharacterSkin
import com.example.data.CharacterState
import com.example.data.DailyStage
import com.example.data.DailyTask
import com.example.data.EnergyMode
import com.example.data.ExamAttempt
import com.example.data.Flashcard
import com.example.data.LeaderboardEntry
import com.example.data.LessonProgress
import com.example.data.LoungeStatus
import com.example.data.PomodoroSession
import com.example.data.ReviewStatus
import com.example.data.ServerLoungeMember
import com.example.data.StudySite
import com.example.data.TutorDifficulty
import com.example.data.TutorLanguage
import com.example.data.TutorPersona
import com.example.data.TutorStyle
import com.example.data.TutorUnlockedMode
import com.example.data.UserProfile
import com.example.data.streakXpMultiplier
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "BacViewModel"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

sealed interface AiUiState<out T> {
    data object Idle : AiUiState<Nothing>
    data object Loading : AiUiState<Nothing>
    data class Success<T>(val data: T) : AiUiState<T>
    data class Error(val message: String) : AiUiState<Nothing>
}

data class TeacherChatMessage(
    val id: String,
    val question: String,
    val subject: String,
    val personaName: String,
    val personaEmoji: String,
    val personaId: String,
    val result: TeacherResearchResult
)

data class PomodoroTimerState(
    val durationMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val running: Boolean = false,
    val focusMode: Boolean = false,
    val selectedSubject: String = "الرياضيات"
)

class BacViewModel(
    private val repository: BacDataStore,
    private val aiService: BacAiService,
    val currentUserId: String,
    initialDisplayName: String
) : ViewModel() {

    val isCloudSynced: Boolean = repository.isCloudSynced

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private fun <T> Flow<T>.toSafeStateFlow(fallbackMessage: String): StateFlow<DataUiState<T>> =
        map<T, DataUiState<T>> { DataUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, fallbackMessage, root)
                emit(DataUiState.Error(root.localizedMessage ?: fallbackMessage))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = DataUiState.Loading
            )

    val profileState: StateFlow<DataUiState<UserProfile?>> =
        repository.observeProfile(currentUserId).toSafeStateFlow("تعذر تحميل الملف الشخصي")

    val tasksState: StateFlow<DataUiState<List<DailyTask>>> =
        repository.observeTasks(currentUserId).toSafeStateFlow("تعذر تحميل مهام اليوم")

    val lessonProgressState: StateFlow<DataUiState<List<LessonProgress>>> =
        repository.observeLessonProgress(currentUserId).toSafeStateFlow("تعذر تحميل تقدم الدروس")

    val flashcardsState: StateFlow<DataUiState<List<Flashcard>>> =
        repository.observeFlashcards(currentUserId).toSafeStateFlow("تعذر تحميل بطاقات المراجعة")

    val pomodoroSessionsState: StateFlow<DataUiState<List<PomodoroSession>>> =
        repository.observePomodoroSessions(currentUserId).toSafeStateFlow("تعذر تحميل سجل الجلسات")

    val examAttemptsState: StateFlow<DataUiState<List<ExamAttempt>>> =
        repository.observeExamAttempts(currentUserId).toSafeStateFlow("تعذر تحميل نتائج الامتحانات")

    val studySitesState: StateFlow<DataUiState<List<StudySite>>> =
        repository.observeStudySites(currentUserId).toSafeStateFlow("تعذر تحميل المواقع المحفوظة")

    val leaderboardState: StateFlow<DataUiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard(currentUserId).toSafeStateFlow("تعذر تحميل لوحة المتصدرين")

    val tutorPersonasState: StateFlow<DataUiState<List<TutorPersona>>> =
        repository.observeTutorPersonas(currentUserId).toSafeStateFlow("تعذر تحميل شخصيات الأساتذة")

    val characterState: StateFlow<DataUiState<CharacterState?>> =
        repository.observeCharacterState(currentUserId).toSafeStateFlow("تعذر تحميل بيانات شخصيتك")

    val serverLoungeState: StateFlow<DataUiState<List<ServerLoungeMember>>> =
        repository.observeServerLounge(currentUserId).toSafeStateFlow("تعذر تحميل صالة الاستراحة")

    private val _selectedPersonaId = MutableStateFlow<String?>(null)
    val selectedPersonaId: StateFlow<String?> = _selectedPersonaId.asStateFlow()

    private val _activePersonaModeId = MutableStateFlow(TutorUnlockedMode.QUICK_REVIEW.id)
    val activePersonaModeId: StateFlow<String> = _activePersonaModeId.asStateFlow()

    private var starterPersonaSeeded = false

    // --- AI STATES ---
    private val _teacherHistory = MutableStateFlow<List<TeacherChatMessage>>(emptyList())
    val teacherHistory: StateFlow<List<TeacherChatMessage>> = _teacherHistory.asStateFlow()

    private val _teacherUiState = MutableStateFlow<AiUiState<TeacherResearchResult>>(AiUiState.Idle)
    val teacherUiState: StateFlow<AiUiState<TeacherResearchResult>> = _teacherUiState.asStateFlow()

    private val _interactiveEvaluations = MutableStateFlow<Map<String, AiUiState<InteractiveAnswerEvaluation>>>(emptyMap())
    val interactiveEvaluations: StateFlow<Map<String, AiUiState<InteractiveAnswerEvaluation>>> = _interactiveEvaluations.asStateFlow()

    private val _diagnosticState = MutableStateFlow<AiUiState<List<AiGeneratedQuizItem>>>(AiUiState.Idle)
    val diagnosticState: StateFlow<AiUiState<List<AiGeneratedQuizItem>>> = _diagnosticState.asStateFlow()

    private val _diagnosticSubject = MutableStateFlow<String>("")
    val diagnosticSubject: StateFlow<String> = _diagnosticSubject.asStateFlow()

    private val _lessonQuizState = MutableStateFlow<AiUiState<List<AiGeneratedQuizItem>>>(AiUiState.Idle)
    val lessonQuizState: StateFlow<AiUiState<List<AiGeneratedQuizItem>>> = _lessonQuizState.asStateFlow()

    private val _generatedHtmlState = MutableStateFlow<AiUiState<String>>(AiUiState.Idle)
    val generatedHtmlState: StateFlow<AiUiState<String>> = _generatedHtmlState.asStateFlow()

    private val _workshopDiffState = MutableStateFlow<AiUiState<WorkshopDiffProposal>>(AiUiState.Idle)
    val workshopDiffState: StateFlow<AiUiState<WorkshopDiffProposal>> = _workshopDiffState.asStateFlow()

    // --- POMODORO TIMER ---
    private val _timerState = MutableStateFlow(PomodoroTimerState())
    val timerState: StateFlow<PomodoroTimerState> = _timerState.asStateFlow()
    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureProfileInitialized(currentUserId, initialDisplayName)
                .onFailure { _bannerMessage.value = "تعذر تهيئة الملف السحابي: ${it.localizedMessage}" }
            repository.ensureCharacterInitialized(currentUserId, currentProfileOrDefault())
        }
        viewModelScope.launch {
            tutorPersonasState.collect { st ->
                if (st is DataUiState.Success) {
                    val list = st.data
                    if (list.isEmpty() && !starterPersonaSeeded) {
                        starterPersonaSeeded = true
                        repository.createTutorPersona(
                            userId = currentUserId,
                            name = "الأستاذ أمين",
                            avatarEmoji = "🧑‍🏫",
                            style = TutorStyle.SOCRATIC,
                            language = TutorLanguage.AR_DARIJA_LIGHT,
                            difficulty = TutorDifficulty.STANDARD,
                            specialties = listOf("الرياضيات", "الفيزياء"),
                            tone = "صبور ومشجّع",
                            signature = "يسأل دائماً: واش راك فهمت من هذا؟",
                            memoryEnabled = true,
                            memorySummary = ""
                        ).onSuccess { newId ->
                            _selectedPersonaId.value = newId
                        }
                    } else if (list.isNotEmpty() && (_selectedPersonaId.value == null || list.none { it.id == _selectedPersonaId.value })) {
                        _selectedPersonaId.value = list.first().id
                    }
                }
            }
        }
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun currentProfileOrDefault(): UserProfile =
        (profileState.value as? DataUiState.Success)?.data ?: UserProfile(userId = currentUserId)

    fun currentCharacterOrDefault(): CharacterState =
        (characterState.value as? DataUiState.Success)?.data ?: CharacterState()

    // --- ANIMATED CHARACTER, SKINS SHOP & BREAK LOUNGE ---

    fun buyOrEquipSkin(skin: CharacterSkin) {
        val currentChar = currentCharacterOrDefault()
        val alreadyOwned = skin.id in currentChar.ownedSkins
        viewModelScope.launch {
            repository.purchaseAndEquipSkin(
                userId = currentUserId,
                profile = currentProfileOrDefault(),
                currentCharacter = currentChar,
                skin = skin
            ).onSuccess {
                _bannerMessage.value = if (alreadyOwned) {
                    "تم ارتداء سكن «${skin.nameAr}» ${skin.badgeEmoji}"
                } else {
                    "مبروك! اشتريت سكن «${skin.nameAr}» بـ ${skin.priceCoins} عملة ${skin.badgeEmoji}"
                }
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "تعذر شراء السكن"
            }
        }
    }

    fun saveCharacterCustomization(
        equippedSkinId: String,
        hairStyle: AvatarHairStyle,
        skinTone: AvatarSkinTone,
        outfitColor: AvatarOutfitColor,
        accessory: AvatarAccessory,
        motto: String,
        loungeStatus: LoungeStatus
    ) {
        viewModelScope.launch {
            repository.saveCharacterCustomization(
                userId = currentUserId,
                profile = currentProfileOrDefault(),
                currentCharacter = currentCharacterOrDefault(),
                equippedSkinId = equippedSkinId,
                hairStyle = hairStyle,
                skinTone = skinTone,
                outfitColor = outfitColor,
                accessory = accessory,
                motto = motto,
                loungeStatus = loungeStatus
            ).onSuccess {
                _bannerMessage.value = "تم حفظ شخصيتك وتحديث ظهورك في السيرفر! ✨"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "تعذر حفظ تعديلات الشخصية"
            }
        }
    }

    fun setLoungeStatus(status: LoungeStatus) {
        viewModelScope.launch {
            repository.setLoungeStatus(
                userId = currentUserId,
                profile = currentProfileOrDefault(),
                currentCharacter = currentCharacterOrDefault(),
                status = status
            ).onSuccess {
                _bannerMessage.value = if (status == LoungeStatus.BREAK) {
                    "أنت الآن في صالة الاستراحة ☕ يمكنك رؤية شخصيات زملائك في السيرفر!"
                } else {
                    "تم تحويل حالتك إلى: يراجع الآن 📚"
                }
            }.onFailure {
                _bannerMessage.value = it.localizedMessage
            }
        }
    }

    fun cheerServerMember(member: ServerLoungeMember) {
        if (!isCloudSynced) {
            _bannerMessage.value = "سجّل بحساب Google لتشجيع زملائك في السيرفر المباشر!"
            return
        }
        viewModelScope.launch {
            repository.cheerLoungeMember(member)
                .onSuccess { _bannerMessage.value = "أرسلت تحية تشجيع إلى ${member.displayName} 👏" }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "تعذر إرسال التحية" }
        }
    }

    private fun withStreakBonus(baseXp: Long): Long {
        val mult = streakXpMultiplier(currentProfileOrDefault().streakDays)
        return (baseXp * mult).toLong().coerceAtLeast(baseXp)
    }

    fun activePersonaOrDefault(): TutorPersona {
        val list = (tutorPersonasState.value as? DataUiState.Success)?.data.orEmpty()
        return list.firstOrNull { it.id == _selectedPersonaId.value }
            ?: list.firstOrNull()
            ?: TutorPersona(id = "default_amin")
    }

    // --- TUTOR PERSONAS CRUD & MEMORY ---

    fun selectPersona(personaId: String) {
        _selectedPersonaId.value = personaId
        val persona = (tutorPersonasState.value as? DataUiState.Success)?.data
            ?.firstOrNull { it.id == personaId }
        if (persona != null && _activePersonaModeId.value !in persona.unlockedModes) {
            _activePersonaModeId.value = TutorUnlockedMode.QUICK_REVIEW.id
        }
    }

    fun selectPersonaMode(modeId: String) {
        val persona = activePersonaOrDefault()
        if (modeId in persona.unlockedModes) {
            _activePersonaModeId.value = modeId
        } else {
            val needed = TutorUnlockedMode.fromId(modeId)?.requiredBond ?: 2L
            _bannerMessage.value = "يُفتح هذا الوضع عند مستوى الرابطة $needed مع ${persona.name}"
        }
    }

    fun createPersona(
        name: String,
        avatarEmoji: String,
        style: TutorStyle,
        language: TutorLanguage,
        difficulty: TutorDifficulty,
        specialties: List<String>,
        tone: String,
        signature: String,
        memoryEnabled: Boolean
    ) {
        viewModelScope.launch {
            repository.createTutorPersona(
                userId = currentUserId,
                name = name,
                avatarEmoji = avatarEmoji,
                style = style,
                language = language,
                difficulty = difficulty,
                specialties = specialties,
                tone = tone,
                signature = signature,
                memoryEnabled = memoryEnabled
            ).onSuccess { newId ->
                _selectedPersonaId.value = newId
                _bannerMessage.value = "تم إنشاء شخصية «$name» بنجاح!"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "تعذر إنشاء شخصية الأستاذ"
            }
        }
    }

    fun updatePersona(
        personaId: String,
        name: String,
        avatarEmoji: String,
        style: TutorStyle,
        language: TutorLanguage,
        difficulty: TutorDifficulty,
        specialties: List<String>,
        tone: String,
        signature: String,
        memoryEnabled: Boolean,
        memorySummary: String
    ) {
        viewModelScope.launch {
            repository.updateTutorPersona(
                userId = currentUserId,
                personaId = personaId,
                name = name,
                avatarEmoji = avatarEmoji,
                style = style,
                language = language,
                difficulty = difficulty,
                specialties = specialties,
                tone = tone,
                signature = signature,
                memoryEnabled = memoryEnabled,
                memorySummary = memorySummary
            ).onSuccess {
                _bannerMessage.value = "تم تحديث إعدادات «$name»"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "تعذر تحديث شخصية الأستاذ"
            }
        }
    }

    fun updatePersonaMemory(personaId: String, memoryEnabled: Boolean, memorySummary: String) {
        viewModelScope.launch {
            repository.updatePersonaMemory(currentUserId, personaId, memoryEnabled, memorySummary)
                .onSuccess {
                    _bannerMessage.value = if (memorySummary.isBlank()) "تم مسح ذاكرة الشخصية بنجاح" else "تم حفظ الذاكرة"
                }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun deletePersona(personaId: String) {
        viewModelScope.launch {
            repository.deleteTutorPersona(currentUserId, personaId)
                .onSuccess { _bannerMessage.value = "تم حذف شخصية الأستاذ" }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    // --- PROFILE & WORKSHOP ---

    fun selectStream(stream: BacStream) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, streamId = stream.id)
                .onSuccess { _bannerMessage.value = "تم تحديث الشعبة إلى ${stream.titleAr}" }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "تعذر حفظ الشعبة" }
        }
    }

    fun setEnergyMode(mode: EnergyMode) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, energyMode = mode.id)
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "تعذر حفظ وضع الطاقة" }
        }
    }

    fun toggleNightBeforeMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, nightBeforeMode = enabled)
                .onSuccess {
                    _bannerMessage.value = if (enabled) "تم تفعيل وضع ليلة الامتحان (ملخص 20 دقيقة)" else "تم إيقاف وضع ليلة الامتحان"
                }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun setAccentTheme(themeId: String) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, accentTheme = themeId)
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    // --- DAILY TASKS ---

    fun addTask(title: String, subject: String, stage: DailyStage, energyTag: EnergyMode) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addTask(currentUserId, title, subject, stage, energyTag)
                .onSuccess { _bannerMessage.value = "تمت إضافة المهمة إلى ${stage.labelAr}" }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "تعذر إضافة المهمة" }
        }
    }

    fun toggleTask(task: DailyTask) {
        val nextDone = !task.done
        viewModelScope.launch {
            repository.toggleTaskDone(currentUserId, task.id, nextDone)
                .onSuccess {
                    if (nextDone) {
                        val xp = withStreakBonus(20L)
                        repository.awardXpAndStats(currentUserId, currentProfileOrDefault(), xpDelta = xp)
                        repository.awardCoins(currentUserId, currentCharacterOrDefault(), coinsDelta = 25L)
                        _bannerMessage.value = "مهمة مكتملة! +$xp XP و +25 عملة سكنات 🪙"
                    }
                }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun carryOverUnfinishedTasks(tasks: List<DailyTask>) {
        val pending = tasks.filter { !it.done }
        if (pending.isEmpty()) {
            _bannerMessage.value = "أحسنت! لا توجد مهام متأخرة للترحيل."
            return
        }
        viewModelScope.launch {
            pending.forEach { task ->
                val nextStage = when (DailyStage.fromId(task.stage)) {
                    DailyStage.MORNING -> DailyStage.AFTERNOON
                    DailyStage.AFTERNOON -> DailyStage.EVENING
                    DailyStage.EVENING -> DailyStage.MORNING
                }
                repository.carryOverTask(currentUserId, task.id, nextStage)
            }
            _bannerMessage.value = "تم ترحيل ${pending.size} مهام غير مكتملة إلى المرحلة التالية."
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(currentUserId, taskId)
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    // --- LESSON PROGRESS ---

    fun updateLessonProgress(
        lessonId: String,
        subject: String,
        favorite: Boolean,
        reviewStatus: ReviewStatus,
        quizAccuracy: Long,
        attempts: Long
    ) {
        viewModelScope.launch {
            repository.saveLessonProgress(
                currentUserId, lessonId, subject, favorite, reviewStatus, quizAccuracy, attempts
            ).onSuccess {
                if (reviewStatus == ReviewStatus.MASTERED) {
                    val xp = withStreakBonus(50L)
                    repository.awardXpAndStats(currentUserId, currentProfileOrDefault(), xpDelta = xp)
                    repository.awardCoins(currentUserId, currentCharacterOrDefault(), coinsDelta = 50L)
                    _bannerMessage.value = "إتقان درس! +$xp XP و +50 عملة سكنات 🏅"
                }
            }.onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    // --- FLASHCARDS ---

    fun addFlashcard(subject: String, front: String, back: String) {
        viewModelScope.launch {
            repository.addFlashcard(currentUserId, subject, front, back)
                .onSuccess { _bannerMessage.value = "تمت إضافة البطاقة إلى جدول التباعد الزمني" }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun reviewFlashcard(card: Flashcard, remembered: Boolean) {
        viewModelScope.launch {
            repository.reviewFlashcard(currentUserId, card, remembered)
                .onSuccess {
                    if (remembered) {
                        repository.awardXpAndStats(currentUserId, currentProfileOrDefault(), xpDelta = 15L)
                    }
                }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun deleteFlashcard(cardId: String) {
        viewModelScope.launch {
            repository.deleteFlashcard(currentUserId, cardId)
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    // --- POMODORO TIMER ---

    fun setPomodoroDuration(minutes: Int) {
        if (_timerState.value.running) return
        _timerState.value = _timerState.value.copy(
            durationMinutes = minutes,
            remainingSeconds = minutes * 60
        )
    }

    fun setPomodoroSubject(subject: String) {
        _timerState.value = _timerState.value.copy(selectedSubject = subject)
    }

    fun toggleFocusMode(enabled: Boolean) {
        _timerState.value = _timerState.value.copy(focusMode = enabled)
    }

    fun togglePomodoroRunning() {
        val current = _timerState.value
        if (current.running) {
            timerJob?.cancel()
            _timerState.value = current.copy(running = false)
        } else {
            _timerState.value = current.copy(running = true)
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (_timerState.value.remainingSeconds > 0 && _timerState.value.running) {
                    delay(1000L)
                    _timerState.value = _timerState.value.copy(
                        remainingSeconds = (_timerState.value.remainingSeconds - 1).coerceAtLeast(0)
                    )
                }
                if (_timerState.value.remainingSeconds == 0 && _timerState.value.running) {
                    completePomodoroSession()
                }
            }
        }
    }

    fun resetPomodoro() {
        timerJob?.cancel()
        val mins = _timerState.value.durationMinutes
        _timerState.value = _timerState.value.copy(
            running = false,
            remainingSeconds = mins * 60
        )
    }

    fun completePomodoroSession() {
        timerJob?.cancel()
        val st = _timerState.value
        val mins = st.durationMinutes.toLong().coerceAtLeast(5L)
        val xp = mins * 2L + if (st.focusMode) 20L else 0L
        _timerState.value = st.copy(running = false, remainingSeconds = st.durationMinutes * 60)
        viewModelScope.launch {
            repository.logPomodoroSession(currentUserId, st.selectedSubject, mins, xp, st.focusMode)
                .onSuccess {
                    repository.awardXpAndStats(
                        currentUserId,
                        currentProfileOrDefault(),
                        xpDelta = xp,
                        focusMinutesDelta = mins
                    )
                    repository.awardCoins(currentUserId, currentCharacterOrDefault(), coinsDelta = 30L)
                    repository.setLoungeStatus(currentUserId, currentProfileOrDefault(), currentCharacterOrDefault(), LoungeStatus.BREAK)
                    _bannerMessage.value = "أحسنت! +$xp XP و +30 عملة سكنات 🪙 — يمكنك دخول الاستراحة الآن ☕"
                }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    // --- EXAM SIMULATOR ---

    fun submitExamAttempt(
        examId: String,
        subject: String,
        year: Int,
        scoreOutOf20: Double,
        correctCount: Int,
        totalCount: Int,
        weakTopics: List<String>,
        durationSeconds: Long
    ) {
        viewModelScope.launch {
            repository.recordExamAttempt(
                currentUserId, examId, subject, year, scoreOutOf20,
                correctCount, totalCount, weakTopics, durationSeconds
            ).onSuccess {
                val baseXp = if (scoreOutOf20 >= 10.0) 100L else (scoreOutOf20 * 5).toLong().coerceAtLeast(25L)
                val earnedXp = withStreakBonus(baseXp)
                repository.awardXpAndStats(currentUserId, currentProfileOrDefault(), xpDelta = earnedXp)
                repository.awardCoins(currentUserId, currentCharacterOrDefault(), coinsDelta = 60L)
                _bannerMessage.value = "تم حفظ نتيجة الامتحان (%.1f / 20) +$earnedXp XP و +60 عملة 🪙".format(scoreOutOf20)
            }.onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    // --- AI FEATURES (FIREBASE AI LOGIC + CUSTOM PERSONA LOOP) ---

    fun askTeacher(question: String, subjectHint: String) {
        val clean = question.trim()
        if (clean.isEmpty()) return
        val profile = currentProfileOrDefault()
        val stream = BacStream.fromId(profile.streamId)
        val persona = activePersonaOrDefault()
        val modeId = _activePersonaModeId.value
        viewModelScope.launch {
            _teacherUiState.value = AiUiState.Loading
            try {
                val res = aiService.askResearchTeacher(
                    question = clean,
                    streamTitleAr = stream.titleAr,
                    subjectHint = subjectHint,
                    studentName = profile.displayName,
                    persona = persona,
                    activeModeId = modeId
                )
                _teacherUiState.value = AiUiState.Success(res)
                _teacherHistory.value = listOf(
                    TeacherChatMessage(
                        id = System.currentTimeMillis().toString(),
                        question = clean,
                        subject = subjectHint,
                        personaName = persona.name,
                        personaEmoji = persona.avatarEmoji,
                        personaId = persona.id,
                        result = res
                    )
                ) + _teacherHistory.value
                if (persona.id.isNotBlank() && persona.id != "default_amin") {
                    repository.recordPersonaInteraction(currentUserId, persona).onSuccess { updated ->
                        if (updated.bondLevel > persona.bondLevel) {
                            _bannerMessage.value = "ارتفعت الرابطة مع ${persona.name} إلى المستوى ${updated.bondLevel}! ✨"
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Teacher AI timed out", e)
                _teacherUiState.value = AiUiState.Error("استغرق الأستاذ الباحث وقتاً طويلاً. يرجى المحاولة مجدداً.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Teacher AI failed", e)
                _teacherUiState.value = AiUiState.Error(e.localizedMessage ?: "تعذر الاتصال بالأستاذ الذكي.")
            }
        }
    }

    fun submitInteractiveAnswer(message: TeacherChatMessage, studentAnswer: String) {
        val clean = studentAnswer.trim()
        if (clean.isEmpty()) return
        val profile = currentProfileOrDefault()
        val stream = BacStream.fromId(profile.streamId)
        val persona = activePersonaOrDefault()
        viewModelScope.launch {
            _interactiveEvaluations.value = _interactiveEvaluations.value + (message.id to AiUiState.Loading)
            try {
                val eval = aiService.evaluateInteractiveAnswer(
                    persona = persona,
                    studentName = profile.displayName,
                    streamTitleAr = stream.titleAr,
                    subject = message.subject,
                    interactiveQuestion = message.result.interactiveQuestionAr,
                    studentAnswer = clean
                )
                _interactiveEvaluations.value = _interactiveEvaluations.value + (message.id to AiUiState.Success(eval))
                if (eval.isCorrect) {
                    val diff = TutorDifficulty.fromId(persona.difficulty)
                    val earnedXp = withStreakBonus(5L * diff.xpWeight)
                    repository.awardXpAndStats(currentUserId, profile, xpDelta = earnedXp)
                    _bannerMessage.value = "إجابة صحيحة! +$earnedXp XP 🎯"
                }
                if (persona.id.isNotBlank() && persona.id != "default_amin") {
                    repository.recordPersonaInteraction(currentUserId, persona)
                }
            } catch (e: TimeoutCancellationException) {
                _interactiveEvaluations.value = _interactiveEvaluations.value +
                    (message.id to AiUiState.Error("انتهت مهلة التصحيح. حاول مجدداً."))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Interactive grading failed", e)
                _interactiveEvaluations.value = _interactiveEvaluations.value +
                    (message.id to AiUiState.Error(e.localizedMessage ?: "تعذر تصحيح الإجابة."))
            }
        }
    }

    fun appendNoteToPersonaMemory(note: String) {
        val persona = activePersonaOrDefault()
        if (persona.id.isBlank() || persona.id == "default_amin") return
        if (!persona.memoryEnabled) {
            _bannerMessage.value = "ذاكرة الشخصية متوقفة. فعّلها أولاً من إعدادات الأستاذ."
            return
        }
        val merged = if (persona.memorySummary.isBlank()) {
            note.trim().take(1000)
        } else {
            "${persona.memorySummary.trim()} • ${note.trim()}".takeLast(1000)
        }
        updatePersonaMemory(persona.id, true, merged)
    }

    fun startQuickDiagnostic(subject: String) {
        val stream = BacStream.fromId(currentProfileOrDefault().streamId)
        val persona = activePersonaOrDefault()
        _diagnosticSubject.value = subject
        viewModelScope.launch {
            _diagnosticState.value = AiUiState.Loading
            try {
                val items = aiService.generateQuickDiagnostic(persona, subject, stream.titleAr)
                _diagnosticState.value = AiUiState.Success(items)
            } catch (e: TimeoutCancellationException) {
                _diagnosticState.value = AiUiState.Error("انتهت مهلة التشخيص السريع. حاول مجدداً.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Diagnostic generation failed", e)
                _diagnosticState.value = AiUiState.Error(e.localizedMessage ?: "تعذر إنشاء التشخيص السريع.")
            }
        }
    }

    fun completeQuickDiagnostic(subject: String, correctCount: Int, totalCount: Int, saveToMemory: Boolean) {
        val levelAr = when {
            correctCount >= 3 -> "متقدم (مستوى البكالوريا)"
            correctCount == 2 -> "جيد (مستوى المنهاج)"
            else -> "يحتاج تأسيس ودعم في $subject"
        }
        val xp = withStreakBonus(25L)
        viewModelScope.launch {
            repository.awardXpAndStats(currentUserId, currentProfileOrDefault(), xpDelta = xp)
            val persona = activePersonaOrDefault()
            if (persona.id.isNotBlank() && persona.id != "default_amin") {
                val note = if (saveToMemory && persona.memoryEnabled) {
                    "تشخيص $subject ($correctCount/$totalCount): $levelAr"
                } else null
                repository.recordPersonaInteraction(currentUserId, persona, appendedMemoryNote = note)
            }
            _diagnosticState.value = AiUiState.Idle
            _bannerMessage.value = "تم التشخيص ($correctCount/$totalCount): $levelAr • +$xp XP"
        }
    }

    fun dismissDiagnostic() {
        _diagnosticState.value = AiUiState.Idle
    }

    fun computeBadges(
        profile: UserProfile,
        lessonProgress: List<LessonProgress>,
        examAttempts: List<ExamAttempt>,
        personas: List<TutorPersona>
    ): List<BacBadge> {
        val mastered = lessonProgress.count { it.reviewStatus == ReviewStatus.MASTERED.id }
        val maxBond = personas.maxOfOrNull { it.bondLevel } ?: 1L
        return listOf(
            BacBadge(
                id = "badge_master_lesson",
                titleAr = "سيد الدروس",
                subtitleAr = "إتقان أول درس في المنهاج",
                emoji = "📘",
                unlocked = mastered >= 1,
                progressText = "$mastered/1"
            ),
            BacBadge(
                id = "badge_streak_7",
                titleAr = "7 أيام متواصلة",
                subtitleAr = "مضاعف XP ×1.35",
                emoji = "🔥",
                unlocked = profile.streakDays >= 7L,
                progressText = "${profile.streakDays}/7"
            ),
            BacBadge(
                id = "badge_first_exam",
                titleAr = "أول امتحان تجريبي",
                subtitleAr = "إتمام محاكي البكالوريا",
                emoji = "🎯",
                unlocked = examAttempts.isNotEmpty(),
                progressText = "${examAttempts.size}/1"
            ),
            BacBadge(
                id = "badge_bond_3",
                titleAr = "رفيق الأستاذ",
                subtitleAr = "رابطة المستوى 3 (فتح وضع الامتحان)",
                emoji = "🤝",
                unlocked = maxBond >= 3L,
                progressText = "$maxBond/3"
            ),
            BacBadge(
                id = "badge_focus_100",
                titleAr = "بطل التركيز",
                subtitleAr = "100 دقيقة بومودورو",
                emoji = "⏱️",
                unlocked = profile.totalFocusMinutes >= 100L,
                progressText = "${profile.totalFocusMinutes}/100 د"
            )
        )
    }

    fun generateQuizForLesson(lessonTitle: String, subject: String, summary: String) {
        val stream = BacStream.fromId(currentProfileOrDefault().streamId)
        viewModelScope.launch {
            _lessonQuizState.value = AiUiState.Loading
            try {
                val quiz = aiService.generateLessonQuiz(lessonTitle, subject, stream.titleAr, summary)
                _lessonQuizState.value = AiUiState.Success(quiz)
            } catch (e: TimeoutCancellationException) {
                _lessonQuizState.value = AiUiState.Error("انتهت مهلة توليد الاختبار. حاول مجدداً.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                _lessonQuizState.value = AiUiState.Error(e.localizedMessage ?: "تعذر توليد الاختبار.")
            }
        }
    }

    fun resetLessonQuiz() {
        _lessonQuizState.value = AiUiState.Idle
    }

    fun generateStudySite(topic: String, subject: String) {
        val clean = topic.trim()
        if (clean.isEmpty()) return
        val stream = BacStream.fromId(currentProfileOrDefault().streamId)
        viewModelScope.launch {
            _generatedHtmlState.value = AiUiState.Loading
            try {
                val html = aiService.generateStudySiteHtml(clean, subject, stream.titleAr)
                _generatedHtmlState.value = AiUiState.Success(html)
            } catch (e: TimeoutCancellationException) {
                _generatedHtmlState.value = AiUiState.Error("انتهت مهلة بناء صفحة المراجعة. حاول مجدداً.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Site builder failed", e)
                _generatedHtmlState.value = AiUiState.Error(e.localizedMessage ?: "تعذر إنشاء الموقع.")
            }
        }
    }

    fun saveGeneratedSite(title: String, subject: String, html: String) {
        viewModelScope.launch {
            repository.saveStudySite(currentUserId, title, subject, html)
                .onSuccess {
                    repository.awardXpAndStats(currentUserId, currentProfileOrDefault(), xpDelta = 30L)
                    _bannerMessage.value = "تم حفظ موقع المراجعة سحابياً (+30 XP)"
                }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun deleteStudySite(siteId: String) {
        viewModelScope.launch {
            repository.deleteStudySite(currentUserId, siteId)
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun requestWorkshopDiff(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        val profile = currentProfileOrDefault()
        val stream = BacStream.fromId(profile.streamId)
        viewModelScope.launch {
            _workshopDiffState.value = AiUiState.Loading
            try {
                val diff = aiService.proposeWorkshopCustomization(
                    userRequest = clean,
                    currentAccent = profile.accentTheme,
                    currentEnergy = profile.energyMode,
                    streamTitleAr = stream.titleAr
                )
                _workshopDiffState.value = AiUiState.Success(diff)
            } catch (e: TimeoutCancellationException) {
                _workshopDiffState.value = AiUiState.Error("انتهت مهلة اقتراح الورشة. حاول مجدداً.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Workshop agent failed", e)
                _workshopDiffState.value = AiUiState.Error(e.localizedMessage ?: "تعذر توليد اقتراح الورشة.")
            }
        }
    }

    fun applyWorkshopProposal(proposal: WorkshopDiffProposal) {
        viewModelScope.launch {
            repository.updateProfilePreferences(
                userId = currentUserId,
                energyMode = proposal.recommendedEnergyMode,
                accentTheme = proposal.recommendedAccentId
            )
            if (proposal.suggestedTaskTitle.isNotBlank()) {
                repository.addTask(
                    userId = currentUserId,
                    title = proposal.suggestedTaskTitle,
                    subject = proposal.suggestedTaskSubject.ifBlank { "مراجعة" },
                    stage = DailyStage.MORNING,
                    energyTag = EnergyMode.fromId(proposal.recommendedEnergyMode)
                )
            }
            _workshopDiffState.value = AiUiState.Idle
            _bannerMessage.value = "تم تطبيق تعديلات الورشة وإضافة المهمة المقترحة!"
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
