package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.database.AppDatabase
import com.example.data.local.repository.PortfolioRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.PortfolioViewModel
import com.example.ui.viewmodel.PortfolioViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Initialize DB & Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = PortfolioRepository(database.portfolioDao())
        
        // 2. Instantiate ViewModel with standard Factory
        val viewModel = ViewModelProvider(
            this,
            PortfolioViewModelFactory(repository)
        )[PortfolioViewModel::class.java]

        enableEdgeToEdge()

        setContent {
            // Support local toggle state for Light and Dark theme, defaulting to system standard
            val systemTheme = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(systemTheme) }

            var selectedTab by remember { mutableStateOf(0) }

            MyApplicationTheme(darkTheme = isDarkTheme) {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars), // edge to edge notch protection
                    topBar = {
                        @OptIn(ExperimentalMaterial3Api::class)
                        TopAppBar(
                            title = { Text(text = "Portfolio+") },
                            actions = {
                                IconButton(
                                    onClick = { isDarkTheme = !isDarkTheme },
                                    modifier = Modifier.testTag("theme_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Toggle Dark/Light Mode"
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background,
                                titleContentColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.navigationBars) // safe systems bar
                                .testTag("bottom_nav_bar")
                        ) {
                            val items = listOf(
                                NavigationItem("Home", Icons.Filled.Home, Icons.Outlined.Home, 0, "tab_home"),
                                NavigationItem("Projects", Icons.Filled.Source, Icons.Outlined.Source, 1, "tab_projects"),
                                NavigationItem("Skills", Icons.Filled.Bolt, Icons.Outlined.Bolt, 2, "tab_skills"),
                                NavigationItem("AI Chat", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, 3, "tab_ai_chat")
                            )

                            items.forEach { item ->
                                val isSelected = selectedTab == item.index
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { selectedTab = item.index },
                                    label = { Text(item.title) },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.title
                                        )
                                    },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            0 -> HomeScreen(viewModel = viewModel)
                            1 -> ProjectsScreen(viewModel = viewModel)
                            2 -> SkillsScreen(viewModel = viewModel)
                            3 -> AIChatScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

data class NavigationItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val index: Int,
    val testTag: String
)
