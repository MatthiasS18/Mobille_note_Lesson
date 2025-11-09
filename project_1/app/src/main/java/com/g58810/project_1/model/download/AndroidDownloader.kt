package com.g58810.project_1.model.download

import android.app.DownloadManager
import android.content.Context
import android.os.Environment
import androidx.core.net.toUri

/**
 * A class responsible for downloading files using the Android DownloadManager.
 *
 * @param context The context used to access system services.
 */
class AndroidDownloader(
    context: Context
) : Downloader {

    private val downloadManager =
        context.getSystemService(DownloadManager::class.java) // Access the DownloadManager

    override fun downloadFile(url: String, lesson: String): Long {
        val extension = url.substringAfterLast('.', "").lowercase()
        val formatFile = when (extension) {
            "pdf" -> "application/pdf"
            "txt" -> "text/plain"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            else -> "application/octet-stream"
        }
        val request = DownloadManager.Request(url.toUri())
            .setMimeType(formatFile)
            .setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setTitle(lesson)
            .addRequestHeader("Authorization", "Bearer <token>")
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, lesson)
        return downloadManager.enqueue(request)
    }


}