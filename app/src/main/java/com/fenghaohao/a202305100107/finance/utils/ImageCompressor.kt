package com.fenghaohao.a202305100107.finance.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.quality
import id.zelory.compressor.constraint.resolution
import id.zelory.compressor.constraint.format
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * 图片压缩工具
 */
object ImageCompressor {
    private const val MAX_WIDTH = 1920
    private const val MAX_HEIGHT = 1920
    private const val INITIAL_QUALITY = 85 // 重命名避免混淆
    private const val MAX_SIZE_KB = 500 // 最大500KB

    suspend fun compressImage(context: Context, imageUri: Uri): File? = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(imageUri)
            val originalFile = File(context.cacheDir, "temp_${System.currentTimeMillis()}.jpg")
            inputStream?.use { input ->
                originalFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            // 修复：适配新版Compressor的配置方式
            val compressedFile = Compressor.compress(context, originalFile) {
                resolution(MAX_WIDTH, MAX_HEIGHT)
                quality(INITIAL_QUALITY)
                format(Bitmap.CompressFormat.JPEG)
            }

            // 进一步压缩（修复质量参数传递）
            var finalFile = compressedFile
            var currentQuality = INITIAL_QUALITY
            while (finalFile.length() > MAX_SIZE_KB * 1024 && currentQuality > 10) { // 质量下限避免过度压缩
                val bitmap = BitmapFactory.decodeFile(finalFile.absolutePath)
                currentQuality = (currentQuality * 0.8).toInt() // 动态降低质量
                val compressedBitmap = compressBitmap(bitmap, currentQuality)
                finalFile = saveBitmapToFile(context, compressedBitmap, currentQuality)
                bitmap.recycle()
            }

            originalFile.delete()
            finalFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun compressBitmap(bitmap: Bitmap, quality: Int): Bitmap {
        var width = bitmap.width
        var height = bitmap.height
        val ratio = width.toFloat() / height.toFloat()

        if (width > MAX_WIDTH || height > MAX_HEIGHT) {
            if (width > height) {
                width = MAX_WIDTH
                height = (width / ratio).toInt()
            } else {
                height = MAX_HEIGHT
                width = (height * ratio).toInt()
            }
        }

        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

    // 修复：接收动态质量参数
    private fun saveBitmapToFile(context: Context, bitmap: Bitmap, quality: Int): File {
        val file = File(context.cacheDir, "compressed_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out) // 使用动态质量
        }
        return file
    }
}

