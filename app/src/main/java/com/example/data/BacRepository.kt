package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BacRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً.")

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // --- USER PROFILE & LEADERBOARD ---

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileInitialized(
        userId: String,
        displayName: String,
        defaultStreamId: String = BacStream.SE.id
    ): Result<Unit> {
        val userPath = "users/$userId"
        val lbPath = "leaderboard/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "عدم تطابق هوية المستخدم." }
            val userRef = db.collection("users").document(userId)
            val snap = userRef.get().await()
            val cleanName = displayName.trim().ifBlank { "طالب بكالوريا" }.take(60)
            if (!snap.exists()) {
                val now = FieldValue.serverTimestamp()
                val profilePayload = mapOf(
                    "userId" to userId,
                    "displayName" to cleanName,
                    "streamId" to defaultStreamId,
                    "xp" to 50L,
                    "rank" to RankTier.BRONZE.id,
                    "streakDays" to 1L,
                    "totalFocusMinutes" to 0L,
                    "energyMode" to EnergyMode.MEDIUM.id,
                    "nightBeforeMode" to false,
                    "accentTheme" to "aurora",
                    "createdAt" to now,
                    "updatedAt" to now
                )
                userRef.set(profilePayload).await()

                val lbPayload = mapOf(
                    "userId" to userId,
                    "displayName" to cleanName,
                    "streamId" to defaultStreamId,
                    "xp" to 50L,
                    "rank" to RankTier.BRONZE.id,
                    "streakDays" to 1L,
                    "publicVisible" to true,
                    "updatedAt" to now
                )
                db.collection("leaderboard").document(userId).set(lbPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "$userPath | $lbPath")
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        userId: String,
        displayName: String? = null,
        streamId: String? = null,
        energyMode: String? = null,
        nightBeforeMode: Boolean? = null,
        accentTheme: String? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            displayName?.trim()?.take(60)?.takeIf { it.isNotEmpty() }?.let { updates["displayName"] = it }
            streamId?.let { updates["streamId"] = BacStream.fromId(it).id }
            energyMode?.let { updates["energyMode"] = EnergyMode.fromId(it).id }
            nightBeforeMode?.let { updates["nightBeforeMode"] = it }
            accentTheme?.takeIf { it in listOf("aurora", "emerald", "amber", "violet") }?.let {
                updates["accentTheme"] = it
            }
            db.collection("users").document(userId).update(updates).await()

            // Mirror public displayName / streamId to leaderboard if changed
            val lbUpdates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            updates["displayName"]?.let { lbUpdates["displayName"] = it }
            updates["streamId"]?.let { lbUpdates["streamId"] = it }
            if (lbUpdates.size > 1) {
                runCatching {
                    db.collection("leaderboard").document(userId).update(lbUpdates).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun awardXpAndStats(
        userId: String,
        currentProfile: UserProfile,
        xpDelta: Long,
        focusMinutesDelta: Long = 0L
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val newXp = (currentProfile.xp + xpDelta).coerceIn(0L, 10_000_000L)
            val newRank = RankTier.fromXp(newXp).id
            val newFocus = (currentProfile.totalFocusMinutes + focusMinutesDelta).coerceIn(0L, 1_000_000L)
            val now = FieldValue.serverTimestamp()

            db.collection("users").document(userId).update(
                mapOf(
                    "xp" to newXp,
                    "rank" to newRank,
                    "streakDays" to currentProfile.streakDays.coerceAtLeast(1L),
                    "totalFocusMinutes" to newFocus,
                    "updatedAt" to now
                )
            ).await()

            val lbPayload = mapOf(
                "userId" to userId,
                "displayName" to currentProfile.displayName.take(60).ifBlank { "طالب بكالوريا" },
                "streamId" to BacStream.fromId(currentProfile.streamId).id,
                "xp" to newXp,
                "rank" to newRank,
                "streakDays" to currentProfile.streakDays.coerceAtLeast(1L),
                "publicVisible" to true,
                "updatedAt" to now
            )
            db.collection("leaderboard").document(userId).set(lbPayload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeLeaderboard(currentUserId: String): Flow<List<LeaderboardEntry>> = flow {
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("publicVisible", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.xp }
                        .take(30)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- DAILY TASKS ---

    fun observeTasks(userId: String): Flow<List<DailyTask>> = flow {
        val path = "users/$userId/tasks"
        emitAll(
            db.collection("users").document(userId).collection("tasks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DailyTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<DailyTask> { it.done }.thenBy { it.stage })
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addTask(
        userId: String,
        title: String,
        subject: String,
        stage: DailyStage,
        energyTag: EnergyMode
    ): Result<Unit> {
        val path = "users/$userId/tasks"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanTitle = title.trim().take(160)
            require(cleanTitle.isNotEmpty()) { "عنوان المهمة مطلوب" }
            val cleanSubject = subject.trim().take(60).ifBlank { "مراجعة عامة" }
            val now = FieldValue.serverTimestamp()
            val payload = mapOf(
                "title" to cleanTitle,
                "subject" to cleanSubject,
                "stage" to stage.id,
                "energyTag" to energyTag.id,
                "done" to false,
                "carriedOver" to false,
                "dueDate" to todayDateString(),
                "createdAt" to now,
                "updatedAt" to now
            )
            db.collection("users").document(userId).collection("tasks").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleTaskDone(userId: String, taskId: String, done: Boolean): Result<Unit> {
        val path = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(taskId.isNotBlank())
            db.collection("users").document(userId).collection("tasks").document(taskId)
                .update(mapOf("done" to done, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun carryOverTask(userId: String, taskId: String, nextStage: DailyStage): Result<Unit> {
        val path = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(taskId.isNotBlank())
            db.collection("users").document(userId).collection("tasks").document(taskId)
                .update(
                    mapOf(
                        "carriedOver" to true,
                        "dueDate" to todayDateString(),
                        "stage" to nextStage.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(userId: String, taskId: String): Result<Unit> {
        val path = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId).collection("tasks").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- LESSON PROGRESS ---

    fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> = flow {
        val path = "users/$userId/lessonProgress"
        emitAll(
            db.collection("users").document(userId).collection("lessonProgress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveLessonProgress(
        userId: String,
        lessonId: String,
        subject: String,
        favorite: Boolean,
        reviewStatus: ReviewStatus,
        quizAccuracy: Long,
        attempts: Long
    ): Result<Unit> {
        val path = "users/$userId/lessonProgress/$lessonId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val payload = mapOf(
                "lessonId" to lessonId.take(80),
                "subject" to subject.take(60),
                "favorite" to favorite,
                "reviewStatus" to reviewStatus.id,
                "quizAccuracy" to quizAccuracy.coerceIn(0L, 100L),
                "attempts" to attempts.coerceIn(0L, 10000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(userId)
                .collection("lessonProgress").document(lessonId)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- FLASHCARDS (SPACED REPETITION) ---

    fun observeFlashcards(userId: String): Flow<List<Flashcard>> = flow {
        val path = "users/$userId/flashcards"
        emitAll(
            db.collection("users").document(userId).collection("flashcards")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Flashcard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.nextReviewEpochMs }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addFlashcard(
        userId: String,
        subject: String,
        front: String,
        back: String
    ): Result<Unit> {
        val path = "users/$userId/flashcards"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanFront = front.trim().take(400)
            val cleanBack = back.trim().take(1200)
            require(cleanFront.isNotEmpty() && cleanBack.isNotEmpty()) { "الرجاء ملء السؤال والإجابة" }
            val now = FieldValue.serverTimestamp()
            val payload = mapOf(
                "subject" to subject.trim().take(60).ifBlank { "عام" },
                "front" to cleanFront,
                "back" to cleanBack,
                "box" to 1L,
                "intervalDays" to 1L,
                "nextReviewEpochMs" to System.currentTimeMillis(),
                "createdAt" to now,
                "updatedAt" to now
            )
            db.collection("users").document(userId).collection("flashcards").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewFlashcard(
        userId: String,
        card: Flashcard,
        remembered: Boolean
    ): Result<Unit> {
        val path = "users/$userId/flashcards/${card.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(card.id.isNotBlank())
            val nextBox = if (remembered) (card.box + 1L).coerceAtMost(5L) else 1L
            val intervalDays = when (nextBox.toInt()) {
                1 -> 1L
                2 -> 3L
                3 -> 7L
                4 -> 14L
                else -> 30L
            }
            val nextEpoch = System.currentTimeMillis() + intervalDays * 86_400_000L
            db.collection("users").document(userId)
                .collection("flashcards").document(card.id)
                .update(
                    mapOf(
                        "box" to nextBox,
                        "intervalDays" to intervalDays,
                        "nextReviewEpochMs" to nextEpoch,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFlashcard(userId: String, cardId: String): Result<Unit> {
        val path = "users/$userId/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId).collection("flashcards").document(cardId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- POMODORO SESSIONS ---

    fun observePomodoroSessions(userId: String): Flow<List<PomodoroSession>> = flow {
        val path = "users/$userId/pomodoroSessions"
        emitAll(
            db.collection("users").document(userId).collection("pomodoroSessions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PomodoroSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun logPomodoroSession(
        userId: String,
        subject: String,
        durationMinutes: Long,
        xpEarned: Long,
        focusMode: Boolean
    ): Result<Unit> {
        val path = "users/$userId/pomodoroSessions"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val payload = mapOf(
                "subject" to subject.trim().take(60).ifBlank { "تركيز حر" },
                "durationMinutes" to durationMinutes.coerceIn(1L, 180L),
                "xpEarned" to xpEarned.coerceIn(0L, 5000L),
                "focusMode" to focusMode,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(userId).collection("pomodoroSessions").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- EXAM ATTEMPTS ---

    fun observeExamAttempts(userId: String): Flow<List<ExamAttempt>> = flow {
        val path = "users/$userId/examAttempts"
        emitAll(
            db.collection("users").document(userId).collection("examAttempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ExamAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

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
    ): Result<Unit> {
        val path = "users/$userId/examAttempts"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val payload = mapOf(
                "examId" to examId.take(80),
                "subject" to subject.take(60),
                "year" to year.toLong().coerceIn(2008L, 2030L),
                "scoreOutOf20" to scoreOutOf20.coerceIn(0.0, 20.0),
                "correctCount" to correctCount.toLong().coerceIn(0L, 100L),
                "totalCount" to totalCount.toLong().coerceIn(1L, 100L),
                "weakTopics" to weakTopics.distinct().take(15).map { it.take(100) },
                "durationSeconds" to durationSeconds.coerceIn(0L, 36000L),
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(userId).collection("examAttempts").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- STUDY SITES (AI HTML BUILDER) ---

    fun observeStudySites(userId: String): Flow<List<StudySite>> = flow {
        val path = "users/$userId/studySites"
        emitAll(
            db.collection("users").document(userId).collection("studySites")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudySite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveStudySite(
        userId: String,
        title: String,
        subject: String,
        htmlContent: String
    ): Result<Unit> {
        val path = "users/$userId/studySites"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val now = FieldValue.serverTimestamp()
            val payload = mapOf(
                "title" to title.trim().take(120).ifBlank { "صفحة مراجعة ذكية" },
                "subject" to subject.trim().take(60).ifBlank { "مراجعة" },
                "htmlContent" to htmlContent.take(120000),
                "createdAt" to now,
                "updatedAt" to now
            )
            db.collection("users").document(userId).collection("studySites").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudySite(userId: String, siteId: String): Result<Unit> {
        val path = "users/$userId/studySites/$siteId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId).collection("studySites").document(siteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- CUSTOM AI TUTOR PERSONAS ---

    fun observeTutorPersonas(userId: String): Flow<List<TutorPersona>> = flow {
        val path = "users/$userId/tutorPersonas"
        emitAll(
            db.collection("users").document(userId).collection("tutorPersonas")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TutorPersona::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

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
    ): Result<String> {
        val path = "users/$userId/tutorPersonas"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val validationError = PersonaSafetyFilter.validate(name, tone, signature)
            require(validationError == null) { validationError ?: "بيانات غير صالحة" }

            val col = db.collection("users").document(userId).collection("tutorPersonas")
            val existingCount = col.get().await().size()
            require(existingCount < 20) { "وصلت إلى الحد الأقصى (20 شخصية أستاذ)." }

            val cleanSpecialties = specialties
                .map { it.trim().take(60) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(10)
                .ifEmpty { listOf("الرياضيات") }

            val now = FieldValue.serverTimestamp()
            val docRef = col.document()
            val payload = mapOf(
                "name" to name.trim().take(50),
                "avatarEmoji" to avatarEmoji.trim().take(16).ifBlank { "🧑‍🏫" },
                "style" to style.id,
                "language" to language.id,
                "difficulty" to difficulty.id,
                "specialties" to cleanSpecialties,
                "tone" to tone.trim().take(80),
                "signature" to signature.trim().take(140),
                "memoryEnabled" to memoryEnabled,
                "memorySummary" to memorySummary.trim().take(1000),
                "bondLevel" to 1L,
                "sessionsCount" to 0L,
                "unlockedModes" to TutorUnlockedMode.unlockedForBond(1L),
                "createdAt" to now,
                "updatedAt" to now
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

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
    ): Result<Unit> {
        val path = "users/$userId/tutorPersonas/$personaId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(personaId.isNotBlank())
            val validationError = PersonaSafetyFilter.validate(name, tone, signature)
            require(validationError == null) { validationError ?: "بيانات غير صالحة" }

            val cleanSpecialties = specialties
                .map { it.trim().take(60) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(10)
                .ifEmpty { listOf("الرياضيات") }

            val updates = mapOf(
                "name" to name.trim().take(50),
                "avatarEmoji" to avatarEmoji.trim().take(16).ifBlank { "🧑‍🏫" },
                "style" to style.id,
                "language" to language.id,
                "difficulty" to difficulty.id,
                "specialties" to cleanSpecialties,
                "tone" to tone.trim().take(80),
                "signature" to signature.trim().take(140),
                "memoryEnabled" to memoryEnabled,
                "memorySummary" to memorySummary.trim().take(1000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(userId)
                .collection("tutorPersonas").document(personaId)
                .update(updates)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePersonaMemory(
        userId: String,
        personaId: String,
        memoryEnabled: Boolean,
        memorySummary: String
    ): Result<Unit> {
        val path = "users/$userId/tutorPersonas/$personaId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(personaId.isNotBlank())
            db.collection("users").document(userId)
                .collection("tutorPersonas").document(personaId)
                .update(
                    mapOf(
                        "memoryEnabled" to memoryEnabled,
                        "memorySummary" to memorySummary.trim().take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordPersonaInteraction(
        userId: String,
        persona: TutorPersona,
        appendedMemoryNote: String? = null
    ): Result<TutorPersona> {
        val path = "users/$userId/tutorPersonas/${persona.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(persona.id.isNotBlank())
            val nextSessions = (persona.sessionsCount + 1L).coerceAtMost(100_000L)
            val nextBond = (1L + nextSessions / 2L).coerceIn(persona.bondLevel, 100L)
            val nextModes = TutorUnlockedMode.unlockedForBond(nextBond)
            val updates = mutableMapOf<String, Any>(
                "sessionsCount" to nextSessions,
                "bondLevel" to nextBond,
                "unlockedModes" to nextModes,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            var nextMemory = persona.memorySummary
            if (!appendedMemoryNote.isNullOrBlank() && persona.memoryEnabled) {
                nextMemory = if (persona.memorySummary.isBlank()) {
                    appendedMemoryNote.trim().take(1000)
                } else {
                    "${persona.memorySummary.trim()} • ${appendedMemoryNote.trim()}".takeLast(1000)
                }
                updates["memorySummary"] = nextMemory
            }
            db.collection("users").document(userId)
                .collection("tutorPersonas").document(persona.id)
                .update(updates).await()
            Result.success(
                persona.copy(
                    sessionsCount = nextSessions,
                    bondLevel = nextBond,
                    unlockedModes = nextModes,
                    memorySummary = nextMemory
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTutorPersona(userId: String, personaId: String): Result<Unit> {
        val path = "users/$userId/tutorPersonas/$personaId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId)
                .collection("tutorPersonas").document(personaId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ANIMATED CHARACTER, SKINS SHOP & SERVER BREAK LOUNGE ---

    fun observeCharacterState(userId: String): Flow<CharacterState?> = flow {
        val path = "users/$userId/characterState/main"
        emitAll(
            db.collection("users").document(userId)
                .collection("characterState").document("main")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(CharacterState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeServerLounge(currentUserId: String): Flow<List<ServerLoungeMember>> = flow {
        val path = "serverLounge"
        emitAll(
            db.collection("serverLounge")
                .whereEqualTo("publicVisible", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ServerLoungeMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<ServerLoungeMember> { it.loungeStatus == LoungeStatus.BREAK.id }
                                .thenByDescending { it.xp }
                        )
                        .take(40)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    private suspend fun syncPublicLoungePresence(
        userId: String,
        profile: UserProfile,
        charState: CharacterState
    ) {
        val loungeRef = db.collection("serverLounge").document(userId)
        val snap = runCatching { loungeRef.get().await() }.getOrNull()
        val now = FieldValue.serverTimestamp()
        if (snap != null && snap.exists()) {
            val updates = mapOf(
                "displayName" to profile.displayName.take(60).ifBlank { "طالب بكالوريا" },
                "streamId" to BacStream.fromId(profile.streamId).id,
                "rank" to RankTier.fromXp(profile.xp).id,
                "xp" to profile.xp.coerceIn(0L, 10_000_000L),
                "equippedSkinId" to charState.equippedSkinId.take(40),
                "hairStyle" to charState.hairStyle.take(30),
                "skinTone" to charState.skinTone.take(20),
                "outfitColor" to charState.outfitColor.take(20),
                "accessoryId" to charState.accessoryId.take(30),
                "motto" to charState.motto.take(80),
                "loungeStatus" to LoungeStatus.fromId(charState.loungeStatus).id,
                "publicVisible" to true,
                "updatedAt" to now
            )
            loungeRef.update(updates).await()
        } else {
            val payload = mapOf(
                "userId" to userId,
                "displayName" to profile.displayName.take(60).ifBlank { "طالب بكالوريا" },
                "streamId" to BacStream.fromId(profile.streamId).id,
                "rank" to RankTier.fromXp(profile.xp).id,
                "xp" to profile.xp.coerceIn(0L, 10_000_000L),
                "equippedSkinId" to charState.equippedSkinId.take(40),
                "hairStyle" to charState.hairStyle.take(30),
                "skinTone" to charState.skinTone.take(20),
                "outfitColor" to charState.outfitColor.take(20),
                "accessoryId" to charState.accessoryId.take(30),
                "motto" to charState.motto.take(80),
                "loungeStatus" to LoungeStatus.fromId(charState.loungeStatus).id,
                "cheersCount" to 0L,
                "publicVisible" to true,
                "updatedAt" to now
            )
            loungeRef.set(payload).await()
        }
    }

    suspend fun ensureCharacterInitialized(userId: String, profile: UserProfile): Result<Unit> {
        val path = "users/$userId/characterState/main"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val charRef = db.collection("users").document(userId)
                .collection("characterState").document("main")
            val snap = charRef.get().await()
            val current = if (!snap.exists()) {
                val now = FieldValue.serverTimestamp()
                val payload = mapOf(
                    "coins" to 60L,
                    "ownedSkins" to listOf("classic_student"),
                    "equippedSkinId" to "classic_student",
                    "hairStyle" to AvatarHairStyle.SHORT.id,
                    "skinTone" to AvatarSkinTone.WARM.id,
                    "outfitColor" to AvatarOutfitColor.CYAN.id,
                    "accessoryId" to AvatarAccessory.GLASSES.id,
                    "motto" to "نحو امتياز البكالوريا!",
                    "loungeStatus" to LoungeStatus.STUDYING.id,
                    "createdAt" to now,
                    "updatedAt" to now
                )
                charRef.set(payload).await()
                CharacterState()
            } else {
                snap.toObject(CharacterState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: CharacterState()
            }
            syncPublicLoungePresence(userId, profile, current)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun awardCoins(
        userId: String,
        currentCharacter: CharacterState,
        coinsDelta: Long
    ): Result<Unit> {
        val path = "users/$userId/characterState/main"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val nextCoins = (currentCharacter.coins + coinsDelta).coerceIn(0L, 10_000_000L)
            db.collection("users").document(userId)
                .collection("characterState").document("main")
                .update(
                    mapOf(
                        "coins" to nextCoins,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseAndEquipSkin(
        userId: String,
        profile: UserProfile,
        currentCharacter: CharacterState,
        skin: CharacterSkin
    ): Result<Unit> {
        val path = "users/$userId/characterState/main"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val alreadyOwned = skin.id in currentCharacter.ownedSkins
            require(alreadyOwned || currentCharacter.coins >= skin.priceCoins) {
                "رصيدك غير كافٍ! تحتاج ${skin.priceCoins} عملة مهام."
            }
            val nextCoins = if (alreadyOwned) currentCharacter.coins else (currentCharacter.coins - skin.priceCoins).coerceAtLeast(0L)
            val nextOwned = (currentCharacter.ownedSkins + skin.id).distinct().take(30)
            db.collection("users").document(userId)
                .collection("characterState").document("main")
                .update(
                    mapOf(
                        "coins" to nextCoins,
                        "ownedSkins" to nextOwned,
                        "equippedSkinId" to skin.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            val updatedChar = currentCharacter.copy(
                coins = nextCoins,
                ownedSkins = nextOwned,
                equippedSkinId = skin.id
            )
            syncPublicLoungePresence(userId, profile, updatedChar)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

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
    ): Result<Unit> {
        val path = "users/$userId/characterState/main"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeSkin = if (equippedSkinId in currentCharacter.ownedSkins) equippedSkinId else currentCharacter.equippedSkinId
            val cleanMotto = motto.trim().take(80)
            db.collection("users").document(userId)
                .collection("characterState").document("main")
                .update(
                    mapOf(
                        "equippedSkinId" to safeSkin,
                        "hairStyle" to hairStyle.id,
                        "skinTone" to skinTone.id,
                        "outfitColor" to outfitColor.id,
                        "accessoryId" to accessory.id,
                        "motto" to cleanMotto,
                        "loungeStatus" to loungeStatus.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            val updatedChar = currentCharacter.copy(
                equippedSkinId = safeSkin,
                hairStyle = hairStyle.id,
                skinTone = skinTone.id,
                outfitColor = outfitColor.id,
                accessoryId = accessory.id,
                motto = cleanMotto,
                loungeStatus = loungeStatus.id
            )
            syncPublicLoungePresence(userId, profile, updatedChar)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setLoungeStatus(
        userId: String,
        profile: UserProfile,
        currentCharacter: CharacterState,
        status: LoungeStatus
    ): Result<Unit> {
        val path = "users/$userId/characterState/main"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId)
                .collection("characterState").document("main")
                .update(
                    mapOf(
                        "loungeStatus" to status.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            syncPublicLoungePresence(userId, profile, currentCharacter.copy(loungeStatus = status.id))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cheerLoungeMember(targetMember: ServerLoungeMember): Result<Unit> {
        val path = "serverLounge/${targetMember.userId}"
        return try {
            requireUserId()
            require(targetMember.userId.isNotBlank())
            db.collection("serverLounge").document(targetMember.userId)
                .update(
                    mapOf(
                        "cheersCount" to (targetMember.cheersCount + 1L).coerceAtMost(1_000_000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
