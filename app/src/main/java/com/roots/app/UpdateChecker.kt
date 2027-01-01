package com.roots.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

fun appVersionName(ctx: Context): String {
    return try {
        ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: ""
    } catch (e: Exception) { "" }
}

fun appVersionCode(ctx: Context): Int {
    return try {
        val pi = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
        PackageInfoCompat.getLongVersionCode(pi).toInt()
    } catch (e: Exception) { 0 }
}

suspend fun downloadApk(ctx: Context, url: String): File {
    return withContext(Dispatchers.IO) {
        val dir = File(ctx.getExternalFilesDir(null) ?: ctx.filesDir, "updates")
        if (!dir.exists()) dir.mkdirs()
        val f = File(dir, "roots.apk")
        if (f.exists()) f.delete()
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000
        c.readTimeout = 120000
        c.instanceFollowRedirects = true
        c.inputStream.use { input -> FileOutputStream(f).use { out -> input.copyTo(out) } }
        c.disconnect()
        f
    }
}

fun installApk(ctx: Context, file: File) {
    if (!ctx.packageManager.canRequestPackageInstalls()) {
        val i = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + ctx.packageName))
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
        return
    }
    val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".fileprovider", file)
    val i = Intent(Intent.ACTION_VIEW)
    i.setDataAndType(uri, "application/vnd.android.package-archive")
    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    ctx.startActivity(i)
}