package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject

data class CustomQuestionSpec(
    val id: String,
    val prompt: String,
    val options: List<String> = emptyList(),
    val correctAnswer: String = "",
    val explanation: String = "",
    val isOpenEnded: Boolean = false
)

data class PaperQuestionGrade(
    val questionIndex: Int,
    val status: String, // "CORRECTA", "PARCIAL", "PRACTICAR"
    val comment: String = ""
)

object CustomActivityJsonCodec {

    fun encodeQuestions(list: List<CustomQuestionSpec>): String {
        val arr = JSONArray()
        list.forEach { q ->
            arr.put(JSONObject().apply {
                put("id", q.id)
                put("prompt", q.prompt)
                put("options", JSONArray(q.options))
                put("correctAnswer", q.correctAnswer)
                put("explanation", q.explanation)
                put("isOpenEnded", q.isOpenEnded)
            })
        }
        return arr.toString()
    }

    fun decodeQuestions(json: String): List<CustomQuestionSpec> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                val optsArr = obj.optJSONArray("options") ?: JSONArray()
                val opts = (0 until optsArr.length()).map { j -> optsArr.getString(j) }
                CustomQuestionSpec(
                    id = obj.optString("id", "q_$i"),
                    prompt = obj.optString("prompt", ""),
                    options = opts,
                    correctAnswer = obj.optString("correctAnswer", ""),
                    explanation = obj.optString("explanation", ""),
                    isOpenEnded = obj.optBoolean("isOpenEnded", false)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeStringMap(map: Map<String, String>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    fun decodeStringMap(json: String): Map<String, String> {
        if (json.isBlank() || json == "[]") return emptyMap()
        return runCatching {
            val obj = JSONObject(json)
            val result = mutableMapOf<String, String>()
            obj.keys().forEach { key -> result[key] = obj.optString(key, "") }
            result
        }.getOrDefault(emptyMap())
    }

    fun encodePaperGrades(grades: List<PaperQuestionGrade>): String {
        val arr = JSONArray()
        grades.forEach { g ->
            arr.put(JSONObject().apply {
                put("questionIndex", g.questionIndex)
                put("status", g.status)
                put("comment", g.comment)
            })
        }
        return arr.toString()
    }

    fun decodePaperGrades(json: String): List<PaperQuestionGrade> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                PaperQuestionGrade(
                    questionIndex = obj.optInt("questionIndex", i),
                    status = obj.optString("status", "CORRECTA"),
                    comment = obj.optString("comment", "")
                )
            }
        }.getOrDefault(emptyList())
    }
}
