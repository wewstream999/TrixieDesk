package io.trixiedesk.app.core

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import io.trixiedesk.app.model.TrixiePreferences
import java.io.File

/**
 * Bridges TrixieDesk to Termux via RUN_COMMAND without requiring root.
 * When Termux external-apps permission isn't enabled yet, we gracefully copy
 * the exact command to the clipboard and explain how to run it.
 */
object ShellRunner {

    private const val TERMUX_PKG = "com.termux"
    private const val TERMUX_SERVICE = "com.termux.app.RunCommandService"
    private const val ACTION_RUN_COMMAND = "com.termux.RUN_COMMAND"
    private const val EXTRA_COMMAND_PATH = "com.termux.RUN_COMMAND_PATH"
    private const val EXTRA_ARGUMENTS = "com.termux.RUN_COMMAND_ARGUMENTS"
    private const val EXTRA_BACKGROUND = "com.termux.RUN_COMMAND_BACKGROUND"
    private const val EXTRA_WORKDIR = "com.termux.RUN_COMMAND_WORKDIR"

    fun buildEnvPrefix(prefs: TrixiePreferences): String {
        val locale = if (prefs.language.isRtl) "ar_IQ.UTF-8" else "en_US.UTF-8"
        return buildString {
            append("TRIXIEDESK_LOCALE=").append(locale)
            append(" TRIXIEDESK_USER=").append(prefs.desktopUser)
            append(" TRIXIEDESK_GPU_DRIVER=").append(prefs.selectedDriver.id)
            append(" TRIXIEDESK_TU_NOCONFORM=").append(if (prefs.tuNoConform) "1" else "0")
            append(" TRIXIEDESK_TU_SYSMEM=").append(if (prefs.tuSysmem) "1" else "0")
            append(" TRIXIEDESK_TU_WSI_SW=").append(if (prefs.tuWsiSw) "1" else "0")
            append(" TRIXIEDESK_TURNIP_OVERLAY=").append(if (prefs.tuOverlay) "1" else "0")
            append(" TRIXIEDESK_PAN_DEBUG=").append(prefs.panDebugMode.id)
            append(" TRIXIEDESK_THEME_MODE=").append(prefs.win11Style.id)
            append(" TRIXIEDESK_TASKBAR_ALIGN=").append(prefs.taskbarAlign.id)
            append(" TRIXIEDESK_DPI=").append(prefs.resolution.dpi)
            append(" TRIXIEDESK_AUDIO=").append(if (prefs.audioEnabled) "1" else "0")
        }
    }

    fun buildReadableCommand(
        scriptsRoot: String,
        scriptName: String,
        prefs: TrixiePreferences,
        extraArg: String? = null
    ): String {
        val env = buildEnvPrefix(prefs)
        val path = "$scriptsRoot/scripts/$scriptName"
        val argPart = if (extraArg.isNullOrBlank()) "" else " $extraArg"
        return "$env bash \"$path\"$argPart"
    }

    fun launchInTermux(
        context: Context,
        scriptsRoot: String,
        scriptName: String,
        prefs: TrixiePreferences,
        extraArg: String? = null
    ): Boolean {
        val fullCmd = buildReadableCommand(scriptsRoot, scriptName, prefs, extraArg)
        val scriptFile = File(scriptsRoot, "scripts/$scriptName")
        if (!scriptFile.exists()) return false

        return try {
            val intent = Intent(ACTION_RUN_COMMAND).apply {
                setClassName(TERMUX_PKG, TERMUX_SERVICE)
                putExtra(EXTRA_COMMAND_PATH, "/data/data/com.termux/files/usr/bin/bash")
                putExtra(EXTRA_ARGUMENTS, arrayOf("-lc", fullCmd))
                putExtra(EXTRA_WORKDIR, "/data/data/com.termux/files/home")
                putExtra(EXTRA_BACKGROUND, false)
            }
            context.startService(intent)
            true
        } catch (_: Exception) {
            copyToClipboard(context, "TrixieDesk Command", fullCmd)
            false
        }
    }

    fun openTermuxX11(context: Context): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage("com.termux.x11")
            ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
        return true
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
