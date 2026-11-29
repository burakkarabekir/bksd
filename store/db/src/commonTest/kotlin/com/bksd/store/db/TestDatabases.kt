package com.bksd.store.db

import androidx.room3.ConstructedBy
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor

@Entity(tableName = "notes")
internal data class Note(
    @PrimaryKey val id: Long,
    val text: String,
)

@Dao
internal interface NoteDao {
    @Insert
    suspend fun insert(note: Note)

    @Query("SELECT * FROM notes ORDER BY id")
    suspend fun all(): List<Note>
}

@Database(entities = [Note::class], version = 1, exportSchema = false)
@ConstructedBy(NotesV1Constructor::class)
internal abstract class NotesV1 : RoomDatabase() {
    abstract fun notes(): NoteDao
}

@Database(entities = [Note::class], version = 2, exportSchema = false)
@ConstructedBy(NotesV2Constructor::class)
internal abstract class NotesV2 : RoomDatabase() {
    abstract fun notes(): NoteDao
}

@Suppress("KotlinNoActualForExpect")
internal expect object NotesV1Constructor : RoomDatabaseConstructor<NotesV1> {
    override fun initialize(): NotesV1
}

@Suppress("KotlinNoActualForExpect")
internal expect object NotesV2Constructor : RoomDatabaseConstructor<NotesV2> {
    override fun initialize(): NotesV2
}

internal expect fun testDatabasePath(): String
