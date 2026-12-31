package com.example.util

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val arabicLocale = Locale.forLanguageTag("ar-IQ")

fun currentArabicDateTime(): String {
    val now = Date()
    val dateFmt = SimpleDateFormat("EEEE، d MMMM yyyy", arabicLocale)
    val timeFmt = SimpleDateFormat("hh:mm:ss a", arabicLocale)
    return "${dateFmt.format(now)} | ${timeFmt.format(now)}"
}

fun todayIsoDate(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun currentShortTime(): String =
    SimpleDateFormat("hh:mm a", arabicLocale).format(Date())

fun arabicDayName(isoDate: String): String = runCatching {
    val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(isoDate)
    if (parsed != null) SimpleDateFormat("EEEE", arabicLocale).format(parsed) else "-"
}.getOrDefault("-")

fun playNotificationChime(urgent: Boolean = false) {
    runCatching {
        val toneType = if (urgent) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP
        val generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 65)
        generator.startTone(toneType, if (urgent) 260 else 160)
    }
}

/**
 * Renders HTML into an offscreen WebView and launches Android's native Print / Save as A4 PDF flow.
 */
fun printHtmlAsPdf(context: Context, html: String, jobName: String) {
    val webView = WebView(context)
    webView.settings.javaScriptEnabled = false
    webView.webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

        override fun onPageFinished(view: WebView?, url: String?) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
            val adapter = webView.createPrintDocumentAdapter(jobName)
            val attrs = PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build()
            printManager.print(jobName, adapter, attrs)
        }
    }
    webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
}

fun createTempCameraUri(context: Context): Pair<Uri, File> {
    val camDir = File(context.cacheDir, "camera").apply { if (!exists()) mkdirs() }
    val photoFile = File(camDir, "cam_${System.currentTimeMillis()}.jpg")
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
    return uri to photoFile
}

fun openLocalDocument(context: Context, localPath: String, mimeType: String): Boolean {
    val file = File(localPath)
    if (!file.exists()) return false
    return runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType.ifBlank { "*/*" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "فتح المستند"))
        true
    }.getOrDefault(false)
}

fun shareLocalDocument(context: Context, localPath: String, mimeType: String, title: String): Boolean {
    val file = File(localPath)
    if (!file.exists()) return false
    return runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType.ifBlank { "*/*" }
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة / حفظ المستند"))
        true
    }.getOrDefault(false)
}
