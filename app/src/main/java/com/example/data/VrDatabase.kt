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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "vr_games")
data class VrGameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val displayName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val fileSizeBytes: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val sourceUri: String,
    val iconPath: String?,
    val detectedEngines: String, // Comma-separated (e.g., "OpenXR,Unity,Meta OVR")
    val detectedAbis: String,    // Comma-separated (e.g., "arm64-v8a")
    val vrFeatures: String,      // Comma-separated manifest features
    val dexCount: Int,
    val preferredMode: String,   // "dual_arms" or "locomotion"
    val importedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "emulator_settings")
data class EmulatorSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val defaultMode: String = "dual_arms",
    val joystickSensitivity: Float = 1.0f,
    val deadzone: Float = 0.08f,
    val armReachMeters: Float = 0.85f,
    val snapTurnDegrees: Int = 45,
    val controlOpacity: Float = 0.82f,
    val buttonScale: Float = 1.0f,
    val hapticsEnabled: Boolean = true,
    val gyroEnabled: Boolean = false,
    val udpEnabled: Boolean = false,
    val udpHost: String = "192.168.1.100",
    val udpPort: Int = 7878
)

@Dao
interface VrGameDao {
    @Query("SELECT * FROM vr_games ORDER BY importedAt DESC")
    fun observeAllGames(): Flow<List<VrGameEntity>>

    @Query("SELECT * FROM vr_games WHERE id = :id LIMIT 1")
    suspend fun getGameById(id: Long): VrGameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: VrGameEntity): Long

    @Query("UPDATE vr_games SET preferredMode = :mode WHERE id = :id")
    suspend fun updatePreferredMode(id: Long, mode: String)

    @Query("DELETE FROM vr_games WHERE id = :id")
    suspend fun deleteGameById(id: Long)
}

@Dao
interface EmulatorSettingsDao {
    @Query("SELECT * FROM emulator_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<EmulatorSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: EmulatorSettingsEntity)
}

@Database(
    entities = [VrGameEntity::class, EmulatorSettingsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FlatVrDatabase : RoomDatabase() {
    abstract fun vrGameDao(): VrGameDao
    abstract fun emulatorSettingsDao(): EmulatorSettingsDao

    companion object {
        @Volatile
        private var instance: FlatVrDatabase? = null

        fun getInstance(context: Context): FlatVrDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FlatVrDatabase::class.java,
                    "flatvr_database.db"
                ).build().also { instance = it }
            }
        }
    }
}
