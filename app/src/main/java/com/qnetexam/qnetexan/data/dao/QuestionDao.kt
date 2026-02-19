package com.qnetexam.qnetexan.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.qnetexam.qnetexan.data.model.Question
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<Question>): Unit

    @Query("SELECT * FROM questions WHERE subject = :subject")
    fun getAllQuestionsBySubject(subject: String): Flow<List<Question>>

    @Query("SELECT * FROM questions WHERE subject = :subject AND category = :category")
    fun getQuestionsByCategoryAndSubject(subject: String, category: String): Flow<List<Question>>

    @Query("SELECT DISTINCT category FROM questions WHERE subject = :subject")
    fun getCategoriesBySubject(subject: String): Flow<List<String>>

    @Query("SELECT DISTINCT subject FROM questions")
    fun getSubjects(): Flow<List<String>>

    @Query("UPDATE questions SET isFavorite = :isFavorite WHERE id = :questionId")
    suspend fun updateFavoriteStatus(questionId: Int, isFavorite: Boolean): Int

    @Query("SELECT * FROM questions WHERE subject = :subject AND isFavorite = 1")
    fun getFavoritedQuestionsBySubject(subject: String): Flow<List<Question>>

    @Query("SELECT * FROM questions WHERE subject = :subject ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomQuestions(subject: String, limit: Int): List<Question>

    @Query(
        "SELECT * FROM questions " +
            "WHERE (:subjectScope = '__all__' OR subject = :subjectScope) " +
            "AND (:categoryScope IS NULL OR category = :categoryScope) " +
            "ORDER BY RANDOM() LIMIT 1"
    )
    fun getRandomQuestionForNotification(subjectScope: String, categoryScope: String?): Question?

    @Query(
        "SELECT * FROM questions " +
            "WHERE isFavorite = 1 " +
            "AND (:subjectScope = '__all__' OR subject = :subjectScope) " +
            "AND (:categoryScope IS NULL OR category = :categoryScope) " +
            "ORDER BY RANDOM() LIMIT 1"
    )
    fun getRandomFavoriteQuestionForNotification(subjectScope: String, categoryScope: String?): Question?

    @Query("DELETE FROM questions")
    suspend fun deleteAll()
}
