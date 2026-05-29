package com.example.data.local.repository

import com.example.data.local.database.dao.PortfolioDao
import com.example.data.local.database.entities.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class PortfolioRepository(private val portfolioDao: PortfolioDao) {

    // --- Profile ---
    val profile: Flow<ProfileEntity?> = portfolioDao.getProfile()
    suspend fun getProfileOnce(): ProfileEntity? = portfolioDao.getProfileOnce()
    suspend fun saveProfile(profile: ProfileEntity) {
        portfolioDao.insertProfile(profile)
    }

    // --- Projects ---
    val projects: Flow<List<ProjectEntity>> = portfolioDao.getAllProjects()
    suspend fun getProjectsOnce(): List<ProjectEntity> = portfolioDao.getAllProjectsOnce()
    suspend fun saveProject(project: ProjectEntity) {
        portfolioDao.insertProject(project)
    }
    suspend fun deleteProject(project: ProjectEntity) {
        portfolioDao.deleteProject(project)
    }

    // --- Skills ---
    val skills: Flow<List<SkillEntity>> = portfolioDao.getAllSkills()
    suspend fun getSkillsOnce(): List<SkillEntity> = portfolioDao.getAllSkillsOnce()
    suspend fun saveSkill(skill: SkillEntity) {
        portfolioDao.insertSkill(skill)
    }
    suspend fun deleteSkill(skill: SkillEntity) {
        portfolioDao.deleteSkill(skill)
    }

    // --- Experience ---
    val experiences: Flow<List<ExperienceEntity>> = portfolioDao.getAllExperiences()
    suspend fun getExperiencesOnce(): List<ExperienceEntity> = portfolioDao.getAllExperiencesOnce()
    suspend fun saveExperience(experience: ExperienceEntity) {
        portfolioDao.insertExperience(experience)
    }
    suspend fun deleteExperience(experience: ExperienceEntity) {
        portfolioDao.deleteExperience(experience)
    }

    // --- Education ---
    val education: Flow<List<EducationEntity>> = portfolioDao.getAllEducation()
    suspend fun getEducationOnce(): List<EducationEntity> = portfolioDao.getAllEducationOnce()
    suspend fun saveEducation(education: EducationEntity) {
        portfolioDao.insertEducation(education)
    }
    suspend fun deleteEducation(education: EducationEntity) {
        portfolioDao.deleteEducation(education)
    }

    // Seeding helper to pre-fill the portfolio if both profile and skills are empty.
    suspend fun seedMockDataIfEmpty() {
        val existingProfile = portfolioDao.getProfileOnce()
        val existingSkills = portfolioDao.getAllSkillsOnce()
        
        if (existingProfile == null && existingSkills.isEmpty()) {
            // Seed Profile
            val defaultProfile = ProfileEntity(
                name = "Aarav Sharma",
                bio = "Passionate Android Developer specialising in lightweight on-device AI integration, modern Jetpack Compose layouts, and offline-first mobile architecture.",
                email = "aarav.sharma@example.com",
                phone = "+91 98765 43210",
                location = "New Delhi, India",
                profilePhotoPath = null
            )
            portfolioDao.insertProfile(defaultProfile)

            // Seed Skills
            val defaultSkills = listOf(
                SkillEntity(name = "Kotlin & Coroutines", proficiency = 95),
                SkillEntity(name = "Jetpack Compose", proficiency = 90),
                SkillEntity(name = "Room Database", proficiency = 85),
                SkillEntity(name = "On-Device NLP & RAG", proficiency = 80),
                SkillEntity(name = "Git & CI / CD", proficiency = 75)
            )
            defaultSkills.forEach { portfolioDao.insertSkill(it) }

            // Seed Projects
            val defaultProjects = listOf(
                ProjectEntity(
                    title = "Portfolio+ AI",
                    description = "An offline-first Android portfolio showcasing text vectorization, Keyword-based retrieval augmented generation (RAG) and Material 3 design.",
                    techStack = "Kotlin, Jetpack Compose, Room DB, TF-IDF Search Engine",
                    githubLink = "https://github.com/aaravsharma/portfolio-ai-rag"
                ),
                ProjectEntity(
                    title = "MindFlow Zen",
                    description = "A client-side meditation app featuring interactive sine-wave synth beats, local streak counters, and beautiful fluid UI ripples.",
                    techStack = "Jetpack Compose, Audio Synthesis, DataStore, Room",
                    githubLink = "https://github.com/aaravsharma/mindflow-zen"
                )
            )
            defaultProjects.forEach { portfolioDao.insertProject(it) }

            // Seed Experience
            val defaultExp = listOf(
                ExperienceEntity(
                    company = "ByteLabs Techno",
                    role = "Senior Android Specialist",
                    duration = "2023 - Present",
                    description = "Devised scalable client-side offline engines. Guided team of 4 devs to migrate legacy XML modules to Jetpack Compose with proper Edge-to-Edge support."
                ),
                ExperienceEntity(
                    company = "AppDynamics Corp",
                    role = "Assistant Mobile Engineer",
                    duration = "2021 - 2023",
                    description = "Delivered offline caching strategies reducing network traffic by 40%. Implemented Material 3 dynamic color theming across multi-apk products."
                )
            )
            defaultExp.forEach { portfolioDao.insertExperience(it) }

            // Seed Education
            val defaultEdu = listOf(
                EducationEntity(
                    degree = "B.Tech in Computer Science & Engineering",
                    institute = "Delhi Technological University (DTU)",
                    year = "2017 - 2021"
                )
            )
            defaultEdu.forEach { portfolioDao.insertEducation(it) }
        }
    }
}
