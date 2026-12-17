package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AvatarAccessory
import com.example.data.AvatarHairStyle
import com.example.data.AvatarOutfitColor
import com.example.data.AvatarSkinTone
import com.example.data.CharacterSkinCatalog
import com.example.data.LoungeStatus
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedBacCharacter(
    skinId: String,
    hairStyleId: String,
    skinToneId: String,
    outfitColorId: String,
    accessoryId: String,
    loungeStatusId: String,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp
) {
    val skin = CharacterSkinCatalog.byId(skinId)
    val hairStyle = AvatarHairStyle.fromId(hairStyleId)
    val skinToneColor = Color(AvatarSkinTone.fromId(skinToneId).colorHex)
    val outfitColor = AvatarOutfitColor.fromId(outfitColorId)
    val accessory = AvatarAccessory.fromId(accessoryId)
    val status = LoungeStatus.fromId(loungeStatusId)

    val skinPrimary = Color(skin.primaryHex)
    val skinGlow = Color(skin.glowHex)
    val bodyMainColor = when (skin.id) {
        "lab_scientist" -> Color(0xFFF1F5F9)
        "desert_nomad" -> Color(0xFFB45309)
        "bac_champion" -> Color(0xFF0F172A)
        "space_astronaut" -> Color(0xFFE2E8F0)
        "aurora_king" -> Color(0xFF1E1B4B)
        else -> Color(outfitColor.primaryHex)
    }
    val bodyAccentColor = when (skin.id) {
        "lab_scientist" -> Color(0xFF34D399)
        "cyber_coder" -> Color(0xFFC084FC)
        "desert_nomad" -> Color(0xFFFBBF24)
        "bac_champion" -> Color(0xFFFBBF24)
        "space_astronaut" -> Color(0xFF38BDF8)
        "aurora_king" -> Color(0xFFFBBF24)
        else -> Color(outfitColor.accentHex)
    }

    val transition = rememberInfiniteTransition(label = "bac_character_anim")
    val bobPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (status == LoungeStatus.BREAK) 1800 else 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bob"
    )
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )
    val waveAngle by transition.animateFloat(
        initialValue = -18f,
        targetValue = 22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )
    val blinkCycle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )

    val isBlinking = blinkCycle > 0.93f && blinkCycle < 0.98f

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val bobAmp = if (skin.id == "space_astronaut" || status == LoungeStatus.BREAK) h * 0.032f else h * 0.018f
        val bobY = sin(bobPhase) * bobAmp

        // 1. Animated Aurora Floor Shadow & Background Halo
        val haloRadius = w * 0.44f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    skinPrimary.copy(alpha = 0.28f),
                    skinGlow.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(cx, h * 0.52f + bobY * 0.4f),
                radius = haloRadius
            ),
            radius = haloRadius,
            center = Offset(cx, h * 0.52f + bobY * 0.4f)
        )

        // Floor shadow shrinks subtly as character floats upward
        val shadowScale = 1f - (sin(bobPhase) * 0.08f)
        drawOval(
            color = Color.Black.copy(alpha = 0.32f),
            topLeft = Offset(cx - w * 0.22f * shadowScale, h * 0.87f),
            size = Size(w * 0.44f * shadowScale, h * 0.07f)
        )

        // 2. Special Back-Layer Skin Effects (Wings / Cape / Orbit Ring)
        if (skin.id == "aurora_king") {
            val wingSpread = sin(bobPhase) * (w * 0.035f)
            // Left Energy Wing
            val leftWing = Path().apply {
                moveTo(cx - w * 0.14f, h * 0.56f + bobY)
                quadraticTo(cx - w * 0.46f - wingSpread, h * 0.36f + bobY, cx - w * 0.40f - wingSpread, h * 0.66f + bobY)
                quadraticTo(cx - w * 0.26f, h * 0.68f + bobY, cx - w * 0.14f, h * 0.65f + bobY)
                close()
            }
            val rightWing = Path().apply {
                moveTo(cx + w * 0.14f, h * 0.56f + bobY)
                quadraticTo(cx + w * 0.46f + wingSpread, h * 0.36f + bobY, cx + w * 0.40f + wingSpread, h * 0.66f + bobY)
                quadraticTo(cx + w * 0.26f, h * 0.68f + bobY, cx + w * 0.14f, h * 0.65f + bobY)
                close()
            }
            val wingBrush = Brush.linearGradient(listOf(Color(0xFF38BDF8).copy(alpha = 0.78f), Color(0xFFFBBF24).copy(alpha = 0.72f)))
            drawPath(leftWing, brush = wingBrush)
            drawPath(rightWing, brush = wingBrush)
        } else if (skin.id == "desert_nomad" || skin.id == "bac_champion") {
            // Flowing cape behind shoulders
            val sway = sin(bobPhase) * w * 0.025f
            val cape = Path().apply {
                moveTo(cx - w * 0.19f, h * 0.55f + bobY)
                lineTo(cx + w * 0.19f, h * 0.55f + bobY)
                lineTo(cx + w * 0.27f + sway, h * 0.84f + bobY)
                lineTo(cx - w * 0.27f + sway, h * 0.84f + bobY)
                close()
            }
            drawPath(cape, color = bodyAccentColor.copy(alpha = 0.38f))
        }

        // Orbiting ring for special skins
        if (skin.id in listOf("aurora_scholar", "lab_scientist", "cyber_coder", "space_astronaut", "aurora_king")) {
            val rad = orbitAngle * (PI / 180.0)
            val rx = w * 0.39f
            val ry = h * 0.14f
            val px = cx + (cos(rad) * rx).toFloat()
            val py = h * 0.48f + bobY + (sin(rad) * ry).toFloat()
            drawCircle(color = skinGlow, radius = w * 0.032f, center = Offset(px, py))
            val px2 = cx + (cos(rad + PI) * rx).toFloat()
            val py2 = h * 0.48f + bobY + (sin(rad + PI) * ry).toFloat()
            drawCircle(color = skinPrimary, radius = w * 0.024f, center = Offset(px2, py2))
            if (skin.id == "lab_scientist" || skin.id == "space_astronaut") {
                drawOval(
                    color = skinPrimary.copy(alpha = 0.28f),
                    topLeft = Offset(cx - rx, h * 0.48f + bobY - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = w * 0.012f)
                )
            }
        }

        // 3. Legs & Feet
        val legY = h * 0.74f + bobY
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(cx - w * 0.12f, legY),
            size = Size(w * 0.085f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(cx + w * 0.035f, legY),
            size = Size(w * 0.085f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )

        // 4. Torso / Outfit
        val torsoTop = h * 0.52f + bobY
        val torsoW = w * 0.38f
        val torsoH = h * 0.26f
        drawRoundRect(
            color = bodyMainColor,
            topLeft = Offset(cx - torsoW / 2f, torsoTop),
            size = Size(torsoW, torsoH),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
        // Outfit accent stripe / sash / collar
        drawRoundRect(
            color = bodyAccentColor,
            topLeft = Offset(cx - w * 0.055f, torsoTop + torsoH * 0.08f),
            size = Size(w * 0.11f, torsoH * 0.78f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        if (skin.id == "cyber_coder" || skin.id == "aurora_scholar") {
            drawRoundRect(
                color = skinGlow.copy(alpha = 0.85f),
                topLeft = Offset(cx - torsoW / 2f + w * 0.02f, torsoTop + torsoH * 0.04f),
                size = Size(torsoW - w * 0.04f, torsoH - w * 0.04f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                style = Stroke(width = w * 0.015f)
            )
        }

        // 5. Animated Arms (Waving in Break mode, holding glowing study book in Studying mode)
        val leftShoulder = Offset(cx - torsoW * 0.48f, torsoTop + torsoH * 0.22f)
        val rightShoulder = Offset(cx + torsoW * 0.48f, torsoTop + torsoH * 0.22f)

        // Left arm
        drawLine(
            color = bodyMainColor,
            start = leftShoulder,
            end = Offset(cx - torsoW * 0.68f, torsoTop + torsoH * 0.62f),
            strokeWidth = w * 0.075f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = skinToneColor,
            radius = w * 0.042f,
            center = Offset(cx - torsoW * 0.68f, torsoTop + torsoH * 0.64f)
        )

        // Right arm (animated!)
        if (status == LoungeStatus.BREAK) {
            rotate(degrees = waveAngle, pivot = rightShoulder) {
                val handPos = Offset(cx + torsoW * 0.74f, torsoTop - torsoH * 0.14f)
                drawLine(
                    color = bodyMainColor,
                    start = rightShoulder,
                    end = handPos,
                    strokeWidth = w * 0.075f,
                    cap = StrokeCap.Round
                )
                drawCircle(color = skinToneColor, radius = w * 0.045f, center = handPos)
            }
            // Floating coffee cup or break sparkle next to left hand
            if (accessory == AvatarAccessory.COFFEE || status == LoungeStatus.BREAK) {
                val cupX = cx - torsoW * 0.76f
                val cupY = torsoTop + torsoH * 0.56f
                drawRoundRect(
                    color = Color(0xFFFDE68A),
                    topLeft = Offset(cupX - w * 0.05f, cupY),
                    size = Size(w * 0.10f, h * 0.09f),
                    cornerRadius = CornerRadius(w * 0.025f, w * 0.025f)
                )
                // Rising steam dot
                val steamRise = ((bobPhase / (2f * PI.toFloat())) * h * 0.06f)
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = w * 0.014f,
                    center = Offset(cupX, cupY - steamRise)
                )
            }
        } else {
            // Studying: right arm holding glowing open notebook
            val handPos = Offset(cx + torsoW * 0.64f, torsoTop + torsoH * 0.58f)
            drawLine(
                color = bodyMainColor,
                start = rightShoulder,
                end = handPos,
                strokeWidth = w * 0.075f,
                cap = StrokeCap.Round
            )
            drawCircle(color = skinToneColor, radius = w * 0.042f, center = handPos)
            // Mini study book
            drawRoundRect(
                color = Color(0xFF38BDF8),
                topLeft = Offset(cx - w * 0.10f, torsoTop + torsoH * 0.44f),
                size = Size(w * 0.20f, h * 0.13f),
                cornerRadius = CornerRadius(w * 0.025f, w * 0.025f)
            )
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(cx, torsoTop + torsoH * 0.46f),
                end = Offset(cx, torsoTop + torsoH * 0.55f),
                strokeWidth = w * 0.012f
            )
        }

        // 6. Neck & Head
        val headCenter = Offset(cx, h * 0.34f + bobY)
        val headRadius = w * 0.195f

        // Back hair / Hijab drape behind face
        if (hairStyle == AvatarHairStyle.HIJAB) {
            drawCircle(
                color = bodyAccentColor,
                radius = headRadius * 1.18f,
                center = Offset(cx, headCenter.y + headRadius * 0.06f)
            )
            drawRoundRect(
                color = bodyAccentColor,
                topLeft = Offset(cx - headRadius * 1.12f, headCenter.y + headRadius * 0.2f),
                size = Size(headRadius * 2.24f, headRadius * 1.18f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
            )
        } else if (hairStyle == AvatarHairStyle.LONG) {
            drawRoundRect(
                color = Color(0xFF1E1B24),
                topLeft = Offset(cx - headRadius * 1.12f, headCenter.y - headRadius * 0.4f),
                size = Size(headRadius * 2.24f, headRadius * 1.75f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
            )
        }

        // Head skin circle
        drawCircle(
            color = skinToneColor,
            radius = headRadius,
            center = headCenter
        )

        // Rosy cheeks
        drawCircle(
            color = Color(0xFFFB7185).copy(alpha = 0.28f),
            radius = headRadius * 0.18f,
            center = Offset(headCenter.x - headRadius * 0.52f, headCenter.y + headRadius * 0.18f)
        )
        drawCircle(
            color = Color(0xFFFB7185).copy(alpha = 0.28f),
            radius = headRadius * 0.18f,
            center = Offset(headCenter.x + headRadius * 0.52f, headCenter.y + headRadius * 0.18f)
        )

        // 7. Eyes (Animated Blinking!) & Happy Smile
        val eyeY = headCenter.y - headRadius * 0.04f
        val eyeOffsetX = headRadius * 0.36f
        if (isBlinking) {
            drawLine(
                color = Color(0xFF0F172A),
                start = Offset(headCenter.x - eyeOffsetX - headRadius * 0.12f, eyeY),
                end = Offset(headCenter.x - eyeOffsetX + headRadius * 0.12f, eyeY),
                strokeWidth = w * 0.018f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF0F172A),
                start = Offset(headCenter.x + eyeOffsetX - headRadius * 0.12f, eyeY),
                end = Offset(headCenter.x + eyeOffsetX + headRadius * 0.12f, eyeY),
                strokeWidth = w * 0.018f,
                cap = StrokeCap.Round
            )
        } else {
            val eyeR = headRadius * 0.13f
            drawCircle(Color(0xFF0F172A), eyeR, Offset(headCenter.x - eyeOffsetX, eyeY))
            drawCircle(Color(0xFF0F172A), eyeR, Offset(headCenter.x + eyeOffsetX, eyeY))
            // Eye catchlights
            drawCircle(Color.White, eyeR * 0.38f, Offset(headCenter.x - eyeOffsetX + eyeR * 0.25f, eyeY - eyeR * 0.25f))
            drawCircle(Color.White, eyeR * 0.38f, Offset(headCenter.x + eyeOffsetX + eyeR * 0.25f, eyeY - eyeR * 0.25f))
        }

        // Smile arc
        val smilePath = Path().apply {
            val sy = headCenter.y + headRadius * 0.34f
            moveTo(headCenter.x - headRadius * 0.24f, sy)
            quadraticTo(headCenter.x, sy + headRadius * 0.22f, headCenter.x + headRadius * 0.24f, sy)
        }
        drawPath(
            path = smilePath,
            color = Color(0xFF0F172A),
            style = Stroke(width = w * 0.018f, cap = StrokeCap.Round)
        )

        // 8. Front Hair Styles
        val hairColor = Color(0xFF1E1B24)
        when (hairStyle) {
            AvatarHairStyle.SHORT -> {
                drawArc(
                    color = hairColor,
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headRadius * 1.03f, headCenter.y - headRadius * 1.08f),
                    size = Size(headRadius * 2.06f, headRadius * 1.45f)
                )
            }
            AvatarHairStyle.CURLY -> {
                for (i in -2..2) {
                    drawCircle(
                        color = hairColor,
                        radius = headRadius * 0.34f,
                        center = Offset(
                            headCenter.x + i * headRadius * 0.36f,
                            headCenter.y - headRadius * (0.88f - kotlin.math.abs(i) * 0.10f)
                        )
                    )
                }
            }
            AvatarHairStyle.SPIKY -> {
                val spike = Path().apply {
                    moveTo(headCenter.x - headRadius * 0.95f, headCenter.y - headRadius * 0.35f)
                    lineTo(headCenter.x - headRadius * 0.55f, headCenter.y - headRadius * 1.25f)
                    lineTo(headCenter.x - headRadius * 0.18f, headCenter.y - headRadius * 0.82f)
                    lineTo(headCenter.x + headRadius * 0.05f, headCenter.y - headRadius * 1.35f)
                    lineTo(headCenter.x + headRadius * 0.35f, headCenter.y - headRadius * 0.85f)
                    lineTo(headCenter.x + headRadius * 0.70f, headCenter.y - headRadius * 1.20f)
                    lineTo(headCenter.x + headRadius * 0.95f, headCenter.y - headRadius * 0.35f)
                    close()
                }
                drawPath(spike, color = hairColor)
            }
            AvatarHairStyle.CAP -> {
                drawArc(
                    color = bodyAccentColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headRadius * 1.04f, headCenter.y - headRadius * 1.10f),
                    size = Size(headRadius * 2.08f, headRadius * 1.35f)
                )
                drawRoundRect(
                    color = bodyMainColor,
                    topLeft = Offset(headCenter.x - headRadius * 1.0f, headCenter.y - headRadius * 0.50f),
                    size = Size(headRadius * 2.35f, headRadius * 0.22f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
            }
            AvatarHairStyle.LONG -> {
                drawArc(
                    color = hairColor,
                    startAngle = 185f,
                    sweepAngle = 170f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headRadius * 1.04f, headCenter.y - headRadius * 1.06f),
                    size = Size(headRadius * 2.08f, headRadius * 1.35f)
                )
            }
            AvatarHairStyle.HIJAB -> {
                // Soft upper wrap band
                drawArc(
                    color = bodyAccentColor,
                    startAngle = 185f,
                    sweepAngle = 170f,
                    useCenter = false,
                    topLeft = Offset(headCenter.x - headRadius * 1.05f, headCenter.y - headRadius * 1.05f),
                    size = Size(headRadius * 2.10f, headRadius * 1.75f),
                    style = Stroke(width = headRadius * 0.34f, cap = StrokeCap.Round)
                )
            }
        }

        // 9. Accessories & Skin Headgear
        if (accessory == AvatarAccessory.GLASSES || skin.id == "lab_scientist") {
            val gStroke = Stroke(width = w * 0.018f)
            val lensR = headRadius * 0.28f
            val glassColor = if (skin.id == "cyber_coder") Color(0xFF38BDF8) else Color(0xFFE2E8F0)
            drawCircle(glassColor, lensR, Offset(headCenter.x - eyeOffsetX, eyeY), style = gStroke)
            drawCircle(glassColor, lensR, Offset(headCenter.x + eyeOffsetX, eyeY), style = gStroke)
            drawLine(
                glassColor,
                Offset(headCenter.x - eyeOffsetX + lensR, eyeY),
                Offset(headCenter.x + eyeOffsetX - lensR, eyeY),
                strokeWidth = w * 0.018f
            )
        }

        if (accessory == AvatarAccessory.HEADPHONES || skin.id == "cyber_coder") {
            drawArc(
                color = skinGlow,
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(headCenter.x - headRadius * 1.15f, headCenter.y - headRadius * 1.18f),
                size = Size(headRadius * 2.30f, headRadius * 2.15f),
                style = Stroke(width = w * 0.03f, cap = StrokeCap.Round)
            )
            drawRoundRect(
                color = skinPrimary,
                topLeft = Offset(headCenter.x - headRadius * 1.24f, eyeY - headRadius * 0.25f),
                size = Size(headRadius * 0.28f, headRadius * 0.56f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
            drawRoundRect(
                color = skinPrimary,
                topLeft = Offset(headCenter.x + headRadius * 0.96f, eyeY - headRadius * 0.25f),
                size = Size(headRadius * 0.28f, headRadius * 0.56f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
        }

        if (skin.id == "bac_champion") {
            // Graduation Cap (قبعة التخرج)
            val capY = headCenter.y - headRadius * 0.92f
            val diamond = Path().apply {
                moveTo(cx, capY - headRadius * 0.42f)
                lineTo(cx + headRadius * 1.25f, capY)
                lineTo(cx, capY + headRadius * 0.30f)
                lineTo(cx - headRadius * 1.25f, capY)
                close()
            }
            drawPath(diamond, color = Color(0xFF0F172A))
            drawPath(diamond, color = Color(0xFFFBBF24), style = Stroke(width = w * 0.014f))
            // Golden tassel
            drawLine(
                color = Color(0xFFFBBF24),
                start = Offset(cx + headRadius * 1.05f, capY + headRadius * 0.05f),
                end = Offset(cx + headRadius * 1.10f, capY + headRadius * 0.62f),
                strokeWidth = w * 0.018f,
                cap = StrokeCap.Round
            )
        }

        if (skin.id == "space_astronaut") {
            // Glass Space Helmet Bubble
            drawCircle(
                color = Color(0xFFBAE6FD).copy(alpha = 0.22f),
                radius = headRadius * 1.32f,
                center = headCenter
            )
            drawCircle(
                color = Color(0xFF38BDF8).copy(alpha = 0.78f),
                radius = headRadius * 1.32f,
                center = headCenter,
                style = Stroke(width = w * 0.022f)
            )
        }

        if (accessory == AvatarAccessory.CROWN || skin.id == "aurora_king") {
            val cy = headCenter.y - headRadius * 1.05f
            val crown = Path().apply {
                moveTo(cx - headRadius * 0.62f, cy + headRadius * 0.16f)
                lineTo(cx - headRadius * 0.50f, cy - headRadius * 0.36f)
                lineTo(cx - headRadius * 0.18f, cy - headRadius * 0.04f)
                lineTo(cx, cy - headRadius * 0.48f)
                lineTo(cx + headRadius * 0.18f, cy - headRadius * 0.04f)
                lineTo(cx + headRadius * 0.50f, cy - headRadius * 0.36f)
                lineTo(cx + headRadius * 0.62f, cy + headRadius * 0.16f)
                close()
            }
            drawPath(crown, color = Color(0xFFFBBF24))
            drawCircle(Color(0xFF38BDF8), w * 0.02f, Offset(cx, cy - headRadius * 0.05f))
        }

        if (accessory == AvatarAccessory.STAR_PIN) {
            drawCircle(
                color = Color(0xFFFBBF24),
                radius = w * 0.035f,
                center = Offset(cx + torsoW * 0.24f, torsoTop + torsoH * 0.30f)
            )
        }
    }
}
