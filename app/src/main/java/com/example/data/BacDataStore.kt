package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

interface BacDataStore {
    val isCloudSynced: Boolean
    fun observeProfile(userId: String): Flow<UserProfile?>
    fun observeTasks(userId: String): Flow<List<DailyTask>>
    fun observeLessonProgress(userId: String): Flow<List<LessonProgress>>
    fun observeFlashcards(userId: String): Flow<List<Flashcard>>
    fun observePomodoroSessions(userId: String): Flow<List<PomodoroSession>>
    fun observeExamAttempts(userId: String): Flow<List<ExamAttempt>>
    fun observeStudySites(userId: String): Flow<List<StudySite>>
    fun observeLeaderboard(currentUserId: String): Flow<List<LeaderboardEntry>>
    fun observeTutorPersonas(userId: String): Flow<List<TutorPersona>>
    fun observeCharacterState(userId: String): Flow<CharacterState?>
    fun observeServerLounge(currentUserId: String): Flow<List<ServerLoungeMember>>

    suspend fun ensureProfileInitialized(userId: String, displayName: String): Result<Unit>
    suspend fun updateProfilePreferences(
        userId: String,
        displayName: String? = null,
        streamId: String? = null,
        energyMode: String? = null,
        nightBeforeMode: Boolean? = null,
        accentTheme: String? = null
    ): Result<Unit>

    suspend fun awardXpAndStats(
        userId: String,
        currentProfile: UserProfile,
        xpDelta: Long,
        focusMinutesDelta: Long = 0L
    ): Result<Unit>

    suspend fun addTask(userId: String, title: String, subject: String, stage: DailyStage, energyTag: EnergyMode): Result<Unit>
    suspend fun toggleTaskDone(userId: String, taskId: String, done: Boolean): Result<Unit>
    suspend fun carryOverTask(userId: String, taskId: String, nextStage: DailyStage): Result<Unit>
    suspend fun deleteTask(userId: String, taskId: String): Result<Unit>

    suspend fun saveLessonProgress(
        userId: String,
        lessonId: String,
        subject: String,
        favorite: Boolean,
        reviewStatus: ReviewStatus,
        quizAccuracy: Long,
        attempts: Long
    ): Result<Unit>

    suspend fun addFlashcard(userId: String, subject: String, front: String, back: String): Result<Unit>
    suspend fun reviewFlashcard(userId: String, card: Flashcard, remembered: Boolean): Result<Unit>
    suspend fun deleteFlashcard(userId: String, cardId: String): Result<Unit>

    suspend fun logPomodoroSession(
        userId: String,
        subject: String,
        durationMinutes: Long,
        xpEarned: Long,
        focusMode: Boolean
    ): Result<Unit>

    suspend fun recordExamAttempt(
        userId: String,
        examId: String,
        subject: String,
        year: Int,
        scoreOutOf20: Double,
        correctCount: Int,
        totalCount: Int,
        weakTopics: List<String>,
        durationSeconds: Long
    ): Result<Unit>

    suspend fun saveStudySite(userId: String, title: String, subject: String, htmlContent: String): Result<Unit>
    suspend fun deleteStudySite(userId: String, siteId: String): Result<Unit>

    suspend fun createTutorPersona(
        userId: String,
        name: String,
        avatarEmoji: String,
        style: TutorStyle,
        language: TutorLanguage,
        difficulty: TutorDifficulty,
        specialties: List<String>,
        tone: String,
        signature: String,
        memoryEnabled: Boolean,
        memorySummary: String = ""
    ): Result<String>

    suspend fun updateTutorPersona(
        userId: String,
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
    ): Result<Unit>

    suspend fun updatePersonaMemory(
        userId: String,
        personaId: String,
        memoryEnabled: Boolean,
        memorySummary: String
    ): Result<Unit>

    suspend fun recordPersonaInteraction(
        userId: String,
        persona: TutorPersona,
        appendedMemoryNote: String? = null
    ): Result<TutorPersona>

    suspend fun deleteTutorPersona(userId: String, personaId: String): Result<Unit>

    suspend fun ensureCharacterInitialized(userId: String, profile: UserProfile): Result<Unit>
    suspend fun awardCoins(userId: String, currentCharacter: CharacterState, coinsDelta: Long): Result<Unit>
    suspend fun purchaseAndEquipSkin(
        userId: String,
        profile: UserProfile,
        currentCharacter: CharacterState,
        skin: CharacterSkin
    ): Result<Unit>
    suspend fun saveCharacterCustomization(
        userId: String,
        profile: UserProfile,
        currentCharacter: CharacterState,
        equippedSkinId: String,
        hairStyle: AvatarHairStyle,
        skinTone: AvatarSkinTone,
        outfitColor: AvatarOutfitColor,
        accessory: AvatarAccessory,
        motto: String,
        loungeStatus: LoungeStatus
    ): Result<Unit>
    suspend fun setLoungeStatus(
        userId: String,
        profile: UserProfile,
        currentCharacter: CharacterState,
        status: LoungeStatus
    ): Result<Unit>
    suspend fun cheerLoungeMember(targetMember: ServerLoungeMember): Result<Unit>
}

class CloudBacDataStore(
    private val repository: BacRepository
) : BacDataStore {
    override val isCloudSynced: Boolean = true
    override fun observeProfile(userId: String) = repository.observeProfile(userId)
    override fun observeTasks(userId: String) = repository.observeTasks(userId)
    override fun observeLessonProgress(userId: String) = repository.observeLessonProgress(userId)
    override fun observeFlashcards(userId: String) = repository.observeFlashcards(userId)
    override fun observePomodoroSessions(userId: String) = repository.observePomodoroSessions(userId)
    override fun observeExamAttempts(userId: String) = repository.observeExamAttempts(userId)
    override fun observeStudySites(userId: String) = repository.observeStudySites(userId)
    override fun observeLeaderboard(currentUserId: String) = repository.observeLeaderboard(currentUserId)
    override fun observeTutorPersonas(userId: String) = repository.observeTutorPersonas(userId)
    override fun observeCharacterState(userId: String) = repository.observeCharacterState(userId)
    override fun observeServerLounge(currentUserId: String) = repository.observeServerLounge(currentUserId)

    override suspend fun ensureProfileInitialized(userId: String, displayName: String) =
        repository.ensureProfileInitialized(userId, displayName)

    override suspend fun updateProfilePreferences(
        userId: String,
        displayName: String?,
        streamId: String?,
        energyMode: String?,
        nightBeforeMode: Boolean?,
        accentTheme: String?
    ) = repository.updateProfilePreferences(userId, displayName, streamId, energyMode, nightBeforeMode, accentTheme)

    override suspend fun awardXpAndStats(
        userId: String,
        currentProfile: UserProfile,
        xpDelta: Long,
        focusMinutesDelta: Long
    ) = repository.awardXpAndStats(userId, currentProfile, xpDelta, focusMinutesDelta)

    override suspend fun addTask(userId: String, title: String, subject: String, stage: DailyStage, energyTag: EnergyMode) =
        repository.addTask(userId, title, subject, stage, energyTag)

    override suspend fun toggleTaskDone(userId: String, taskId: String, done: Boolean) =
        repository.toggleTaskDone(userId, taskId, done)

    override suspend fun carryOverTask(userId: String, taskId: String, nextStage: DailyStage) =
        repository.carryOverTask(userId, taskId, nextStage)

    override suspend fun deleteTask(userId: String, taskId: String) =
        repository.deleteTask(userId, taskId)

    override suspend fun saveLessonProgress(
        userId: String,
        lessonId: String,
        subject: String,
        favorite: Boolean,
        reviewStatus: ReviewStatus,
        quizAccuracy: Long,
        attempts: Long
    ) = repository.saveLessonProgress(userId, lessonId, subject, favorite, reviewStatus, quizAccuracy, attempts)

    override suspend fun addFlashcard(userId: String, subject: String, front: String, back: String) =
        repository.addFlashcard(userId, subject, front, back)

    override suspend fun reviewFlashcard(userId: String, card: Flashcard, remembered: Boolean) =
        repository.reviewFlashcard(userId, card, remembered)

    override suspend fun deleteFlashcard(userId: String, cardId: String) =
        repository.deleteFlashcard(userId, cardId)

    override suspend fun logPomodoroSession(
        userId: String,
        subject: String,
        durationMinutes: Long,
        xpEarned: Long,
        focusMode: Boolean
    ) = repository.logPomodoroSession(userId, subject, durationMinutes, xpEarned, focusMode)

    override suspend fun recordExamAttempt(
        userId: String,
        examId: String,
        subject: String,
        year: Int,
        scoreOutOf20: Double,
        correctCount: Int,
        totalCount: Int,
        weakTopics: List<String>,
        durationSeconds: Long
    ) = repository.recordExamAttempt(
        userId, examId, subject, year, scoreOutOf20, correctCount, totalCount, weakTopics, durationSeconds
    )

    override suspend fun saveStudySite(userId: String, title: String, subject: String, htmlContent: String) =
        repository.saveStudySite(userId, title, subject, htmlContent)

    override suspend fun deleteStudySite(userId: String, siteId: String) =
        repository.deleteStudySite(userId, siteId)

    override suspend fun createTutorPersona(
        userId: String,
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
    ) = repository.createTutorPersona(
        userId, name, avatarEmoji, style, language, difficulty, specialties, tone, signature, memoryEnabled, memorySummary
    )

    override suspend fun updateTutorPersona(
        userId: String,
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
    ) = repository.updateTutorPersona(
        userId, personaId, name, avatarEmoji, style, language, difficulty, specialties, tone, signature, memoryEnabled, memorySummary
    )

    override suspend fun updatePersonaMemory(
        userId: String,
        personaId: String,
        memoryEnabled: Boolean,
        memorySummary: String
    ) = repository.updatePersonaMemory(userId, personaId, memoryEnabled, memorySummary)

    override suspend fun recordPersonaInteraction(
        userId: String,
        persona: TutorPersona,
        appendedMemoryNote: String?
    ) = repository.recordPersonaInteraction(userId, persona, appendedMemoryNote)

    override suspend fun deleteTutorPersona(userId: String, personaId: String) =
        repository.deleteTutorPersona(userId, personaId)

    override suspend fun ensureCharacterInitialized(userId: String, profile: UserProfile) =
        repository.ensureCharacterInitialized(userId, profile)

    override suspend fun awardCoins(userId: String, currentCharacter: CharacterState, coinsDelta: Long) =
        repository.awardCoins(userId, currentCharacter, coinsDelta)

    override suspend fun purchaseAndEquipSkin(
        userId: String,
        profile: UserProfile,
        currentCharacter: CharacterState,
        skin: CharacterSkin
    ) = repository.purchaseAndEquipSkin(userId, profile, currentCharacter, skin)

    override suspend fun saveCharacterCustomization(
        userId: String,
        profile: UserProfile,
        currentCharacter: CharacterState,
        equippedSkinId: String,
        hairStyle: AvatarHairStyle,
        skinTone: AvatarSkinTone,
        outfitColor: AvatarOutfitColor,
        accessory: AvatarAccessory,
        motto: String,
        loungeStatus: LoungeStatus
    ) = repository.saveCharacterCustomization(
        userId, profile, currentCharacter, equippedSkinId, hairStyle, skinTone, outfitColor, accessory, motto, loungeStatus
    )

    override suspend fun setLoungeStatus(
        userId: String,
        profile: UserProfile,
        currentCharacter: CharacterState,
        status: LoungeStatus
    ) = repository.setLoungeStatus(userId, profile, currentCharacter, status)

    override suspend fun cheerLoungeMember(targetMember: ServerLoungeMember) =
        repository.cheerLoungeMember(targetMember)
}

/**
 * Purely local device storage (zero Firestore calls) used when the student prefers
 * to use BAC Assistant without signing in with a Google account.
 */
class LocalBacDataStore(context: Context) : BacDataStore {
    override val isCloudSynced: Boolean = false

    private val prefs = context.applicationContext.getSharedPreferences("bac_local_store_v1", Context.MODE_PRIVATE)

    private val _profile = MutableStateFlow(loadProfile())
    private val _tasks = MutableStateFlow(loadTasks())
    private val _progress = MutableStateFlow(loadProgress())
    private val _flashcards = MutableStateFlow(loadFlashcards())
    private val _sessions = MutableStateFlow(loadSessions())
    private val _attempts = MutableStateFlow(loadAttempts())
    private val _sites = MutableStateFlow(loadSites())
    private val _personas = MutableStateFlow(loadPersonas())
    private val _character = MutableStateFlow(loadCharacterState())

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    override fun observeProfile(userId: String): Flow<UserProfile?> = _profile.asStateFlow()
    override fun observeTasks(userId: String): Flow<List<DailyTask>> = _tasks.asStateFlow()
    override fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> = _progress.asStateFlow()
    override fun observeFlashcards(userId: String): Flow<List<Flashcard>> = _flashcards.asStateFlow()
    override fun observePomodoroSessions(userId: String): Flow<List<PomodoroSession>> = _sessions.asStateFlow()
    override fun observeExamAttempts(userId: String): Flow<List<ExamAttempt>> = _attempts.asStateFlow()
    override fun observeStudySites(userId: String): Flow<List<StudySite>> = _sites.asStateFlow()
    override fun observeTutorPersonas(userId: String): Flow<List<TutorPersona>> = _personas.asStateFlow()
    override fun observeCharacterState(userId: String): Flow<CharacterState?> = _character.asStateFlow()

    override fun observeServerLounge(currentUserId: String): Flow<List<ServerLoungeMember>> =
        _character.map { c ->
            val p = _profile.value
            listOf(
                ServerLoungeMember(
                    id = p.userId,
                    userId = p.userId,
                    displayName = p.displayName,
                    streamId = p.streamId,
                    rank = p.rank,
                    xp = p.xp,
                    equippedSkinId = c.equippedSkinId,
                    hairStyle = c.hairStyle,
                    skinTone = c.skinTone,
                    outfitColor = c.outfitColor,
                    accessoryId = c.accessoryId,
                    motto = c.motto,
                    loungeStatus = c.loungeStatus,
                    cheersCount = 0L,
                    publicVisible = true
                )
            )
        }

    override fun observeLeaderboard(currentUserId: String): Flow<List<LeaderboardEntry>> =
        _profile.map { p ->
            listOf(
                LeaderboardEntry(
                    id = p.userId,
                    userId = p.userId,
                    displayName = p.displayName,
                    streamId = p.streamId,
                    xp = p.xp,
                    rank = p.rank,
                    streakDays = p.streakDays,
                    publicVisible = true
                )
            )
        }

    override suspend fun ensureProfileInitialized(userId: String, displayName: String): Result<Unit> {
        if (prefs.getString("profile", null) == null) {
            val initial = UserProfile(
                id = userId,
                userId = userId,
                displayName = displayName.ifBlank { "طالب بكالوريا (محلي)" },
                streamId = BacStream.SE.id,
                xp = 50L,
                rank = RankTier.BRONZE.id,
                streakDays = 1L,
                totalFocusMinutes = 0L,
                energyMode = EnergyMode.MEDIUM.id,
                nightBeforeMode = false,
                accentTheme = "aurora"
            )
            _profile.value = initial
            persistProfile(initial)
        }
        return Result.success(Unit)
    }

    override suspend fun updateProfilePreferences(
        userId: String,
        displayName: String?,
        streamId: String?,
        energyMode: String?,
        nightBeforeMode: Boolean?,
        accentTheme: String?
    ): Result<Unit> {
        val cur = _profile.value
        val updated = cur.copy(
            displayName = displayName?.trim()?.take(60)?.takeIf { it.isNotEmpty() } ?: cur.displayName,
            streamId = streamId?.let { BacStream.fromId(it).id } ?: cur.streamId,
            energyMode = energyMode?.let { EnergyMode.fromId(it).id } ?: cur.energyMode,
            nightBeforeMode = nightBeforeMode ?: cur.nightBeforeMode,
            accentTheme = accentTheme ?: cur.accentTheme
        )
        _profile.value = updated
        persistProfile(updated)
        return Result.success(Unit)
    }

    override suspend fun awardXpAndStats(
        userId: String,
        currentProfile: UserProfile,
        xpDelta: Long,
        focusMinutesDelta: Long
    ): Result<Unit> {
        val cur = _profile.value
        val newXp = (cur.xp + xpDelta).coerceIn(0L, 10_000_000L)
        val updated = cur.copy(
            xp = newXp,
            rank = RankTier.fromXp(newXp).id,
            totalFocusMinutes = (cur.totalFocusMinutes + focusMinutesDelta).coerceIn(0L, 1_000_000L)
        )
        _profile.value = updated
        persistProfile(updated)
        return Result.success(Unit)
    }

    override suspend fun addTask(
        userId: String,
        title: String,
        subject: String,
        stage: DailyStage,
        energyTag: EnergyMode
    ): Result<Unit> {
        val newTask = DailyTask(
            id = UUID.randomUUID().toString(),
            title = title.trim().take(160),
            subject = subject.trim().take(60).ifBlank { "مراجعة" },
            stage = stage.id,
            energyTag = energyTag.id,
            done = false,
            carriedOver = false,
            dueDate = todayDateString()
        )
        val next = (_tasks.value + newTask).sortedWith(compareBy<DailyTask> { it.done }.thenBy { it.stage })
        _tasks.value = next
        persistTasks(next)
        return Result.success(Unit)
    }

    override suspend fun toggleTaskDone(userId: String, taskId: String, done: Boolean): Result<Unit> {
        val next = _tasks.value.map { if (it.id == taskId) it.copy(done = done) else it }
            .sortedWith(compareBy<DailyTask> { it.done }.thenBy { it.stage })
        _tasks.value = next
        persistTasks(next)
        return Result.success(Unit)
    }

    override suspend fun carryOverTask(userId: String, taskId: String, nextStage: DailyStage): Result<Unit> {
        val next = _tasks.value.map {
            if (it.id == taskId) it.copy(carriedOver = true, dueDate = todayDateString(), stage = nextStage.id) else it
        }
        _tasks.value = next
        persistTasks(next)
        return Result.success(Unit)
    }

    override suspend fun deleteTask(userId: String, taskId: String): Result<Unit> {
        val next = _tasks.value.filterNot { it.id == taskId }
        _tasks.value = next
        persistTasks(next)
        return Result.success(Unit)
    }

    override suspend fun saveLessonProgress(
        userId: String,
        lessonId: String,
        subject: String,
        favorite: Boolean,
        reviewStatus: ReviewStatus,
        quizAccuracy: Long,
        attempts: Long
    ): Result<Unit> {
        val item = LessonProgress(
            id = lessonId,
            lessonId = lessonId,
            subject = subject,
            favorite = favorite,
            reviewStatus = reviewStatus.id,
            quizAccuracy = quizAccuracy,
            attempts = attempts
        )
        val next = _progress.value.filterNot { it.lessonId == lessonId } + item
        _progress.value = next
        persistProgress(next)
        return Result.success(Unit)
    }

    override suspend fun addFlashcard(userId: String, subject: String, front: String, back: String): Result<Unit> {
        val card = Flashcard(
            id = UUID.randomUUID().toString(),
            subject = subject.trim().take(60),
            front = front.trim().take(400),
            back = back.trim().take(1200),
            box = 1L,
            intervalDays = 1L,
            nextReviewEpochMs = System.currentTimeMillis()
        )
        val next = (_flashcards.value + card).sortedBy { it.nextReviewEpochMs }
        _flashcards.value = next
        persistFlashcards(next)
        return Result.success(Unit)
    }

    override suspend fun reviewFlashcard(userId: String, card: Flashcard, remembered: Boolean): Result<Unit> {
        val nextBox = if (remembered) (card.box + 1L).coerceAtMost(5L) else 1L
        val interval = when (nextBox.toInt()) {
            1 -> 1L
            2 -> 3L
            3 -> 7L
            4 -> 14L
            else -> 30L
        }
        val nextEpoch = System.currentTimeMillis() + interval * 86_400_000L
        val next = _flashcards.value.map {
            if (it.id == card.id) it.copy(box = nextBox, intervalDays = interval, nextReviewEpochMs = nextEpoch) else it
        }.sortedBy { it.nextReviewEpochMs }
        _flashcards.value = next
        persistFlashcards(next)
        return Result.success(Unit)
    }

    override suspend fun deleteFlashcard(userId: String, cardId: String): Result<Unit> {
        val next = _flashcards.value.filterNot { it.id == cardId }
        _flashcards.value = next
        persistFlashcards(next)
        return Result.success(Unit)
    }

    override suspend fun logPomodoroSession(
        userId: String,
        subject: String,
        durationMinutes: Long,
        xpEarned: Long,
        focusMode: Boolean
    ): Result<Unit> {
        val session = PomodoroSession(
            id = UUID.randomUUID().toString(),
            subject = subject,
            durationMinutes = durationMinutes,
            xpEarned = xpEarned,
            focusMode = focusMode
        )
        val next = (listOf(session) + _sessions.value).take(30)
        _sessions.value = next
        persistSessions(next)
        return Result.success(Unit)
    }

    override suspend fun recordExamAttempt(
        userId: String,
        examId: String,
        subject: String,
        year: Int,
        scoreOutOf20: Double,
        correctCount: Int,
        totalCount: Int,
        weakTopics: List<String>,
        durationSeconds: Long
    ): Result<Unit> {
        val attempt = ExamAttempt(
            id = UUID.randomUUID().toString(),
            examId = examId,
            subject = subject,
            year = year.toLong(),
            scoreOutOf20 = scoreOutOf20,
            correctCount = correctCount.toLong(),
            totalCount = totalCount.toLong(),
            weakTopics = weakTopics,
            durationSeconds = durationSeconds
        )
        val next = (listOf(attempt) + _attempts.value).take(30)
        _attempts.value = next
        persistAttempts(next)
        return Result.success(Unit)
    }

    override suspend fun saveStudySite(userId: String, title: String, subject: String, htmlContent: String): Result<Unit> {
        val site = StudySite(
            id = UUID.randomUUID().toString(),
            title = title.trim().take(120).ifBlank { "صفحة مراجعة" },
            subject = subject.trim().take(60),
            htmlContent = htmlContent.take(120000)
        )
        val next = (listOf(site) + _sites.value).take(20)
        _sites.value = next
        persistSites(next)
        return Result.success(Unit)
    }

    override suspend fun deleteStudySite(userId: String, siteId: String): Result<Unit> {
        val next = _sites.value.filterNot { it.id == siteId }
        _sites.value = next
        persistSites(next)
        return Result.success(Unit)
    }

    override suspend fun createTutorPersona(
        userId: String,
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
    ): Result<String> {
        val validationError = PersonaSafetyFilter.validate(name, tone, signature)
        if (validationError != null) return Result.failure(IllegalArgumentException(validationError))
        if (_personas.value.size >= 20) {
            return Result.failure(IllegalStateException("وصلت إلى الحد الأقصى (20 شخصية أستاذ)."))
        }
        val id = UUID.randomUUID().toString()
        val persona = TutorPersona(
            id = id,
            name = name.trim().take(50),
            avatarEmoji = avatarEmoji.trim().take(16).ifBlank { "🧑‍🏫" },
            style = style.id,
            language = language.id,
            difficulty = difficulty.id,
            specialties = specialties.map { it.trim().take(60) }.filter { it.isNotEmpty() }.distinct().take(10)
                .ifEmpty { listOf("الرياضيات") },
            tone = tone.trim().take(80),
            signature = signature.trim().take(140),
            memoryEnabled = memoryEnabled,
            memorySummary = memorySummary.trim().take(1000),
            bondLevel = 1L,
            sessionsCount = 0L,
            unlockedModes = TutorUnlockedMode.unlockedForBond(1L)
        )
        val next = listOf(persona) + _personas.value
        _personas.value = next
        persistPersonas(next)
        return Result.success(id)
    }

    override suspend fun updateTutorPersona(
        userId: String,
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
    ): Result<Unit> {
        val validationError = PersonaSafetyFilter.validate(name, tone, signature)
        if (validationError != null) return Result.failure(IllegalArgumentException(validationError))
        val cleanSpec = specialties.map { it.trim().take(60) }.filter { it.isNotEmpty() }.distinct().take(10)
            .ifEmpty { listOf("الرياضيات") }
        val next = _personas.value.map { p ->
            if (p.id == personaId) {
                p.copy(
                    name = name.trim().take(50),
                    avatarEmoji = avatarEmoji.trim().take(16).ifBlank { "🧑‍🏫" },
                    style = style.id,
                    language = language.id,
                    difficulty = difficulty.id,
                    specialties = cleanSpec,
                    tone = tone.trim().take(80),
                    signature = signature.trim().take(140),
                    memoryEnabled = memoryEnabled,
                    memorySummary = memorySummary.trim().take(1000)
                )
            } else p
        }
        _personas.value = next
        persistPersonas(next)
        return Result.success(Unit)
    }

    override suspend fun updatePersonaMemory(
        userId: String,
        personaId: String,
        memoryEnabled: Boolean,
        memorySummary: String
    ): Result<Unit> {
        val next = _personas.value.map { p ->
            if (p.id == personaId) {
                p.copy(memoryEnabled = memoryEnabled, memorySummary = memorySummary.trim().take(1000))
            } else p
        }
        _personas.value = next
        persistPersonas(next)
        return Result.success(Unit)
    }

    override suspend fun recordPersonaInteraction(
        userId: String,
        persona: TutorPersona,
        appendedMemoryNote: String?
    ): Result<TutorPersona> {
        val nextSessions = (persona.sessionsCount + 1L).coerceAtMost(100_000L)
        val nextBond = (1L + nextSessions / 2L).coerceIn(persona.bondLevel, 100L)
        val nextModes = TutorUnlockedMode.unlockedForBond(nextBond)
        val nextMemory = if (!appendedMemoryNote.isNullOrBlank() && persona.memoryEnabled) {
            if (persona.memorySummary.isBlank()) appendedMemoryNote.trim().take(1000)
            else "${persona.memorySummary.trim()} • ${appendedMemoryNote.trim()}".takeLast(1000)
        } else persona.memorySummary
        val updated = persona.copy(
            sessionsCount = nextSessions,
            bondLevel = nextBond,
            unlockedModes = nextModes,
            memorySummary = nextMemory
        )
        val next = _personas.value.map { if (it.id == persona.id) updated else it }
        _personas.value = next
        persistPersonas(next)
        return Result.success(updated)
    }

    override suspend fun deleteTutorPersona(userId: String, personaId: String): Result<Unit> {
        val next = _personas.value.filterNot { it.id == personaId }
        _personas.value = next
        persistPersonas(next)
        return Result.success(Unit)
    }

    override suspend fun ensureCharacterInitialized(userId: String, profile: UserProfile): Result<Unit> {
        if (prefs.getString("character_state", null) == null) {
            persistCharacterState(_character.value)
        }
        return Result.success(Unit)
    }

    override suspend fun awardCoins(userId: String, currentCharacter: CharacterState, coinsDelta: Long): Result<Unit> {
        val cur = _character.value
        val updated = cur.copy(coins = (cur.coins + coinsDelta).coerceIn(0L, 10_000_000L))
        _character.value = updated
        persistCharacterState(updated)
        return Result.success(Unit)
    }

    override suspend fun purchaseAndEquipSkin(
        userId: String,
        profile: UserProfile,
        currentCharacter: CharacterState,
        skin: CharacterSkin
    ): Result<Unit> {
        val cur = _character.value
        val owned = skin.id in cur.ownedSkins
        if (!owned && cur.coins < skin.priceCoins) {
            return Result.failure(IllegalStateException("رصيدك غير كافٍ! تحتاج ${skin.priceCoins} عملة مهام."))
        }
        val updated = cur.copy(
            coins = if (owned) cur.coins else (cur.coins - skin.priceCoins).coerceAtLeast(0L),
            ownedSkins = (cur.ownedSkins + skin.id).distinct().take(30),
            equippedSkinId = skin.id
        )
        _character.value = updated
        persistCharacterState(updated)
        return Result.success(Unit)
    }

    override suspend fun saveCharacterCustomization(
        userId: String,
        profile: UserProfile,
        currentCharacter: CharacterState,
        equippedSkinId: String,
        hairStyle: AvatarHairStyle,
        skinTone: AvatarSkinTone,
        outfitColor: AvatarOutfitColor,
        accessory: AvatarAccessory,
        motto: String,
        loungeStatus: LoungeStatus
    ): Result<Unit> {
        val cur = _character.value
        val safeSkin = if (equippedSkinId in cur.ownedSkins) equippedSkinId else cur.equippedSkinId
        val updated = cur.copy(
            equippedSkinId = safeSkin,
            hairStyle = hairStyle.id,
            skinTone = skinTone.id,
            outfitColor = outfitColor.id,
            accessoryId = accessory.id,
            motto = motto.trim().take(80),
            loungeStatus = loungeStatus.id
        )
        _character.value = updated
        persistCharacterState(updated)
        return Result.success(Unit)
    }

    override suspend fun setLoungeStatus(
        userId: String,
        profile: UserProfile,
        currentCharacter: CharacterState,
        status: LoungeStatus
    ): Result<Unit> {
        val updated = _character.value.copy(loungeStatus = status.id)
        _character.value = updated
        persistCharacterState(updated)
        return Result.success(Unit)
    }

    override suspend fun cheerLoungeMember(targetMember: ServerLoungeMember): Result<Unit> =
        Result.success(Unit)

    // --- JSON SERIALIZATION HELPERS ---

    private fun loadProfile(): UserProfile {
        val raw = prefs.getString("profile", null) ?: return UserProfile(
            id = "local_guest",
            userId = "local_guest",
            displayName = "طالب بكالوريا (محلي)",
            xp = 50L
        )
        return runCatching {
            val o = JSONObject(raw)
            UserProfile(
                id = o.optString("userId", "local_guest"),
                userId = o.optString("userId", "local_guest"),
                displayName = o.optString("displayName", "طالب بكالوريا (محلي)"),
                streamId = o.optString("streamId", BacStream.SE.id),
                xp = o.optLong("xp", 50L),
                rank = o.optString("rank", RankTier.BRONZE.id),
                streakDays = o.optLong("streakDays", 1L),
                totalFocusMinutes = o.optLong("totalFocusMinutes", 0L),
                energyMode = o.optString("energyMode", EnergyMode.MEDIUM.id),
                nightBeforeMode = o.optBoolean("nightBeforeMode", false),
                accentTheme = o.optString("accentTheme", "aurora")
            )
        }.getOrElse { UserProfile(id = "local_guest", userId = "local_guest", displayName = "طالب بكالوريا (محلي)", xp = 50L) }
    }

    private fun persistProfile(p: UserProfile) {
        val o = JSONObject().apply {
            put("userId", p.userId)
            put("displayName", p.displayName)
            put("streamId", p.streamId)
            put("xp", p.xp)
            put("rank", p.rank)
            put("streakDays", p.streakDays)
            put("totalFocusMinutes", p.totalFocusMinutes)
            put("energyMode", p.energyMode)
            put("nightBeforeMode", p.nightBeforeMode)
            put("accentTheme", p.accentTheme)
        }
        prefs.edit().putString("profile", o.toString()).apply()
    }

    private fun loadTasks(): List<DailyTask> {
        val raw = prefs.getString("tasks", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                DailyTask(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    subject = o.optString("subject"),
                    stage = o.optString("stage", DailyStage.MORNING.id),
                    energyTag = o.optString("energyTag", EnergyMode.MEDIUM.id),
                    done = o.optBoolean("done", false),
                    carriedOver = o.optBoolean("carriedOver", false),
                    dueDate = o.optString("dueDate")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun persistTasks(list: List<DailyTask>) {
        val arr = JSONArray()
        list.forEach { t ->
            arr.put(JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("subject", t.subject)
                put("stage", t.stage)
                put("energyTag", t.energyTag)
                put("done", t.done)
                put("carriedOver", t.carriedOver)
                put("dueDate", t.dueDate)
            })
        }
        prefs.edit().putString("tasks", arr.toString()).apply()
    }

    private fun loadProgress(): List<LessonProgress> {
        val raw = prefs.getString("progress", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                LessonProgress(
                    id = o.optString("lessonId"),
                    lessonId = o.optString("lessonId"),
                    subject = o.optString("subject"),
                    favorite = o.optBoolean("favorite", false),
                    reviewStatus = o.optString("reviewStatus", ReviewStatus.NOT_STARTED.id),
                    quizAccuracy = o.optLong("quizAccuracy", 0L),
                    attempts = o.optLong("attempts", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun persistProgress(list: List<LessonProgress>) {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(JSONObject().apply {
                put("lessonId", p.lessonId)
                put("subject", p.subject)
                put("favorite", p.favorite)
                put("reviewStatus", p.reviewStatus)
                put("quizAccuracy", p.quizAccuracy)
                put("attempts", p.attempts)
            })
        }
        prefs.edit().putString("progress", arr.toString()).apply()
    }

    private fun loadFlashcards(): List<Flashcard> {
        val raw = prefs.getString("flashcards", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Flashcard(
                    id = o.optString("id"),
                    subject = o.optString("subject"),
                    front = o.optString("front"),
                    back = o.optString("back"),
                    box = o.optLong("box", 1L),
                    intervalDays = o.optLong("intervalDays", 1L),
                    nextReviewEpochMs = o.optLong("nextReviewEpochMs", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun persistFlashcards(list: List<Flashcard>) {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(JSONObject().apply {
                put("id", c.id)
                put("subject", c.subject)
                put("front", c.front)
                put("back", c.back)
                put("box", c.box)
                put("intervalDays", c.intervalDays)
                put("nextReviewEpochMs", c.nextReviewEpochMs)
            })
        }
        prefs.edit().putString("flashcards", arr.toString()).apply()
    }

    private fun loadSessions(): List<PomodoroSession> {
        val raw = prefs.getString("sessions", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                PomodoroSession(
                    id = o.optString("id"),
                    subject = o.optString("subject"),
                    durationMinutes = o.optLong("durationMinutes", 25L),
                    xpEarned = o.optLong("xpEarned", 50L),
                    focusMode = o.optBoolean("focusMode", false)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun persistSessions(list: List<PomodoroSession>) {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("subject", s.subject)
                put("durationMinutes", s.durationMinutes)
                put("xpEarned", s.xpEarned)
                put("focusMode", s.focusMode)
            })
        }
        prefs.edit().putString("sessions", arr.toString()).apply()
    }

    private fun loadAttempts(): List<ExamAttempt> {
        val raw = prefs.getString("attempts", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val weakArr = o.optJSONArray("weakTopics")
                val weak = buildList {
                    if (weakArr != null) {
                        for (j in 0 until weakArr.length()) add(weakArr.getString(j))
                    }
                }
                ExamAttempt(
                    id = o.optString("id"),
                    examId = o.optString("examId"),
                    subject = o.optString("subject"),
                    year = o.optLong("year", 2024L),
                    scoreOutOf20 = o.optDouble("scoreOutOf20", 0.0),
                    correctCount = o.optLong("correctCount", 0L),
                    totalCount = o.optLong("totalCount", 1L),
                    weakTopics = weak,
                    durationSeconds = o.optLong("durationSeconds", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun persistAttempts(list: List<ExamAttempt>) {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("examId", a.examId)
                put("subject", a.subject)
                put("year", a.year)
                put("scoreOutOf20", a.scoreOutOf20)
                put("correctCount", a.correctCount)
                put("totalCount", a.totalCount)
                put("weakTopics", JSONArray(a.weakTopics))
                put("durationSeconds", a.durationSeconds)
            })
        }
        prefs.edit().putString("attempts", arr.toString()).apply()
    }

    private fun loadSites(): List<StudySite> {
        val raw = prefs.getString("sites", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                StudySite(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    subject = o.optString("subject"),
                    htmlContent = o.optString("htmlContent")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun persistSites(list: List<StudySite>) {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("title", s.title)
                put("subject", s.subject)
                put("htmlContent", s.htmlContent)
            })
        }
        prefs.edit().putString("sites", arr.toString()).apply()
    }

    private fun loadPersonas(): List<TutorPersona> {
        val raw = prefs.getString("tutor_personas", null)
        if (raw == null) {
            val starter = listOf(
                TutorPersona(
                    id = "starter_amin",
                    name = "الأستاذ أمين",
                    avatarEmoji = "🧑‍🏫",
                    style = TutorStyle.SOCRATIC.id,
                    language = TutorLanguage.AR_DARIJA_LIGHT.id,
                    difficulty = TutorDifficulty.STANDARD.id,
                    specialties = listOf("الرياضيات", "الفيزياء"),
                    tone = "صبور ومشجّع",
                    signature = "يسأل دائماً: واش راك فهمت من هذا؟",
                    memoryEnabled = true,
                    memorySummary = "",
                    bondLevel = 1L,
                    sessionsCount = 0L,
                    unlockedModes = TutorUnlockedMode.unlockedForBond(1L)
                )
            )
            persistPersonas(starter)
            return starter
        }
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val specArr = o.optJSONArray("specialties")
                val specs = buildList {
                    if (specArr != null) {
                        for (j in 0 until specArr.length()) add(specArr.getString(j))
                    }
                }.ifEmpty { listOf("الرياضيات") }
                val modesArr = o.optJSONArray("unlockedModes")
                val modes = buildList {
                    if (modesArr != null) {
                        for (j in 0 until modesArr.length()) add(modesArr.getString(j))
                    }
                }.ifEmpty { TutorUnlockedMode.unlockedForBond(o.optLong("bondLevel", 1L)) }
                TutorPersona(
                    id = o.optString("id"),
                    name = o.optString("name", "الأستاذ أمين"),
                    avatarEmoji = o.optString("avatarEmoji", "🧑‍🏫"),
                    style = o.optString("style", TutorStyle.SOCRATIC.id),
                    language = o.optString("language", TutorLanguage.AR_FUSHA.id),
                    difficulty = o.optString("difficulty", TutorDifficulty.STANDARD.id),
                    specialties = specs,
                    tone = o.optString("tone", "صبور ومشجّع"),
                    signature = o.optString("signature", ""),
                    memoryEnabled = o.optBoolean("memoryEnabled", true),
                    memorySummary = o.optString("memorySummary", ""),
                    bondLevel = o.optLong("bondLevel", 1L),
                    sessionsCount = o.optLong("sessionsCount", 0L),
                    unlockedModes = modes
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun persistPersonas(list: List<TutorPersona>) {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("avatarEmoji", p.avatarEmoji)
                put("style", p.style)
                put("language", p.language)
                put("difficulty", p.difficulty)
                put("specialties", JSONArray(p.specialties))
                put("tone", p.tone)
                put("signature", p.signature)
                put("memoryEnabled", p.memoryEnabled)
                put("memorySummary", p.memorySummary)
                put("bondLevel", p.bondLevel)
                put("sessionsCount", p.sessionsCount)
                put("unlockedModes", JSONArray(p.unlockedModes))
            })
        }
        prefs.edit().putString("tutor_personas", arr.toString()).apply()
    }

    private fun loadCharacterState(): CharacterState {
        val raw = prefs.getString("character_state", null) ?: return CharacterState()
        return runCatching {
            val o = JSONObject(raw)
            val skinsArr = o.optJSONArray("ownedSkins")
            val owned = buildList {
                if (skinsArr != null) {
                    for (i in 0 until skinsArr.length()) add(skinsArr.getString(i))
                }
            }.ifEmpty { listOf("classic_student") }
            CharacterState(
                id = "main",
                coins = o.optLong("coins", 60L),
                ownedSkins = owned,
                equippedSkinId = o.optString("equippedSkinId", "classic_student"),
                hairStyle = o.optString("hairStyle", AvatarHairStyle.SHORT.id),
                skinTone = o.optString("skinTone", AvatarSkinTone.WARM.id),
                outfitColor = o.optString("outfitColor", AvatarOutfitColor.CYAN.id),
                accessoryId = o.optString("accessoryId", AvatarAccessory.GLASSES.id),
                motto = o.optString("motto", "نحو امتياز البكالوريا!"),
                loungeStatus = o.optString("loungeStatus", LoungeStatus.STUDYING.id)
            )
        }.getOrElse { CharacterState() }
    }

    private fun persistCharacterState(c: CharacterState) {
        val o = JSONObject().apply {
            put("coins", c.coins)
            put("ownedSkins", JSONArray(c.ownedSkins))
            put("equippedSkinId", c.equippedSkinId)
            put("hairStyle", c.hairStyle)
            put("skinTone", c.skinTone)
            put("outfitColor", c.outfitColor)
            put("accessoryId", c.accessoryId)
            put("motto", c.motto)
            put("loungeStatus", c.loungeStatus)
        }
        prefs.edit().putString("character_state", o.toString()).apply()
    }
}
