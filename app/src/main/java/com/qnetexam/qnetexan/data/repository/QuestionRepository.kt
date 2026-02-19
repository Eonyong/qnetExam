package com.qnetexam.qnetexan.data.repository

import com.qnetexam.qnetexan.data.dao.QuestionDao
import com.qnetexam.qnetexan.data.model.Question
import kotlinx.coroutines.flow.Flow

class QuestionRepository(private val questionDao: QuestionDao) {

    fun getSubjects(): Flow<List<String>> {
        return questionDao.getSubjects()
    }

    fun getAllQuestionsBySubject(subject: String): Flow<List<Question>> {
        return questionDao.getAllQuestionsBySubject(subject)
    }

    fun getQuestionsByCategoryAndSubject(subject: String, category: String): Flow<List<Question>> {
        return questionDao.getQuestionsByCategoryAndSubject(subject, category)
    }

    fun getCategoriesBySubject(subject: String): Flow<List<String>> {
        return questionDao.getCategoriesBySubject(subject)
    }
    
    fun getFavoritedQuestionsBySubject(subject: String): Flow<List<Question>> {
        return questionDao.getFavoritedQuestionsBySubject(subject)
    }

    suspend fun getRandomQuestions(subject: String, limit: Int): List<Question> {
        return questionDao.getRandomQuestions(subject, limit)
    }

    suspend fun updateFavoriteStatus(questionId: Int, isFavorite: Boolean): Int {
        return questionDao.updateFavoriteStatus(questionId, isFavorite)
    }
}
