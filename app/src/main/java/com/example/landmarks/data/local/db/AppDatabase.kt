package com.example.landmarks.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.landmarks.data.local.db.dao.HistoryAlternativesDao
import com.example.landmarks.data.local.db.dao.HistoryDao
import com.example.landmarks.data.local.db.entity.HistoryAlternativeEntity
import com.example.landmarks.data.local.db.entity.HistoryEntity

@Database(
    entities = [
        HistoryEntity::class,
        HistoryAlternativeEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun historyAlternativesDao(): HistoryAlternativesDao

    companion object {
        val CALLBACK = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS limit_history_size
                    AFTER INSERT ON history
                    BEGIN
                        DELETE FROM history 
                        WHERE id NOT IN (
                            SELECT id FROM history ORDER BY timestamp DESC LIMIT 200
                        );
                    END;
                    """.trimIndent()
                )
            }
        }
    }
}
