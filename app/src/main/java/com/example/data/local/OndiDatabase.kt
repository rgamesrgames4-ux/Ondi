package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.UUID

@Database(
    entities = [ChatSessionEntity::class, ChatMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class OndiDatabase : RoomDatabase() {
    abstract fun ondiDao(): OndiDao

    companion object {
        @Volatile
        private var INSTANCE: OndiDatabase? = null

        fun getInstance(context: Context): OndiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    OndiDatabase::class.java,
                    "ondi_database.db"
                )
                    .addCallback(SeedCallback(context.applicationContext))
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class SeedCallback(private val appContext: Context) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    val dao = getInstance(appContext).ondiDao()
                    if (dao.countSessions() == 0) {
                        val now = System.currentTimeMillis()

                        val s1Id = "seed_reading_time"
                        dao.upsertSession(
                            ChatSessionEntity(
                                id = s1Id,
                                title = "How my reading time changed",
                                accent = ChatAccent.PEACH.name,
                                previewText = "Here's a quick breakdown of your weekly reading rhythm.",
                                createdAt = now - 3_600_000L,
                                updatedAt = now - 1_800_000L
                            )
                        )
                        dao.upsertMessage(
                            ChatMessageEntity(
                                id = UUID.randomUUID().toString(),
                                sessionId = s1Id,
                                role = "user",
                                text = "Help me reflect on how my reading time changed over the past few weeks.",
                                timestamp = now - 3_500_000L
                            )
                        )
                        dao.upsertMessage(
                            ChatMessageEntity(
                                id = UUID.randomUUID().toString(),
                                sessionId = s1Id,
                                role = "model",
                                text = "Shifting your reading habit usually comes down to rhythm rather than willpower. Try comparing:\n\n• **Morning vs. evening energy** — short 15-minute chapters often stick better before bed.\n• **Friction** — keeping one book or article within arm's reach beats scrolling.\n• **Consistency** — three quiet evenings a week quickly outperform one rushed weekend session.\n\nShare your approximate minutes per day and we can spot the pattern together.",
                                timestamp = now - 1_800_000L
                            )
                        )

                        val s2Id = "seed_rainy_sunday"
                        dao.upsertSession(
                            ChatSessionEntity(
                                id = s2Id,
                                title = "Ideas for a rainy Sunday",
                                accent = ChatAccent.MINT.name,
                                previewText = "A few calm, screen-light ideas for a slow Sunday.",
                                createdAt = now - 86_400_000L,
                                updatedAt = now - 82_800_000L
                            )
                        )
                        dao.upsertMessage(
                            ChatMessageEntity(
                                id = UUID.randomUUID().toString(),
                                sessionId = s2Id,
                                role = "user",
                                text = "Give me a few relaxing ideas for a rainy Sunday afternoon.",
                                timestamp = now - 86_300_000L
                            )
                        )
                        dao.upsertMessage(
                            ChatMessageEntity(
                                id = UUID.randomUUID().toString(),
                                sessionId = s2Id,
                                role = "model",
                                text = "A slow rainy Sunday is perfect for resetting without pressure:\n\n• **Brew something warm** and sketch a small UI concept on paper with no rush.\n• **Tidy one shelf or desk corner** — tiny wins make the whole week feel lighter.\n• **Cook one comforting meal** while listening to a calm playlist.\n\nWant to turn one of these into a simple afternoon schedule?",
                                timestamp = now - 82_800_000L
                            )
                        )
                    }
                }
            }
        }
    }
}
