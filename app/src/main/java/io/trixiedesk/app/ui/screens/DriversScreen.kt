package io.trixiedesk.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.trixiedesk.app.model.AppLanguage
import io.trixiedesk.app.model.GpuDriver
import io.trixiedesk.app.model.MainUiState
import io.trixiedesk.app.model.PanDebugMode
import io.trixiedesk.app.ui.components.SectionHeader

@Composable
fun DriversScreen(
    state: MainUiState,
    onSelectDriver: (GpuDriver) -> Unit,
    onToggleNoConform: (Boolean) -> Unit,
    onToggleSysmem: (Boolean) -> Unit,
    onToggleWsiSw: (Boolean) -> Unit,
    onToggleOverlay: (Boolean) -> Unit,
    onSelectPanDebug: (PanDebugMode) -> Unit,
    onApplyDriver: () -> Unit,
    onVerifyDriver: () -> Unit,
    onCopyCommand: () -> Unit,
    onRefreshProbe: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAr = state.prefs.language == AppLanguage.AR
    val selected = state.prefs.selectedDriver

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Honest Hardware Probe summary card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) "فحص كرت الشاشة بدون روت" else "Rootless GPU Probe",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${state.hardware.gpuVendor} • ${state.hardware.socHint}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(onClick = onRefreshProbe, shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Rounded.Refresh, null, Modifier.size(18.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProbeBadge(
                            label = if (state.hardware.kgslAccessible) "KGSL ✓" else "KGSL ✕",
                            ok = state.hardware.kgslAccessible
                        )
                        ProbeBadge(
                            label = if (state.hardware.driAccessible) "DRI ✓" else "DRI ✕",
                            ok = state.hardware.driAccessible
                        )
                        ProbeBadge(
                            label = if (isAr) "المقترح: ${state.hardware.recommendedDriver.id.uppercase()}"
                            else "Best: ${state.hardware.recommendedDriver.id.uppercase()}",
                            ok = true
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = if (isAr) "اختر تعريف الرسوميات" else "Choose GPU Driver",
                subtitle = if (isAr) "كل تعريف يضبط متغيرات Mesa و Vulkan ICD تلقائياً" else "Each profile configures Mesa & Vulkan ICD variables automatically"
            )
        }

        GpuDriver.entries.forEach { driver ->
            item {
                val isSelected = selected == driver
                val desc = driverDescription(driver, isAr)
                Card(
                    onClick = { onSelectDriver(driver) },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isAr) driver.titleAr else driver.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                if (driver == state.hardware.recommendedDriver) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.tertiaryContainer
                                    ) {
                                        Text(
                                            text = if (isAr) "موصى به" else "Recommended",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // Honest PanVK rootless warning when DRM nodes aren't accessible
        if (selected == GpuDriver.PANVK && !state.hardware.driAccessible) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = if (isAr) {
                                "تنبيه صريح: منفذ /dev/dri/renderD* غير متاح بدون روت على هذا الجهاز. سيتم تجهيز تعريف PanVK داخل Debian 13 (trixie-backports)، لكن إن لم يتعرف على كرت Mali بدون روت فجرّب VirGL كبديل مستقر."
                            } else {
                                "Heads up: /dev/dri/renderD* isn't accessible without root on this kernel. PanVK will be configured from trixie-backports, but if Mali isn't exposed under PRoot, switch to VirGL."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Driver-specific toggles
        if (selected == GpuDriver.TURNIP) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = if (isAr) "خيارات Turnip المتقدمة" else "Turnip Tuning Flags",
                            style = MaterialTheme.typography.titleMedium
                        )
                        ToggleRow(
                            title = "TU_DEBUG=noconform",
                            subtitle = if (isAr) "يتيح تشغيل معظم تطبيقات Vulkan و Zink على Adreno" else "Enables non-conformant Vulkan features needed by Zink",
                            checked = state.prefs.tuNoConform,
                            onCheckedChange = onToggleNoConform
                        )
                        ToggleRow(
                            title = "TU_DEBUG=sysmem",
                            subtitle = if (isAr) "يحل الوميض في بعض ألعاب 3D على حساب جزء بسيط من الأداء" else "Fixes flickering artifacts on certain Adreno 7xx workloads",
                            checked = state.prefs.tuSysmem,
                            onCheckedChange = onToggleSysmem
                        )
                        ToggleRow(
                            title = "MESA_VK_WSI_DEBUG=sw",
                            subtitle = if (isAr) "موصى به داخل PRoot لضمان توافق العرض مع Termux:X11" else "Recommended inside PRoot for stable Termux:X11 presentation",
                            checked = state.prefs.tuWsiSw,
                            onCheckedChange = onToggleWsiSw
                        )
                        ToggleRow(
                            title = if (isAr) "تحديث Turnip 27.0 الإضافي" else "Turnip 27.0 Overlay",
                            subtitle = if (isAr) "يثبّت أحدث بناء Turnip (2026-11-29) فوق حزمة Mesa الأساسية" else "Installs latest standalone Turnip (2026-11-29) over base Mesa",
                            checked = state.prefs.tuOverlay,
                            onCheckedChange = onToggleOverlay
                        )
                    }
                }
            }
        }

        if (selected == GpuDriver.PANVK) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isAr) "خيارات PanVK للتصحيح" else "PanVK Debug Mode",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PanDebugMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.prefs.panDebugMode == mode,
                                    onClick = { onSelectPanDebug(mode) },
                                    label = { Text(mode.name.lowercase(), fontFamily = FontFamily.Monospace) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Apply, Verify & Copy buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onApplyDriver,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isAr) "تثبيت وتطبيق التعريف" else "Install & Apply Driver")
                    }
                    FilledTonalButton(
                        onClick = onCopyCommand,
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, null, Modifier.size(18.dp))
                    }
                }

                FilledTonalButton(
                    onClick = onVerifyDriver,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 13.dp)
                ) {
                    Icon(Icons.Rounded.Verified, null, Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isAr) "فحص التعريف النشط (vulkaninfo / glxinfo)" else "Verify Active Driver (vulkaninfo / glxinfo)")
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ProbeBadge(label: String, ok: Boolean) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (ok) MaterialTheme.colorScheme.tertiaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge, fontFamily = FontFamily.Monospace)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun driverDescription(driver: GpuDriver, isAr: Boolean): String = when (driver) {
    GpuDriver.TURNIP -> if (isAr) "أفضل أداء Vulkan + Zink لهواتف Snapdragon Adreno 6xx/7xx/8xx عبر KGSL."
    else "Best Vulkan + Zink acceleration for Snapdragon Adreno 6xx/7xx/8xx via KGSL."
    GpuDriver.PANVK -> if (isAr) "تعريف Vulkan مفتوح المصدر لمعالجات ARM Mali (Bifrost / Valhall / CSF) من Mesa."
    else "Open-source Mesa Vulkan driver for ARM Mali Bifrost, Valhall & CSF GPUs."
    GpuDriver.VIRGL -> if (isAr) "تسريع OpenGL متوافق مع أغلب الأجهزة بدون روت عبر خادم Termux."
    else "Universal OpenGL acceleration that works reliably on most rootless Android devices."
    GpuDriver.LLVMPIPE -> if (isAr) "تصيير على المعالج CPU — أبطأ قليلاً لكنه الأكثر ثباتاً عند وجود مشاكل رسومية."
    else "CPU software rendering — safest fallback when troubleshooting display issues."
}
