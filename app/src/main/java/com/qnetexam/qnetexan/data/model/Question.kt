package com.qnetexam.qnetexan.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val category: String,
    val question: String,
    val answer: String,
    val subject: String = "전기기사",
    val isFavorite: Boolean = false
)
