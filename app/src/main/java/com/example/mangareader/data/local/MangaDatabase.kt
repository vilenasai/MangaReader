package com.example.mangareader.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FavoriteMangaEntity::class,
        MangaEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MangaDatabase : RoomDatabase() {

    abstract fun favoriteMangaDao(): FavoriteMangaDao

    abstract fun mangaDao(): MangaDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS manga_cache (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        coverUrl TEXT,
                        author TEXT NOT NULL,
                        genres TEXT NOT NULL,
                        status TEXT NOT NULL,
                        year INTEGER
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
