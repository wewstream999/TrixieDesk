package io.trixiedesk.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.trixiedesk.app.model.AppLanguage
import io.trixiedesk.app.model.MainUiState
import io.trixiedesk.app.model.StepStatus
import io.trixiedesk.app.ui.components.SectionHeader

@Composable
fun SetupScreen(
    state: MainUiState,
    onRunStep: (String) -> Unit,
    onOpenConsole: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAr = state.prefs.language == AppLanguage.AR

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isAr) "معالج التثبيت خطوة بخطوة" else "Guided Rootless Setup",
                subtitle = if (isAr) {
                    "نفّذ الخطوات بالترتيب داخل Termux. إذا لم تكن صلاحية الأوامر الخارجية مفعّلة سيتم نسخ الأمر تلقائياً للحافظة."
                } else {
                    "Run each step in order via Termux. If RUN_COMMAND isn't enabled yet, the exact command is copied to your clipboard."
                }
            )
        }

        itemsIndexed(state.steps) { index, step ->
            val badgeBg = when (step.status) {
                StepStatus.DONE -> MaterialTheme.colorScheme.tertiaryContainer
                StepStatus.RUNNING -> MaterialTheme.colorScheme.primaryContainer
                StepStatus.WARNING -> MaterialTheme.colorScheme.secondaryContainer
                StepStatus.PENDING -> MaterialTheme.colorScheme.surfaceContainerHigh
            }
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            when (step.status) {
                                StepStatus.DONE -> Icon(Icons.Rounded.Check, null, Modifier.size(18.dp))
                                StepStatus.WARNING -> Icon(Icons.Rounded.WarningAmber, null, Modifier.size(18.dp))
                                else -> Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) step.titleAr else step.titleEn,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (isAr) step.subtitleAr else step.subtitleEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = step.scriptName,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FilledTonalButton(
                            onClick = { onRunStep(step.id) },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "تشغيل" else "Run")
                        }
                    }
                }
            }
        }

        // First-time Termux external-apps tip
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isAr) "تفعيل التشغيل المباشر من التطبيق" else "Enable Direct Termux Launching",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isAr) {
                            "نفّذ هذا السطر مرة واحدة داخل Termux للسماح للتطبيق بتشغيل السكربتات مباشرة:"
                        } else {
                            "Run this once inside Termux so TrixieDesk can launch scripts directly:"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "echo \"allow-external-apps=true\" >> ~/.termux/termux.properties && termux-reload-settings",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FilledTonalButton(
                        onClick = onOpenConsole,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Terminal, null, Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isAr) "فتح سجل الأوامر" else "Open Console")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
