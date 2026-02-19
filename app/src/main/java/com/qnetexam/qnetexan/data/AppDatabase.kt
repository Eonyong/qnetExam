package com.qnetexam.qnetexan.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.qnetexam.qnetexan.data.dao.QuestionDao
import com.qnetexam.qnetexan.data.model.Question

@Database(entities = [Question::class], version = 3, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
}
