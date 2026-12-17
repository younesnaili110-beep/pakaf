package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.RankTier
import com.example.ui.theme.AuroraMidnight
import com.example.ui.theme.AuroraOutline
import com.example.ui.theme.AuroraSurfaceGlass
import com.example.ui.theme.AuroraVoid
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RankBronze
import com.example.ui.theme.RankDiamond
import com.example.ui.theme.RankGold
import com.example.ui.theme.RankMaster
import com.example.ui.theme.RankPlatinum
import com.example.ui.theme.RankSilver
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

fun calculateDaysUntilBac(): Long {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply {
        // Algerian Baccalaureate session is typically mid-June (June 15)
        val targetYear = if (now.get(Calendar.MONTH) > Calendar.JUNE ||
            (now.get(Calendar.MONTH) == Calendar.JUNE && now.get(Calendar.DAY_OF_MONTH) > 15)
        ) {
            now.get(Calendar.YEAR) + 1
        } else {
            now.get(Calendar.YEAR)
        }
        set(targetYear, Calendar.JUNE, 15, 8, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val diffMs = (target.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
    return diffMs / 86_400_000L
}

fun rankColor(rank: RankTier): Color = when (rank) {
    RankTier.BRONZE -> RankBronze
    RankTier.SILVER -> RankSilver
    RankTier.GOLD -> RankGold
    RankTier.PLATINUM -> RankPlatinum
    RankTier.DIAMOND -> RankDiamond
    RankTier.MASTER -> RankMaster
}

@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    showStarfield: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val transition = rememberInfiniteTransition(label = "aurora_drift")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_phase"
    )

    val stars = remember {
        List(44) { idx ->
            Triple(
                ((idx * 73 + 19) % 100) / 100f,
                ((idx * 41 + 11) % 100) / 100f,
                1.2f + (idx % 3) * 0.9f
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(AuroraVoid, AuroraMidnight, AuroraVoid)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft cyan aurora orb
            val c1 = Offset(
                x = w * (0.22f + 0.14f * cos(phase)),
                y = h * (0.14f + 0.06f * sin(phase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = if (showStarfield) 0.14f else 0.22f), Color.Transparent),
                    center = c1,
                    radius = w * 0.72f
                ),
                center = c1,
                radius = w * 0.72f
            )

            // Soft emerald aurora orb
            val c2 = Offset(
                x = w * (0.82f + 0.12f * sin(phase)),
                y = h * (0.36f + 0.08f * cos(phase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(secondary.copy(alpha = if (showStarfield) 0.12f else 0.18f), Color.Transparent),
                    center = c2,
                    radius = w * 0.68f
                ),
                center = c2,
                radius = w * 0.68f
            )

            // Subtle lower accent glow
            val c3 = Offset(
                x = w * 0.45f,
                y = h * 0.88f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tertiary.copy(alpha = 0.10f), Color.Transparent),
                    center = c3,
                    radius = w * 0.65f
                ),
                center = c3,
                radius = w * 0.65f
            )

            if (showStarfield) {
                stars.forEachIndexed { idx, (sx, sy, radius) ->
                    val twinkle = 0.35f + 0.55f * (0.5f + 0.5f * sin(phase * 2f + idx))
                    drawCircle(
                        color = Color.White.copy(alpha = twinkle),
                        radius = radius,
                        center = Offset(w * sx, h * sy)
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color = AuroraOutline.copy(alpha = 0.75f),
    containerColor: Color = AuroraSurfaceGlass,
    contentPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun BacCountdownChip(
    modifier: Modifier = Modifier
) {
    val daysLeft = remember { calculateDaysUntilBac() }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = "عدّاد البكالوريا",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "بقي $daysLeft يوم للباك",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun RankBadgePill(
    rank: RankTier,
    xp: Long,
    modifier: Modifier = Modifier
) {
    val color = rankColor(rank)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = rank.titleAr,
                tint = color,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = rank.titleAr,
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "• $xp XP",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector = Icons.Rounded.AutoAwesome,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EmptyStateGlassCard(
    icon: ImageVector,
    title: String,
    tip: String,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tip,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
