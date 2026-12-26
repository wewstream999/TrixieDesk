package io.trixiedesk.app.core

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.StatFs
import io.trixiedesk.app.model.GpuDriver
import io.trixiedesk.app.model.HardwareInfo
import java.io.File

/**
 * Probes the Android device safely without root so TrixieDesk can recommend
 * the GPU driver most likely to actually work under PRoot.
 */
object HardwareProbe {

    private const val TERMUX_PKG = "com.termux"
    private const val TERMUX_X11_PKG = "com.termux.x11"

    fun inspect(context: Context): HardwareInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
        val statFs = StatFs(context.filesDir.absolutePath)
        val freeStorageGb = (statFs.availableBlocksLong * statFs.blockSizeLong) / (1024.0 * 1024.0 * 1024.0)

        val kgsl = File("/dev/kgsl-3d0")
        val kgslAccessible = kgsl.exists() && kgsl.canRead() && kgsl.canWrite()

        val driDir = File("/dev/dri")
        val driNodes = driDir.listFiles { _, name -> name.startsWith("renderD") }.orEmpty()
        val driAccessible = driNodes.any { it.canRead() && it.canWrite() }

        val socHint = buildSocHint()
        val gpuVendor = detectGpuVendor(kgsl.exists(), socHint)

        val recommended = when {
            kgslAccessible -> GpuDriver.TURNIP
            gpuVendor.contains("Mali", ignoreCase = true) && driAccessible -> GpuDriver.PANVK
            else -> GpuDriver.VIRGL
        }

        val pm = context.packageManager
        return HardwareInfo(
            deviceModel = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
            socHint = socHint,
            abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a",
            totalRamGb = totalRamGb,
            freeStorageGb = freeStorageGb,
            kgslAccessible = kgslAccessible,
            driAccessible = driAccessible,
            gpuVendor = gpuVendor,
            termuxInstalled = isInstalled(pm, TERMUX_PKG),
            termuxX11Installed = isInstalled(pm, TERMUX_X11_PKG),
            recommendedDriver = recommended
        )
    }

    private fun buildSocHint(): String {
        val parts = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val soc = Build.SOC_MODEL.takeIf { it.isNotBlank() && it != Build.UNKNOWN }
            val mfg = Build.SOC_MANUFACTURER.takeIf { it.isNotBlank() && it != Build.UNKNOWN }
            if (mfg != null) parts += mfg
            if (soc != null) parts += soc
        }
        if (parts.isEmpty()) {
            parts += Build.HARDWARE.ifBlank { Build.BOARD }
        }
        return parts.joinToString(" ")
    }

    private fun detectGpuVendor(kgslExists: Boolean, socHint: String): String {
        val lower = socHint.lowercase()
        return when {
            kgslExists || lower.contains("qcom") || lower.contains("snapdragon") || lower.contains("sm") ->
                "Qualcomm Adreno"
            lower.contains("exynos") && (lower.contains("2200") || lower.contains("2400") || lower.contains("2500")) ->
                "Samsung Xclipse (RDNA)"
            lower.contains("mt") || lower.contains("dimensity") || lower.contains("helio") ||
                lower.contains("tensor") || lower.contains("kirin") || lower.contains("mali") ->
                "ARM Mali"
            lower.contains("powervr") || lower.contains("img") ->
                "PowerVR"
            else -> "Android GPU"
        }
    }

    private fun isInstalled(pm: PackageManager, pkgName: String): Boolean =
        try {
            pm.getPackageInfo(pkgName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
}
