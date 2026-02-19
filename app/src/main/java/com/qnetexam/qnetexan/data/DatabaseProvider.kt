package com.qnetexam.qnetexan.data

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.qnetexam.qnetexan.data.model.Question
import java.io.InputStreamReader

// Temporary data class for parsing JSON that doesn't have the 'subject' field
private data class JsonQuestion(
    val category: String,
    val question: String,
    val answer: List<String>
)

object DatabaseProvider {

    @Volatile
    private var INSTANCE: AppDatabase? = null

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE questions ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
        }
    }

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "qnet_database"
            )
            .addMigrations(MIGRATION_1_2)
            .fallbackToDestructiveMigration()
            .build()
            INSTANCE = instance
            instance
        }
    }

    suspend fun refreshDatabase(context: Context, database: AppDatabase) {
        database.questionDao().deleteAll()
        prepopulateDatabase(context, database)
    }

    suspend fun prepopulateDatabase(context: Context, database: AppDatabase) {
        // The new type is a Map where the key is the subject and value is the list of questions
        val qnaType = object : TypeToken<Map<String, List<JsonQuestion>>>() {}.type
        val gson = Gson()
        val inputStream = context.assets.open("qna.json")
        val reader = InputStreamReader(inputStream)
        val questionsBySubject: Map<String, List<JsonQuestion>> = gson.fromJson(reader, qnaType)

        // Flatten the map into a single list of Question entities
        val allQuestions = questionsBySubject.flatMap { (subject, jsonQuestions) ->
            jsonQuestions.map { jsonQuestion ->
                Question(
                    category = jsonQuestion.category,
                    question = jsonQuestion.question,
                    answer = jsonQuestion.answer.joinToString("\n"),
                    subject = subject // Assign subject from the map key
                )
            }
        }
        
        database.questionDao().insertAll(allQuestions)
    }
}
