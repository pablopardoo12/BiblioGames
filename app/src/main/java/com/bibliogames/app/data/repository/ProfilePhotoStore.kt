package com.bibliogames.app.data.repository

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject

class ProfilePhotoStore @Inject constructor(@param:ApplicationContext private val context: Context) {
    private fun directory(uid: String) = File(context.noBackupFilesDir, "avatars/$uid")
    fun current(uid: String): File? = directory(uid).listFiles().orEmpty()
        .filter { it.extension == "photo" }.maxByOrNull { it.lastModified() }

    private fun capture(uid: String) = File(context.cacheDir, "profile-camera/$uid.jpg")

    fun prepareCamera(uid: String): Uri {
        val file = capture(uid)
        file.parentFile?.mkdirs()
        file.outputStream().close()
        return FileProvider.getUriForFile(context, "${context.packageName}.profilephotos", file)
    }

    fun discardCapture(uid: String) { capture(uid).delete() }

    fun importPhoto(uid: String, galleryUri: Uri?): File {
        val folder = directory(uid).apply { mkdirs() }
        val temp = File.createTempFile("avatar-", ".tmp", folder)
        try {
            val stream: InputStream = if (galleryUri == null) capture(uid).inputStream()
                else context.contentResolver.openInputStream(galleryUri) ?: throw IOException()
            stream.use { input ->
                temp.outputStream().use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var total = 0L
                    var count = input.read(buffer)
                    while (count != -1) {
                        total += count
                        if (total > 32L * 1024 * 1024) throw IOException("Imagen demasiado grande")
                        output.write(buffer, 0, count)
                        count = input.read(buffer)
                    }
                }
            }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(temp.path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Imagen ilegible")
            val preview = BitmapFactory.Options().apply {
                inSampleSize = Integer.highestOneBit((maxOf(bounds.outWidth, bounds.outHeight) / 256).coerceAtLeast(1))
            }
            val bitmap = BitmapFactory.decodeFile(temp.path, preview) ?: throw IOException("Imagen ilegible")
            bitmap.recycle()
            // Publicar la copia completa antes de retirar la anterior conserva el avatar si falla la lectura.
            val previous = current(uid)
            val photo = File(folder, temp.nameWithoutExtension + ".photo")
            if (!temp.renameTo(photo)) throw IOException()
            previous?.delete()
            return photo
        } finally {
            temp.delete()
            if (galleryUri == null) discardCapture(uid)
        }
    }

    fun remove(uid: String) {
        directory(uid).listFiles().orEmpty().filter { it.extension == "photo" }.forEach {
            if (!it.delete()) throw IOException()
        }
    }
}
