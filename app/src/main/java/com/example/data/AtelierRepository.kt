package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class AtelierRepository(
    private val dao: AtelierDao,
    private val appContext: Context
) {
    val styleDna: Flow<StyleDnaEntity> = dao.observeStyleDna().map { it ?: StyleDnaEntity() }
    val inspirations: Flow<List<InspirationRefEntity>> = dao.observeInspirations()
    val wardrobe: Flow<List<WardrobeItemEntity>> = dao.observeWardrobe()
    val lookbook: Flow<List<LookbookEntryEntity>> = dao.observeLookbook()

    suspend fun saveStyleDna(dna: StyleDnaEntity) {
        dao.upsertStyleDna(
            dna.copy(
                id = 1,
                isSaved = true,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun addInspirationFromUris(uris: List<Uri>, note: String): Int =
        withContext(Dispatchers.IO) {
            val dir = File(appContext.filesDir, "inspiration").apply { mkdirs() }
            var added = 0
            for (uri in uris) {
                val displayName = resolveDisplayName(uri) ?: "Reference ${added + 1}"
                val savedFile = copyAndCompressImage(uri, dir) ?: continue
                dao.insertInspiration(
                    InspirationRefEntity(
                        filePath = savedFile.absolutePath,
                        displayName = displayName,
                        note = note.trim()
                    )
                )
                added++
            }
            added
        }

    suspend fun removeInspiration(ref: InspirationRefEntity) {
        withContext(Dispatchers.IO) {
            runCatching { File(ref.filePath).takeIf { it.exists() }?.delete() }
            dao.deleteInspiration(ref)
        }
    }

    suspend fun addWardrobeItem(name: String, category: String, colorName: String, notes: String) {
        dao.insertWardrobeItem(
            WardrobeItemEntity(
                name = name.trim(),
                category = category,
                colorName = colorName.trim(),
                notes = notes.trim()
            )
        )
    }

    suspend fun removeWardrobeItem(item: WardrobeItemEntity) {
        dao.deleteWardrobeItem(item)
    }

    suspend fun addLookbookEntry(title: String, occasion: String, description: String, whyItWorks: String) {
        dao.insertLookbookEntry(
            LookbookEntryEntity(
                title = title.trim(),
                occasion = occasion,
                description = description.trim(),
                whyItWorks = whyItWorks.trim()
            )
        )
    }

    suspend fun removeLookbookEntry(entry: LookbookEntryEntity) {
        dao.deleteLookbookEntry(entry)
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx)?.substringBeforeLast(".") else null
                    } else {
                        null
                    }
                }
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    private fun copyAndCompressImage(uri: Uri, targetDir: File): File? {
        return runCatching {
            val resolver = appContext.contentResolver
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, boundsOpts) }

            val maxDimension = 1440
            var sampleSize = 1
            while (boundsOpts.outWidth / sampleSize > maxDimension || boundsOpts.outHeight / sampleSize > maxDimension) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return null

            val outFile = File(targetDir, "ref_${UUID.randomUUID()}.jpg")
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 86, stream)
            }
            bitmap.recycle()
            outFile
        }.getOrNull()
    }
}
