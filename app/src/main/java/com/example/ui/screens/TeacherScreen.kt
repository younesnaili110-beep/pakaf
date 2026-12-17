package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiGeneratedQuizItem
import com.example.ai.EvaluatedSource
import com.example.ai.InteractiveAnswerEvaluation
import com.example.ai.TeacherResearchResult
import com.example.data.BacStream
import com.example.data.TutorDifficulty
import com.example.data.TutorLanguage
import com.example.data.TutorPersona
import com.example.data.TutorStyle
import com.example.data.TutorUnlockedMode
import com.example.data.UserProfile
import com.example.ui.components.EmptyStateGlassCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.EmeraldGlow
import com.example.viewmodel.AiUiState
import com.example.viewmodel.TeacherChatMessage

@Composable
fun TeacherScreen(
    profile: UserProfile,
    personas: List<TutorPersona>,
    activePersona: TutorPersona,
    activeModeId: String,
    history: List<TeacherChatMessage>,
    teacherState: AiUiState<TeacherResearchResult>,
    interactiveEvaluations: Map<String, AiUiState<InteractiveAnswerEvaluation>>,
    diagnosticState: AiUiState<List<AiGeneratedQuizItem>>,
    diagnosticSubject: String,
    prefilledQuestion: Pair<String, String>?,
    onConsumePrefill: () -> Unit,
    onSelectPersona: (String) -> Unit,
    onSelectPersonaMode: (String) -> Unit,
    onCreatePersona: (
        name: String,
        avatarEmoji: String,
        style: TutorStyle,
        language: TutorLanguage,
        difficulty: TutorDifficulty,
        specialties: List<String>,
        tone: String,
        signature: String,
        memoryEnabled: Boolean
    ) -> Unit,
    onUpdatePersona: (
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
    ) -> Unit,
    onDeletePersona: (String) -> Unit,
    onStartDiagnostic: (String) -> Unit,
    onCompleteDiagnostic: (subject: String, correct: Int, total: Int, saveToMemory: Boolean) -> Unit,
    onDismissDiagnostic: () -> Unit,
    onAskTeacher: (question: String, subject: String) -> Unit,
    onSubmitInteractiveAnswer: (TeacherChatMessage, String) -> Unit,
    onAppendMemoryNote: (String) -> Unit,
    onSaveFlashcard: (subject: String, front: String, back: String) -> Unit
) {
    val stream = BacStream.fromId(profile.streamId)
    var question by remember { mutableStateOf("") }
    var selectedSubject by remember(stream) { mutableStateOf(stream.coreSubjects.firstOrNull() ?: "الرياضيات") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingPersona by remember { mutableStateOf<TutorPersona?>(null) }

    LaunchedEffect(prefilledQuestion) {
        if (prefilledQuestion != null) {
            question = prefilledQuestion.first
            selectedSubject = prefilledQuestion.second
            onConsumePrefill()
            onAskTeacher(prefilledQuestion.first, prefilledQuestion.second)
        }
    }

    val quickPrompts = remember(stream) {
        listOf(
            "كيف أزيل حالة عدم التعيين في الدالة الأسية؟",
            "اشرح الفرق بين الشحن والتفريغ في ثنائي القطب RC",
            "خطوات كتابة مقالة فلسفية جدلية كاملة للبكالوريا",
            "أهم تواريخ واستراتيجيات الحرب الباردة للحفظ السريع"
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "أستاذك المخصّص + فاحص المصادر",
                subtitle = "ابنِ شخصيتك التعليمية بأسلوبك ولغتك وتعلّم بحلقة تفاعلية موثّقة",
                icon = Icons.Rounded.School
            )
        }

        // Persona Switcher Carousel + "+ إنشاء أستاذ"
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                personas.forEach { p ->
                    val selected = p.id == activePersona.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectPersona(p.id) },
                        label = {
                            Text(
                                text = "${p.avatarEmoji} ${p.name} • Lv.${p.bondLevel}",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        modifier = Modifier.testTag("persona_chip_${p.id}")
                    )
                }
                OutlinedButton(
                    onClick = { showCreateDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("create_persona_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "إنشاء أستاذ جديد", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("أستاذ جديد (${personas.size}/20)")
                }
            }
        }

        // Active Persona Spotlight Card (Bond + Unlocked Modes + Quick Diagnostic)
        item {
            ActivePersonaCard(
                persona = activePersona,
                activeModeId = activeModeId,
                selectedSubject = selectedSubject,
                onSelectMode = onSelectPersonaMode,
                onEditClick = { editingPersona = activePersona },
                onStartDiagnostic = { onStartDiagnostic(selectedSubject) }
            )
        }

        // Quick 3-Question Diagnostic Flow (if active)
        if (diagnosticState !is AiUiState.Idle) {
            item {
                QuickDiagnosticCard(
                    subject = diagnosticSubject.ifBlank { selectedSubject },
                    persona = activePersona,
                    state = diagnosticState,
                    onComplete = onCompleteDiagnostic,
                    onDismiss = onDismissDiagnostic
                )
            }
        }

        // Subject selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stream.coreSubjects.forEach { subject ->
                    FilterChip(
                        selected = selectedSubject == subject,
                        onClick = { selectedSubject = subject },
                        label = { Text(subject, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
        }

        // Input glass card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_question_input"),
                    label = { Text("اسأل ${activePersona.name} في $selectedSubject...") },
                    placeholder = { Text("مثال: اشرح لي المناقشة البيانية الوسيطية بخطوات بسيطة") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${TutorStyle.fromId(activePersona.style).labelAr} • ${TutorLanguage.fromId(activePersona.language).labelAr}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            if (question.isNotBlank()) {
                                onAskTeacher(question, selectedSubject)
                                question = ""
                            }
                        },
                        enabled = teacherState !is AiUiState.Loading && question.isNotBlank(),
                        modifier = Modifier.testTag("teacher_send_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (teacherState is AiUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "إرسال", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ابدأ الدرس المصغّر")
                        }
                    }
                }
            }
        }

        // Quick suggestions
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.forEach { prompt ->
                    Surface(
                        onClick = { onAskTeacher(prompt, selectedSubject) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                            Text(prompt, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        if (teacherState is AiUiState.Loading) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = MaterialTheme.colorScheme.primary
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                        Column {
                            Text("${activePersona.avatarEmoji} ${activePersona.name} يحضّر درساً مصغّراً ويفحص المصادر...", style = MaterialTheme.typography.titleSmall)
                            Text("هدف مصغّر ← شرح مختصر ← مثال محلول ← سؤال تفاعلي ← بطاقة مراجعة", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        if (teacherState is AiUiState.Error) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = MaterialTheme.colorScheme.error
                ) {
                    Text(teacherState.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        if (history.isEmpty() && teacherState !is AiUiState.Loading) {
            item {
                EmptyStateGlassCard(
                    icon = Icons.Rounded.FactCheck,
                    title = "ابدأ رحلتك مع ${activePersona.name}",
                    tip = "جرّب «تشخيص سريع (3 أسئلة)» لتحديد مستواك، أو اطرح سؤالك ليقدّم لك درساً مصغّراً وتمريناً تفاعلياً وبطاقة مراجعة."
                )
            }
        } else {
            items(history, key = { it.id }) { msg ->
                TeacherResultCard(
                    msg = msg,
                    evalState = interactiveEvaluations[msg.id],
                    memoryEnabled = activePersona.memoryEnabled,
                    onSubmitAnswer = { ans -> onSubmitInteractiveAnswer(msg, ans) },
                    onAppendMemoryNote = onAppendMemoryNote,
                    onSaveFlashcard = onSaveFlashcard
                )
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showCreateDialog) {
        PersonaBuilderDialog(
            existingPersona = null,
            availableSubjects = stream.coreSubjects,
            canDelete = false,
            onDismiss = { showCreateDialog = false },
            onSave = { name, emoji, style, lang, diff, specs, tone, sig, memEnabled, _ ->
                onCreatePersona(name, emoji, style, lang, diff, specs, tone, sig, memEnabled)
                showCreateDialog = false
            }
        )
    }

    editingPersona?.let { target ->
        PersonaBuilderDialog(
            existingPersona = target,
            availableSubjects = stream.coreSubjects,
            canDelete = personas.size > 1 && target.id != "default_amin",
            onDismiss = { editingPersona = null },
            onSave = { name, emoji, style, lang, diff, specs, tone, sig, memEnabled, memSummary ->
                if (target.id == "default_amin") {
                    onCreatePersona(name, emoji, style, lang, diff, specs, tone, sig, memEnabled)
                } else {
                    onUpdatePersona(target.id, name, emoji, style, lang, diff, specs, tone, sig, memEnabled, memSummary)
                }
                editingPersona = null
            },
            onDelete = {
                onDeletePersona(target.id)
                editingPersona = null
            }
        )
    }
}

@Composable
private fun ActivePersonaCard(
    persona: TutorPersona,
    activeModeId: String,
    selectedSubject: String,
    onSelectMode: (String) -> Unit,
    onEditClick: () -> Unit,
    onStartDiagnostic: () -> Unit
) {
    val style = TutorStyle.fromId(persona.style)
    val diff = TutorDifficulty.fromId(persona.difficulty)
    val bondProgress = ((persona.sessionsCount % 2L).toFloat() / 2f).coerceIn(0.15f, 1f)

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(persona.avatarEmoji, style = MaterialTheme.typography.headlineMedium)
                Column {
                    Text(persona.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${style.labelAr} • ${diff.labelAr} • ${persona.tone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            OutlinedButton(
                onClick = onEditClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("edit_persona_button")
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = "تعديل الشخصية والذاكرة", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تخصيص")
            }
        }

        if (persona.signature.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "«${persona.signature}»",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bond Level Progress
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = AuroraAmber, modifier = Modifier.size(16.dp))
                Text("الرابطة: المستوى ${persona.bondLevel}", style = MaterialTheme.typography.labelLarge, color = AuroraAmber)
            }
            Text(
                text = "${persona.sessionsCount} جلسة • ذاكرة ${if (persona.memoryEnabled) "مفعّلة" else "متوقفة"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { bondProgress },
            modifier = Modifier.fillMaxWidth().height(5.dp),
            color = AuroraAmber,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Unlocked Modes Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TutorUnlockedMode.entries.forEach { mode ->
                val unlocked = mode.id in persona.unlockedModes
                FilterChip(
                    selected = unlocked && activeModeId == mode.id,
                    onClick = { onSelectMode(mode.id) },
                    leadingIcon = if (!unlocked) {
                        { Icon(Icons.Rounded.Lock, contentDescription = "مغلق", modifier = Modifier.size(14.dp)) }
                    } else null,
                    label = {
                        Text(
                            text = if (unlocked) mode.labelAr else "${mode.labelAr} (Lv.${mode.requiredBond})",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quick 3-Question Diagnostic CTA
        OutlinedButton(
            onClick = onStartDiagnostic,
            modifier = Modifier.fillMaxWidth().testTag("start_diagnostic_button"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("تشخيص سريع (3 أسئلة) في $selectedSubject")
        }
    }
}

@Composable
private fun QuickDiagnosticCard(
    subject: String,
    persona: TutorPersona,
    state: AiUiState<List<AiGeneratedQuizItem>>,
    onComplete: (subject: String, correct: Int, total: Int, saveToMemory: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = EmeraldGlow.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${persona.avatarEmoji} تشخيص سريع — $subject", style = MaterialTheme.typography.titleMedium, color = EmeraldGlow)
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }

        when (state) {
            is AiUiState.Loading -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text("جاري إعداد 3 أسئلة لتحديد مستواك...", style = MaterialTheme.typography.bodyMedium)
                }
            }
            is AiUiState.Error -> {
                Text(state.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            is AiUiState.Success -> {
                val questions = state.data
                val selections = remember(questions) { mutableStateMapOf<Int, Int>() }
                var saveToMemory by remember { mutableStateOf(persona.memoryEnabled) }

                questions.forEachIndexed { qIdx, item ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${qIdx + 1}) ${item.question}", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    item.options.forEachIndexed { oIdx, opt ->
                        val picked = selections[qIdx] == oIdx
                        Surface(
                            onClick = { selections[qIdx] = oIdx },
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(
                                1.dp,
                                if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                if (persona.memoryEnabled) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = saveToMemory, onCheckedChange = { saveToMemory = it })
                        Text("احفظ مستوى التشخيص في ذاكرة ${persona.name} (بموافقتي)", style = MaterialTheme.typography.bodySmall)
                    }
                }
                val allAnswered = selections.size >= questions.size && questions.isNotEmpty()
                Button(
                    onClick = {
                        val correct = questions.indices.count { i -> selections[i] == questions[i].correctIndex }
                        onComplete(subject, correct, questions.size, saveToMemory)
                    },
                    enabled = allAnswered,
                    modifier = Modifier.fillMaxWidth().testTag("submit_diagnostic_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("إنهاء التشخيص واحتساب المستوى (+25 XP)")
                }
            }
            AiUiState.Idle -> Unit
        }
    }
}

@Composable
private fun TeacherResultCard(
    msg: TeacherChatMessage,
    evalState: AiUiState<InteractiveAnswerEvaluation>?,
    memoryEnabled: Boolean,
    onSubmitAnswer: (String) -> Unit,
    onAppendMemoryNote: (String) -> Unit,
    onSaveFlashcard: (subject: String, front: String, back: String) -> Unit
) {
    val res = msg.result
    var studentAnswer by remember(msg.id) { mutableStateOf("") }
    var flashcardSaved by remember(msg.id) { mutableStateOf(false) }
    var memoryNoteSaved by remember(msg.id) { mutableStateOf(false) }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    ) {
        // Student question header + Persona tag
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "${msg.personaEmoji} ${msg.personaName} • ${msg.subject}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(msg.question, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        // Step 1: Micro-goal
        if (res.microGoalAr.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "🎯 الهدف المصغّر: ${res.microGoalAr}",
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldGlow
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Step 2: Concise Explanation
        Text(
            text = res.answerAr,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Step 3: Worked Example
        if (res.workedExampleAr.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("📝 مثال محلول:", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(res.workedExampleAr, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Step 4: Interactive Verification Question + Instant Grading
        if (res.interactiveQuestionAr.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AuroraAmber.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, AuroraAmber.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("⚡ دورك الآن — سؤال تفاعلي:", style = MaterialTheme.typography.titleSmall, color = AuroraAmber)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(res.interactiveQuestionAr, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = studentAnswer,
                        onValueChange = { studentAnswer = it },
                        label = { Text("اكتب محاولتك هنا قبل التصحيح...") },
                        minLines = 1,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("interactive_answer_input_${msg.id}")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onSubmitAnswer(studentAnswer) },
                        enabled = studentAnswer.isNotBlank() && evalState !is AiUiState.Loading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("submit_interactive_answer_${msg.id}")
                    ) {
                        if (evalState is AiUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("جاري التصحيح الفوري...")
                        } else {
                            Text("تحقق من إجابتي (+XP)")
                        }
                    }

                    when (evalState) {
                        is AiUiState.Success -> {
                            val ev = evalState.data
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = (if (ev.isCorrect) EmeraldGlow else AuroraAmber).copy(alpha = 0.15f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (ev.isCorrect) "✅ إجابة موفّقة!" else "💡 تصحيح موجّه:",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (ev.isCorrect) EmeraldGlow else AuroraAmber
                                    )
                                    Text(ev.correctionWithWhyAr, style = MaterialTheme.typography.bodyMedium)
                                    Text(ev.encouragementAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    if (memoryEnabled && ev.memoryNoteSuggestionAr.isNotBlank() && !memoryNoteSaved) {
                                        TextButton(
                                            onClick = {
                                                onAppendMemoryNote(ev.memoryNoteSuggestionAr)
                                                memoryNoteSaved = true
                                            }
                                        ) {
                                            Text("💾 احفظ للذاكرة (بموافقتي): «${ev.memoryNoteSuggestionAr}»")
                                        }
                                    }
                                }
                            }
                        }
                        is AiUiState.Error -> {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(evalState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        else -> Unit
                    }
                }
            }
        }

        // Step 5: One-tap Flashcard Save
        if (res.flashcardFrontAr.isNotBlank() && res.flashcardBackAr.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    if (!flashcardSaved) {
                        onSaveFlashcard(msg.subject, res.flashcardFrontAr, res.flashcardBackAr)
                        flashcardSaved = true
                    }
                },
                enabled = !flashcardSaved,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (flashcardSaved) Icons.Rounded.CheckCircle else Icons.Rounded.BookmarkAdd,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (flashcardSaved) "تم حفظ بطاقة المراجعة ✓" else "حفظ كبطاقة مراجعة (تباعد زمني)")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Curriculum alignment pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Rounded.Verified, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(18.dp))
            Text(
                text = res.curriculumAlignmentNote,
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldGlow
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Source Sufficiency Checker Report (فاحص المصادر)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.FactCheck, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text("تقرير فاحص المصادر", style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        text = "${res.sourceSufficiencyScore}% • ${res.sourceSufficiencyStatus}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (res.sourceSufficiencyScore >= 75) EmeraldGlow else AuroraAmber,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { res.sourceSufficiencyScore / 100f },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = if (res.sourceSufficiencyScore >= 75) EmeraldGlow else AuroraAmber,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                    Text(
                        text = "استعلام البحث المحسّن: ${res.refinedQuery}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (res.sources.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text("المصادر المُقيّمة (ملاءمة / وضوح / موثوقية)", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            res.sources.forEach { src ->
                SourceEvalItem(src)
            }
        }
    }
}

@Composable
private fun SourceEvalItem(src: EvaluatedSource) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(src.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Text(src.platform, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ملاءمة ${src.relevanceScore}/10", style = MaterialTheme.typography.labelSmall, color = EmeraldGlow)
                Text("وضوح ${src.clarityScore}/10", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text("موثوقية ${src.reliabilityScore}/10", style = MaterialTheme.typography.labelSmall, color = AuroraAmber)
            }
            if (src.verdict.isNotBlank()) {
                Text(src.verdict, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
