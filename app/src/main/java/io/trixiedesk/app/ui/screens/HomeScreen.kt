package io.trixiedesk.app.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.trixiedesk.app.core.CompanionApp
import io.trixiedesk.app.model.AppLanguage
import io.trixiedesk.app.model.MainUiState
import io.trixiedesk.app.ui.components.MetricPill
import io.trixiedesk.app.ui.components.SectionHeader
import io.trixiedesk.app.ui.components.StatusDot
import io.trixiedesk.app.ui.components.Win11DesktopPreview
import java.util.Locale

@Composable
fun HomeScreen(
    state: MainUiState,
    onLaunchToggle: () -> Unit,
    onOpenDrivers: () -> Unit,
    onOpenDesktop: () -> Unit,
    onOpenSetup: () -> Unit,
    onOpenConsole: () -> Unit,
    onInstallCompanion: (CompanionApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAr = state.prefs.language == AppLanguage.AR
    val driverTitle = if (isAr) state.prefs.selectedDriver.titleAr else state.prefs.selectedDriver.titleEn

    val heroContainer by animateColorAsState(
        targetValue = if (state.sessionRunning) {
            MaterialTheme.colorScheme.tertiaryContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        label = "heroColor"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero card — one clear primary action like a real thoughtfully crafted launcher
        item {
            Card(
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = heroContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusDot(
                            active = state.sessionRunning,
                            label = if (state.sessionRunning) {
                                if (isAr) "الجلسة قيد التشغيل" else "Session Running"
                            } else {
                                if (isAr) "جاهز للتشغيل • بدون روت" else "Ready • Rootless PRoot"
                            }
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                        ) {
                            Text(
                                text = "Debian 13",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (isAr) "سطح مكتب لينكس\nبمظهر ويندوز 11" else "Linux Desktop\nwith Windows 11 Feel",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAr) {
                            "توزيعة Trixie بواجهة XFCE 4.20 وتسريع رسومي عبر $driverTitle"
                        } else {
                            "Debian Trixie • XFCE 4.20 • $driverTitle"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onLaunchToggle,
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.sessionRunning) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = if (state.sessionRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (state.sessionRunning) {
                                    if (isAr) "إيقاف الجلسة" else "Stop Session"
                                } else {
                                    if (isAr) "تشغيل سطح المكتب" else "Launch Desktop"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        FilledTonalButton(
                            onClick = onOpenConsole,
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isAr) "السجل" else "Logs")
                        }
                    }
                }
            }
        }

        // Live Windows 11 XFCE desktop preview
        item {
            SectionHeader(
                title = if (isAr) "معاينة سطح المكتب" else "Desktop Preview",
                subtitle = if (isAr) "انقر لتخصيص ثيم Fluent ومكان شريط المهام" else "Tap below to customize Fluent theme & taskbar"
            )
            Spacer(modifier = Modifier.height(6.dp))
            Win11DesktopPreview(
                style = state.prefs.win11Style,
                taskbarAlign = state.prefs.taskbarAlign,
                isArabic = isAr,
                driverBadge = state.prefs.selectedDriver.chipLabel
            )
        }

        // Hardware glance pills
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    icon = Icons.Rounded.Memory,
                    label = if (isAr) "الذاكرة" else "Memory",
                    value = String.format(Locale.US, "%.1f GB", state.hardware.totalRamGb),
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    icon = Icons.Rounded.SdStorage,
                    label = if (isAr) "المساحة الحرة" else "Free Space",
                    value = String.format(Locale.US, "%.1f GB", state.hardware.freeStorageGb),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    icon = Icons.Rounded.Speed,
                    label = if (isAr) "المعالج الرسومي" else "GPU",
                    value = state.hardware.gpuVendor,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    icon = Icons.Rounded.DesktopWindows,
                    label = if (isAr) "الدقة" else "Display",
                    value = state.prefs.resolution.label,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick action chips row
        item {
            SectionHeader(title = if (isAr) "إجراءات سريعة" else "Quick Actions")
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = onOpenDrivers,
                    label = { Text(if (isAr) "التعريفات" else "Drivers") },
                    leadingIcon = { Icon(Icons.Rounded.Tune, null, Modifier.size(18.dp)) }
                )
                AssistChip(
                    onClick = onOpenDesktop,
                    label = { Text(if (isAr) "ويندوز 11" else "Win11 Look") },
                    leadingIcon = { Icon(Icons.Rounded.DesktopWindows, null, Modifier.size(18.dp)) }
                )
                AssistChip(
                    onClick = onOpenSetup,
                    label = { Text(if (isAr) "معالج التثبيت" else "Setup") },
                    leadingIcon = { Icon(Icons.Rounded.RocketLaunch, null, Modifier.size(18.dp)) }
                )
            }
        }

        // Built-in one-tap installer for Termux & Termux:X11
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (state.hardware.termuxInstalled && state.hardware.termuxX11Installed) {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isAr) "محرك Termux و Termux:X11 المدمج" else "Built-in Termux & X11 Setup",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isAr) {
                            "حمّل وثبّت Termux و Termux:X11 الرسميين مباشرة من داخل التطبيق بضغطة واحدة."
                        } else {
                            "Download and install official Termux and Termux:X11 releases directly from inside the app."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    CompanionRow(
                        app = CompanionApp.TERMUX,
                        installed = state.hardware.termuxInstalled,
                        downloading = state.downloadingCompanion == CompanionApp.TERMUX.id,
                        progress = state.companionProgress[CompanionApp.TERMUX.id] ?: 0f,
                        isArabic = isAr,
                        onInstall = { onInstallCompanion(CompanionApp.TERMUX) }
                    )

                    CompanionRow(
                        app = CompanionApp.TERMUX_X11,
                        installed = state.hardware.termuxX11Installed,
                        downloading = state.downloadingCompanion == CompanionApp.TERMUX_X11.id,
                        progress = state.companionProgress[CompanionApp.TERMUX_X11.id] ?: 0f,
                        isArabic = isAr,
                        onInstall = { onInstallCompanion(CompanionApp.TERMUX_X11) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun CompanionRow(
    app: CompanionApp,
    installed: Boolean,
    downloading: Boolean,
    progress: Float,
    isArabic: Boolean,
    onInstall: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) app.titleAr else app.titleEn,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (installed) {
                            if (isArabic) "مثبّت وجاهز ✓ (${app.version})" else "Installed & ready ✓ (${app.version})"
                        } else {
                            if (isArabic) "الإصدار الرسمي ${app.version}" else "Official release ${app.version}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (installed) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                } else {
                    FilledTonalButton(
                        onClick = onInstall,
                        enabled = !downloading,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Download, null, Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (downloading) {
                                "${(progress * 100).toInt()}%"
                            } else {
                                if (isArabic) "تثبيت" else "Install"
                            }
                        )
                    }
                }
            }
            if (downloading) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
