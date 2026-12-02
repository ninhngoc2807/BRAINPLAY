package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        StudentProfileEntity::class,
        UserProgressEntity::class,
        QuestionEntity::class,
        QuestionSrsEntity::class,
        MistakeEntryEntity::class,
        FlashcardEntity::class,
        StudyTaskEntity::class,
        QuestProgressEntity::class,
        BadgeEntity::class,
        ActivityLogEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class BrainPlayDatabase : RoomDatabase() {
    abstract fun brainPlayDao(): BrainPlayDao
    abstract fun userProgressDao(): UserProgressDao
    abstract fun questionSrsDao(): QuestionSrsDao

    companion object {
        @Volatile
        private var INSTANCE: BrainPlayDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE student_profile ADD COLUMN streakShields INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN petAccessoryMask INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN petEquippedAccessory INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN bestMatchPairs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN bestWordBuilder INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN bossWins INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE flashcards ADD COLUMN isCustom INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_progress` (
                        `id` INTEGER NOT NULL,
                        `xp` INTEGER NOT NULL,
                        `coins` INTEGER NOT NULL,
                        `diamonds` INTEGER NOT NULL,
                        `knowledgeBadges` INTEGER NOT NULL,
                        `level` INTEGER NOT NULL,
                        `streakDays` INTEGER NOT NULL,
                        `totalQuestionsAnswered` INTEGER NOT NULL,
                        `totalCorrectAnswers` INTEGER NOT NULL,
                        `totalFlashcardsReviewed` INTEGER NOT NULL,
                        `totalStudyMinutes` INTEGER NOT NULL,
                        `bestCombo` INTEGER NOT NULL,
                        `leagueTier` TEXT NOT NULL,
                        `activeTitleVi` TEXT NOT NULL,
                        `activeTitleEn` TEXT NOT NULL,
                        `petMoodState` TEXT NOT NULL,
                        `petRoomTheme` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `question_srs` (
                        `questionId` INTEGER NOT NULL,
                        `repetitions` INTEGER NOT NULL,
                        `intervalDays` INTEGER NOT NULL,
                        `easeFactor` REAL NOT NULL,
                        `lapseCount` INTEGER NOT NULL,
                        `correctCount` INTEGER NOT NULL,
                        `lastQuality` INTEGER NOT NULL,
                        `lastAnsweredCorrect` INTEGER NOT NULL,
                        `lastReviewedAt` INTEGER NOT NULL,
                        `nextReviewAt` INTEGER NOT NULL,
                        PRIMARY KEY(`questionId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): BrainPlayDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BrainPlayDatabase::class.java,
                    "brainplay_offline.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
