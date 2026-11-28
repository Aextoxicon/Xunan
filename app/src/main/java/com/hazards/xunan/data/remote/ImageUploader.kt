package com.hazards.xunan.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.hazards.xunan.data.model.PresignRequest
import com.hazards.xunan.data.repository.XunanRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.IOException

class ImageUploader(
    context: Context,
    private val repository: XunanRepository,
) {
    private val resolver = context.contentResolver
    private val client = OkHttpClient()

    suspend fun upload(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        val sourceMime = resolver.getType(uri)
        if (sourceMime !in setOf("image/jpeg", "image/png", "image/webp")) {
            return@withContext Result.failure(IllegalArgumentException("仅支持 JPG、PNG、WebP 图片"))
        }
        val source = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return@withContext Result.failure(IOException("无法读取图片"))
        if (source.size > 10 * 1024 * 1024) {
            return@withContext Result.failure(IllegalArgumentException("图片不能超过 10MB"))
        }
        val bytes = runCatching { compress(source) }.getOrElse {
            return@withContext Result.failure(IllegalArgumentException("图片解析失败"))
        }
        val presign = repository.presign(PresignRequest("image.webp", "image/webp", bytes.size.toLong())).getOrElse {
            return@withContext Result.failure(it)
        }
        val request = Request.Builder()
            .url(presign.uploadUrl)
            .put(bytes.toRequestBody("image/webp".toMediaType()))
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                return@withContext Result.failure(IOException("图片上传失败：${response.code}"))
            }
        }
        Result.success(presign.objectKey)
    }

    private fun compress(source: ByteArray): ByteArray {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(source, 0, source.size, bounds)
        var sample = 1
        while (bounds.outWidth / sample > 2400 || bounds.outHeight / sample > 2400) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        var bitmap = BitmapFactory.decodeByteArray(source, 0, source.size, options)
            ?: throw IOException("图片解析失败")
        bitmap = resize(bitmap, 1600)
        var quality = 80
        var bytes = encode(bitmap, quality)
        while (bytes.size > MAX_BYTES && quality > 20) {
            quality -= 10
            bytes = encode(bitmap, quality)
        }
        while (bytes.size > MAX_BYTES && maxOf(bitmap.width, bitmap.height) > 320) {
            bitmap = resize(bitmap, (maxOf(bitmap.width, bitmap.height) * 0.8).toInt())
            quality = 80
            bytes = encode(bitmap, quality)
            while (bytes.size > MAX_BYTES && quality > 20) {
                quality -= 10
                bytes = encode(bitmap, quality)
            }
        }
        bitmap.recycle()
        return bytes
    }

    private fun resize(bitmap: Bitmap, maxSide: Int): Bitmap {
        val scale = minOf(1f, maxSide.toFloat() / maxOf(bitmap.width, bitmap.height))
        if (scale == 1f) return bitmap
        val resized = Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).toInt().coerceAtLeast(1),
            (bitmap.height * scale).toInt().coerceAtLeast(1),
            true,
        )
        bitmap.recycle()
        return resized
    }

    private fun encode(bitmap: Bitmap, quality: Int): ByteArray =
        ByteArrayOutputStream().use { output ->
            if (!bitmap.compress(Bitmap.CompressFormat.WEBP, quality, output)) throw IOException("图片压缩失败")
            output.toByteArray()
        }

    private companion object {
        const val MAX_BYTES = 500 * 1024
    }
}
