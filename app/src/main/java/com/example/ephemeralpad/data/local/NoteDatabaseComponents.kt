package com.example.ephemeralpad.data.local

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import com.example.ephemeralpad.domain.model.Note
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val createdAt: Long,
    @ColumnInfo(index = true) val expiresAt: Long
) {
    fun toDomain() = Note(id = id, content = content, createdAt = createdAt, expiresAt = expiresAt)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE expiresAt > :now ORDER BY createdAt DESC")
    fun observeActive(now: Long): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE expiresAt > :now ORDER BY createdAt DESC")
    suspend fun getActiveSnapshot(now: Long): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM notes WHERE expiresAt <= :now")
    suspend fun deleteExpired(now: Long): Int
}

@Database(entities = [NoteEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}
