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
import androidx.room.Update
import com.example.data.model.AspectRatioPreset
import com.example.data.model.FilmLook
import com.example.data.model.FrameStyle
import com.example.data.model.PhotoShot
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "shots")
data class ShotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val location: String,
    val isVideo: Boolean,
    val videoDurationSeconds: Int,
    val sourceUri: String,
    val renderedPath: String?,
    val aspectRatioName: String,
    val filmLookId: String,
    val lookIntensity: Float,
    val frameStyleId: String,
    val exposure: Float,
    val contrast: Float,
    val warmth: Float,
    val saturation: Float,
    val highlights: Float,
    val fade: Float,
    val grain: Float,
    val vignette: Float,
    val showDateStamp: Boolean,
    val frameCaption: String,
    val rotationDegrees: Int,
    val flipHorizontal: Boolean,
    val focalLength: String,
    val aperture: String,
    val shutterSpeed: String,
    val iso: String,
    val scanSubject: String?,
    val scanLight: String?,
    val scanComposition: String?,
    val scanRationale: String?,
    val scanScore: Int?,
    val isFavorite: Boolean,
    val createdAtMillis: Long
)

fun ShotEntity.toModel(): PhotoShot = PhotoShot(
    id = id,
    title = title,
    location = location,
    isVideo = isVideo,
    videoDurationSeconds = videoDurationSeconds,
    sourceUri = sourceUri,
    renderedPath = renderedPath,
    aspectRatio = AspectRatioPreset.entries.firstOrNull { it.name == aspectRatioName }
        ?: AspectRatioPreset.RATIO_3_4,
    filmLook = FilmLook.fromId(filmLookId),
    lookIntensity = lookIntensity,
    frameStyle = FrameStyle.fromId(frameStyleId),
    exposure = exposure,
    contrast = contrast,
    warmth = warmth,
    saturation = saturation,
    highlights = highlights,
    fade = fade,
    grain = grain,
    vignette = vignette,
    showDateStamp = showDateStamp,
    frameCaption = frameCaption,
    rotationDegrees = rotationDegrees,
    flipHorizontal = flipHorizontal,
    focalLength = focalLength,
    aperture = aperture,
    shutterSpeed = shutterSpeed,
    iso = iso,
    scanSubject = scanSubject,
    scanLight = scanLight,
    scanComposition = scanComposition,
    scanRationale = scanRationale,
    scanScore = scanScore,
    isFavorite = isFavorite,
    createdAtMillis = createdAtMillis
)

fun PhotoShot.toEntity(): ShotEntity = ShotEntity(
    id = id,
    title = title,
    location = location,
    isVideo = isVideo,
    videoDurationSeconds = videoDurationSeconds,
    sourceUri = sourceUri,
    renderedPath = renderedPath,
    aspectRatioName = aspectRatio.name,
    filmLookId = filmLook.id,
    lookIntensity = lookIntensity,
    frameStyleId = frameStyle.id,
    exposure = exposure,
    contrast = contrast,
    warmth = warmth,
    saturation = saturation,
    highlights = highlights,
    fade = fade,
    grain = grain,
    vignette = vignette,
    showDateStamp = showDateStamp,
    frameCaption = frameCaption,
    rotationDegrees = rotationDegrees,
    flipHorizontal = flipHorizontal,
    focalLength = focalLength,
    aperture = aperture,
    shutterSpeed = shutterSpeed,
    iso = iso,
    scanSubject = scanSubject,
    scanLight = scanLight,
    scanComposition = scanComposition,
    scanRationale = scanRationale,
    scanScore = scanScore,
    isFavorite = isFavorite,
    createdAtMillis = createdAtMillis
)

@Dao
interface ShotDao {
    @Query("SELECT * FROM shots ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<ShotEntity>>

    @Query("SELECT COUNT(*) FROM shots")
    suspend fun count(): Int

    @Query("SELECT * FROM shots WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ShotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ShotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ShotEntity>)

    @Update
    suspend fun update(entity: ShotEntity)

    @Query("UPDATE shots SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("DELETE FROM shots WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(entities = [ShotEntity::class], version = 1, exportSchema = false)
abstract class CadreDatabase : RoomDatabase() {
    abstract fun shotDao(): ShotDao

    companion object {
        @Volatile
        private var instance: CadreDatabase? = null

        fun getInstance(context: Context): CadreDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CadreDatabase::class.java,
                    "cadre_darkroom.db"
                ).build().also { instance = it }
            }
        }
    }
}
