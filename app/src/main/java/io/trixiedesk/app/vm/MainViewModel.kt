package io.trixiedesk.app.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.trixiedesk.app.core.CompanionApp
import io.trixiedesk.app.core.CompanionInstaller
import io.trixiedesk.app.core.HardwareProbe
import io.trixiedesk.app.core.PreferencesStore
import io.trixiedesk.app.core.ScriptAssets
import io.trixiedesk.app.core.ShellRunner
import io.trixiedesk.app.model.AppLanguage
import io.trixiedesk.app.model.GpuDriver
import io.trixiedesk.app.model.LogEntry
import io.trixiedesk.app.model.MainUiState
import io.trixiedesk.app.model.PanDebugMode
import io.trixiedesk.app.model.ResolutionPreset
import io.trixiedesk.app.model.StepStatus
import io.trixiedesk.app.model.TaskbarAlign
import io.trixiedesk.app.model.ThemeMode
import io.trixiedesk.app.model.Win11Style
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val store = PreferencesStore(application)
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        val ctx = getApplication<Application>()
        val scriptsDir = ScriptAssets.unpackAll(ctx).absolutePath
        val hardware = HardwareProbe.inspect(ctx)

        _uiState.update {
            it.copy(
                hardware = hardware,
                scriptsDirectory = scriptsDir,
                logs = listOf(
                    log("TrixieDesk initialized — Debian 13 (Trixie) rootless PRoot engine"),
                    log("Device: ${hardware.deviceModel} (${hardware.abi}), GPU: ${hardware.gpuVendor}"),
                    log("KGSL access: ${hardware.kgslAccessible}, DRI access: ${hardware.driAccessible}"),
                    log("Recommended driver: ${hardware.recommendedDriver.id.uppercase()}")
                )
            )
        }

        viewModelScope.launch {
            store.preferencesFlow.collect { prefs ->
                _uiState.update { it.copy(prefs = prefs) }
            }
        }
    }

    private fun log(message: String, isError: Boolean = false) =
        LogEntry(timestamp = timeFormat.format(Date()), message = message, isError = isError)

    private fun appendLog(message: String, isError: Boolean = false) {
        _uiState.update { it.copy(logs = (it.logs + log(message, isError)).takeLast(120)) }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { store.update { it.copy(language = lang) } }
        appendLog("UI language switched to ${lang.name}")
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.prefs.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
        setLanguage(next)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { store.update { it.copy(themeMode = mode) } }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { store.update { it.copy(dynamicColor = enabled) } }
    }

    fun selectDriver(driver: GpuDriver) {
        viewModelScope.launch { store.update { it.copy(selectedDriver = driver) } }
        appendLog("Selected GPU profile: ${driver.id}")
    }

    fun setTuNoConform(enabled: Boolean) {
        viewModelScope.launch { store.update { it.copy(tuNoConform = enabled) } }
    }

    fun setTuSysmem(enabled: Boolean) {
        viewModelScope.launch { store.update { it.copy(tuSysmem = enabled) } }
    }

    fun setTuWsiSw(enabled: Boolean) {
        viewModelScope.launch { store.update { it.copy(tuWsiSw = enabled) } }
    }

    fun setTuOverlay(enabled: Boolean) {
        viewModelScope.launch { store.update { it.copy(tuOverlay = enabled) } }
    }

    fun setPanDebugMode(mode: PanDebugMode) {
        viewModelScope.launch { store.update { it.copy(panDebugMode = mode) } }
    }

    fun setWin11Style(style: Win11Style) {
        viewModelScope.launch { store.update { it.copy(win11Style = style) } }
        appendLog("XFCE Windows 11 appearance: ${style.id}")
    }

    fun setTaskbarAlign(align: TaskbarAlign) {
        viewModelScope.launch { store.update { it.copy(taskbarAlign = align) } }
        appendLog("Taskbar alignment: ${align.id}")
    }

    fun setResolution(preset: ResolutionPreset) {
        viewModelScope.launch { store.update { it.copy(resolution = preset) } }
    }

    fun setAudioEnabled(enabled: Boolean) {
        viewModelScope.launch { store.update { it.copy(audioEnabled = enabled) } }
    }

    fun refreshHardware() {
        val hw = HardwareProbe.inspect(getApplication())
        _uiState.update { it.copy(hardware = hw) }
        appendLog("Re-scanned hardware — Termux: ${hw.termuxInstalled}, Termux:X11: ${hw.termuxX11Installed}")
    }

    fun runStep(stepId: String) {
        val state = _uiState.value
        val step = state.steps.find { it.id == stepId } ?: return
        val ctx = getApplication<Application>()
        val extraArg = if (step.id == "gpu") state.prefs.selectedDriver.id else null
        val isAr = state.prefs.language == AppLanguage.AR

        val launched = ShellRunner.launchInTermux(
            context = ctx,
            scriptsRoot = state.scriptsDirectory,
            scriptName = step.scriptName,
            prefs = state.prefs,
            extraArg = extraArg
        )

        val cmd = ShellRunner.buildReadableCommand(state.scriptsDirectory, step.scriptName, state.prefs, extraArg)
        appendLog("$ $cmd")

        if (launched) {
            updateStepStatus(stepId, StepStatus.RUNNING)
            if (stepId == "launch") {
                _uiState.update { it.copy(sessionRunning = true) }
            }
            showSnack(if (isAr) "تم إرسال الأمر إلى Termux" else "Dispatched to Termux")
        } else {
            updateStepStatus(stepId, StepStatus.WARNING)
            appendLog("Termux RUN_COMMAND unavailable — command copied to clipboard.", isError = true)
            showSnack(
                if (isAr) "تم نسخ الأمر للحافظة — شغّله في Termux (أو فعّل allow-external-apps)"
                else "Command copied to clipboard — run in Termux or enable allow-external-apps"
            )
        }
    }

    fun launchOrStopSession() {
        val state = _uiState.value
        if (state.sessionRunning) {
            _uiState.update { it.copy(sessionRunning = false) }
            appendLog("Marked desktop session stopped.")
            showSnack(if (state.prefs.language == AppLanguage.AR) "تم إيقاف الجلسة" else "Session stopped")
        } else {
            runStep("launch")
            ShellRunner.openTermuxX11(getApplication())
        }
    }

    fun copyCurrentDriverCommand() {
        val state = _uiState.value
        val cmd = ShellRunner.buildReadableCommand(
            state.scriptsDirectory,
            "setup_gpu_driver.sh",
            state.prefs,
            state.prefs.selectedDriver.id
        )
        ShellRunner.copyToClipboard(getApplication(), "TrixieDesk GPU Command", cmd)
        appendLog("Copied GPU setup command: $cmd")
        showSnack(if (state.prefs.language == AppLanguage.AR) "تم نسخ أمر تعريف الكرت" else "GPU setup command copied")
    }

    fun installCompanion(app: CompanionApp) {
        val ctx = getApplication<Application>()
        val isAr = _uiState.value.prefs.language == AppLanguage.AR

        if (!CompanionInstaller.canRequestPackageInstalls(ctx)) {
            appendLog("Requesting 'Install unknown apps' permission for ${app.titleEn}...")
            showSnack(
                if (isAr) "فعّل خيار السماح بتثبيت التطبيقات ثم أعد الضغط"
                else "Enable 'Install unknown apps' then tap again"
            )
            CompanionInstaller.openInstallPermissionSettings(ctx)
            return
        }

        if (_uiState.value.downloadingCompanion != null) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    downloadingCompanion = app.id,
                    companionProgress = it.companionProgress + (app.id to 0.02f)
                )
            }
            appendLog("Downloading ${app.titleEn} (${app.version}) from official GitHub Release...")

            val result = CompanionInstaller.downloadAndInstall(ctx, app) { pct ->
                _uiState.update { st ->
                    st.copy(companionProgress = st.companionProgress + (app.id to pct))
                }
            }

            result.onSuccess { file ->
                appendLog("Downloaded ${file.name} — opening Android package installer.")
                showSnack(
                    if (isAr) "اكتمل التحميل! اضغط تثبيت لـ ${app.titleAr}"
                    else "Download complete — confirm install for ${app.titleEn}"
                )
            }.onFailure { err ->
                appendLog("Download failed for ${app.titleEn}: ${err.message}", isError = true)
                showSnack(
                    if (isAr) "فشل تحميل ${app.titleAr}: ${err.message}"
                    else "Download failed: ${err.message}"
                )
            }

            _uiState.update { it.copy(downloadingCompanion = null) }
            refreshHardware()
        }
    }

    fun runDriverDiagnostics() {
        val state = _uiState.value
        val ctx = getApplication<Application>()
        val isAr = state.prefs.language == AppLanguage.AR
        val launched = ShellRunner.launchInTermux(
            context = ctx,
            scriptsRoot = state.scriptsDirectory,
            scriptName = "verify_gpu.sh",
            prefs = state.prefs
        )
        val cmd = ShellRunner.buildReadableCommand(state.scriptsDirectory, "verify_gpu.sh", state.prefs)
        appendLog("$ $cmd")
        if (launched) {
            showSnack(if (isAr) "جاري فحص التعريفات في Termux..." else "Running GPU diagnostics in Termux...")
        } else {
            showSnack(
                if (isAr) "تم نسخ أمر فحص التعريفات للحافظة"
                else "Copied GPU diagnostics command to clipboard"
            )
        }
    }

    fun setTerminalVisible(visible: Boolean) {
        _uiState.update { it.copy(showTerminalSheet = visible) }
    }

    fun clearLogs() {
        _uiState.update { it.copy(logs = listOf(log("Console cleared."))) }
    }

    fun dismissSnack() {
        _uiState.update { it.copy(snackMessage = null) }
    }

    private fun showSnack(msg: String) {
        _uiState.update { it.copy(snackMessage = msg) }
    }

    private fun updateStepStatus(stepId: String, status: StepStatus) {
        _uiState.update { st ->
            st.copy(steps = st.steps.map { if (it.id == stepId) it.copy(status = status) else it })
        }
    }
}
