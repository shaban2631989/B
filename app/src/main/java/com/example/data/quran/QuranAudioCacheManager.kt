package com.example.data.quran

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

object QuranAudioCacheManager {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private fun getAudioCacheDir(context: Context): File {
        val dir = File(context.filesDir, "qtv_audio_cache")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun getBackdropCacheDir(context: Context): File {
        val dir = File(context.filesDir, "qtv_backdrop_cache")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /**
     * Checks if the ayah audio file already exists locally in cache.
     */
    fun getCachedAyahFile(context: Context, reciterFolder: String, surah: Int, ayah: Int): File? {
        val reciterDir = File(getAudioCacheDir(context), sanitize(reciterFolder))
        val s = surah.coerceIn(1, 114).toString().padStart(3, '0')
        val a = ayah.coerceAtLeast(1).toString().padStart(3, '0')
        val file = File(reciterDir, "${s}_${a}.mp3")
        return if (file.exists() && file.length() > 1024L) file else null
    }

    fun isAyahCached(context: Context, reciterFolder: String, surah: Int, ayah: Int): Boolean {
        return getCachedAyahFile(context, reciterFolder, surah, ayah) != null
    }

    /**
     * Saves audio stream to local cache for offline playback.
     */
    suspend fun cacheAyahAudio(
        context: Context,
        reciterFolder: String,
        surah: Int,
        ayah: Int,
        remoteUrl: String
    ): File? = withContext(Dispatchers.IO) {
        val existing = getCachedAyahFile(context, reciterFolder, surah, ayah)
        if (existing != null) return@withContext existing

        runCatching {
            val reciterDir = File(getAudioCacheDir(context), sanitize(reciterFolder))
            if (!reciterDir.exists()) reciterDir.mkdirs()

            val s = surah.coerceIn(1, 114).toString().padStart(3, '0')
            val a = ayah.coerceAtLeast(1).toString().padStart(3, '0')
            val tempFile = File(reciterDir, "${s}_${a}.tmp")
            val targetFile = File(reciterDir, "${s}_${a}.mp3")

            val req = Request.Builder()
                .url(remoteUrl)
                .header("User-Agent", "NoorAlIman/1.0 (Android; OfflineCache)")
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val body = resp.body ?: return@withContext null
                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        input.copyTo(output)
                    }
                }
            }

            if (tempFile.exists() && tempFile.length() > 1024L) {
                tempFile.renameTo(targetFile)
                targetFile
            } else {
                tempFile.delete()
                null
            }
        }.getOrNull()
    }

    /**
     * Caches custom user 8K background into app internal storage for offline use.
     */
    suspend fun saveCustomBackdropOffline(context: Context, sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = getBackdropCacheDir(context)
            val destFile = File(dir, "custom_8k_bg_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists() && destFile.length() > 1024L) {
                destFile.absolutePath
            } else {
                null
            }
        }.getOrNull()
    }

    /**
     * Returns total cache size in Megabytes as formatted string.
     */
    fun getCacheSizeMb(context: Context): String {
        val totalBytes = getAudioCacheDir(context).walkTopDown().filter { it.isFile }.map { it.length() }.sum() +
            getBackdropCacheDir(context).walkTopDown().filter { it.isFile }.map { it.length() }.sum()
        val mb = totalBytes.toDouble() / (1024.0 * 1024.0)
        return String.format("%.1f ميجابايت", mb)
    }

    fun getCachedFilesCount(context: Context): Int {
        return getAudioCacheDir(context).walkTopDown().count { it.isFile && it.extension == "mp3" }
    }

    fun clearCache(context: Context) {
        runCatching {
            getAudioCacheDir(context).deleteRecursively()
            getBackdropCacheDir(context).deleteRecursively()
        }
    }

    private fun sanitize(name: String): String =
        name.replace(Regex("[^a-zA-Z0-9_-]"), "_")
}
