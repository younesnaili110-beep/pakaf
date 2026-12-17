package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiGeneratedQuizItem
import com.example.data.AlgerianBacCurriculum
import com.example.data.BacLesson
import com.example.data.BacStream
import com.example.data.LessonProgress
import com.example.data.ReviewStatus
import com.example.data.UserProfile
import com.example.ui.components.EmptyStateGlassCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.AiUiState
import java.util.Locale

@Composable
fun LessonsScreen(
    profile: UserProfile,
    progressList: List<LessonProgress>,
    quizState: AiUiState<List<AiGeneratedQuizItem>>,
    onSelectStream: (BacStream) -> Unit,
    onToggleNightBefore: (Boolean) -> Unit,
    onSaveProgress: (lessonId: String, subject: String, favorite: Boolean, status: ReviewStatus, accuracy: Long, attempts: Long) -> Unit,
    onGenerateQuiz: (lessonTitle: String, subject: String, summary: String) -> Unit,
    onResetQuiz: () -> Unit,
    onAddFlashcardFromLesson: (subject: String, front: String, back: String) -> Unit,
    onAskTeacherAboutLesson: (String, String) -> Unit
) {
    var selectedLesson by remember { mutableStateOf<BacLesson?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var selectedSubject by remember { mutableStateOf<String?>(null) }

    val progressById = remember(progressList) { progressList.associateBy { it.lessonId } }
    val activeStream = BacStream.fromId(profile.streamId)
    val streamLessons = remember(activeStream) { AlgerianBacCurriculum.lessonsForStream(activeStream.id) }

    val filteredLessons = remember(streamLessons, searchQuery, favoritesOnly, selectedSubject, progressById) {
        streamLessons.filter { lesson ->
            val matchesQuery = searchQuery.isBlank() ||
                lesson.title.contains(searchQuery, ignoreCase = true) ||
                lesson.subject.contains(searchQuery, ignoreCase = true) ||
                lesson.explanation.contains(searchQuery, ignoreCase = true)
            val matchesFav = !favoritesOnly || (progressById[lesson.id]?.favorite == true)
            val matchesSub = selectedSubject == null || lesson.subject == selectedSubject
            matchesQuery && matchesFav && matchesSub
        }
    }

    if (selectedLesson != null) {
        BackHandler {
            onResetQuiz()
            selectedLesson = null
        }
        val lesson = selectedLesson!!
        LessonDetailView(
            lesson = lesson,
            progress = progressById[lesson.id],
            nightBeforeMode = profile.nightBeforeMode,
            quizState = quizState,
            onBack = {
                onResetQuiz()
                selectedLesson = null
            },
            onSaveProgress = onSaveProgress,
            onGenerateQuiz = { onGenerateQuiz(lesson.title, lesson.subject, lesson.summary20Min) },
            onAddFlashcard = { front, back -> onAddFlashcardFromLesson(lesson.subject, front, back) },
            onAskTeacher = { onAskTeacherAboutLesson("اشرح لي بعمق وأعطني أمثلة بكالوريا حول: ${lesson.title}", lesson.subject) }
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "دروس كل الشعب (9 شعب)",
                subtitle = "شعبتك الحالية: ${activeStream.titleAr}",
                icon = Icons.Rounded.MenuBook
            )
        }

        // Stream selector row (All 9 Algerian BAC streams)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BacStream.entries.forEach { stream ->
                    val selected = stream.id == activeStream.id
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedSubject = null
                            onSelectStream(stream)
                        },
                        label = { Text(stream.shortAr, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.testTag("stream_chip_${stream.id}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        // Night-Before-Exam toggle card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (profile.nightBeforeMode) AuroraAmber.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                onClick = { onToggleNightBefore(!profile.nightBeforeMode) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Nightlight,
                            contentDescription = "وضع ليلة الامتحان",
                            tint = if (profile.nightBeforeMode) AuroraAmber else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "وضع ليلة الامتحان (ملخص 20 دقيقة)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (profile.nightBeforeMode) "مُفعّل: يتم عرض الزبدة والقوانين الحاسمة فقط" else "اضغط للتركيز على الملخصات المكثفة ليلة الامتحان",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (profile.nightBeforeMode) AuroraAmber.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (profile.nightBeforeMode) "مُفعّل" else "إيقاف",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (profile.nightBeforeMode) AuroraAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Search & filters
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lessons_search_input"),
                placeholder = { Text("ابحث في الدروس، القوانين، المصطلحات...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "بحث") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
        }

        item {
            val subjects = remember(streamLessons) { streamLessons.map { it.subject }.distinct() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = favoritesOnly,
                    onClick = { favoritesOnly = !favoritesOnly },
                    label = { Text("المفضلة ⭐") },
                    modifier = Modifier.testTag("favorites_filter_chip")
                )
                FilterChip(
                    selected = selectedSubject == null,
                    onClick = { selectedSubject = null },
                    label = { Text("الكل") }
                )
                subjects.forEach { sub ->
                    FilterChip(
                        selected = selectedSubject == sub,
                        onClick = { selectedSubject = if (selectedSubject == sub) null else sub },
                        label = { Text(sub) }
                    )
                }
            }
        }

        if (filteredLessons.isEmpty()) {
            item {
                EmptyStateGlassCard(
                    icon = Icons.Rounded.MenuBook,
                    title = "لا توجد دروس مطابقة",
                    tip = "جرّب إزالة الفلتر أو البحث بكلمة أخرى أو تغيير الشعبة."
                )
            }
        } else {
            items(filteredLessons, key = { it.id }) { lesson ->
                val prog = progressById[lesson.id]
                val status = ReviewStatus.fromId(prog?.reviewStatus ?: ReviewStatus.NOT_STARTED.id)
                val isFav = prog?.favorite == true
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lesson_card_${lesson.id}"),
                    onClick = { selectedLesson = lesson }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = lesson.subject,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                StatusPill(status)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (profile.nightBeforeMode) lesson.summary20Min.lines().firstOrNull().orEmpty() else lesson.unitTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                        IconButton(
                            onClick = {
                                onSaveProgress(
                                    lesson.id,
                                    lesson.subject,
                                    !isFav,
                                    status,
                                    prog?.quizAccuracy ?: 0L,
                                    prog?.attempts ?: 0L
                                )
                            }
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (isFav) "إزالة من المفضلة" else "إضافة للمفضلة",
                                tint = if (isFav) AuroraAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun StatusPill(status: ReviewStatus) {
    val color = when (status) {
        ReviewStatus.MASTERED -> EmeraldGlow
        ReviewStatus.IN_PROGRESS -> MaterialTheme.colorScheme.primary
        ReviewStatus.NOT_STARTED -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = status.labelAr,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun LessonDetailView(
    lesson: BacLesson,
    progress: LessonProgress?,
    nightBeforeMode: Boolean,
    quizState: AiUiState<List<AiGeneratedQuizItem>>,
    onBack: () -> Unit,
    onSaveProgress: (String, String, Boolean, ReviewStatus, Long, Long) -> Unit,
    onGenerateQuiz: () -> Unit,
    onAddFlashcard: (String, String) -> Unit,
    onAskTeacher: () -> Unit
) {
    val context = LocalContext.current
    var isSpeaking by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale("ar")
            }
        }
        instance
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    val currentStatus = ReviewStatus.fromId(progress?.reviewStatus ?: ReviewStatus.NOT_STARTED.id)
    val isFav = progress?.favorite == true
    val selectedQuizAnswers = remember { mutableStateMapOf<Int, Int>() }
    var quizSubmitted by remember { mutableStateOf(false) }
    var expandedExerciseIndex by remember { mutableIntStateOf(-1) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                    Column {
                        Text(
                            text = lesson.subject,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                IconButton(
                    onClick = {
                        if (isSpeaking) {
                            tts.stop()
                            isSpeaking = false
                        } else {
                            tts.speak(
                                "${lesson.title}. ${lesson.summary20Min}",
                                TextToSpeech.QUEUE_FLUSH,
                                null,
                                lesson.id
                            )
                            isSpeaking = true
                        }
                    },
                    modifier = Modifier.testTag("lesson_tts_button")
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                        contentDescription = "قراءة صوتية للملخص",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // Review status selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReviewStatus.entries.forEach { st ->
                    FilterChip(
                        selected = currentStatus == st,
                        onClick = {
                            onSaveProgress(
                                lesson.id,
                                lesson.subject,
                                isFav,
                                st,
                                progress?.quizAccuracy ?: 0L,
                                progress?.attempts ?: 0L
                            )
                        },
                        label = { Text(st.labelAr) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 20-Minute Intensive Summary (Highlighted in Night Before Mode)
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (nightBeforeMode) AuroraAmber else MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            ) {
                Text(
                    text = if (nightBeforeMode) "⚡ ملخص ليلة الامتحان (20 دقيقة)" else "ملخص مركّز للدرس",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (nightBeforeMode) AuroraAmber else MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = lesson.summary20Min,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (!nightBeforeMode) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("الشرح المنهجي", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(lesson.explanation, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Mathematical / Scientific Formulas block
        if (lesson.formulas.isNotEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "الصيغ والقوانين الأساسية",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    lesson.formulas.forEach { formula ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = formula,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Definitions with one-tap add to Spaced Repetition Flashcards
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("التعريفات والمصطلحات", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                lesson.definitions.forEach { (term, def) ->
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(term, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            OutlinedButton(
                                onClick = { onAddFlashcard("عرّف: $term (${lesson.subject})", def) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("+ بطاقة", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Text(def, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        // Tricks & Common Mistakes
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = EmeraldGlow)
                    Text("حيل ومنهجية البكالوريا", style = MaterialTheme.typography.titleMedium, color = EmeraldGlow)
                }
                Spacer(modifier = Modifier.height(6.dp))
                lesson.tricks.forEach { trick ->
                    Text("• $trick", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AuroraRose)
                    Text("أخطاء شائعة احذر منها", style = MaterialTheme.typography.titleMedium, color = AuroraRose)
                }
                Spacer(modifier = Modifier.height(6.dp))
                lesson.commonMistakes.forEach { mistake ->
                    Text("• $mistake", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
                }
            }
        }

        // Comparison Table
        if (lesson.comparisonRows.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("جدول المقارنة", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("المعيار", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(0.9f))
                        Text(lesson.comparisonHeaders.first, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f))
                        Text(lesson.comparisonHeaders.second, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.weight(1f))
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline)
                    lesson.comparisonRows.forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                            Text(row.criterion, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
                            Text(row.leftValue, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text(row.rightValue, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }

        // Solved Exercises
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("تمارين تطبيقية محلولة", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                lesson.exercises.forEachIndexed { idx, ex ->
                    val expanded = expandedExerciseIndex == idx
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        onClick = { expandedExerciseIndex = if (expanded) -1 else idx }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("تمرين ${idx + 1}: ${ex.question}", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("تلميح: ${ex.hint}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            if (expanded) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("الحل النموذجي:", style = MaterialTheme.typography.labelMedium, color = EmeraldGlow)
                                Text(ex.solution, style = MaterialTheme.typography.bodyMedium)
                            } else {
                                Text("اضغط لإظهار الحل النموذجي", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // AI Short Quiz + Ask Teacher Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        selectedQuizAnswers.clear()
                        quizSubmitted = false
                        onGenerateQuiz()
                    },
                    modifier = Modifier.weight(1f).testTag("generate_ai_quiz_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("اختبار ذكي (AI)")
                }
                OutlinedButton(
                    onClick = onAskTeacher,
                    modifier = Modifier.weight(1f).testTag("ask_teacher_lesson_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("اسأل الأستاذ")
                }
            }
        }

        // Rendered AI Quiz Section
        when (quizState) {
            AiUiState.Idle -> Unit
            AiUiState.Loading -> {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            Text("جاري توليد أسئلة بكالوريا مخصصة لهذا الدرس...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            is AiUiState.Error -> {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = MaterialTheme.colorScheme.error
                    ) {
                        Text(quizState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            is AiUiState.Success -> {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = MaterialTheme.colorScheme.primary
                    ) {
                        Text("اختبار سريع مولّد بالذكاء الاصطناعي", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(10.dp))
                        quizState.data.forEachIndexed { qIdx, item ->
                            Text("${qIdx + 1}. ${item.question}", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(6.dp))
                            item.options.forEachIndexed { oIdx, opt ->
                                val picked = selectedQuizAnswers[qIdx] == oIdx
                                val isRight = quizSubmitted && oIdx == item.correctIndex
                                val isWrongPick = quizSubmitted && picked && oIdx != item.correctIndex
                                Surface(
                                    onClick = { if (!quizSubmitted) selectedQuizAnswers[qIdx] = oIdx },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isRight -> EmeraldGlow.copy(alpha = 0.22f)
                                        isWrongPick -> AuroraRose.copy(alpha = 0.22f)
                                        picked -> MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            isRight -> EmeraldGlow
                                            isWrongPick -> AuroraRose
                                            picked -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        }
                                    )
                                ) {
                                    Text(opt, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            if (quizSubmitted) {
                                Text(
                                    text = "التصحيح: ${item.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldGlow,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                                )
                            } else {
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }

                        if (!quizSubmitted) {
                            Button(
                                onClick = {
                                    quizSubmitted = true
                                    val correct = quizState.data.indices.count { selectedQuizAnswers[it] == quizState.data[it].correctIndex }
                                    val pct = if (quizState.data.isNotEmpty()) (correct * 100L) / quizState.data.size else 0L
                                    onSaveProgress(
                                        lesson.id,
                                        lesson.subject,
                                        isFav,
                                        if (pct >= 75L) ReviewStatus.MASTERED else ReviewStatus.IN_PROGRESS,
                                        pct,
                                        (progress?.attempts ?: 0L) + 1L
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تصحيح الاختبار وحفظ النتيجة")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}
