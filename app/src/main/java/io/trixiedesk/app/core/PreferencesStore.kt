package io.trixiedesk.app.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.trixiedesk.app.model.AppLanguage
import io.trixiedesk.app.model.GpuDriver
import io.trixiedesk.app.model.PanDebugMode
import io.trixiedesk.app.model.ResolutionPreset
import io.trixiedesk.app.model.TaskbarAlign
import io.trixiedesk.app.model.ThemeMode
import io.trixiedesk.app.model.TrixiePreferences
import io.trixiedesk.app.model.Win11Style
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "trixiedesk_prefs")

class PreferencesStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val GPU_DRIVER = stringPreferencesKey("gpu_driver")
        val TU_NOCONFORM = booleanPreferencesKey("tu_noconform")
        val TU_SYSMEM = booleanPreferencesKey("tu_sysmem")
        val TU_WSI_SW = booleanPreferencesKey("tu_wsi_sw")
        val TU_OVERLAY = booleanPreferencesKey("tu_overlay")
        val PAN_DEBUG = stringPreferencesKey("pan_debug")
        val WIN11_STYLE = stringPreferencesKey("win11_style")
        val TASKBAR_ALIGN = stringPreferencesKey("taskbar_align")
        val RESOLUTION = stringPreferencesKey("resolution")
        val AUDIO_ENABLED = booleanPreferencesKey("audio_enabled")
        val DESKTOP_USER = stringPreferencesKey("desktop_user")
    }

    val preferencesFlow: Flow<TrixiePreferences> = context.dataStore.data.map { p ->
        TrixiePreferences(
            language = enumOrDefault(p[Keys.LANGUAGE], AppLanguage.AR),
            themeMode = enumOrDefault(p[Keys.THEME_MODE], ThemeMode.SYSTEM),
            dynamicColor = p[Keys.DYNAMIC_COLOR] ?: true,
            selectedDriver = enumOrDefault(p[Keys.GPU_DRIVER], GpuDriver.TURNIP),
            tuNoConform = p[Keys.TU_NOCONFORM] ?: true,
            tuSysmem = p[Keys.TU_SYSMEM] ?: false,
            tuWsiSw = p[Keys.TU_WSI_SW] ?: true,
            tuOverlay = p[Keys.TU_OVERLAY] ?: false,
            panDebugMode = enumOrDefault(p[Keys.PAN_DEBUG], PanDebugMode.DEFAULT),
            win11Style = enumOrDefault(p[Keys.WIN11_STYLE], Win11Style.DARK),
            taskbarAlign = enumOrDefault(p[Keys.TASKBAR_ALIGN], TaskbarAlign.CENTER),
            resolution = enumOrDefault(p[Keys.RESOLUTION], ResolutionPreset.BALANCED),
            audioEnabled = p[Keys.AUDIO_ENABLED] ?: true,
            desktopUser = p[Keys.DESKTOP_USER] ?: "trixie"
        )
    }

    suspend fun update(transform: (TrixiePreferences) -> TrixiePreferences) {
        context.dataStore.edit { p ->
            val current = TrixiePreferences(
                language = enumOrDefault(p[Keys.LANGUAGE], AppLanguage.AR),
                themeMode = enumOrDefault(p[Keys.THEME_MODE], ThemeMode.SYSTEM),
                dynamicColor = p[Keys.DYNAMIC_COLOR] ?: true,
                selectedDriver = enumOrDefault(p[Keys.GPU_DRIVER], GpuDriver.TURNIP),
                tuNoConform = p[Keys.TU_NOCONFORM] ?: true,
                tuSysmem = p[Keys.TU_SYSMEM] ?: false,
                tuWsiSw = p[Keys.TU_WSI_SW] ?: true,
                tuOverlay = p[Keys.TU_OVERLAY] ?: false,
                panDebugMode = enumOrDefault(p[Keys.PAN_DEBUG], PanDebugMode.DEFAULT),
                win11Style = enumOrDefault(p[Keys.WIN11_STYLE], Win11Style.DARK),
                taskbarAlign = enumOrDefault(p[Keys.TASKBAR_ALIGN], TaskbarAlign.CENTER),
                resolution = enumOrDefault(p[Keys.RESOLUTION], ResolutionPreset.BALANCED),
                audioEnabled = p[Keys.AUDIO_ENABLED] ?: true,
                desktopUser = p[Keys.DESKTOP_USER] ?: "trixie"
            )
            val next = transform(current)
            p[Keys.LANGUAGE] = next.language.name
            p[Keys.THEME_MODE] = next.themeMode.name
            p[Keys.DYNAMIC_COLOR] = next.dynamicColor
            p[Keys.GPU_DRIVER] = next.selectedDriver.name
            p[Keys.TU_NOCONFORM] = next.tuNoConform
            p[Keys.TU_SYSMEM] = next.tuSysmem
            p[Keys.TU_WSI_SW] = next.tuWsiSw
            p[Keys.TU_OVERLAY] = next.tuOverlay
            p[Keys.PAN_DEBUG] = next.panDebugMode.name
            p[Keys.WIN11_STYLE] = next.win11Style.name
            p[Keys.TASKBAR_ALIGN] = next.taskbarAlign.name
            p[Keys.RESOLUTION] = next.resolution.name
            p[Keys.AUDIO_ENABLED] = next.audioEnabled
            p[Keys.DESKTOP_USER] = next.desktopUser
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, fallback: T): T {
        if (name == null) return fallback
        return runCatching { enumValueOf<T>(name) }.getOrDefault(fallback)
    }
}
