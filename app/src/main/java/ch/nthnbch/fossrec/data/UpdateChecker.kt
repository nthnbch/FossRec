package ch.nthnbch.fossrec.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Looks for a newer release on GitHub, downloads its APK and hands it to the system installer.
 * Only used when the user turned update checks on; nothing but a plain request is sent, and Android
 * always asks for confirmation before installing (a silent update is not possible for a normal app).
 */
object UpdateChecker {

    private const val REPO = "https://github.com/nthnbch/Recordium"

    data class Release(val version: String, val apkUrl: String)

    /**
     * The newest published release, or null when it cannot be read. GitHub's public page answers with a redirect to the newest
     * version. Its API would say the same, but allows only 60 requests an hour for a whole home network.
     */
    suspend fun latest(): Release? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = open("$REPO/releases/latest").apply { instanceFollowRedirects = false; requestMethod = "HEAD" }
            try {
                versionIn(conn.getHeaderField("Location"))?.let { Release(it, "$REPO/releases/download/v$it/Recordium-$it.apk") }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    /** "…/releases/tag/v1.2.3" → "1.2.3"; null for anything else. */
    internal fun versionIn(location: String?): String? =
        location?.substringAfter("/releases/tag/", "")?.removePrefix("v")?.takeIf { it.matches(Regex("[0-9][0-9A-Za-z.-]*")) }

    fun isNewer(remote: String, current: String): Boolean {
        fun parts(v: String) = v.split('.', '-').map { it.toIntOrNull() ?: 0 }
        val a = parts(remote)
        val b = parts(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val d = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
            if (d != 0) return d > 0
        }
        return false
    }

    /** Downloads the release APK to the app cache, reporting progress as 0..100 (or -1 when the size is unknown). */
    suspend fun download(context: Context, release: Release, onProgress: (Int) -> Unit): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { deleteRecursively(); mkdirs() }
        val file = File(dir, "Recordium-${release.version}.apk")
        val conn = open(release.apkUrl).apply { readTimeout = 30_000 }
        try {
            check(conn.responseCode == 200) { "HTTP ${conn.responseCode}" }
            val total = conn.contentLengthLong
            var done = 0L
            var last = -2
            conn.inputStream.use { input ->
                file.outputStream().use { out ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        out.write(buffer, 0, n)
                        done += n
                        val pct = if (total > 0) (done * 100 / total).toInt() else -1
                        if (pct != last) { last = pct; onProgress(pct) }
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
        file
    }

    fun canInstall(context: Context): Boolean = context.packageManager.canRequestPackageInstalls()

    /** Sends the user to the "install unknown apps" switch of Recordium. */
    fun requestInstallPermission(context: Context) {
        context.startActivity(
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    /** Opens the system installer on [apk]. */
    fun install(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun open(url: String) = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 10_000
        readTimeout = 10_000
    }
}
