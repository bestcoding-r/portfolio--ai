package com.example.data.local.database.dao

import androidx.room.*
import com.example.data.local.database.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PortfolioDao {

    // --- Profile ---
    @Query("SELECT * FROM profile WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity)

    // --- Projects ---
    @Query("SELECT * FROM projects ORDER BY id DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY id DESC")
    suspend fun getAllProjectsOnce(): List<ProjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    // --- Skills ---
    @Query("SELECT * FROM skills ORDER BY proficiency DESC")
    fun getAllSkills(): Flow<List<SkillEntity>>

    @Query("SELECT * FROM skills ORDER BY proficiency DESC")
    suspend fun getAllSkillsOnce(): List<SkillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkill(skill: SkillEntity)

    @Delete
    suspend fun deleteSkill(skill: SkillEntity)

    // --- Experience ---
    @Query("SELECT * FROM experiences ORDER BY id DESC")
    fun getAllExperiences(): Flow<List<ExperienceEntity>>

    @Query("SELECT * FROM experiences ORDER BY id DESC")
    suspend fun getAllExperiencesOnce(): List<ExperienceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExperience(experience: ExperienceEntity)

    @Delete
    suspend fun deleteExperience(experience: ExperienceEntity)

    // --- Education ---
    @Query("SELECT * FROM education ORDER BY id DESC")
    fun getAllEducation(): Flow<List<EducationEntity>>

    @Query("SELECT * FROM education ORDER BY id DESC")
    suspend fun getAllEducationOnce(): List<EducationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEducation(education: EducationEntity)

    @Delete
    suspend fun deleteEducation(education: EducationEntity)
}
