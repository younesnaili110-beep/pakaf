package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Difference
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ai.WorkshopDiffProposal
import com.example.data.BacStream
import com.example.data.StudySite
import com.example.data.UserProfile
import com.example.ui.components.EmptyStateGlassCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AccentThemePreset
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.AiUiState

@Composable
fun WorkshopScreen(
    profile: UserProfile,
    isCloudSynced: Boolean,
    studySites: List<StudySite>,
    generatedHtmlState: AiUiState<String>,
    workshopDiffState: AiUiState<WorkshopDiffProposal>,
    onGenerateSite: (topic: String, subject: String) -> Unit,
    onSaveSite: (title: String, subject: String, html: String) -> Unit,
    onDeleteSite: (String) -> Unit,
    onSelectAccentTheme: (String) -> Unit,
    onRequestWorkshopDiff: (String) -> Unit,
    onApplyWorkshopDiff: (WorkshopDiffProposal) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOut: () -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = صانع المواقع, 1 = الورشة والتخصيص
    val stream = BacStream.fromId(profile.streamId)

    var siteTopic by remember { mutableStateOf("") }
    var siteSubject by remember(stream) { mutableStateOf(stream.coreSubjects.firstOrNull() ?: "الرياضيات") }
    var previewHtml by remember { mutableStateOf<String?>(null) }

    var workshopPrompt by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "صانع المواقع والورشة",
                subtitle = "توليد صفحات مراجعة HTML تفاعلية وتخصيص الواجهة بالذكاء الاصطناعي",
                icon = Icons.Rounded.Build
            )
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("tab_site_builder")
                ) { Text("صانع مواقع المراجعة") }
                SegmentedButton(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("tab_workshop_customize")
                ) { Text("الورشة والوكيل") }
            }
        }

        if (subTab == 0) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("ولّد موقع مراجعة HTML تفاعلي لدرسك", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        stream.coreSubjects.forEach { s ->
                            FilterChip(selected = siteSubject == s, onClick = { siteSubject = s }, label = { Text(s) })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = siteTopic,
                        onValueChange = { siteTopic = it },
                        label = { Text("عنوان الدرس أو المحور") },
                        placeholder = { Text("مثال: ملخص الدوال الأسية مع بطاقات تفاعلية") },
                        modifier = Modifier.fillMaxWidth().testTag("site_topic_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (siteTopic.isNotBlank()) {
                                previewHtml = null
                                onGenerateSite(siteTopic, siteSubject)
                            }
                        },
                        enabled = generatedHtmlState !is AiUiState.Loading && siteTopic.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("generate_site_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (generatedHtmlState is AiUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جاري بناء صفحة HTML...")
                        } else {
                            Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("توليد موقع المراجعة بالذكاء الاصطناعي")
                        }
                    }
                }
            }

            if (generatedHtmlState is AiUiState.Error) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = MaterialTheme.colorScheme.error) {
                        Text(generatedHtmlState.message, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            val htmlToPreview = previewHtml ?: (generatedHtmlState as? AiUiState.Success)?.data
            if (!htmlToPreview.isNullOrBlank()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = MaterialTheme.colorScheme.primary
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("معاينة آمنة لصفحة المراجعة", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            if (previewHtml == null) {
                                Button(
                                    onClick = {
                                        onSaveSite(
                                            siteTopic.ifBlank { "صفحة $siteSubject" },
                                            siteSubject,
                                            htmlToPreview
                                        )
                                    },
                                    modifier = Modifier.testTag("save_site_cloud_button"),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("حفظ سحابي")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        SafeHtmlPreviewBox(
                            html = htmlToPreview,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(340.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                }
            }

            item {
                Text("مواقعك المحفوظة سحابياً (${studySites.size})", style = MaterialTheme.typography.titleMedium)
            }

            if (studySites.isEmpty()) {
                item {
                    EmptyStateGlassCard(
                        icon = Icons.Rounded.Code,
                        title = "لم تحفظ أي موقع مراجعة بعد",
                        tip = "ولّد صفحة مراجعة تفاعلية لدرسك المفضل ثم اضغط حفظ سحابي للرجوع إليها في أي وقت."
                    )
                }
            } else {
                items(studySites, key = { it.id }) { site ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(site.title, style = MaterialTheme.typography.titleSmall)
                                Text(site.subject, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Row {
                                IconButton(onClick = { previewHtml = site.htmlContent }) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = "معاينة الموقع", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDeleteSite(site.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الموقع", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Theme customization presets
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("تخصيص الهوية البصرية (أورورا)", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AccentThemePreset.entries.forEach { preset ->
                            val selected = profile.accentTheme == preset.id
                            Surface(
                                onClick = { onSelectAccentTheme(preset.id) },
                                modifier = Modifier.weight(1f).testTag("theme_preset_${preset.id}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) preset.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) preset.primary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(preset.primary)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(preset.labelAr.substringBefore(" "), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            // AI Self-Builder Diff Agent
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Difference, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("وكيل الورشة الذكي (معاينة الفرق Diff قبل التطبيق)", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "اطلب تعديلاً في أجواء المراجعة أو مستوى الضغط اليومي، وسيقترح الوكيل التعديل مع عرض الفرق قبل موافقتك.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = workshopPrompt,
                        onValueChange = { workshopPrompt = it },
                        label = { Text("ماذا تريد أن تعدّل في بيئة مراجعتك؟") },
                        placeholder = { Text("مثال: أشعر بالتعب وأحتاج أجواء هادئة ومهمة خفيفة في التاريخ") },
                        modifier = Modifier.fillMaxWidth().testTag("workshop_prompt_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { if (workshopPrompt.isNotBlank()) onRequestWorkshopDiff(workshopPrompt) },
                        enabled = workshopDiffState !is AiUiState.Loading && workshopPrompt.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("workshop_propose_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (workshopDiffState is AiUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("اقتراح تعديل وعرض الفرق (Diff)")
                        }
                    }
                }
            }

            when (workshopDiffState) {
                AiUiState.Idle, AiUiState.Loading -> Unit
                is AiUiState.Error -> {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = MaterialTheme.colorScheme.error) {
                            Text(workshopDiffState.message, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                is AiUiState.Success -> {
                    val diff = workshopDiffState.data
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = EmeraldGlow
                        ) {
                            Text(diff.summaryAr, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = AuroraRose.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "- قبل: ${diff.diffBefore}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = AuroraRose,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldGlow.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "+ بعد: ${diff.diffAfter}\n+ مهمة مقترحة: ${diff.suggestedTaskTitle} (${diff.suggestedTaskSubject})",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = EmeraldGlow,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { onApplyWorkshopDiff(diff) },
                                modifier = Modifier.fillMaxWidth().testTag("apply_workshop_diff_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تطبيق التعديل المقترح")
                            }
                        }
                    }
                }
            }

            // Account / Cloud Sync card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isCloudSynced) "حسابك السحابي (متصل)" else "الوضع المحلي (بدون حساب)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (isCloudSynced) profile.displayName else "بياناتك محفوظة على جهازك. يمكنك ربط Google لاحقاً للمزامنة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (isCloudSynced) {
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier.testTag("sign_out_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("خروج")
                            }
                        } else {
                            Button(
                                onClick = onSignInGoogle,
                                modifier = Modifier.testTag("connect_google_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("ربط Google")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SafeHtmlPreviewBox(
    html: String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.domStorageEnabled = false
                setBackgroundColor(android.graphics.Color.parseColor("#07111F"))
                loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        }
    )
}
