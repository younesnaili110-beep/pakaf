package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AvatarAccessory
import com.example.data.AvatarHairStyle
import com.example.data.AvatarOutfitColor
import com.example.data.AvatarSkinTone
import com.example.data.BacStream
import com.example.data.CharacterSkin
import com.example.data.CharacterSkinCatalog
import com.example.data.CharacterState
import com.example.data.LoungeStatus
import com.example.data.RankTier
import com.example.data.ServerLoungeMember
import com.example.data.UserProfile
import com.example.ui.components.AnimatedBacCharacter
import com.example.ui.components.GlassCard
import com.example.ui.components.RankBadgePill
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun CharacterLoungePanel(
    profile: UserProfile,
    character: CharacterState,
    serverLounge: List<ServerLoungeMember>,
    isCloudSynced: Boolean,
    onBuyOrEquipSkin: (CharacterSkin) -> Unit,
    onSaveCustomization: (
        equippedSkinId: String,
        hairStyle: AvatarHairStyle,
        skinTone: AvatarSkinTone,
        outfitColor: AvatarOutfitColor,
        accessory: AvatarAccessory,
        motto: String,
        loungeStatus: LoungeStatus
    ) -> Unit,
    onSetLoungeStatus: (LoungeStatus) -> Unit,
    onCheerMember: (ServerLoungeMember) -> Unit,
    onSignInGoogle: () -> Unit
) {
    // 0 = صالة الاستراحة (السيرفر), 1 = مصمم شخصيتي, 2 = متجر السكنات
    var innerTab by remember { mutableIntStateOf(0) }
    var inspectedMember by remember { mutableStateOf<ServerLoungeMember?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Wallet + Status Toggle Header
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = AuroraAmber.copy(alpha = 0.55f)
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
                    AnimatedBacCharacter(
                        skinId = character.equippedSkinId,
                        hairStyleId = character.hairStyle,
                        skinToneId = character.skinTone,
                        outfitColorId = character.outfitColor,
                        accessoryId = character.accessoryId,
                        loungeStatusId = character.loungeStatus,
                        size = 76.dp
                    )
                    Column {
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        val equippedSkin = CharacterSkinCatalog.byId(character.equippedSkinId)
                        Text(
                            text = "${equippedSkin.badgeEmoji} ${equippedSkin.nameAr}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AuroraAmber.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, AuroraAmber.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "🪙 ${character.coins} عملة مهام",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = AuroraAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Break / Studying Status Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LoungeStatus.entries.forEach { st ->
                    val selected = character.loungeStatus == st.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSetLoungeStatus(st) },
                        label = { Text("${st.emoji} ${st.labelAr}") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lounge_status_${st.id}")
                    )
                }
            }
        }

        // 3-Mode Inner Switcher
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = innerTab == 0,
                onClick = { innerTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 3),
                modifier = Modifier.testTag("character_tab_lounge")
            ) {
                Text("الاستراحة", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = innerTab == 1,
                onClick = { innerTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 3),
                modifier = Modifier.testTag("character_tab_builder")
            ) {
                Text("شخصيتي", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = innerTab == 2,
                onClick = { innerTab = 2 },
                shape = SegmentedButtonDefaults.itemShape(2, 3),
                modifier = Modifier.testTag("character_tab_shop")
            ) {
                Text("السكنات", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        when (innerTab) {
            0 -> ServerBreakLoungeView(
                currentUserId = profile.userId,
                character = character,
                members = serverLounge,
                isCloudSynced = isCloudSynced,
                onSelectMember = { inspectedMember = it },
                onEnterBreakMode = { onSetLoungeStatus(LoungeStatus.BREAK) },
                onSignInGoogle = onSignInGoogle
            )
            1 -> CharacterBuilderView(
                character = character,
                onSave = onSaveCustomization
            )
            else -> SkinsShopView(
                character = character,
                onBuyOrEquip = onBuyOrEquipSkin
            )
        }
    }

    inspectedMember?.let { member ->
        ServerCharacterInspectorDialog(
            member = member,
            isMe = member.userId == profile.userId,
            onCheer = {
                onCheerMember(member)
                inspectedMember = member.copy(cheersCount = member.cheersCount + 1L)
            },
            onDismiss = { inspectedMember = null }
        )
    }
}

@Composable
private fun ServerBreakLoungeView(
    currentUserId: String,
    character: CharacterState,
    members: List<ServerLoungeMember>,
    isCloudSynced: Boolean,
    onSelectMember: (ServerLoungeMember) -> Unit,
    onEnterBreakMode: () -> Unit,
    onSignInGoogle: () -> Unit
) {
    var filterStatus by remember { mutableStateOf("all") } // all | break | studying
    val filteredMembers = remember(members, filterStatus) {
        when (filterStatus) {
            "break" -> members.filter { it.loungeStatus == LoungeStatus.BREAK.id }
            "studying" -> members.filter { it.loungeStatus == LoungeStatus.STUDYING.id }
            else -> members
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = EmeraldGlow.copy(alpha = 0.5f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Groups, contentDescription = null, tint = EmeraldGlow)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "صالة الاستراحة المباشرة (السيرفر)",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldGlow
                    )
                    Text(
                        text = "اضغط على أي شخصية في السيرفر لمشاهدتها عن قرب وإرسال تحية تشجيع",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (character.loungeStatus != LoungeStatus.BREAK.id) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onEnterBreakMode,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Coffee, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("فعّل وضع الاستراحة ☕ لتلوّح لزملائك في السيرفر")
                }
            }

            if (!isCloudSynced) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "أنت في الوضع المحلي — اربط حساب Google للانضمام إلى السيرفر المباشر ورؤية شخصيات الطلاب الآخرين في وقت الاستراحة.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = onSignInGoogle,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("الاتصال بالسيرفر بحساب Google")
                        }
                    }
                }
            }
        }

        // Filter row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filterStatus == "all",
                onClick = { filterStatus = "all" },
                label = { Text("الكل (${members.size})") }
            )
            FilterChip(
                selected = filterStatus == "break",
                onClick = { filterStatus = "break" },
                label = { Text("☕ في استراحة (${members.count { it.loungeStatus == LoungeStatus.BREAK.id }})") }
            )
            FilterChip(
                selected = filterStatus == "studying",
                onClick = { filterStatus = "studying" },
                label = { Text("📚 يراجعون (${members.count { it.loungeStatus == LoungeStatus.STUDYING.id }})") }
            )
        }

        // 2-column Lounge Grid
        if (filteredMembers.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "لا توجد شخصيات في هذا الفلتر حالياً. جرّب عرض «الكل» أو فعّل وضع الاستراحة!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            filteredMembers.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { member ->
                        val isMe = member.userId == currentUserId
                        val status = LoungeStatus.fromId(member.loungeStatus)
                        val skin = CharacterSkinCatalog.byId(member.equippedSkinId)
                        Surface(
                            onClick = { onSelectMember(member) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            border = BorderStroke(
                                width = if (isMe) 1.5.dp else 1.dp,
                                color = if (isMe) MaterialTheme.colorScheme.primary
                                else if (status == LoungeStatus.BREAK) EmeraldGlow.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lounge_member_${member.userId}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = (if (status == LoungeStatus.BREAK) EmeraldGlow else MaterialTheme.colorScheme.primary)
                                        .copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "${status.emoji} ${status.labelAr}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (status == LoungeStatus.BREAK) EmeraldGlow else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                AnimatedBacCharacter(
                                    skinId = member.equippedSkinId,
                                    hairStyleId = member.hairStyle,
                                    skinToneId = member.skinTone,
                                    outfitColorId = member.outfitColor,
                                    accessoryId = member.accessoryId,
                                    loungeStatusId = member.loungeStatus,
                                    size = 94.dp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isMe) "${member.displayName} (أنت)" else member.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${skin.badgeEmoji} ${BacStream.fromId(member.streamId).shortAr}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (member.motto.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "«${member.motto}»",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CharacterBuilderView(
    character: CharacterState,
    onSave: (
        equippedSkinId: String,
        hairStyle: AvatarHairStyle,
        skinTone: AvatarSkinTone,
        outfitColor: AvatarOutfitColor,
        accessory: AvatarAccessory,
        motto: String,
        loungeStatus: LoungeStatus
    ) -> Unit
) {
    var hairStyle by remember(character) { mutableStateOf(AvatarHairStyle.fromId(character.hairStyle)) }
    var skinTone by remember(character) { mutableStateOf(AvatarSkinTone.fromId(character.skinTone)) }
    var outfitColor by remember(character) { mutableStateOf(AvatarOutfitColor.fromId(character.outfitColor)) }
    var accessory by remember(character) { mutableStateOf(AvatarAccessory.fromId(character.accessoryId)) }
    var motto by remember(character) { mutableStateOf(character.motto) }
    var previewStatus by remember(character) { mutableStateOf(LoungeStatus.fromId(character.loungeStatus)) }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("ابنِ شخصيتك المتحركة", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live Animated Preview Stage
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedBacCharacter(
                    skinId = character.equippedSkinId,
                    hairStyleId = hairStyle.id,
                    skinToneId = skinTone.id,
                    outfitColorId = outfitColor.id,
                    accessoryId = accessory.id,
                    loungeStatusId = previewStatus.id,
                    size = 160.dp
                )
                Text(
                    text = "سكنك الحالي: ${CharacterSkinCatalog.byId(character.equippedSkinId).nameAr}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Skin tone swatches
        Text("لون البشرة:", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AvatarSkinTone.entries.forEach { tone ->
                val selected = skinTone == tone
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(tone.colorHex))
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.4f),
                            shape = CircleShape
                        )
                        .clickable { skinTone = tone }
                        .testTag("skin_tone_${tone.id}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Hair style / Hijab
        Text("الشعر / الحجاب:", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AvatarHairStyle.entries.forEach { hs ->
                FilterChip(
                    selected = hairStyle == hs,
                    onClick = { hairStyle = hs },
                    label = { Text(hs.labelAr) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Outfit color swatches
        Text("لون الزي:", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AvatarOutfitColor.entries.forEach { oc ->
                val selected = outfitColor == oc
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(oc.primaryHex))
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.3f),
                            shape = CircleShape
                        )
                        .clickable { outfitColor = oc }
                        .testTag("outfit_color_${oc.id}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Accessory
        Text("الإكسسوار:", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AvatarAccessory.entries.forEach { acc ->
                FilterChip(
                    selected = accessory == acc,
                    onClick = { accessory = acc },
                    label = { Text("${acc.emoji} ${acc.labelAr}") }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Motto shown in server lounge
        OutlinedTextField(
            value = motto,
            onValueChange = { motto = it.take(80) },
            label = { Text("عبارتك الظاهرة في السيرفر (Motto)") },
            placeholder = { Text("مثال: نخدمو للامتياز إن شاء الله 💪") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("character_motto_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                onSave(
                    character.equippedSkinId,
                    hairStyle,
                    skinTone,
                    outfitColor,
                    accessory,
                    motto,
                    previewStatus
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_character_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("حفظ شخصيتي وتحديث السيرفر")
        }
    }
}

@Composable
private fun SkinsShopView(
    character: CharacterState,
    onBuyOrEquip: (CharacterSkin) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = AuroraAmber.copy(alpha = 0.55f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = AuroraAmber)
                Column {
                    Text("متجر السكنات المتحركة", style = MaterialTheme.typography.titleMedium, color = AuroraAmber)
                    Text(
                        text = "اكسب عملات بإتمام مهام اليوم (+25 🪙)، البومودورو (+30 🪙)، إتقان الدروس (+50 🪙)، والامتحانات (+60 🪙).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        CharacterSkinCatalog.allSkins.forEach { skin ->
            val owned = skin.id in character.ownedSkins
            val equipped = character.equippedSkinId == skin.id
            val canAfford = character.coins >= skin.priceCoins

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = when {
                    equipped -> EmeraldGlow
                    owned -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    else -> Color(skin.primaryHex).copy(alpha = 0.35f)
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnimatedBacCharacter(
                        skinId = skin.id,
                        hairStyleId = character.hairStyle,
                        skinToneId = character.skinTone,
                        outfitColorId = character.outfitColor,
                        accessoryId = character.accessoryId,
                        loungeStatusId = LoungeStatus.BREAK.id,
                        size = 86.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${skin.badgeEmoji} ${skin.nameAr}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(skin.primaryHex).copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = skin.rarityAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(skin.primaryHex),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = skin.descriptionAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        when {
                            equipped -> {
                                OutlinedButton(
                                    onClick = {},
                                    enabled = false,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("مُرتدى حالياً")
                                }
                            }
                            owned -> {
                                Button(
                                    onClick = { onBuyOrEquip(skin) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("equip_skin_${skin.id}")
                                ) {
                                    Text("ارتداء السكن")
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { onBuyOrEquip(skin) },
                                    enabled = canAfford,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("buy_skin_${skin.id}")
                                ) {
                                    if (!canAfford) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("تحتاج ${skin.priceCoins} 🪙 (ينقصك ${skin.priceCoins - character.coins})")
                                    } else {
                                        Text("شراء وارتداء بـ ${skin.priceCoins} 🪙")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ServerCharacterInspectorDialog(
    member: ServerLoungeMember,
    isMe: Boolean,
    onCheer: () -> Unit,
    onDismiss: () -> Unit
) {
    val skin = CharacterSkinCatalog.byId(member.equippedSkinId)
    val status = LoungeStatus.fromId(member.loungeStatus)
    val stream = BacStream.fromId(member.streamId)
    val rank = RankTier.fromId(member.rank)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isMe) "${member.displayName} (أنت)" else member.displayName,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedBacCharacter(
                    skinId = member.equippedSkinId,
                    hairStyleId = member.hairStyle,
                    skinToneId = member.skinTone,
                    outfitColorId = member.outfitColor,
                    accessoryId = member.accessoryId,
                    loungeStatusId = member.loungeStatus,
                    size = 156.dp
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = (if (status == LoungeStatus.BREAK) EmeraldGlow else MaterialTheme.colorScheme.primary)
                        .copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "${status.emoji} ${status.labelAr}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (status == LoungeStatus.BREAK) EmeraldGlow else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                RankBadgePill(rank = rank, xp = member.xp)
                Text(
                    text = "الشعبة: ${stream.titleAr}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "السكن: ${skin.badgeEmoji} ${skin.nameAr} (${skin.rarityAr})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                if (member.motto.isNotBlank()) {
                    Text(
                        text = "«${member.motto}»",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "👏 عدد التحيات: ${member.cheersCount}",
                    style = MaterialTheme.typography.labelLarge,
                    color = AuroraAmber
                )
            }
        },
        confirmButton = {
            if (!isMe) {
                Button(
                    onClick = onCheer,
                    modifier = Modifier.testTag("cheer_member_button")
                ) {
                    Icon(Icons.Rounded.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("أرسل تحية 👏")
                }
            } else {
                Button(onClick = onDismiss) { Text("حسناً") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}
