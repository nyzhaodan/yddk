package cn.yingda.duokai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Rect
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object CloneIconImporter {
    fun import(context: Context, uri: Uri, cloneId: String): String {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IllegalArgumentException("无法读取所选图片")
        }
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > 768 || bounds.outHeight / sampleSize > 768) {
            sampleSize *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val source = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: throw IllegalArgumentException("无法读取所选图片")

        val outputSize = 192
        val output = Bitmap.createBitmap(outputSize, outputSize, Bitmap.Config.ARGB_8888)
        val side = minOf(source.width, source.height)
        val left = (source.width - side) / 2
        val top = (source.height - side) / 2
        Canvas(output).drawBitmap(
            source,
            Rect(left, top, left + side, top + side),
            Rect(0, 0, outputSize, outputSize),
            null,
        )
        source.recycle()

        val directory = File(context.filesDir, "clone_icons").apply { mkdirs() }
        val file = File(directory, "$cloneId.png")
        FileOutputStream(file).use { output.compress(Bitmap.CompressFormat.PNG, 100, it) }
        output.recycle()
        return file.absolutePath
    }

    fun delete(context: Context, cloneId: String) {
        File(File(context.filesDir, "clone_icons"), "$cloneId.png").delete()
    }
}
