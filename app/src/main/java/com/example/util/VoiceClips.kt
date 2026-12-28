package com.example.util

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Recordings of real people. Looked up first in the phone's own folder (made in the voice studio or
 * imported), then in the app's assets, where finished voices are bundled for everyone.
 * Layout in all three places: voices/<language>/<word id>.m4a
 */
class VoiceClips(private val context: Context) {
    private val root = File(context.filesDir, "voices")
    private val bundled = mutableMapOf<String, Set<String>>()

    fun file(languageId: String, id: String) = File(root, "$languageId/$id.m4a")
    fun hasOwn(languageId: String, id: String) = file(languageId, id).length() > 0
    fun has(languageId: String, id: String) = hasOwn(languageId, id) || "$id.m4a" in assets(languageId)

    private fun assets(languageId: String) = bundled.getOrPut(languageId) {
        runCatching { context.assets.list("voices/$languageId").orEmpty().toSet() }.getOrDefault(emptySet())
    }

    /** Points a player at the clip, or returns false when there is none. */
    fun load(player: MediaPlayer, languageId: String, id: String): Boolean = runCatching {
        if (hasOwn(languageId, id)) player.setDataSource(file(languageId, id).path)
        else if (has(languageId, id)) context.assets.openFd("voices/$languageId/$id.m4a").use {
            player.setDataSource(it.fileDescriptor, it.startOffset, it.length)
        } else return false
        true
    }.getOrDefault(false)

    fun export(languageId: String, out: OutputStream): Int {
        val clips = File(root, languageId).listFiles { f -> f.name.endsWith(".m4a") && f.length() > 0 }.orEmpty().sortedBy { it.name }
        ZipOutputStream(out).use { zip ->
            clips.forEach { f ->
                zip.putNextEntry(ZipEntry("voices/$languageId/${f.name}"))
                f.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
        return clips.size
    }

    /** Accepts only names this app would have written, so a crafted zip cannot place files elsewhere. */
    fun import(input: InputStream): Int {
        var count = 0
        ZipInputStream(input).use { zip ->
            while (count < MAX_CLIPS) {
                val entry = zip.nextEntry ?: break
                val name = CLIP_NAME.matchEntire(entry.name) ?: continue
                val bytes = zip.readAtMost(MAX_BYTES) ?: continue
                file(name.groupValues[1], name.groupValues[2]).apply { parentFile!!.mkdirs() }.writeBytes(bytes)
                count++
            }
        }
        return count
    }

    private fun InputStream.readAtMost(limit: Int): ByteArray? {
        val out = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val n = read(buffer)
            if (n < 0) return out.toByteArray().takeIf { it.isNotEmpty() }
            if (out.size() + n > limit) return null
            out.write(buffer, 0, n)
        }
    }

    companion object {
        private const val MAX_BYTES = 2_000_000
        private const val MAX_CLIPS = 5000
        private val CLIP_NAME = Regex("voices/(amharic|tigrinya|geez|oromifa|somali|english)/([a-z0-9]+\\.\\d+)\\.m4a")
    }
}

/** Records one short clip at a time. */
class VoiceRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var target: File? = null

    fun start(file: File): Boolean {
        stop()
        file.parentFile?.mkdirs()
        val temp = File(context.cacheDir, "recording.m4a").apply { delete() }
        @Suppress("DEPRECATION")
        val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
        return runCatching {
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioChannels(1); r.setAudioSamplingRate(44100); r.setAudioEncodingBitRate(64000)
            r.setMaxDuration(15_000)
            r.setOutputFile(temp.path)
            r.prepare(); r.start()
            recorder = r; target = file
        }.onFailure { r.release() }.isSuccess
    }

    /** Returns true when a usable clip was saved. A tap too short to hold sound is discarded. */
    fun stop(): Boolean {
        val r = recorder ?: return false
        recorder = null
        val ok = runCatching { r.stop() }.isSuccess
        r.release()
        val temp = File(context.cacheDir, "recording.m4a")
        val saved = ok && temp.length() > 0 && runCatching { temp.copyTo(target!!, overwrite = true) }.isSuccess
        temp.delete()
        return saved
    }
}

fun shareZip(context: Context, file: File) {
    val uri: Uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.files", file)
    val send = android.content.Intent(android.content.Intent.ACTION_SEND).setType("application/zip")
        .putExtra(android.content.Intent.EXTRA_STREAM, uri).addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(android.content.Intent.createChooser(send, null))
}
