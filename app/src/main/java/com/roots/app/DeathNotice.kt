package com.roots.app

import android.graphics.Bitmap
import android.graphics.Color as AColor
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roots.app.data.Api
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

private fun renderPdfPages(file: File): List<Bitmap> {
    val out = mutableListOf<Bitmap>()
    val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    val r = PdfRenderer(pfd)
    try {
        val w = 1000
        for (i in 0 until r.pageCount) {
            val p = r.openPage(i)
            val h = (w.toLong() * p.height / p.width).toInt()
            val bmp = Bitmap.createBitmap(w, h.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
            bmp.eraseColor(AColor.WHITE)
            p.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            p.close()
            out.add(bmp)
        }
    } finally { r.close(); pfd.close() }
    return out
}

@Composable
fun DeathNoticeViewer(token: String, deathId: String, onClose: () -> Unit) {
    val ctx = LocalContext.current
    var pages by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var fileName by remember { mutableStateOf("avis.pdf") }
    var file by remember { mutableStateOf<File?>(null) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(deathId) {
        try {
            val r = Api.roots.deathNotice("Bearer $token", deathId)
            if (r.ok && r.dataBase64.isNotEmpty()) {
                val bytes = android.util.Base64.decode(r.dataBase64, android.util.Base64.DEFAULT)
                val f = File(ctx.cacheDir, "avis_" + deathId + ".pdf")
                f.writeBytes(bytes)
                file = f
                if (r.fileName.isNotBlank()) fileName = r.fileName
                pages = withContext(Dispatchers.IO) { renderPdfPages(f) }
            } else error = r.error ?: "Aucun avis"
        } catch (e: Exception) { error = e.message }
        loading = false
    }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        Row(Modifier.fillMaxWidth().background(Color(0xFF0A1F5C)).padding(top = 32.dp).padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Avis de d\u00E9c\u00E8s", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("Fermer", color = Color.White, fontSize = 13.sp, modifier = Modifier.clickable { onClose() })
        }
        Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                try {
                    val dm = ctx.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
                    val req = android.app.DownloadManager.Request(Uri.parse("https://roots-server-48cz.onrender.com/v1/roots/deaths/" + deathId + "/notice/file"))
                        .addRequestHeader("Authorization", "Bearer " + token)
                        .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        .setTitle(fileName)
                    dm.enqueue(req)
                    error = "T\u00E9l\u00E9chargement lanc\u00E9 dans Downloads"
                } catch (e: Exception) { error = e.message }
            }) { Text("T\u00E9l\u00E9charger") }
            Button(onClick = {
                val f = file
                if (f != null) {
                    val pm = ctx.getSystemService(android.content.Context.PRINT_SERVICE) as PrintManager
                    val n = pages.size.coerceAtLeast(1)
                    pm.print("Avis " + fileName, object : PrintDocumentAdapter() {
                        override fun onLayout(oldA: PrintAttributes?, newA: PrintAttributes?, cs: CancellationSignal?, cb: PrintDocumentAdapter.LayoutResultCallback?, ex: Bundle?) {
                            if (cs?.isCanceled == true) { cb?.onLayoutCancelled(); return }
                            val info = PrintDocumentInfo.Builder(fileName).setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(n).build()
                            cb?.onLayoutFinished(info, true)
                        }
                        override fun onWrite(pg: Array<out PageRange>?, dest: ParcelFileDescriptor?, cs: CancellationSignal?, cb: PrintDocumentAdapter.WriteResultCallback?) {
                            try {
                                FileInputStream(f).use { input -> FileOutputStream(dest?.fileDescriptor).use { out -> input.copyTo(out) } }
                                cb?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                            } catch (e: Exception) { cb?.onWriteFailed(e.message) }
                        }
                    }, PrintAttributes.Builder().build())
                }
            }) { Text("Imprimer") }
        }
        if (error != null) Text(error!!, color = Color(0xFFB3261E), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp))
        if (loading) Text("Chargement...", modifier = Modifier.padding(12.dp))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            pages.forEach { bmp -> Image(bitmap = bmp.asImageBitmap(), contentDescription = "page", modifier = Modifier.fillMaxWidth().padding(8.dp)) }
        }
    }
}