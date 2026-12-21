package com.example.data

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
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "version_profiles")
data class VersionProfileEntity(
    @PrimaryKey val versionId: String,
    val displayName: String,
    val loaderLabel: String,
    val renderer: String,
    val javaVersion: String,
    val allocatedRamMb: Int,
    val resolutionScale: Int,
    val performanceMode: String,
    val jvmFlags: String,
    val isActive: Boolean = false,
)

@Entity(tableName = "crash_reports")
data class CrashReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val versionId: String,
    val exitCode: Int,
    val category: String,
    val severity: String,
    val title: String,
    val matchedExcerpt: String,
    val fixLabel: String,
    val fixApplied: Boolean = false,
)

@Entity(tableName = "mod_entries")
data class ModEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val fileName: String,
    val category: String, // Mod, Shader, Resource Pack
    val versionTag: String,
    val isEnabled: Boolean,
)

@Entity(tableName = "cursor_entries")
data class CursorEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val displayName: String,
    val filePath: String, // empty string for built-in vector cursors
    val sizeDp: Float = 28f,
    val opacity: Float = 1.0f,
    val animationStyle: String = "Static",
    val isActive: Boolean = false,
)

@Entity(tableName = "skin_entries")
data class SkinEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val localUri: String, // empty string for built-in drawable
    val accentHex: Long,
    val animatedCape: Boolean = true,
    val isActive: Boolean = false,
)

@Dao
interface JavaCraftDao {
    @Query("SELECT * FROM version_profiles ORDER BY versionId DESC")
    fun observeProfiles(): Flow<List<VersionProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<VersionProfileEntity>)

    @Update
    suspend fun updateProfile(profile: VersionProfileEntity)

    @Query("UPDATE version_profiles SET isActive = (versionId = :versionId)")
    suspend fun setActiveProfile(versionId: String)

    @Query("SELECT COUNT(*) FROM version_profiles")
    suspend fun countProfiles(): Int

    @Query("SELECT * FROM crash_reports ORDER BY timestamp DESC LIMIT 25")
    fun observeCrashReports(): Flow<List<CrashReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrashReport(report: CrashReportEntity): Long

    @Query("UPDATE crash_reports SET fixApplied = 1 WHERE id = :id")
    suspend fun markCrashFixApplied(id: Int)

    @Query("DELETE FROM crash_reports")
    suspend fun clearCrashHistory()

    @Query("SELECT * FROM mod_entries ORDER BY category ASC, name ASC")
    fun observeMods(): Flow<List<ModEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMods(mods: List<ModEntryEntity>)

    @Query("UPDATE mod_entries SET isEnabled = :enabled WHERE id = :id")
    suspend fun setModEnabled(id: Int, enabled: Boolean)

    @Query("SELECT COUNT(*) FROM mod_entries")
    suspend fun countMods(): Int

    @Query("SELECT * FROM cursor_entries ORDER BY id ASC")
    fun observeCursors(): Flow<List<CursorEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCursor(cursor: CursorEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCursors(cursors: List<CursorEntryEntity>)

    @Query("UPDATE cursor_entries SET isActive = (id = :id)")
    suspend fun setActiveCursor(id: Int)

    @Query("UPDATE cursor_entries SET sizeDp = :sizeDp, opacity = :opacity, animationStyle = :animation WHERE id = :id")
    suspend fun updateCursorTuning(id: Int, sizeDp: Float, opacity: Float, animation: String)

    @Query("SELECT COUNT(*) FROM cursor_entries")
    suspend fun countCursors(): Int

    @Query("SELECT * FROM skin_entries ORDER BY id ASC")
    fun observeSkins(): Flow<List<SkinEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkin(skin: SkinEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkins(skins: List<SkinEntryEntity>)

    @Query("UPDATE skin_entries SET isActive = (id = :id)")
    suspend fun setActiveSkin(id: Int)

    @Query("UPDATE skin_entries SET animatedCape = :animated WHERE id = :id")
    suspend fun setSkinAnimatedCape(id: Int, animated: Boolean)

    @Query("SELECT COUNT(*) FROM skin_entries")
    suspend fun countSkins(): Int
}

@Database(
    entities = [
        VersionProfileEntity::class,
        CrashReportEntity::class,
        ModEntryEntity::class,
        CursorEntryEntity::class,
        SkinEntryEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class JavaCraftDatabase : RoomDatabase() {
    abstract fun dao(): JavaCraftDao

    companion object {
        @Volatile
        private var INSTANCE: JavaCraftDatabase? = null

        fun getInstance(context: Context): JavaCraftDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    JavaCraftDatabase::class.java,
                    "javacraft_local.db",
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
