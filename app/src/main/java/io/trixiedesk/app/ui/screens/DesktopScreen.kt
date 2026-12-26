package io.trixiedesk.app.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.trixiedesk.app.model.AppLanguage
import io.trixiedesk.app.model.MainUiState
import io.trixiedesk.app.model.ResolutionPreset
import io.trixiedesk.app.model.TaskbarAlign
import io.trixiedesk.app.model.Win11Style
import io.trixiedesk.app.ui.components.SectionHeader
import io.trixiedesk.app.ui.components.Win11DesktopPreview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesktopScreen(
    state: MainUiState,
    onSetStyle: (Win11Style) -> Unit,
    onSetAlign: (TaskbarAlign) -> Unit,
    onSetResolution: (ResolutionPreset) -> Unit,
    onToggleAudio: (Boolean) -> Unit,
    onApplyTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAr = state.prefs.language == AppLanguage.AR

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = if (isAr) "تخصيص واجهة XFCE بمظهر ويندوز 11" else "XFCE 4.20 Windows 11 Look",
                subtitle = if (isAr) "تغيّر مباشر في المعاينة ثم طبّقه على Debian 13 بضغطة واحدة" else "Preview changes live, then apply them to Debian 13 in one tap"
            )
            Spacer(modifier = Modifier.height(6.dp))
            Win11DesktopPreview(
                style = state.prefs.win11Style,
                taskbarAlign = state.prefs.taskbarAlign,
                isArabic = isAr,
                driverBadge = "${state.prefs.resolution.label} • ${state.prefs.resolution.dpi} DPI"
            )
        }

        // Theme Dark / Light selector
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isAr) "مظهر Fluent" else "Fluent Theme Variant",
                        style = MaterialTheme.typography.titleMedium
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = state.prefs.win11Style == Win11Style.DARK,
                            onClick = { onSetStyle(Win11Style.DARK) },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            icon = { Icon(Icons.Rounded.DarkMode, null, Modifier.size(18.dp)) }
                        ) {
                            Text(if (isAr) "داكن (Dark)" else "Dark")
                        }
                        SegmentedButton(
                            selected = state.prefs.win11Style == Win11Style.LIGHT,
                            onClick = { onSetStyle(Win11Style.LIGHT) },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            icon = { Icon(Icons.Rounded.LightMode, null, Modifier.size(18.dp)) }
                        ) {
                            Text(if (isAr) "فاتح (Light)" else "Light")
                        }
                    }

                    Text(
                        text = if (isAr) "محاذاة شريط المهام" else "Taskbar Alignment",
                        style = MaterialTheme.typography.titleMedium
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = state.prefs.taskbarAlign == TaskbarAlign.CENTER,
                            onClick = { onSetAlign(TaskbarAlign.CENTER) },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            icon = { Icon(Icons.Rounded.FormatAlignCenter, null, Modifier.size(18.dp)) }
                        ) {
                            Text(if (isAr) "الوسط (Win 11)" else "Center (Win 11)")
                        }
                        SegmentedButton(
                            selected = state.prefs.taskbarAlign == TaskbarAlign.LEFT,
                            onClick = { onSetAlign(TaskbarAlign.LEFT) },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            icon = { Icon(Icons.AutoMirrored.Rounded.FormatAlignLeft, null, Modifier.size(18.dp)) }
                        ) {
                            Text(if (isAr) "كلاسيكي (يسار)" else "Classic Left")
                        }
                    }
                }
            }
        }

        // Display DPI / Resolution presets
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isAr) "حجم الشاشة والخطوط (DPI)" else "Display Scaling & DPI",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ResolutionPreset.entries.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { preset ->
                                    FilterChip(
                                        selected = state.prefs.resolution == preset,
                                        onClick = { onSetResolution(preset) },
                                        label = { Text("${preset.label} (${preset.dpi}dpi)") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) "الصوت عبر PulseAudio" else "PulseAudio Sound Bridge",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = if (isAr) "بث محلي آمن على 127.0.0.1" else "Low-latency local TCP stream",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = state.prefs.audioEnabled, onCheckedChange = onToggleAudio)
                    }
                }
            }
        }

        item {
            Button(
                onClick = onApplyTheme,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 15.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isAr) "تثبيت وتطبيق مظهر ويندوز 11 على XFCE" else "Install & Apply Win11 XFCE Theme")
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
