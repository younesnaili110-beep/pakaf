package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AlgerianBacCurriculum
import com.example.data.BacOfficialExam
import com.example.data.BacStream
import com.example.data.ExamAttempt
import com.example.data.Flashcard
import com.example.data.LessonProgress
import com.example.data.UserProfile
import com.example.ui.components.EmptyStateGlassCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay

@Composable
fun ExamsFlashcardsScreen(
    profile: UserProfile,
    flashcards: List<Flashcard>,
    examAttempts: List<ExamAttempt>,
    lessonProgress: List<LessonProgress>,
    onAddFlashcard: (subject: String, front: String, back: String) -> Unit,
    onReviewFlashcard: (Flashcard, Boolean) -> Unit,
    onDeleteFlashcard: (String) -> Unit,
    onSubmitExamAttempt: (
        examId: String,
        subject: String,
        year: Int,
        scoreOutOf20: Double,
        correctCount: Int,
        totalCount: Int,
        weakTopics: List<String>,
        durationSeconds: Long
    ) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = بنك المواضيع والمحاكي, 1 = بطاقات التباعد الزمني, 2 = خريطة نقاط الضعف
    var activeExam by remember { mutableStateOf<BacOfficialExam?>(null) }
    var showAddCardDialog by remember { mutableStateOf(false) }

    val stream = BacStream.fromId(profile.streamId)
    val exams = remember(stream) { AlgerianBacCurriculum.examsForStream(stream.id) }
    val weakTopicCounts = remember(examAttempts) {
        examAttempts.flatMap { it.weakTopics }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
    }
    val lowAccuracyLessons = remember(lessonProgress) {
        lessonProgress.filter { it.attempts > 0 && it.quizAccuracy < 75L }
    }

    if (activeExam != null) {
        BackHandler { activeExam = null }
        ExamSimulatorView(
            exam = activeExam!!,
            onExit = { activeExam = null },
            onSubmit = { score, correct, total, weakTopics, elapsedSec ->
                onSubmitExamAttempt(
                    activeExam!!.id,
                    activeExam!!.subject,
                    activeExam!!.year,
                    score,
                    correct,
                    total,
                    weakTopics,
                    elapsedSec
                )
            }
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
                title = "المواضيع الرسمية والبطاقات",
                subtitle = "محاكي امتحان بمؤقت، تباعد زمني، وخريطة نقاط الضعف",
                icon = Icons.Rounded.Assignment
            )
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 3),
                    modifier = Modifier.testTag("tab_exam_bank")
                ) { Text("بنك المواضيع") }
                SegmentedButton(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 3),
                    modifier = Modifier.testTag("tab_flashcards")
                ) { Text("البطاقات (${flashcards.size})") }
                SegmentedButton(
                    selected = subTab == 2,
                    onClick = { subTab = 2 },
                    shape = SegmentedButtonDefaults.itemShape(2, 3),
                    modifier = Modifier.testTag("tab_weakness_map")
                ) { Text("نقاط الضعف") }
            }
        }

        when (subTab) {
            0 -> {
                items(exams, key = { it.id }) { exam ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "بكالوريا ${exam.year} • ${exam.subject}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "${exam.durationMinutes} دقيقة",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(exam.title, style = MaterialTheme.typography.titleMedium)
                        Text(exam.officialNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { activeExam = exam },
                            modifier = Modifier.fillMaxWidth().testTag("start_exam_${exam.id}"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ابدأ محاكي الامتحان (${exam.questions.size} أسئلة)")
                        }
                    }
                }

                if (examAttempts.isNotEmpty()) {
                    item {
                        Text("محاولاتك السابقة", style = MaterialTheme.typography.titleMedium)
                    }
                    items(examAttempts.take(5), key = { it.id }) { attempt ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${attempt.subject} — ${attempt.year}", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "إجابات صحيحة: ${attempt.correctCount}/${attempt.totalCount}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "%.1f / 20".format(attempt.scoreOutOf20),
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = if (attempt.scoreOutOf20 >= 12.0) EmeraldGlow else AuroraAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    Button(
                        onClick = { showAddCardDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("add_flashcard_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إنشاء بطاقة مراجعة جديدة (Spaced Repetition)")
                    }
                }

                val nowMs = System.currentTimeMillis()
                val dueCards = flashcards.filter { it.nextReviewEpochMs <= nowMs }

                if (flashcards.isEmpty()) {
                    item {
                        EmptyStateGlassCard(
                            icon = Icons.Rounded.Style,
                            title = "لا توجد بطاقات بعد",
                            tip = "أنشئ بطاقة جديدة أو أضف التعريفات مباشرة من داخل أي درس بنقرة واحدة."
                        )
                    }
                } else {
                    item {
                        Text(
                            text = "المستحقة للمراجعة الآن: ${dueCards.size} من ${flashcards.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(flashcards, key = { it.id }) { card ->
                        FlashcardReviewItem(
                            card = card,
                            isDue = card.nextReviewEpochMs <= nowMs,
                            onRemembered = { onReviewFlashcard(card, true) },
                            onRepeat = { onReviewFlashcard(card, false) },
                            onDelete = { onDeleteFlashcard(card.id) }
                        )
                    }
                }
            }

            2 -> {
                if (weakTopicCounts.isEmpty() && lowAccuracyLessons.isEmpty()) {
                    item {
                        EmptyStateGlassCard(
                            icon = Icons.Rounded.Insights,
                            title = "خريطة نقاط الضعف فارغة حالياً",
                            tip = "أجرِ محاكي امتحان أو اختباراً ذكياً للدرس ليقوم التطبيق برصد المحاور التي تحتاج مراجعة إضافية تلقائياً."
                        )
                    }
                } else {
                    if (weakTopicCounts.isNotEmpty()) {
                        item {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = AuroraRose.copy(alpha = 0.65f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AuroraRose)
                                    Text("محاور أخطأت فيها في الامتحانات", style = MaterialTheme.typography.titleMedium, color = AuroraRose)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                weakTopicCounts.forEach { (topic, count) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("• $topic", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                        Text(
                                            text = "تكرر $count مرة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AuroraAmber
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (lowAccuracyLessons.isNotEmpty()) {
                        item {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = AuroraAmber.copy(alpha = 0.65f)
                            ) {
                                Text("دروس دقتها أقل من 75%", style = MaterialTheme.typography.titleMedium, color = AuroraAmber)
                                Spacer(modifier = Modifier.height(8.dp))
                                lowAccuracyLessons.forEach { prog ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${prog.subject} (${prog.lessonId})", style = MaterialTheme.typography.bodyMedium)
                                        Text("${prog.quizAccuracy}%", style = MaterialTheme.typography.labelLarge, color = AuroraRose)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showAddCardDialog) {
        AddFlashcardDialog(
            subjects = stream.coreSubjects,
            onDismiss = { showAddCardDialog = false },
            onConfirm = { sub, front, back ->
                onAddFlashcard(sub, front, back)
                showAddCardDialog = false
            }
        )
    }
}

@Composable
private fun FlashcardReviewItem(
    card: Flashcard,
    isDue: Boolean,
    onRemembered: () -> Unit,
    onRepeat: () -> Unit,
    onDelete: () -> Unit
) {
    var revealed by remember(card.id) { mutableStateOf(false) }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (isDue) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant,
        onClick = { revealed = !revealed }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(card.subject, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(
                        text = "صندوق ${card.box}/5 • كل ${card.intervalDays} يوم",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف البطاقة", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(card.front, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        if (revealed) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = EmeraldGlow.copy(alpha = 0.14f)
            ) {
                Text(
                    text = card.back,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        revealed = false
                        onRepeat()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("صعبة (أعدها غداً)", color = AuroraRose)
                }
                Button(
                    onClick = {
                        revealed = false
                        onRemembered()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGlow)
                ) {
                    Text("تذكرتها (+15 XP)")
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Flip, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Text("اضغط على البطاقة لإظهار الإجابة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ExamSimulatorView(
    exam: BacOfficialExam,
    onExit: () -> Unit,
    onSubmit: (score: Double, correct: Int, total: Int, weakTopics: List<String>, elapsedSec: Long) -> Unit
) {
    var remainingSec by remember(exam.id) { mutableLongStateOf(exam.durationMinutes * 60L) }
    val selected = remember(exam.id) { mutableStateMapOf<Int, Int>() }
    var submitted by remember(exam.id) { mutableStateOf(false) }

    LaunchedEffect(exam.id, submitted) {
        while (!submitted && remainingSec > 0L) {
            delay(1000L)
            remainingSec = (remainingSec - 1L).coerceAtLeast(0L)
        }
    }

    val totalPts = exam.questions.sumOf { it.points }.coerceAtLeast(1.0)
    val earnedPts = exam.questions.indices.sumOf { idx ->
        if (selected[idx] == exam.questions[idx].correctIndex) exam.questions[idx].points else 0.0
    }
    val scoreOutOf20 = (earnedPts / totalPts) * 20.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onExit) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                    Text(exam.title, style = MaterialTheme.typography.titleMedium)
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(
                            text = "%02d:%02d".format(remainingSec / 60, remainingSec % 60),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                        )
                    }
                }
            }
        }

        if (submitted) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (scoreOutOf20 >= 12.0) EmeraldGlow else AuroraAmber
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("التقدير الفوري لنقطة البكالوريا", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "%.1f / 20".format(scoreOutOf20),
                            style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = if (scoreOutOf20 >= 12.0) EmeraldGlow else AuroraAmber,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "تم تحديث خريطة نقاط الضعف وحفظ النتيجة سحابياً.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(exam.questions.indices.toList()) { idx ->
            val q = exam.questions[idx]
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("سؤال ${idx + 1} • ${q.topic}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("${q.points.toInt()} نقاط", style = MaterialTheme.typography.labelSmall)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(q.prompt, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                q.options.forEachIndexed { oIdx, opt ->
                    val picked = selected[idx] == oIdx
                    val isRight = submitted && oIdx == q.correctIndex
                    val isWrong = submitted && picked && oIdx != q.correctIndex
                    Surface(
                        onClick = { if (!submitted) selected[idx] = oIdx },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isRight -> EmeraldGlow.copy(alpha = 0.22f)
                            isWrong -> AuroraRose.copy(alpha = 0.22f)
                            picked -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isRight -> EmeraldGlow
                                isWrong -> AuroraRose
                                picked -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        )
                    ) {
                        Text(opt, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (submitted) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("التصحيح المنهجي: ${q.explanation}", style = MaterialTheme.typography.bodySmall, color = EmeraldGlow)
                }
            }
        }

        item {
            if (!submitted) {
                Button(
                    onClick = {
                        submitted = true
                        val correct = exam.questions.indices.count { selected[it] == exam.questions[it].correctIndex }
                        val weakTopics = exam.questions.indices
                            .filter { selected[it] != exam.questions[it].correctIndex }
                            .map { exam.questions[it].topic }
                            .distinct()
                        val elapsed = (exam.durationMinutes * 60L - remainingSec).coerceAtLeast(1L)
                        onSubmit(scoreOutOf20, correct, exam.questions.size, weakTopics, elapsed)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("submit_exam_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تصحيح فوري وتقدير النقطة")
                }
            } else {
                OutlinedButton(
                    onClick = onExit,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("العودة لبنك المواضيع")
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun AddFlashcardDialog(
    subjects: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var subject by remember { mutableStateOf(subjects.firstOrNull() ?: "الفلسفة") }
    var front by remember { mutableStateOf("") }
    var back by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("بطاقة مراجعة جديدة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subjects.forEach { s ->
                        FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) })
                    }
                }
                OutlinedTextField(
                    value = front,
                    onValueChange = { front = it },
                    label = { Text("الوجه الأمامي (السؤال أو المفهوم)") },
                    modifier = Modifier.fillMaxWidth().testTag("flashcard_front_input")
                )
                OutlinedTextField(
                    value = back,
                    onValueChange = { back = it },
                    label = { Text("الوجه الخلفي (الإجابة أو القانون)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("flashcard_back_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (front.isNotBlank() && back.isNotBlank()) onConfirm(subject, front, back) },
                enabled = front.isNotBlank() && back.isNotBlank(),
                modifier = Modifier.testTag("confirm_add_flashcard_button")
            ) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
