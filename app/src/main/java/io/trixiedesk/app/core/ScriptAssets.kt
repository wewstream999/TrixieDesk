package io.trixiedesk.app.core

import android.content.Context
import java.io.File

/**
 * Extracts bundled shell scripts and XFCE Windows 11 XML configs from assets
 * into the app's private filesDir so they can be inspected, copied, or passed to Termux.
 */
object ScriptAssets {

    fun unpackAll(context: Context): File {
        val root = File(context.filesDir, "trixiedesk")
        val scriptsDir = File(root, "scripts").apply { mkdirs() }
        val xfceDir = File(root, "xfce-win11").apply { mkdirs() }

        copyAssetFolder(context, "scripts", scriptsDir, makeExecutable = true)
        copyAssetFolder(context, "xfce-win11", xfceDir, makeExecutable = false)

        return root
    }

    private fun copyAssetFolder(
        context: Context,
        assetPath: String,
        targetDir: File,
        makeExecutable: Boolean
    ) {
        val files = context.assets.list(assetPath).orEmpty()
        for (name in files) {
            val outFile = File(targetDir, name)
            context.assets.open("$assetPath/$name").use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (makeExecutable && name.endsWith(".sh")) {
                outFile.setExecutable(true, false)
            }
        }
    }
}
