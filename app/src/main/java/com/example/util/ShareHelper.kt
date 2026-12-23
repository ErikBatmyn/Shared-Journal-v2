package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID

object ShareHelper {
    private fun authority(context: Context): String = "${context.packageName}.fileprovider"

    fun shareText(context: Context, title: String, text: String): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(intent, title))
            true
        }.getOrDefault(false)
    }

    fun shareGratitudeMoment(
        context: Context,
        feelingLabel: String,
        feelingEmoji: String,
        noteText: String,
        imagePath: String? = null,
        draftUri: Uri? = null
    ): Boolean {
        val message = buildString {
            appendLine("INNER ROOM — Gratitude Moment")
            appendLine("Feeling: $feelingEmoji $feelingLabel")
            if (noteText.isNotBlank()) {
                appendLine()
                appendLine(noteText.trim())
            }
            appendLine()
            append("THINK DEEPER • GROW HIGHER")
        }

        val shareUri: Uri? = when {
            !imagePath.isNullOrBlank() -> {
                val file = File(imagePath)
                if (file.exists()) {
                    runCatching { FileProvider.getUriForFile(context, authority(context), file) }.getOrNull()
                } else null
            }
            draftUri != null -> {
                // Copy draft URI into cache/shared so external apps reliably get read permission
                runCatching {
                    val dir = File(context.cacheDir, "shared").apply { if (!exists()) mkdirs() }
                    val temp = File(dir, "share_${UUID.randomUUID()}.jpg")
                    context.contentResolver.openInputStream(draftUri)?.use { input ->
                        temp.outputStream().use { output -> input.copyTo(output) }
                    }
                    FileProvider.getUriForFile(context, authority(context), temp)
                }.getOrNull()
            }
            else -> null
        }

        return runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                if (shareUri != null) {
                    type = "image/*"
                    putExtra(Intent.EXTRA_STREAM, shareUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } else {
                    type = "text/plain"
                }
                putExtra(Intent.EXTRA_SUBJECT, "INNER ROOM — Gratitude Moment")
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(intent, "Share Gratitude Moment"))
            true
        }.getOrDefault(false)
    }

    fun shareJsonFile(context: Context, fileName: String, jsonContent: String, chooserTitle: String): Boolean {
        return runCatching {
            val dir = File(context.cacheDir, "shared").apply { if (!exists()) mkdirs() }
            val outFile = File(dir, fileName)
            outFile.writeText(jsonContent)
            val uri = FileProvider.getUriForFile(context, authority(context), outFile)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, chooserTitle)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, chooserTitle))
            true
        }.getOrDefault(false)
    }

    fun openExternalUrl(context: Context, url: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }
}
