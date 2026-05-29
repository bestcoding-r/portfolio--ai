package com.example.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1, // Single profile row
    val name: String,
    val bio: String,
    val email: String,
    val phone: String,
    val location: String,
    val profilePhotoPath: String? = null
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val techStack: String, // Comma separated values, e.g. "Kotlin, Compose, Room"
    val imagePath: String? = null, // Single image path or comma separated paths
    val githubLink: String
)

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val proficiency: Int // 0 to 100
)

@Entity(tableName = "experiences")
data class ExperienceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val company: String,
    val role: String,
    val duration: String, // e.g. "Jan 2023 - Present"
    val description: String
)

@Entity(tableName = "education")
data class EducationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val degree: String,
    val institute: String,
    val year: String // e.g. "2022" or "2019 - 2023"
)
