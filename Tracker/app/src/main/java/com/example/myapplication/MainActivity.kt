package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.myapplication.data.MoodRepository
import com.example.myapplication.ui.DashboardScreen
import com.example.myapplication.ui.InputScreen
import com.example.myapplication.ui.NotesScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.PrimaryPastel
import com.example.myapplication.ui.theme.TextDarkGray
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Inisialisasi dan Ambil Data dari Database Room
        MoodRepository.initialize(this)
        
        enableEdgeToEdge()
        setContent {
            val scope = rememberCoroutineScope()
            
            // Muat data lama di awal
            LaunchedEffect(Unit) {
                MoodRepository.fetchAllFromDb()
            }

            MyApplicationTheme {
                MainAppContainer()
            }
        }
    }
}

@Composable
fun MainAppContainer() {
    var currentScreen by remember { mutableStateOf("dashboard") }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = androidx.compose.ui.graphics.Color.White,
                contentColor = PrimaryPastel
            ) {
                NavigationBarItem(
                    selected = currentScreen == "dashboard",
                    onClick = { currentScreen = "dashboard" },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TextDarkGray,
                        selectedTextColor = TextDarkGray,
                        indicatorColor = PrimaryPastel
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == "input",
                    onClick = { currentScreen = "input" },
                    icon = { Icon(Icons.Default.List, contentDescription = "Input") },
                    label = { Text("Tracker") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TextDarkGray,
                        selectedTextColor = TextDarkGray,
                        indicatorColor = PrimaryPastel
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == "notes",
                    onClick = { currentScreen = "notes" },
                    icon = { Icon(Icons.Default.EditNote, contentDescription = "Notes") },
                    label = { Text("Notes") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TextDarkGray,
                        selectedTextColor = TextDarkGray,
                        indicatorColor = PrimaryPastel
                    )
                )
            }
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                "dashboard" -> DashboardScreen()
                "input" -> InputScreen(onSave = { currentScreen = "dashboard" })
                "notes" -> NotesScreen()
            }
        }
    }
}
