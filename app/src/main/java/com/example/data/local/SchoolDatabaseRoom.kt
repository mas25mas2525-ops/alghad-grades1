package com.example.data.local

import android.content.Context
import android.net.Uri
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

@Entity(tableName = "school_state")
data class SchoolStateEntity(
    @PrimaryKey val id: String = "main",
    val jsonPayload: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface SchoolDao {
    @Query("SELECT * FROM school_state WHERE id = 'main' LIMIT 1")
    fun observeState(): Flow<SchoolStateEntity?>

    @Query("SELECT * FROM school_state WHERE id = 'main' LIMIT 1")
    suspend fun getStateOnce(): SchoolStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveState(state: SchoolStateEntity)
}

@Database(entities = [SchoolStateEntity::class], version = 1, exportSchema = false)
abstract class AlghadRoomDatabase : RoomDatabase() {
    abstract fun schoolDao(): SchoolDao

    companion object {
        @Volatile
        private var INSTANCE: AlghadRoomDatabase? = null

        fun getInstance(context: Context): AlghadRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AlghadRoomDatabase::class.java,
                    "alghad_school_db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

/**
 * Stores heavy teacher documents (PDFs and camera images) directly inside app-private filesDir/docs/
 * so Room stays tiny and fast (Android equivalent of AlghadDocsBlobsDB IndexedDB storage).
 */
class DocBlobStorage(private val context: Context) {
    private val docsDir: File
        get() = File(context.filesDir, "docs").apply { if (!exists()) mkdirs() }

    suspend fun saveFromUri(docId: String, uri: Uri, extension: String): String =
        withContext(Dispatchers.IO) {
            val safeExt = extension.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "bin" }
            val dest = File(docsDir, "${docId}.$safeExt")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            dest.absolutePath
        }

    suspend fun deleteFile(localPath: String) = withContext(Dispatchers.IO) {
        if (localPath.isNotBlank()) {
            runCatching {
                val f = File(localPath)
                if (f.exists()) f.delete()
            }
        }
    }
}
