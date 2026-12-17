package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.PersonaSafetyFilter
import com.example.data.TutorDifficulty
import com.example.data.TutorLanguage
import com.example.data.TutorPersona
import com.example.data.TutorStyle
import com.example.ui.theme.EmeraldGlow

private val AVATAR_EMOJIS = listOf("🧑‍🏫", "👩‍🏫", "🧠", "📐", "⚛️", "🧬", "📚", "🎓", "🧭", "⚡")

private val TONE_PRESETS = listOf(
    "صبور ومشجّع",
    "حازم ومنظّم",
    "مرح وقريب من الطالب",
    "تحليلي وعميق"
)

@Composable
fun PersonaBuilderDialog(
    existingPersona: TutorPersona?,
    availableSubjects: List<String>,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (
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
    onDelete: (() -> Unit)? = null
) {
    var name by remember(existingPersona) { mutableStateOf(existingPersona?.name ?: "") }
    var avatarEmoji by remember(existingPersona) { mutableStateOf(existingPersona?.avatarEmoji ?: "🧑‍🏫") }
    var style by remember(existingPersona) {
        mutableStateOf(TutorStyle.fromId(existingPersona?.style ?: TutorStyle.SOCRATIC.id))
    }
    var language by remember(existingPersona) {
        mutableStateOf(TutorLanguage.fromId(existingPersona?.language ?: TutorLanguage.AR_DARIJA_LIGHT.id))
    }
    var difficulty by remember(existingPersona) {
        mutableStateOf(TutorDifficulty.fromId(existingPersona?.difficulty ?: TutorDifficulty.STANDARD.id))
    }
    var selectedSpecialties by remember(existingPersona, availableSubjects) {
        mutableStateOf(
            existingPersona?.specialties?.ifEmpty { availableSubjects.take(2) }
                ?: availableSubjects.take(2).ifEmpty { listOf("الرياضيات") }
        )
    }
    var tone by remember(existingPersona) { mutableStateOf(existingPersona?.tone ?: "صبور ومشجّع") }
    var signature by remember(existingPersona) {
        mutableStateOf(existingPersona?.signature ?: "يسأل دائماً: واش راك فهمت من هذا؟")
    }
    var memoryEnabled by remember(existingPersona) { mutableStateOf(existingPersona?.memoryEnabled ?: true) }
    var memorySummary by remember(existingPersona) { mutableStateOf(existingPersona?.memorySummary ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(if (existingPersona == null) "بناء شخصيتك التعليمية" else "تعديل الأستاذ والذاكرة")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Avatar picker
                Text("الرمز التعبيري:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AVATAR_EMOJIS.forEach { em ->
                        FilterChip(
                            selected = avatarEmoji == em,
                            onClick = { avatarEmoji = em },
                            label = { Text(em, style = MaterialTheme.typography.titleMedium) }
                        )
                    }
                }

                // Name
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(50)
                        errorText = null
                    },
                    label = { Text("اسم الأستاذ (مثال: الأستاذ أمين)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("persona_name_input")
                )

                // Style
                Text("أسلوب التدريس:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TutorStyle.entries.forEach { st ->
                        FilterChip(
                            selected = style == st,
                            onClick = { style = st },
                            label = { Text(st.labelAr) },
                            modifier = Modifier.testTag("persona_style_${st.id}")
                        )
                    }
                }
                Text(
                    text = style.promptDescAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Language
                Text("لغة الشرح:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TutorLanguage.entries.forEach { lg ->
                        FilterChip(
                            selected = language == lg,
                            onClick = { language = lg },
                            label = { Text(lg.labelAr) }
                        )
                    }
                }

                // Difficulty
                Text("مستوى الصعوبة:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TutorDifficulty.entries.forEach { df ->
                        FilterChip(
                            selected = difficulty == df,
                            onClick = { difficulty = df },
                            label = { Text("${df.labelAr} (×${df.xpWeight} XP)") }
                        )
                    }
                }

                // Specialties
                Text("المواد المتخصص فيها:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableSubjects.forEach { sub ->
                        val selected = sub in selectedSpecialties
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedSpecialties = if (selected) {
                                    if (selectedSpecialties.size > 1) selectedSpecialties - sub else selectedSpecialties
                                } else {
                                    (selectedSpecialties + sub).take(10)
                                }
                            },
                            label = { Text(sub) }
                        )
                    }
                }

                // Tone presets + custom
                Text("النبرة:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TONE_PRESETS.forEach { preset ->
                        FilterChip(
                            selected = tone == preset,
                            onClick = { tone = preset },
                            label = { Text(preset) }
                        )
                    }
                }
                OutlinedTextField(
                    value = tone,
                    onValueChange = { tone = it.take(80) },
                    label = { Text("وصف النبرة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Signature
                OutlinedTextField(
                    value = signature,
                    onValueChange = { signature = it.take(140) },
                    label = { Text("عبارة أو عادة مميزة (Signature)") },
                    placeholder = { Text("مثال: يسأل دائماً: واش راك فهمت من هذا؟") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                // Memory & Privacy controls
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Security, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(18.dp))
                                Column {
                                    Text("ذاكرة نقاط الضعف (بموافقتك)", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "نصية فقط وخاصة بحسابك؛ يمكنك تعديلها أو مسحها في أي لحظة.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = memoryEnabled,
                                onCheckedChange = { memoryEnabled = it },
                                modifier = Modifier.testTag("persona_memory_toggle")
                            )
                        }

                        if (memoryEnabled || memorySummary.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = memorySummary,
                                onValueChange = { memorySummary = it.take(1000) },
                                label = { Text("ملخص الذاكرة (${memorySummary.length}/1000)") },
                                placeholder = { Text("مثال: ضعيف في المشتقات، قوي في الهندسة.") },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("persona_memory_input")
                            )
                            if (memorySummary.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                TextButton(
                                    onClick = { memorySummary = "" },
                                    modifier = Modifier.testTag("persona_clear_memory_button")
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("مسح الذاكرة بنقرة واحدة")
                                }
                            }
                        }
                    }
                }

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (existingPersona != null && canDelete && onDelete != null) {
                    OutlinedButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("حذف هذه الشخصية")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val err = PersonaSafetyFilter.validate(name, tone, signature)
                    if (err != null) {
                        errorText = err
                    } else {
                        onSave(
                            name,
                            avatarEmoji,
                            style,
                            language,
                            difficulty,
                            selectedSpecialties,
                            tone,
                            signature,
                            memoryEnabled,
                            memorySummary
                        )
                    }
                },
                modifier = Modifier.testTag("persona_save_button")
            ) {
                Text(if (existingPersona == null) "إنشاء الأستاذ" else "حفظ التعديلات")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
