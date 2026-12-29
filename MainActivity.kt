package com.animeflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF100D1C)
private val Panel = Color(0xFF211B35)
private val Violet = Color(0xFFB69CFF)
private val Muted = Color(0xFFBDB5CF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AnimeFlowApp() }
    }
}

data class Tool(val title: String, val subtitle: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimeFlowApp() {
    var selected by remember { mutableStateOf("Home") }
    var message by remember { mutableStateOf("Choose a studio to get started.") }
    var pickedFile by remember { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        pickedFile = uri?.toString().orEmpty()
        if (pickedFile.isNotBlank()) message = "Selected file: $pickedFile"
    }

    val tools = listOf(
        Tool("Video Translator", "Captions, translation and dubbing", Icons.Default.Translate),
        Tool("Video Editor", "Trim and prepare video projects", Icons.Default.Movie),
        Tool("Audio Studio", "Import and prepare audio", Icons.Default.GraphicEq),
        Tool("AI Manga Maker", "Create manga art from prompts", Icons.Default.AutoAwesome)
    )

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Violet,
            background = Ink,
            surface = Panel,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf("Home", "Projects", "Settings").forEach { item ->
                        NavigationBarItem(
                            selected = selected == item,
                            onClick = { selected = item },
                            icon = {
                                Icon(
                                    when (item) {
                                        "Projects" -> Icons.Default.Folder
                                        "Settings" -> Icons.Default.Settings
                                        else -> Icons.Default.Home
                                    }, contentDescription = item
                                )
                            },
                            label = { Text(item) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding)
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Text("ANIME FLOW", color = Violet, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(
                    when (selected) {
                        "Projects" -> "Your Projects"
                        "Settings" -> "Settings"
                        else -> "Create something amazing."
                    },
                    color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text("Your anime video and manga creation studio.", color = Muted)
                Spacer(Modifier.height(20.dp))

                if (selected == "Home") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Text("CREATOR WORKSPACE", color = Violet, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text("Turn ideas into anime content.", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text("Choose a tool below. Import buttons currently open Android's file picker; processing integrations are the next development stage.", color = Muted)
                            Spacer(Modifier.height(14.dp))
                            Button(onClick = { filePicker.launch("*/*") }) {
                                Icon(Icons.Default.UploadFile, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Import a file")
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("STUDIOS", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(tools) { tool ->
                            ToolCard(tool) {
                                message = "${tool.title} selected. This starter screen is ready for its processing module."
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(message, color = Muted, fontSize = 12.sp)
                } else {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                        Column(Modifier.padding(18.dp)) {
                            Text(
                                if (selected == "Projects") "No saved projects yet." else "Anime Flow starter version 1.0",
                                color = Color.White, fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                if (selected == "Projects") "Your edited and generated projects will appear here after project storage is added."
                                else "Processing services are not connected yet. See README.md for the setup roadmap.",
                                color = Muted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToolCard(tool: Tool, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(150.dp).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(tool.icon, contentDescription = null, tint = Violet, modifier = Modifier.size(30.dp))
            Column {
                Text(tool.title, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(tool.subtitle, color = Muted, fontSize = 11.sp, lineHeight = 14.sp)
            }
        }
    }
}
