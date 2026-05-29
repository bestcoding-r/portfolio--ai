package com.example.data.rag

object ResponseGenerator {

    fun formatResponse(prefix: String = "According to your portfolio", rawAnswer: String): String {
        val trimmed = rawAnswer.trim()
        return if (trimmed.startsWith(prefix, ignoreCase = true)) {
            trimmed
        } else {
            "$prefix, $trimmed"
        }
    }
}
