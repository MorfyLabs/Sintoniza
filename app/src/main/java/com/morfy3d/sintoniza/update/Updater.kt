package com.morfy3d.sintoniza.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Atualização pelo GitHub: cada build do Actions publica um Release com o APK. */
object Updater {
    const val REPO = "Morfy3D/Sintoniza"

    data class Release(val versionCode: Int, val name: String, val assetUrl: String, val sizeBytes: Long, val notes: String)

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private fun Request.Builder.auth(token: String) = apply {
        if (token.isNotBlank()) header("Authorization", "Bearer ${token.trim()}")
        header("User-Agent", "Sintoniza-Updater")
    }

    /** Busca a versão mais nova publicada; null se ainda não há nenhuma. */
    suspend fun latest(token: String): Release? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("https://api.github.com/repos/$REPO/releases/latest")
            .header("Accept", "application/vnd.github+json")
            .auth(token).get().build()
        client.newCall(request).execute().use { response ->
            when {
                response.code == 404 -> return@use null
                response.code == 401 || response.code == 403 -> throw IOException("O GitHub recusou o acesso. Confira o código de acesso.")
                !response.isSuccessful -> throw IOException("O GitHub respondeu com erro ${response.code}.")
            }
            val json = JSONObject(response.body?.string().orEmpty())
            val code = Regex("""\d+""").find(json.optString("tag_name"))?.value?.toIntOrNull() ?: return@use null
            val assets = json.optJSONArray("assets") ?: return@use null
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                if (asset.optString("name").endsWith(".apk", true)) {
                    return@use Release(code, json.optString("name", "build $code"), asset.getString("url"), asset.optLong("size"), json.optString("body"))
                }
            }
            null
        }
    }

    suspend fun download(context: Context, token: String, release: Release, onProgress: (Float) -> Unit): File =
        withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "updates").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
            val target = File(dir, "sintoniza-${release.versionCode}.apk")
            val request = Request.Builder().url(release.assetUrl).header("Accept", "application/octet-stream").auth(token).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Não consegui baixar a atualização (erro ${response.code}).")
                val body = response.body ?: throw IOException("Download vazio.")
                val total = body.contentLength().takeIf { it > 0 } ?: release.sizeBytes
                body.byteStream().use { input ->
                    target.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var done = 0L
                        while (true) {
                            val n = input.read(buffer)
                            if (n < 0) break
                            output.write(buffer, 0, n)
                            done += n
                            if (total > 0) onProgress((done.toFloat() / total).coerceIn(0f, 1f))
                        }
                    }
                }
            }
            target
        }

    /** Abre o instalador do Android. Retorna false se antes for preciso liberar "instalar apps desta fonte". */
    fun install(context: Context, apk: File): Boolean {
        if (!context.packageManager.canRequestPackageInstalls()) {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            return false
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        return true
    }
}
