package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.AlgerianBacCurriculum
import com.example.data.AvatarAccessory
import com.example.data.AvatarHairStyle
import com.example.data.AvatarOutfitColor
import com.example.data.AvatarSkinTone
import com.example.data.BacBadge
import com.example.data.BacStream
import com.example.data.CharacterSkin
import com.example.data.CharacterState
import com.example.data.DailyStage
import com.example.data.DailyTask
import com.example.data.EnergyMode
import com.example.data.ExamAttempt
import com.example.data.LeaderboardEntry
import com.example.data.LessonProgress
import com.example.data.LoungeStatus
import com.example.data.PomodoroSession
import com.example.data.RankTier
import com.example.data.ReviewStatus
import com.example.data.ServerLoungeMember
import com.example.data.UserProfile
import com.example.data.streakXpMultiplier
import com.example.ui.components.AnimatedBacCharacter
import com.example.ui.components.BacCountdownChip
import com.example.ui.components.EmptyStateGlassCard
import com.example.ui.components.GlassCard
import com.example.ui.components.RankBadgePill
import com.example.ui.components.SectionHeader
import com.example.ui.components.rankColor
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.PomodoroTimerState
import java.util.Calendar

@Composable
fun PlanPomodoroScreen(
    profile: UserProfile,
    tasks: List<DailyTask>,
    sessions: List<PomodoroSession>,
    leaderboard: List<LeaderboardEntry>,
    examAttempts: List<ExamAttempt>,
    lessonProgress: List<LessonProgress>,
    badges: List<BacBadge>,
    character: CharacterState,
    serverLounge: List<ServerLoungeMember>,
    isCloudSynced: Boolean,
    timerState: PomodoroTimerState,
    onSetEnergyMode: (EnergyMode) -> Unit,
    onAddTask: (String, String, DailyStage, EnergyMode) -> Unit,
    onToggleTask: (DailyTask) -> Unit,
    onCarryOverTasks: (List<DailyTask>) -> Unit,
    onDeleteTask: (String) -> Unit,
    onSetDuration: (Int) -> Unit,
    onSetPomodoroSubject: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onFinishSessionNow: () -> Unit,
    onToggleFocusMode: (Boolean) -> Unit,
    onBuyOrEquipSkin: (CharacterSkin) -> Unit,
    onSaveCharacterCustomization: (
        equippedSkinId: String,
        hairStyle: AvatarHairStyle,
        skinTone: AvatarSkinTone,
        outfitColor: AvatarOutfitColor,
        accessory: AvatarAccessory,
        motto: String,
        loungeStatus: LoungeStatus
    ) -> Unit,
    onSetLoungeStatus: (LoungeStatus) -> Unit,
    onCheerServerMember: (ServerLoungeMember) -> Unit,
    onSignInGoogle: () -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0 = مهام اليوم, 1 = بومودورو, 2 = شخصيتي والسيرفر
    var showAddTaskDialog by remember { mutableStateOf(false) }

    val stream = BacStream.fromId(profile.streamId)
    val energyMode = EnergyMode.fromId(profile.energyMode)
    val currentRank = RankTier.fromXp(profile.xp)
    val nextRank = RankTier.nextTier(currentRank)

    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val quoteOfDay = AlgerianBacCurriculum.dailyMotivationalQuotes[dayOfYear % AlgerianBacCurriculum.dailyMotivationalQuotes.size]

    // Focus Mode full-screen dimmed starfield view
    if (timerState.focusMode) {
        FocusModeOverlay(
            timerState = timerState,
            onToggleTimer = onToggleTimer,
            onFinishNow = onFinishSessionNow,
            onExitFocus = { onToggleFocusMode(false) }
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header Card: BAC Countdown + Streak + Rank Badge
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BacCountdownChip()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "سلسلة الأيام",
                            tint = AuroraAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${profile.streakDays} يوم",
                            style = MaterialTheme.typography.labelLarge,
                            color = AuroraAmber
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimatedBacCharacter(
                        skinId = character.equippedSkinId,
                        hairStyleId = character.hairStyle,
                        skinToneId = character.skinTone,
                        outfitColorId = character.outfitColor,
                        accessoryId = character.accessoryId,
                        loungeStatusId = character.loungeStatus,
                        size = 64.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مرحباً ${profile.displayName}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "شعبة ${stream.shortAr}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "• 🪙 ${character.coins}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = AuroraAmber
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RankBadgePill(rank = currentRank, xp = profile.xp)
                    if (nextRank != null) {
                        Text(
                            text = "التالي: ${nextRank.titleAr} (${nextRank.minXp} XP)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (nextRank != null) {
                    val progress = ((profile.xp - currentRank.minXp).toFloat() /
                        (nextRank.minXp - currentRank.minXp).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = rankColor(currentRank),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // Sub-tab switcher: Daily Plan vs Pomodoro & Ranks vs Animated Character & Server Lounge
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 3),
                    modifier = Modifier.testTag("tab_daily_plan")
                ) {
                    Text("مهام اليوم")
                }
                SegmentedButton(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 3),
                    modifier = Modifier.testTag("tab_pomodoro_ranks")
                ) {
                    Text("بومودورو")
                }
                SegmentedButton(
                    selected = selectedSubTab == 2,
                    onClick = { selectedSubTab = 2 },
                    shape = SegmentedButtonDefaults.itemShape(2, 3),
                    modifier = Modifier.testTag("tab_character_lounge")
                ) {
                    Text("شخصيتي")
                }
            }
        }

        if (selectedSubTab == 0) {
            // Energy Mode Card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = AuroraAmber)
                        Text("وضع طاقتك اليوم", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EnergyMode.entries.forEach { mode ->
                            FilterChip(
                                selected = energyMode == mode,
                                onClick = { onSetEnergyMode(mode) },
                                label = { Text(mode.labelAr, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.weight(1f).testTag("energy_mode_${mode.id}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = energyMode.hintAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Action row: Add Task + Carry over unfinished
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showAddTaskDialog = true },
                        modifier = Modifier.weight(1f).testTag("add_task_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مهمة جديدة")
                    }
                    OutlinedButton(
                        onClick = { onCarryOverTasks(tasks) },
                        modifier = Modifier.weight(1f).testTag("carry_over_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ترحيل المتأخرة")
                    }
                }
            }

            // 3 Daily Stages
            if (tasks.isEmpty()) {
                item {
                    EmptyStateGlassCard(
                        icon = Icons.Rounded.EventNote,
                        title = "خطتك اليومية جاهزة للانطلاق",
                        tip = "أضف 3 مهام صغيرة موزعة على الصباح والمساء والليل حسب طاقتك."
                    )
                }
            } else {
                DailyStage.entries.forEach { stage ->
                    val stageTasks = tasks.filter { it.stage == stage.id }
                    if (stageTasks.isNotEmpty()) {
                        item {
                            Text(
                                text = "${stage.labelAr} (${stageTasks.count { it.done }}/${stageTasks.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(stageTasks, key = { it.id }) { task ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = task.done,
                                        onCheckedChange = { onToggleTask(task) },
                                        modifier = Modifier.testTag("task_check_${task.id}")
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                                            color = if (task.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(task.subject, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                            Text(EnergyMode.fromId(task.energyTag).labelAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (task.carriedOver) {
                                                Text("مرحّلة", style = MaterialTheme.typography.labelSmall, color = AuroraAmber)
                                            }
                                        }
                                    }
                                    IconButton(onClick = { onDeleteTask(task.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "حذف المهمة",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // End-of-Day & Weekly Report Card (الحصيلة الأسبوعية ومراجعة نهاية اليوم)
            item {
                val doneTasks = tasks.count { it.done }
                val masteredLessons = lessonProgress.count { it.reviewStatus == ReviewStatus.MASTERED.id }
                val avgExam = if (examAttempts.isNotEmpty()) examAttempts.map { it.scoreOutOf20 }.average() else 0.0
                val hoursFocused = profile.totalFocusMinutes / 60.0

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = EmeraldGlow.copy(alpha = 0.5f)
                ) {
                    Text("الحصيلة ومراجعة نهاية اليوم", style = MaterialTheme.typography.titleMedium, color = EmeraldGlow)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatMetricBox("ساعات التركيز", "%.1f س".format(hoursFocused))
                        StatMetricBox("المهام المنجزة", "$doneTasks / ${tasks.size}")
                        StatMetricBox("دروس متقنة", "$masteredLessons")
                        StatMetricBox("معدل الامتحان", if (examAttempts.isEmpty()) "—" else "%.1f/20".format(avgExam))
                    }
                }
            }

            // Motivational Badges & Streak Multiplier Showcase
            item {
                val multiplier = streakXpMultiplier(profile.streakDays)
                val unlockedCount = badges.count { it.unlocked }
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = AuroraAmber.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🏅 الشارات والإنجازات ($unlockedCount/${badges.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = AuroraAmber
                        )
                        Text(
                            text = "مضاعف السلسلة: ×%.2f XP".format(multiplier),
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldGlow
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        badges.forEach { badge ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (badge.unlocked) EmeraldGlow.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(
                                    1.dp,
                                    if (badge.unlocked) EmeraldGlow else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(badge.emoji, style = MaterialTheme.typography.titleLarge)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = badge.titleAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (badge.unlocked) EmeraldGlow else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (badge.unlocked) "مفتوحة ✓" else badge.progressText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Daily Motivational Quote
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "✨ عبارة اليوم التحفيزية",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "«$quoteOfDay»",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        } else if (selectedSubTab == 1) {
            // POMODORO TIMER CARD
            item {
                val totalSecs = (timerState.durationMinutes * 60).coerceAtLeast(1)
                val progress = timerState.remainingSeconds.toFloat() / totalSecs.toFloat()
                val mins = timerState.remainingSeconds / 60
                val secs = timerState.remainingSeconds % 60
                val primaryColor = MaterialTheme.colorScheme.primary
                val trackColor = MaterialTheme.colorScheme.surfaceVariant

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Subject selector for session
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            stream.coreSubjects.forEach { sub ->
                                FilterChip(
                                    selected = timerState.selectedSubject == sub,
                                    onClick = { onSetPomodoroSubject(sub) },
                                    label = { Text(sub, style = MaterialTheme.typography.labelMedium) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Circular Pomodoro Ring
                        Box(
                            modifier = Modifier.size(190.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                                drawArc(
                                    color = trackColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = stroke
                                )
                                drawArc(
                                    color = primaryColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    style = stroke
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "%02d:%02d".format(mins, secs),
                                    style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = timerState.selectedSubject,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Duration presets
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 25, 45, 50).forEach { m ->
                                FilterChip(
                                    selected = timerState.durationMinutes == m,
                                    onClick = { onSetDuration(m) },
                                    label = { Text("$m د") }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onToggleTimer,
                                modifier = Modifier.weight(1f).testTag("pomodoro_toggle_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = if (timerState.running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (timerState.running) "إيقاف مؤقت" else "ابدأ الجلسة")
                            }
                            OutlinedButton(
                                onClick = onResetTimer,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "إعادة ضبط", modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onToggleFocusMode(true) },
                                modifier = Modifier.weight(1f).testTag("focus_mode_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.SelfImprovement, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("وضع التركيز العميق")
                            }
                            OutlinedButton(
                                onClick = onFinishSessionNow,
                                modifier = Modifier.weight(1f).testTag("complete_pomodoro_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تسجيل (+XP و 🪙)")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                onSetLoungeStatus(LoungeStatus.BREAK)
                                selectedSubTab = 2
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("enter_break_lounge_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("☕ دخول استراحة السيرفر ومشاهدة الشخصيات")
                        }
                    }
                }
            }

            // Competitive Leaderboard
            item {
                SectionHeader(
                    title = "لوحة المتصدرين (الرتب)",
                    subtitle = "برونزي ← فضي ← ذهبي ← بلاتيني ← ماسي ← أستاذ الباك",
                    icon = Icons.Rounded.EmojiEvents
                )
            }

            if (leaderboard.isEmpty()) {
                item {
                    EmptyStateGlassCard(
                        icon = Icons.Rounded.EmojiEvents,
                        title = "أنت أول المتنافسين!",
                        tip = "أكمل جلسة بومودورو لترتفع نقاط XP الخاصة بك وتظهر في الصدارة."
                    )
                }
            } else {
                items(leaderboard.take(10), key = { it.id.ifBlank { it.userId } }) { entry ->
                    val idx = leaderboard.indexOf(entry) + 1
                    val tier = RankTier.fromId(entry.rank)
                    val isMe = entry.userId == profile.userId
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 12.dp,
                        borderColor = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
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
                                Text(
                                    text = "#$idx",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = if (idx <= 3) AuroraAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column {
                                    Text(
                                        text = if (isMe) "${entry.displayName} (أنت)" else entry.displayName,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = BacStream.fromId(entry.streamId).shortAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            RankBadgePill(rank = tier, xp = entry.xp)
                        }
                    }
                }
            }

            // Recent Sessions Log
            if (sessions.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "سجل جلسات البومودورو",
                        icon = Icons.Rounded.Timer
                    )
                }
                items(sessions.take(6), key = { it.id }) { session ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(session.subject, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${session.durationMinutes} دقيقة ${if (session.focusMode) "• وضع تركيز" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "+${session.xpEarned} XP",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = EmeraldGlow
                            )
                        }
                    }
                }
            }
        } else {
            item {
                CharacterLoungePanel(
                    profile = profile,
                    character = character,
                    serverLounge = serverLounge,
                    isCloudSynced = isCloudSynced,
                    onBuyOrEquipSkin = onBuyOrEquipSkin,
                    onSaveCustomization = onSaveCharacterCustomization,
                    onSetLoungeStatus = onSetLoungeStatus,
                    onCheerMember = onCheerServerMember,
                    onSignInGoogle = onSignInGoogle
                )
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showAddTaskDialog) {
        AddTaskDialog(
            subjects = stream.coreSubjects,
            defaultEnergy = energyMode,
            onDismiss = { showAddTaskDialog = false },
            onConfirm = { title, subject, stage, energy ->
                onAddTask(title, subject, stage, energy)
                showAddTaskDialog = false
            }
        )
    }
}

@Composable
private fun StatMetricBox(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FocusModeOverlay(
    timerState: PomodoroTimerState,
    onToggleTimer: () -> Unit,
    onFinishNow: () -> Unit,
    onExitFocus: () -> Unit
) {
    val mins = timerState.remainingSeconds / 60
    val secs = timerState.remainingSeconds % 60
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SelfImprovement,
                contentDescription = "وضع التركيز",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "وضع التركيز العميق — ${timerState.selectedSubject}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = "%02d:%02d".format(mins, secs),
                style = MaterialTheme.typography.displayLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "كل شيء مُخفت لتبقى مركزاً على هدفك فقط (+20 XP مكافأة التركيز)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onToggleTimer, shape = RoundedCornerShape(16.dp)) {
                    Text(if (timerState.running) "إيقاف مؤقت" else "تشغيل")
                }
                OutlinedButton(onClick = onFinishNow, shape = RoundedCornerShape(16.dp)) {
                    Text("إنهاء وحفظ")
                }
            }
            TextButton(onClick = onExitFocus) {
                Text("الخروج من وضع التركيز")
            }
        }
    }
}

@Composable
private fun AddTaskDialog(
    subjects: List<String>,
    defaultEnergy: EnergyMode,
    onDismiss: () -> Unit,
    onConfirm: (String, String, DailyStage, EnergyMode) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf(subjects.firstOrNull() ?: "الرياضيات") }
    var stage by remember { mutableStateOf(DailyStage.MORNING) }
    var energy by remember { mutableStateOf(defaultEnergy) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة مهمة لخطة اليوم") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان المهمة") },
                    placeholder = { Text("مثال: حل موضوع بكالوريا 2023") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_task_title_input")
                )
                Text("المادة:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subjects.forEach { s ->
                        FilterChip(
                            selected = subject == s,
                            onClick = { subject = s },
                            label = { Text(s) }
                        )
                    }
                }
                Text("المرحلة اليومية:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DailyStage.entries.forEach { st ->
                        FilterChip(
                            selected = stage == st,
                            onClick = { stage = st },
                            label = { Text(st.labelAr.removePrefix("فترة ").removePrefix("الفترة ")) }
                        )
                    }
                }
                Text("الطاقة المطلوبة:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EnergyMode.entries.forEach { em ->
                        FilterChip(
                            selected = energy == em,
                            onClick = { energy = em },
                            label = { Text(em.labelAr.removePrefix("طاقة ")) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onConfirm(title, subject, stage, energy) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("confirm_add_task_button")
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
