package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_surahs")
data class CachedSurahEntity(
    @PrimaryKey val surahNumber: Int,
    val versesJson: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String, // e.g., "surah_1", "hadith_5", "story_yusuf", "hisn_12"
    val category: String, // "quran", "hadith", "story", "hisn"
    val titleAr: String,
    val subtitleAr: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloaded_audio")
data class DownloadedAudioEntity(
    @PrimaryKey val trackId: String,
    val titleAr: String,
    val reciterAr: String,
    val category: String,
    val localFilePath: String,
    val fileSizeBytes: Long,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Dao
interface IslamicAppDao {
    // Cached Quran Surahs
    @Query("SELECT * FROM cached_surahs WHERE surahNumber = :surahNumber LIMIT 1")
    suspend fun getCachedSurah(surahNumber: Int): CachedSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCachedSurah(entity: CachedSurahEntity)

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: String)

    // Offline Downloaded Audio
    @Query("SELECT * FROM downloaded_audio ORDER BY downloadedAt DESC")
    fun observeDownloadedAudio(): Flow<List<DownloadedAudioEntity>>

    @Query("SELECT * FROM downloaded_audio WHERE trackId = :trackId LIMIT 1")
    suspend fun getDownloadedAudio(trackId: String): DownloadedAudioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDownloadedAudio(entity: DownloadedAudioEntity)

    @Query("DELETE FROM downloaded_audio WHERE trackId = :trackId")
    suspend fun deleteDownloadedAudio(trackId: String)
}

@Database(
    entities = [CachedSurahEntity::class, BookmarkEntity::class, DownloadedAudioEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun islamicDao(): IslamicAppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "noor_al_iman.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
