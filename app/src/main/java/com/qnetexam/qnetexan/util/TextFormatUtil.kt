package com.qnetexam.qnetexan.util

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

object TextFormatUtil {

    fun isJson(text: String): Boolean {
        if (text.isEmpty()) return false
        return try {
            JSONObject(text)
            true
        } catch (e: JSONException) {
            try {
                JSONArray(text)
                true
            } catch (e: JSONException) {
                false
            }
        }
    }

    fun parseAnswerToList(answer: String): List<String> {
        return answer.split('\n')
            .map { it.trim() }
            .map { 
                if (it.startsWith("·")) it.removePrefix("·").trim() else it
            }
            .filter { it.isNotEmpty() }
    }

    fun formatJsonString(jsonString: String): String {
        return try {
            when {
                jsonString.startsWith("{") -> {
                    val jsonObject = JSONObject(jsonString)
                    jsonObject.toString(2) // Indent with 2 spaces
                }
                jsonString.startsWith("[") -> {
                    val jsonArray = JSONArray(jsonString)
                    jsonArray.toString(2) // Indent with 2 spaces
                }
                else -> jsonString // Not a recognized JSON format, return as is
            }
        } catch (e: JSONException) {
            // Handle parsing error, e.g., log it and return original string
            jsonString
        }
    }
}
