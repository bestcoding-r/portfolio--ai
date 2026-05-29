package com.example.data.rag

import java.util.Locale

object KeywordMatcher {
    
    fun matchKeywords(query: String, targetText: String): Double {
        val queryWords = query.lowercase(Locale.getDefault())
            .split(Regex("\\W+"))
            .filter { it.length > 2 }
        if (queryWords.isEmpty()) return 0.0

        val targetLower = targetText.lowercase(Locale.getDefault())
        var matchCount = 0
        for (word in queryWords) {
            if (targetLower.contains(word)) {
                matchCount++
            }
        }
        return matchCount.toDouble() / queryWords.size.toDouble()
    }
}
