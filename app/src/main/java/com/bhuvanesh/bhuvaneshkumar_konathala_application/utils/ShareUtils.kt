package com.bhuvanesh.bhuvaneshkumar_konathala_application.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.bhuvanesh.bhuvaneshkumar_konathala_application.BuildConfig
import java.io.File

object ShareUtils {
    /**
     * Shares a file via the system share sheet to third-party apps.
     *
     * @param context Activity or app Context
     * @param file The file to share (must exist)
     * @param mimeType MIME type for the file (e.g., "application/pdf", "text/csv")
     * @param title Optional chooser title
     */
    fun shareFile(context: Context, file: File, mimeType: String, title: String = "Share") {
        if (!file.exists()) return
        val authority = "${BuildConfig.APPLICATION_ID}.fileprovider"
        val uri: Uri = FileProvider.getUriForFile(context, authority, file)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
    }
}


