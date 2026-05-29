package com.example.data.rag

import com.example.data.local.database.entities.*
import java.util.Locale

data class RAGContextItem(
    val type: String, // "Profile", "Project", "Skill", "Experience", "Education"
    val content: String,
    val score: Float
)

object SimpleRAGEngine {

    /**
     * Entry point to retrieve best response given user query and current database snapshot.
     */
    fun generateOfflineResponse(
        query: String,
        profile: ProfileEntity?,
        projects: List<ProjectEntity>,
        skills: List<SkillEntity>,
        experiences: List<ExperienceEntity>,
        educations: List<EducationEntity>
    ): String {
        val cleanQuery = query.lowercase(Locale.getDefault()).trim()
        if (cleanQuery.isEmpty()) {
            return "According to your portfolio, you can ask me anything about your skills, projects, work experience, or education background."
        }

        // --- Intent Recognition (Pre-loaded common patterns or structural matches) ---

        // 1. Skill summary intent
        if (isQueryAboutAllSkills(cleanQuery)) {
            if (skills.isEmpty()) {
                return "According to your portfolio, you haven't added any skills yet. Go to the 'Skills' tab or tap the Floating Action Button in home to add your skills!"
            }
            val skillsList = skills.joinToString("\n") { "• ${it.name} (Proficiency: ${it.proficiency}%)" }
            return "According to your portfolio, you possess the following key skills:\n\n$skillsList"
        }

        // 2. Experience summary intent
        if (isQueryAboutExperienceSummary(cleanQuery)) {
            if (experiences.isEmpty()) {
                return "According to your portfolio, there are currently no work experiences recorded. You can add them to build.gradle.kts or through our Add sheet!"
            }
            val expList = experiences.joinToString("\n\n") { exp ->
                "• **${exp.role}** at **${exp.company}** (${exp.duration})\n  ${exp.description}"
            }
            return "According to your portfolio, here is a summary of your professional work experience:\n\n$expList"
        }

        // 3. Education background intent
        if (isQueryAboutEducation(cleanQuery)) {
            if (educations.isEmpty()) {
                return "According to your portfolio, your academic history is empty. Tap the Float button to add your school, college, or university degree."
            }
            val eduList = educations.joinToString("\n\n") { edu ->
                "• **${edu.degree}** from **${edu.institute}** (Year/Duration: ${edu.year})"
            }
            return "According to your portfolio, your educational background includes:\n\n$eduList"
        }

        // 4. Best project intent
        if (isQueryAboutBestProject(cleanQuery)) {
            if (projects.isEmpty()) {
                return "According to your portfolio, you haven't published any projects yet. Start adding projects using the '+' button to display your work."
            }
            // Project with the most extensive tech stack or longest description
            val bestProject = projects.maxByOrNull { proj ->
                val techCount = proj.techStack.split(",").size
                val descLength = proj.description.length
                techCount * 5 + descLength
            }
            return if (bestProject != null) {
                "According to your portfolio, your most prominent project is **${bestProject.title}**.\n\nDescription: ${bestProject.description}\n\nTechnologies: ${bestProject.techStack}\nGitHub: ${bestProject.githubLink}"
            } else {
                "According to your portfolio, your projects are still being indexed."
            }
        }

        // 5. Specific project inquiry
        val matchedProject = findSpecificProject(cleanQuery, projects)
        if (matchedProject != null) {
            return "According to your portfolio, **${matchedProject.title}** is a project built with **${matchedProject.techStack}**.\n\n" +
                   "Description: ${matchedProject.description}\n\nLink: ${matchedProject.githubLink}"
        }

        // --- Standard Local RAG (TF-IDF keyword overlap + text similarity) ---
        val matches = retrieveTopMatches(cleanQuery, profile, projects, skills, experiences, educations)
        if (matches.isEmpty() || matches.first().score < 0.05f) {
            // Friendly fallback suggestions
            return "According to your portfolio, I couldn't find a direct match for \"$query\" in your record. " +
                   "Try asking \"What skills do I have?\", \"Tell me about Portfolio+ AI\", \"My experience summary\", or \"Education background\"!"
        }

        // Compile context and generate response
        val responseBuilder = StringBuilder()
        responseBuilder.append("According to your portfolio, I found some relevant information in your profile:\n\n")
        
        matches.take(3).forEachIndexed { index, item ->
            responseBuilder.append("[Match ${index + 1}] (${item.type}):\n")
            responseBuilder.append(item.content)
            responseBuilder.append("\n\n")
        }

        // Simple synthesis
        val firstMatch = matches.first()
        responseBuilder.append("Based on your search, the most relevant section is your **${firstMatch.type}**.")

        return responseBuilder.toString()
    }

    // --- Helpers / Pattern Matchers ---

    private fun isQueryAboutAllSkills(cleanQuery: String): Boolean {
        return cleanQuery.contains("skills") || cleanQuery.contains("skillset") ||
                cleanQuery.contains("what can i do") || cleanQuery.contains("proficiency") ||
                cleanQuery.contains("what technologies") || (cleanQuery.contains("what") && cleanQuery.contains("know"))
    }

    private fun isQueryAboutExperienceSummary(cleanQuery: String): Boolean {
        return cleanQuery.contains("experience") || cleanQuery.contains("work history") ||
                cleanQuery.contains("where did i work") || cleanQuery.contains("employment") ||
                cleanQuery.contains("job summary") || cleanQuery.contains("career details")
    }

    private fun isQueryAboutEducation(cleanQuery: String): Boolean {
        return cleanQuery.contains("education") || cleanQuery.contains("college") ||
                cleanQuery.contains("university") || cleanQuery.contains("school") ||
                cleanQuery.contains("degree") || cleanQuery.contains("study") ||
                cleanQuery.contains("academic")
    }

    private fun isQueryAboutBestProject(cleanQuery: String): Boolean {
        return cleanQuery.contains("best project") || cleanQuery.contains("top project") ||
                cleanQuery.contains("favorite project") || cleanQuery.contains("main project") ||
                cleanQuery.contains("biggest project")
    }

    private fun findSpecificProject(cleanQuery: String, projects: List<ProjectEntity>): ProjectEntity? {
        if (projects.isEmpty()) return null
        
        // Remove "tell me about", "what is", "explain" to isolate potential project name
        var sanitized = cleanQuery
            .replace("tell me about", "")
            .replace("what is", "")
            .replace("explain", "")
            .replace("details of", "")
            .trim()
            
        // Look for exact or contains match
        for (project in projects) {
            val titleLower = project.title.lowercase(Locale.getDefault())
            if (sanitized.contains(titleLower) || titleLower.contains(sanitized) && sanitized.length > 2) {
                return project
            }
        }
        return null
    }

    /**
     * Scores all items in the database against the cleaned query and ranks them.
     */
    private fun retrieveTopMatches(
        query: String,
        profile: ProfileEntity?,
        projects: List<ProjectEntity>,
        skills: List<SkillEntity>,
        experiences: List<ExperienceEntity>,
        educations: List<EducationEntity>
    ): List<RAGContextItem> {
        val matches = mutableListOf<RAGContextItem>()
        val queryTokens = tokenize(query)
        if (queryTokens.isEmpty()) return emptyList()

        // 1. Profile Context
        profile?.let { prof ->
            val content = "Name: ${prof.name}\nBio: ${prof.bio}\nEmail: ${prof.email}\nPhone: ${prof.phone}\nLocation: ${prof.location}"
            val score = computeCosineOverlappingScore(queryTokens, content)
            matches.add(RAGContextItem("Profile", content, score))
        }

        // 2. Project Context
        projects.forEach { proj ->
            val content = "Project Tool: ${proj.title}\nDescription: ${proj.description}\nTech Stack: ${proj.techStack}\nGitHub: ${proj.githubLink}"
            val score = computeCosineOverlappingScore(queryTokens, content)
            // Extra weight if title contains query
            val titleMatchBonus = if (proj.title.lowercase(Locale.getDefault()).contains(query)) 0.3f else 0f
            matches.add(RAGContextItem("Project", content, score + titleMatchBonus))
        }

        // 3. Skill Context
        skills.forEach { skill ->
            val content = "Skill: ${skill.name} with proficiency level ${skill.proficiency}%"
            val score = computeCosineOverlappingScore(queryTokens, content)
            matches.add(RAGContextItem("Skill", content, score))
        }

        // 4. Experience Context
        experiences.forEach { exp ->
            val content = "Work Experience - Role: ${exp.role} at ${exp.company} during ${exp.duration}. Responsibilities: ${exp.description}"
            val score = computeCosineOverlappingScore(queryTokens, content)
            matches.add(RAGContextItem("Experience", content, score))
        }

        // 5. Education Context
        educations.forEach { edu ->
            val content = "Education - Degree: ${edu.degree} from ${edu.institute} completed in ${edu.year}"
            val score = computeCosineOverlappingScore(queryTokens, content)
            matches.add(RAGContextItem("Education", content, score))
        }

        // Sort descending by score
        return matches.sortedByDescending { it.score }
    }

    private fun tokenize(text: String): Set<String> {
        return text.lowercase(Locale.getDefault())
            .split(Regex("[^a-zA-Z0-9]+"))
            .filter { it.length > 2 && !stopWords.contains(it) }
            .toSet()
    }

    private fun computeCosineOverlappingScore(queryTokens: Set<String>, documentText: String): Float {
        val docLower = documentText.lowercase(Locale.getDefault())
        var hitCount = 0
        for (token in queryTokens) {
            if (docLower.contains(token)) {
                hitCount++
            }
        }
        if (hitCount == 0) return 0f
        
        // Simple overlap ratio
        return hitCount.toFloat() / Math.sqrt((queryTokens.size * Math.max(1, tokenize(documentText).size)).toDouble()).toFloat()
    }

    // Standard list of English stop words to filter out for better keyword matching
    private val stopWords = setOf(
        "the", "a", "an", "and", "or", "but", "if", "then", "else", "when", "at", "from", "by", "for", 
        "with", "about", "against", "between", "into", "through", "during", "before", "after", "above", 
        "below", "to", "of", "in", "on", "out", "over", "under", "again", "further", "then", "once",
        "here", "there", "all", "any", "both", "each", "few", "more", "most", "other", "some", "such",
        "no", "nor", "not", "only", "own", "same", "so", "than", "too", "very", "s", "t", "can", "will",
        "just", "don", "should", "now", "i", "me", "my", "myself", "we", "our", "ours", "ourselves", 
        "you", "your", "yours", "yourself", "yourselves", "he", "him", "his", "himself", "she", "her", 
        "hers", "herself", "it", "its", "itself", "they", "them", "their", "theirs", "themselves"
    )
}
