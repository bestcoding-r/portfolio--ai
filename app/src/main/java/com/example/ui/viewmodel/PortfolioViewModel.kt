package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.database.entities.*
import com.example.data.local.repository.PortfolioRepository
import com.example.data.rag.SimpleRAGEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class ChatMessage(
    val sender: String, // "User" or "AI"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

class PortfolioViewModel(private val repository: PortfolioRepository) : ViewModel() {

    // --- State flows initialized with repository flows ---
    val profile: StateFlow<ProfileEntity?> = repository.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val projects: StateFlow<List<ProjectEntity>> = repository.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skills: StateFlow<List<SkillEntity>> = repository.skills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val experiences: StateFlow<List<ExperienceEntity>> = repository.experiences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val education: StateFlow<List<EducationEntity>> = repository.education
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Chat Room Local UI States ---
    private val _chatHistory = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("AI", "Hello! I am your Portfolio+ AI chatbot. Ask me anything about your skills, projects, work experience, or academic history!")
        )
    )
    val chatHistory: StateFlow<List<ChatMessage>> = _chatHistory

    private val _isAITyping = MutableStateFlow(false)
    val isAITyping: StateFlow<Boolean> = _isAITyping

    init {
        // Pre-seed mock data on startup so that user has a rich experience immediately.
        viewModelScope.launch {
            repository.seedMockDataIfEmpty()
        }
    }

    // --- Database CRUD operations ---

    fun saveProfile(profileEntity: ProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(profileEntity)
        }
    }

    fun saveProject(projectEntity: ProjectEntity) {
        viewModelScope.launch {
            repository.saveProject(projectEntity)
        }
    }

    fun deleteProject(projectEntity: ProjectEntity) {
        viewModelScope.launch {
            repository.deleteProject(projectEntity)
        }
    }

    fun saveSkill(skillEntity: SkillEntity) {
        viewModelScope.launch {
            repository.saveSkill(skillEntity)
        }
    }

    fun deleteSkill(skillEntity: SkillEntity) {
        viewModelScope.launch {
            repository.deleteSkill(skillEntity)
        }
    }

    fun saveExperience(experienceEntity: ExperienceEntity) {
        viewModelScope.launch {
            repository.saveExperience(experienceEntity)
        }
    }

    fun deleteExperience(experienceEntity: ExperienceEntity) {
        viewModelScope.launch {
            repository.deleteExperience(experienceEntity)
        }
    }

    fun saveEducation(educationEntity: EducationEntity) {
        viewModelScope.launch {
            repository.saveEducation(educationEntity)
        }
    }

    fun deleteEducation(educationEntity: EducationEntity) {
        viewModelScope.launch {
            repository.deleteEducation(educationEntity)
        }
    }

    // --- RAG Chat Execution ---

    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return
        
        // Append user response
        val userMsg = ChatMessage("User", text.trim())
        _chatHistory.value = _chatHistory.value + userMsg

        // Trigger typing state & generate reply
        viewModelScope.launch {
            _isAITyping.value = true
            
            // Artificial delay to simulate realistic local NLP thinking
            delay(1000)

            val currentProfile = repository.getProfileOnce()
            val currentProjects = repository.getProjectsOnce()
            val currentSkills = repository.getSkillsOnce()
            val currentExperiences = repository.getExperiencesOnce()
            val currentEducations = repository.getEducationOnce()

            val aiAnswer = withContext(Dispatchers.Default) {
                SimpleRAGEngine.generateOfflineResponse(
                    query = text,
                    profile = currentProfile,
                    projects = currentProjects,
                    skills = currentSkills,
                    experiences = currentExperiences,
                    educations = currentEducations
                )
            }

            _isAITyping.value = false
            _chatHistory.value = _chatHistory.value + ChatMessage("AI", aiAnswer)
        }
    }

    fun clearChat() {
        _chatHistory.value = listOf(
            ChatMessage("AI", "Chat history cleared. How can I assist you with your portfolio today?")
        )
    }

    // --- Photo Persistence Utility ---

    fun saveImageToInternalStorage(context: Context, uri: Uri, prefix: String): String? {
        return try {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val file = File(context.filesDir, "${prefix}_${System.currentTimeMillis()}.png")
            val outputStream = FileOutputStream(file)
            
            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // --- JSON Import/Export Operations (Offline) ---

    fun exportPortfolioToJson(context: Context): String? {
        return try {
            viewModelScope.launch {
                val profileVal = repository.getProfileOnce()
                val projectsVal = repository.getProjectsOnce()
                val skillsVal = repository.getSkillsOnce()
                val expVal = repository.getExperiencesOnce()
                val eduVal = repository.getEducationOnce()

                val rootObj = JSONObject()

                // Profile Json
                if (profileVal != null) {
                    val pObj = JSONObject().apply {
                        put("name", profileVal.name)
                        put("bio", profileVal.bio)
                        put("email", profileVal.email)
                        put("phone", profileVal.phone)
                        put("location", profileVal.location)
                        put("photoPath", profileVal.profilePhotoPath ?: "")
                    }
                    rootObj.put("profile", pObj)
                }

                // Projects Json Array
                val projectsArray = JSONArray()
                projectsVal.forEach {
                    val entity = JSONObject().apply {
                        put("title", it.title)
                        put("description", it.description)
                        put("techStack", it.techStack)
                        put("imagePath", it.imagePath ?: "")
                        put("github", it.githubLink)
                    }
                    projectsArray.put(entity)
                }
                rootObj.put("projects", projectsArray)

                // Skills Json Array
                val skillsArray = JSONArray()
                skillsVal.forEach {
                    val entity = JSONObject().apply {
                        put("name", it.name)
                        put("proficiency", it.proficiency)
                    }
                    skillsArray.put(entity)
                }
                rootObj.put("skills", skillsArray)

                // Experience Json Array
                val expArray = JSONArray()
                expVal.forEach {
                    val entity = JSONObject().apply {
                        put("company", it.company)
                        put("role", it.role)
                        put("duration", it.duration)
                        put("description", it.description)
                    }
                    expArray.put(entity)
                }
                rootObj.put("experiences", expArray)

                // Education Json Array
                val eduArray = JSONArray()
                eduVal.forEach {
                    val entity = JSONObject().apply {
                        put("degree", it.degree)
                        put("institute", it.institute)
                        put("year", it.year)
                    }
                    eduArray.put(entity)
                }
                rootObj.put("education", eduArray)

                val stateString = rootObj.toString(4)
                
                // Write to a temporary sharing file or system copyboard
                val exportFile = File(context.cacheDir, "portfolio_export.json")
                FileOutputStream(exportFile).use { fos ->
                    fos.write(stateString.toByteArray())
                }
            }
            "Successfully prepared export file!"
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun importPortfolioFromJson(jsonString: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val rootObj = JSONObject(jsonString)

                // 1. Parse Profile
                if (rootObj.has("profile")) {
                    val pObj = rootObj.getJSONObject("profile")
                    val profileEntity = ProfileEntity(
                        id = 1,
                        name = pObj.getString("name"),
                        bio = pObj.getString("bio"),
                        email = pObj.getString("email"),
                        phone = pObj.getString("phone"),
                        location = pObj.getString("location"),
                        profilePhotoPath = pObj.optString("photoPath", null).ifEmpty { null }
                    )
                    repository.saveProfile(profileEntity)
                }

                // 2. Parse Projects
                if (rootObj.has("projects")) {
                    val projs = rootObj.getJSONArray("projects")
                    for (i in 0 until projs.length()) {
                        val obj = projs.getJSONObject(i)
                        val project = ProjectEntity(
                            title = obj.getString("title"),
                            description = obj.getString("description"),
                            techStack = obj.getString("techStack"),
                            imagePath = obj.optString("imagePath", null).ifEmpty { null },
                            githubLink = obj.getString("github")
                        )
                        repository.saveProject(project)
                    }
                }

                // 3. Parse Skills
                if (rootObj.has("skills")) {
                    val sks = rootObj.getJSONArray("skills")
                    for (i in 0 until sks.length()) {
                        val obj = sks.getJSONObject(i)
                        val skill = SkillEntity(
                            name = obj.getString("name"),
                            proficiency = obj.getInt("proficiency")
                        )
                        repository.saveSkill(skill)
                    }
                }

                // 4. Parse Experiences
                if (rootObj.has("experiences")) {
                    val exps = rootObj.getJSONArray("experiences")
                    for (i in 0 until exps.length()) {
                        val obj = exps.getJSONObject(i)
                        val exp = ExperienceEntity(
                            company = obj.getString("company"),
                            role = obj.getString("role"),
                            duration = obj.getString("duration"),
                            description = obj.getString("description")
                        )
                        repository.saveExperience(exp)
                    }
                }

                // 5. Parse Education
                if (rootObj.has("education")) {
                    val edus = rootObj.getJSONArray("education")
                    for (i in 0 until edus.length()) {
                        val obj = edus.getJSONObject(i)
                        val edu = EducationEntity(
                            degree = obj.getString("degree"),
                            institute = obj.getString("institute"),
                            year = obj.getString("year")
                        )
                        repository.saveEducation(edu)
                    }
                }

                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }
}

// ViewModel Factory
class PortfolioViewModelFactory(private val repository: PortfolioRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PortfolioViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PortfolioViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
