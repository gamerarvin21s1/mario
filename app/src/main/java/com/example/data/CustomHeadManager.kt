package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

class CustomHeadManager(private val context: Context) {

    private val headFile = File(context.filesDir, "custom_head.png")

    fun loadCustomHead(): Bitmap? {
        return if (headFile.exists()) {
            try {
                BitmapFactory.decodeFile(headFile.absolutePath)
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    fun processAndSaveImage(uri: Uri): Bitmap? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val original = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            if (original == null) return null

            val targetSize = 120
            val size = minOf(original.width, original.height)
            val cropX = (original.width - size) / 2
            val cropY = (original.height - size) / 2

            val squareBitmap = Bitmap.createBitmap(original, cropX, cropY, size, size)

            val circularBitmap = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(circularBitmap)

            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val rect = Rect(0, 0, targetSize, targetSize)
            val rectF = RectF(rect)

            canvas.drawARGB(0, 0, 0, 0)
            canvas.drawOval(rectF, paint)

            paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
            canvas.drawBitmap(squareBitmap, Rect(0, 0, squareBitmap.width, squareBitmap.height), rect, paint)

            // Draw thin gold outline border around custom head
            paint.xfermode = null
            paint.style = Paint.Style.STROKE
            paint.color = Color.parseColor("#FFD700")
            paint.strokeWidth = 4f
            canvas.drawOval(rectF, paint)

            val fos = FileOutputStream(headFile)
            circularBitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            fos.flush()
            fos.close()

            circularBitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun removeCustomHead(): Boolean {
        return if (headFile.exists()) {
            headFile.delete()
        } else {
            true
        }
    }
}
