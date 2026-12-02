package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionSrsDao {
    @Query("SELECT * FROM question_srs ORDER BY nextReviewAt ASC")
    fun observeAllQuestionSrs(): Flow<List<QuestionSrsEntity>>

    @Query("SELECT * FROM question_srs ORDER BY nextReviewAt ASC")
    suspend fun getAllQuestionSrsOnce(): List<QuestionSrsEntity>

    @Query("SELECT * FROM question_srs WHERE questionId = :questionId LIMIT 1")
    suspend fun getQuestionSrsById(questionId: Long): QuestionSrsEntity?

    @Query("SELECT COUNT(*) FROM question_srs WHERE nextReviewAt <= :nowMs")
    suspend fun getDueQuestionCount(nowMs: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestionSrs(entry: QuestionSrsEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestionSrsList(entries: List<QuestionSrsEntity>)

    @Query("DELETE FROM question_srs")
    suspend fun clearQuestionSrs()
}
