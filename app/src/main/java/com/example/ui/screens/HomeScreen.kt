package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.database.entities.*
import com.example.ui.viewmodel.PortfolioViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    viewModel: PortfolioViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    val profile by viewModel.profile.collectAsState()
    val experiences by viewModel.experiences.collectAsState()
    val education by viewModel.education.collectAsState()

    var showProfileDialog by remember { mutableStateOf(false) }
    var showExperienceDialog by remember { mutableStateOf(false) }
    var showEducationDialog by remember { mutableStateOf(false) }

    var editingExperience by remember { mutableStateOf<ExperienceEntity?>(null) }
    var editingEducation by remember { mutableStateOf<EducationEntity?>(null) }

    // Backup state
    var backupJsonInput by remember { mutableStateOf("") }
    var showBackupSection by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Greetings Title Banner
        Column {
            Text(
                text = "Welcome to",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
            Text(
                text = "Portfolio+ AI",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // 1. Profile Summary Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_card"),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile Photo (Offline path vs initial fallback)
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profile?.profilePhotoPath != null) {
                            AsyncImage(
                                model = File(profile?.profilePhotoPath!!),
                                contentDescription = "User avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Default avatar",
                                modifier = Modifier.size(40.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.name ?: "Professional Developer",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = profile?.location ?: "Location Unknown",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }

                    IconButton(
                        onClick = { showProfileDialog = true },
                        modifier = Modifier.testTag("edit_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bio
                Text(
                    text = profile?.bio ?: "No professional bio added yet. Click edit button to tell us about your outstanding skills!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                )

                Divider(modifier = Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                // Metadata items (Email & Phone)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "EmailIcon",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = profile?.email ?: "email@example.com",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "PhoneIcon",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = profile?.phone ?: "+1 (000) 000-0000",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // 2. Work Experience Header + Items
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.BusinessCenter,
                    contentDescription = "Experience",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Work Experience",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            TextButton(onClick = {
                editingExperience = null
                showExperienceDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Experience")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add")
            }
        }

        if (experiences.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .background(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                        RoundedCornerShape(12.dp)
                    )
                    .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No employment history added. Tap Add to add companies.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        } else {
            experiences.forEach { exp ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = exp.role,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${exp.company} • ${exp.duration}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Row {
                                IconButton(onClick = {
                                    editingExperience = exp
                                    showExperienceDialog = true
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit exp", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { viewModel.deleteExperience(exp) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete exp", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = exp.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // 3. Education Header + Items
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = "Education",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Education",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            TextButton(onClick = {
                editingEducation = null
                showEducationDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Education")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add")
            }
        }

        if (education.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .background(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                        RoundedCornerShape(12.dp)
                    )
                    .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No education history. Tap Add to record titles.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        } else {
            education.forEach { edu ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = edu.degree,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = edu.institute,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "Graduation: ${edu.year}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            Row {
                                IconButton(onClick = {
                                    editingEducation = edu
                                    showEducationDialog = true
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit edu", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { viewModel.deleteEducation(edu) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete edu", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. JSON Export/Import Drawer control
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { showBackupSection = !showBackupSection },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Icon(Icons.Default.Backup, contentDescription = "Backup panel")
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (showBackupSection) "Hide Offline Backup System" else "Show Offline Backup System")
        }

        AnimatedVisibility(
            visible = showBackupSection,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Portfolio Local Sync (No Internet)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Copy the raw data payload to clipboard to save on another device, or import pasted data instantly.",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.exportPortfolioToJson(context)
                                // We can write the serialized JSON straight to clipboard
                                coroutineScope.launch {
                                    val profileVal = viewModel.profile.value
                                    val projectsVal = viewModel.projects.value
                                    val skillsVal = viewModel.skills.value
                                    val experiencesVal = viewModel.experiences.value
                                    val educationVal = viewModel.education.value

                                    val rootObj = org.json.JSONObject()
                                    if (profileVal != null) {
                                        rootObj.put("profile", org.json.JSONObject().apply {
                                            put("name", profileVal.name)
                                            put("bio", profileVal.bio)
                                            put("email", profileVal.email)
                                            put("phone", profileVal.phone)
                                            put("location", profileVal.location)
                                        })
                                    }
                                    val projs = org.json.JSONArray()
                                    projectsVal.forEach {
                                        projs.put(org.json.JSONObject().apply {
                                            put("title", it.title)
                                            put("description", it.description)
                                            put("techStack", it.techStack)
                                            put("github", it.githubLink)
                                        })
                                    }
                                    rootObj.put("projects", projs)

                                    val sks = org.json.JSONArray()
                                    skillsVal.forEach {
                                        sks.put(org.json.JSONObject().apply {
                                            put("name", it.name)
                                            put("proficiency", it.proficiency)
                                        })
                                    }
                                    rootObj.put("skills", sks)

                                    val exps = org.json.JSONArray()
                                    experiencesVal.forEach {
                                        exps.put(org.json.JSONObject().apply {
                                            put("company", it.company)
                                            put("role", it.role)
                                            put("duration", it.duration)
                                            put("description", it.description)
                                        })
                                    }
                                    rootObj.put("experiences", exps)

                                    val edus = org.json.JSONArray()
                                    educationVal.forEach {
                                        edus.put(org.json.JSONObject().apply {
                                            put("degree", it.degree)
                                            put("institute", it.institute)
                                            put("year", it.year)
                                        })
                                    }
                                    rootObj.put("education", edus)

                                    clipboardManager.setText(AnnotatedString(rootObj.toString(4)))
                                    Toast.makeText(context, "Full portfolio JSON copied to clipboard!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy text")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy JSON")
                        }
                    }

                    OutlinedTextField(
                        value = backupJsonInput,
                        onValueChange = { backupJsonInput = it },
                        label = { Text("Paste Backup JSON String") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4,
                        textStyle = MaterialTheme.typography.bodySmall
                    )

                    Button(
                        onClick = {
                            if (backupJsonInput.isNotBlank()) {
                                coroutineScope.launch {
                                    val success = viewModel.importPortfolioFromJson(backupJsonInput)
                                    if (success) {
                                        Toast.makeText(context, "Portfolio imported and saved locally!", Toast.LENGTH_LONG).show()
                                        backupJsonInput = ""
                                    } else {
                                        Toast.makeText(context, "Failed to parse. Please check JSON syntax.", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.FileDownload, contentDescription = "Import DB")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import & Restore")
                    }
                }
            }
        }
    }

    // --- CRUD Dialog Showcases ---

    if (showProfileDialog) {
        AddEditProfileDialog(
            profile = profile,
            viewModel = viewModel,
            onDismiss = { showProfileDialog = false }
        )
    }

    if (showExperienceDialog) {
        AddEditExperienceDialog(
            experience = editingExperience,
            viewModel = viewModel,
            onDismiss = { showExperienceDialog = false }
        )
    }

    if (showEducationDialog) {
        AddEditEducationDialog(
            education = editingEducation,
            viewModel = viewModel,
            onDismiss = { showEducationDialog = false }
        )
    }
}
