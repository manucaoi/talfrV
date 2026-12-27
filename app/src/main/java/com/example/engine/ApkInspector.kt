package com.example.engine

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.example.data.VrGameEntity
import com.example.model.ControlLayoutMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipFile

sealed interface ApkImportResult {
    data class Success(val game: VrGameEntity) : ApkImportResult
    data class Error(val message: String) : ApkImportResult
}

object ApkInspector {

    suspend fun inspectAndBuildEntity(
        context: Context,
        uri: Uri,
        defaultMode: ControlLayoutMode
    ): ApkImportResult = withContext(Dispatchers.IO) {
        val tempApk = File(context.cacheDir, "inspect_${System.currentTimeMillis()}.apk")
        try {
            // Query display name and file size via SAF resolver
            var queriedName = "jogo_vr.apk"
            var queriedSize = 0L
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) {
                        cursor.getString(nameIdx)?.let { queriedName = it }
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        queriedSize = cursor.getLong(sizeIdx)
                    }
                }
            }

            // Copy APK stream safely to cache for PackageManager & ZipFile inspection
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext ApkImportResult.Error("Falha ao abrir fluxo do arquivo.")

            var copiedBytes = 0L
            inputStream.use { input ->
                FileOutputStream(tempApk).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        copiedBytes += read
                    }
                }
            }

            if (copiedBytes == 0L) {
                return@withContext ApkImportResult.Error("O arquivo selecionado está vazio.")
            }

            val finalSize = if (queriedSize > 0L) queriedSize else copiedBytes

            // Parse zip structure for real VR SDKs, native ABIs, and dex count
            val engines = linkedSetOf<String>()
            val abis = linkedSetOf<String>()
            var dexCount = 0
            var hasAndroidManifest = false

            try {
                ZipFile(tempApk).use { zip ->
                    val entries = zip.entries()
                    while (entries.hasMoreElements()) {
                        val name = entries.nextElement().name
                        val lower = name.lowercase()
                        if (lower == "androidmanifest.xml") hasAndroidManifest = true
                        if (lower.startsWith("classes") && lower.endsWith(".dex")) dexCount++

                        if (lower.startsWith("lib/")) {
                            val parts = lower.split("/")
                            if (parts.size >= 3) {
                                abis.add(parts[1])
                            }
                        }

                        when {
                            lower.contains("openxr") -> engines.add("OpenXR")
                            lower.contains("libovrplugin") || lower.contains("libvrapi") ||
                                lower.contains("ovrplatform") || lower.contains("oculus") -> engines.add("Meta / OVR")
                            lower.contains("libunity.so") || lower.contains("libil2cpp.so") -> engines.add("Unity")
                            lower.contains("libue4.so") || lower.contains("libunreal.so") -> engines.add("Unreal")
                            lower.contains("libgodot") -> engines.add("Godot")
                            lower.contains("openvr") || lower.contains("steamvr") -> engines.add("OpenVR")
                            lower.contains("cardboard") || lower.contains("libgvr") -> engines.add("Cardboard")
                        }
                    }
                }
            } catch (_: Exception) {
                return@withContext ApkImportResult.Error("O arquivo não é um pacote APK (ZIP) válido.")
            }

            if (!hasAndroidManifest) {
                return@withContext ApkImportResult.Error("Arquivo ZIP sem AndroidManifest.xml. Selecione um APK real.")
            }

            // Extract PackageInfo metadata via Android PackageManager
            val pm = context.packageManager
            val archiveInfo: PackageInfo? = getArchiveInfoCompat(pm, tempApk.absolutePath)

            val fallbackName = queriedName.removeSuffix(".apk").removeSuffix(".APK")
            val packageName = archiveInfo?.packageName ?: "apk.local.${fallbackName.lowercase().replace(Regex("[^a-z0-9]"), "_")}"
            val versionName = archiveInfo?.versionName ?: "—"
            val versionCode = archiveInfo?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) it.longVersionCode
                else @Suppress("DEPRECATION") it.versionCode.toLong()
            } ?: 0L

            val appInfo = archiveInfo?.applicationInfo
            val minSdk = appInfo?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) it.minSdkVersion else 24
            } ?: 0
            val targetSdk = appInfo?.targetSdkVersion ?: 0

            val displayLabel = if (appInfo != null) {
                appInfo.sourceDir = tempApk.absolutePath
                appInfo.publicSourceDir = tempApk.absolutePath
                runCatching { pm.getApplicationLabel(appInfo).toString() }.getOrDefault(fallbackName)
            } else {
                fallbackName
            }.ifBlank { fallbackName }

            // Detect declared VR features from AndroidManifest
            val vrFeatures = linkedSetOf<String>()
            archiveInfo?.reqFeatures?.forEach { feature ->
                val fName = feature.name ?: return@forEach
                val lower = fName.lowercase()
                if (lower.contains("vr") || lower.contains("oculus") || lower.contains("headtracking") ||
                    lower.contains("handtracking") || lower.contains("passthrough") || lower.contains("vulkan")
                ) {
                    vrFeatures.add(fName)
                }
            }

            // Extract and persist app icon bitmap locally
            val iconPath = if (appInfo != null) {
                runCatching {
                    appInfo.sourceDir = tempApk.absolutePath
                    appInfo.publicSourceDir = tempApk.absolutePath
                    val drawable = pm.getApplicationIcon(appInfo)
                    saveDrawableAsPng(context, drawable, packageName)
                }.getOrNull()
            } else null

            val engineStr = if (engines.isEmpty()) "Padrão Android" else engines.joinToString(", ")
            val abiStr = if (abis.isEmpty()) "Universal / Java" else abis.joinToString(", ")
            val featureStr = vrFeatures.joinToString(", ")

            ApkImportResult.Success(
                VrGameEntity(
                    displayName = displayLabel,
                    packageName = packageName,
                    versionName = versionName,
                    versionCode = versionCode,
                    fileSizeBytes = finalSize,
                    minSdk = minSdk,
                    targetSdk = targetSdk,
                    sourceUri = uri.toString(),
                    iconPath = iconPath,
                    detectedEngines = engineStr,
                    detectedAbis = abiStr,
                    vrFeatures = featureStr,
                    dexCount = dexCount,
                    preferredMode = defaultMode.storageKey
                )
            )
        } catch (e: Exception) {
            ApkImportResult.Error(e.message ?: "Erro inesperado ao inspecionar o APK.")
        } finally {
            runCatching { tempApk.delete() }
        }
    }

    private fun getArchiveInfoCompat(pm: PackageManager, path: String): PackageInfo? {
        val flags = PackageManager.GET_CONFIGURATIONS or PackageManager.GET_META_DATA
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(path, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(path, flags)
            }
        }.getOrNull()
    }

    private fun saveDrawableAsPng(context: Context, drawable: Drawable, packageName: String): String? {
        val dir = File(context.filesDir, "icons").apply { mkdirs() }
        val safeName = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val outFile = File(dir, "${safeName}_${System.currentTimeMillis()}.png")

        val size = 144
        val bitmap = if (drawable is BitmapDrawable && drawable.bitmap != null) {
            Bitmap.createScaledBitmap(drawable.bitmap, size, size, true)
        } else {
            Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).also { bmp ->
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
            }
        }

        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 92, fos)
        }
        return outFile.absolutePath
    }
}
