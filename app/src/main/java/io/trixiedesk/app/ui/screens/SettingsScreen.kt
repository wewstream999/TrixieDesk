package io.trixiedesk.app.ui.screens

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.trixiedesk.app.model.AppLanguage
import io.trixiedesk.app.model.MainUiState
import io.trixiedesk.app.model.ThemeMode
import io.trixiedesk.app.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: MainUiState,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAr = state.prefs.language == AppLanguage.AR

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = if (isAr) "اللغة والاتجاه" else "Language & Direction",
                subtitle = if (isAr) "التبديل فوري بين العربية (RTL) والإنجليزية (LTR)" else "Switches immediately between Arabic (RTL) and English (LTR)"
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = state.prefs.language == AppLanguage.AR,
                            onClick = { onSetLanguage(AppLanguage.AR) },
                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                        ) { Text("العربية (RTL)") }
                        SegmentedButton(
                            selected = state.prefs.language == AppLanguage.EN,
                            onClick = { onSetLanguage(AppLanguage.EN) },
                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                        ) { Text("English (LTR)") }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = if (isAr) "تصميم Material You" else "Material You Appearance"
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ThemeMode.entries.forEachIndexed { idx, mode ->
                            val label = when (mode) {
                                ThemeMode.SYSTEM -> if (isAr) "النظام" else "System"
                                ThemeMode.LIGHT -> if (isAr) "فاتح" else "Light"
                                ThemeMode.DARK -> if (isAr) "داكن" else "Dark"
                            }
                            SegmentedButton(
                                selected = state.prefs.themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size)
                            ) { Text(label) }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) "ألوان ديناميكية (Android 12+)" else "Dynamic Colors (Android 12+)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    if (isAr) "تستمد ألوان التطبيق من خلفية جهازك تلقائياً" else "Adapts app palette to your wallpaper"
                                } else {
                                    if (isAr) "تستخدم لوحة Fluent Blue الافتراضية على هذا الإصدار" else "Using Fluent Blue fallback palette on this API"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = state.prefs.dynamicColor, onCheckedChange = onSetDynamicColor)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isAr) "عن TrixieDesk" else "About TrixieDesk",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isAr) {
                            "الإصدار 1.0.0 — مشغّل Debian 13 (Trixie) بدون روت مع XFCE 4.20 بمظهر ويندوز 11 ودعم Turnip و PanVK و VirGL."
                        } else {
                            "Version 1.0.0 — Rootless Debian 13 (Trixie) launcher with Win11-styled XFCE 4.20 and Turnip / PanVK / VirGL profiles."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (state.scriptsDirectory.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.scriptsDirectory,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
