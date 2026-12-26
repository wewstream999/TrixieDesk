package io.trixiedesk.app.model

enum class AppLanguage(val tag: String, val isRtl: Boolean) {
    AR("ar", true),
    EN("en", false)
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class GpuDriver(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val chipLabel: String
) {
    TURNIP(
        id = "turnip",
        titleEn = "Turnip (Adreno KGSL)",
        titleAr = "تيرنب (Adreno KGSL)",
        chipLabel = "Adreno • Vulkan"
    ),
    PANVK(
        id = "panvk",
        titleEn = "PanVK (ARM Mali)",
        titleAr = "بان في كي (ARM Mali)",
        chipLabel = "Mali • Vulkan"
    ),
    VIRGL(
        id = "virgl",
        titleEn = "VirGL (Universal)",
        titleAr = "فير جي إل (شامل)",
        chipLabel = "Rootless • GL"
    ),
    LLVMPIPE(
        id = "llvmpipe",
        titleEn = "LLVMpipe (Software)",
        titleAr = "معالجة برمجية (CPU)",
        chipLabel = "Fallback • Safe"
    )
}

enum class Win11Style(val id: String) {
    DARK("dark"),
    LIGHT("light")
}

enum class TaskbarAlign(val id: String) {
    CENTER("center"),
    LEFT("left")
}

enum class ResolutionPreset(val label: String, val dpi: Int) {
    COMPACT("1280 × 720", 96),
    BALANCED("1600 × 900", 120),
    CRISP("1920 × 1080", 144),
    RETINA("2400 × 1080", 168)
}

enum class PanDebugMode(val id: String, val label: String) {
    DEFAULT("default", "Default"),
    SYNC("sync", "PAN_MESA_DEBUG=sync"),
    DEQP("deqp", "PAN_MESA_DEBUG=deqp")
}

data class HardwareInfo(
    val deviceModel: String = "",
    val socHint: String = "",
    val abi: String = "arm64-v8a",
    val totalRamGb: Double = 0.0,
    val freeStorageGb: Double = 0.0,
    val kgslAccessible: Boolean = false,
    val driAccessible: Boolean = false,
    val gpuVendor: String = "Unknown",
    val termuxInstalled: Boolean = false,
    val termuxX11Installed: Boolean = false,
    val recommendedDriver: GpuDriver = GpuDriver.VIRGL
)

enum class StepStatus {
    PENDING,
    RUNNING,
    DONE,
    WARNING
}

data class InstallStep(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val scriptName: String,
    val status: StepStatus = StepStatus.PENDING
)

data class LogEntry(
    val timestamp: String,
    val message: String,
    val isError: Boolean = false
)

data class TrixiePreferences(
    val language: AppLanguage = AppLanguage.AR,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val selectedDriver: GpuDriver = GpuDriver.TURNIP,
    val tuNoConform: Boolean = true,
    val tuSysmem: Boolean = false,
    val tuWsiSw: Boolean = true,
    val tuOverlay: Boolean = false,
    val panDebugMode: PanDebugMode = PanDebugMode.DEFAULT,
    val win11Style: Win11Style = Win11Style.DARK,
    val taskbarAlign: TaskbarAlign = TaskbarAlign.CENTER,
    val resolution: ResolutionPreset = ResolutionPreset.BALANCED,
    val audioEnabled: Boolean = true,
    val desktopUser: String = "trixie"
)

data class MainUiState(
    val prefs: TrixiePreferences = TrixiePreferences(),
    val hardware: HardwareInfo = HardwareInfo(),
    val sessionRunning: Boolean = false,
    val steps: List<InstallStep> = defaultInstallSteps(),
    val logs: List<LogEntry> = emptyList(),
    val showTerminalSheet: Boolean = false,
    val snackMessage: String? = null,
    val scriptsDirectory: String = "",
    val downloadingCompanion: String? = null,
    val companionProgress: Map<String, Float> = emptyMap()
)

fun defaultInstallSteps(): List<InstallStep> = listOf(
    InstallStep(
        id = "bootstrap",
        titleAr = "تجهيز نظام Debian 13 (Trixie)",
        titleEn = "Bootstrap Debian 13 (Trixie)",
        subtitleAr = "تثبيت PRoot وبيئة Debian 13 مع دعم العربية والإنجليزية",
        subtitleEn = "Install rootless PRoot and Debian 13 with AR/EN locales",
        scriptName = "bootstrap_debian13.sh"
    ),
    InstallStep(
        id = "gpu",
        titleAr = "ضبط تعريف كرت الشاشة",
        titleEn = "Configure GPU driver",
        subtitleAr = "تثبيت حزم Mesa Vulkan وتفعيل Turnip أو PanVK أو VirGL",
        subtitleEn = "Install Mesa Vulkan stack and apply Turnip / PanVK / VirGL profile",
        scriptName = "setup_gpu_driver.sh"
    ),
    InstallStep(
        id = "xfce",
        titleAr = "تثبيت XFCE 4.20 بمظهر ويندوز 11",
        titleEn = "Install XFCE 4.20 (Win11 style)",
        subtitleAr = "ثيم Fluent الدائري، أيقونات Win11، شريط المهام في الوسط، وخلفيات Bloom",
        subtitleEn = "Fluent round GTK theme, Win11 icons, centered taskbar & Bloom wallpapers",
        scriptName = "install_xfce_win11.sh"
    ),
    InstallStep(
        id = "launch",
        titleAr = "تشغيل سطح المكتب عبر X11",
        titleEn = "Launch desktop via Termux:X11",
        subtitleAr = "تشغيل الصوت (PulseAudio) وواجهة XFCE على الشاشة الكاملة",
        subtitleEn = "Start PulseAudio bridge and full-screen XFCE session",
        scriptName = "launch_desktop.sh"
    )
)
