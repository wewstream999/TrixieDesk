package io.trixiedesk.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.trixiedesk.app.model.TaskbarAlign
import io.trixiedesk.app.model.Win11Style

/**
 * Live interactive miniature preview of the Debian 13 XFCE 4.20 desktop
 * styled like Windows 11. Reflects Dark/Light mode and Center/Left taskbar live.
 */
@Composable
fun Win11DesktopPreview(
    style: Win11Style,
    taskbarAlign: TaskbarAlign,
    isArabic: Boolean,
    driverBadge: String,
    modifier: Modifier = Modifier
) {
    val isDark = style == Win11Style.DARK

    val bgBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF0A1429), Color(0xFF132A52), Color(0xFF0B162C)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFD5E6FB), Color(0xFFEAF3FF), Color(0xFFC8E0FA)))
    }
    val taskbarColor = if (isDark) Color(0xDD1A202C) else Color(0xDCF2F6FC)
    val cardColor = if (isDark) Color(0xCC1E2634) else Color(0xE6FFFFFF)
    val textPrimary = if (isDark) Color(0xFFF1F5FB) else Color(0xFF18202C)
    val textSecondary = if (isDark) Color(0xFF9FB0C8) else Color(0xFF536278)
    val borderColor = if (isDark) Color(0x33FFFFFF) else Color(0x440F172A)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9.2f)
            .clip(RoundedCornerShape(22.dp))
            .background(bgBrush)
            .border(1.dp, borderColor, RoundedCornerShape(22.dp))
    ) {
        // Fluent bloom ambient petals
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isDark) listOf(Color(0xAA2979FF), Color.Transparent)
                    else listOf(Color(0xAA3B82F6), Color.Transparent),
                    center = Offset(w * 0.48f, h * 0.46f),
                    radius = w * 0.34f
                ),
                radius = w * 0.34f,
                center = Offset(w * 0.48f, h * 0.46f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isDark) listOf(Color(0x886366F1), Color.Transparent)
                    else listOf(Color(0x8860A5FA), Color.Transparent),
                    center = Offset(w * 0.56f, h * 0.40f),
                    radius = w * 0.25f
                ),
                radius = w * 0.25f,
                center = Offset(w * 0.56f, h * 0.40f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isDark) listOf(Color(0x667DD3FC), Color.Transparent)
                    else listOf(Color(0x99BAE6FD), Color.Transparent),
                    center = Offset(w * 0.46f, h * 0.56f),
                    radius = w * 0.20f
                ),
                radius = w * 0.20f,
                center = Offset(w * 0.46f, h * 0.56f)
            )
        }

        // Top-right GPU driver chip inside preview
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(cardColor)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = driverBadge,
                color = textPrimary,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Miniature floating Win11-style window (Thunar / Terminal preview)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 26.dp)
                .fillMaxWidth(0.56f)
                .clip(RoundedCornerShape(10.dp))
                .background(cardColor)
                .border(0.8.dp, borderColor, RoundedCornerShape(10.dp))
                .padding(8.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "تريكسي • XFCE 4.20" else "Debian 13 • XFCE 4.20",
                        color = textPrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF94A3B8)))
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF60A5FA)))
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isArabic) "واجهة Fluent • أيقونات Win11" else "Fluent Round • Win11 Icons",
                    color = textSecondary,
                    fontSize = 8.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (isDark) Color(0x550F172A) else Color(0xFFE2E8F0)),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "  $ uname -sr  →  Debian 13 Trixie",
                        color = if (isDark) Color(0xFF7DD3FC) else Color(0xFF1D4ED8),
                        fontSize = 7.sp
                    )
                }
            }
        }

        // Windows 11-style bottom taskbar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(28.dp)
                .background(taskbarColor)
                .padding(horizontal = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .align(
                        if (taskbarAlign == TaskbarAlign.CENTER) Alignment.Center
                        else Alignment.CenterStart
                    ),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Fluent 4-square Start button
                Column(verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                        Box(Modifier.size(5.dp).clip(RoundedCornerShape(1.dp)).background(Color(0xFF38BDF8)))
                        Box(Modifier.size(5.dp).clip(RoundedCornerShape(1.dp)).background(Color(0xFF60A5FA)))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                        Box(Modifier.size(5.dp).clip(RoundedCornerShape(1.dp)).background(Color(0xFF3B82F6)))
                        Box(Modifier.size(5.dp).clip(RoundedCornerShape(1.dp)).background(Color(0xFF818CF8)))
                    }
                }
                // Pinned app indicators (Files, Terminal, Browser)
                Box(Modifier.size(11.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFFF59E0B)))
                Box(Modifier.size(11.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFF334155)))
                Box(Modifier.size(11.dp).clip(CircleShape).background(Color(0xFF38BDF8)))
                Spacer(modifier = Modifier.width(2.dp))
                Box(
                    Modifier
                        .width(12.dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF60A5FA))
                )
            }

            // Right tray clock
            Text(
                text = "15:12",
                color = textPrimary,
                fontSize = 8.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}
