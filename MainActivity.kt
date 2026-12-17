package com.aistorystudio.app

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) tts?.language = Locale("hi", "IN")
        }
        setContent { MaterialTheme { StoryStudio { text -> tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "scene") } } }
    }
    override fun onDestroy() { tts?.stop(); tts?.shutdown(); super.onDestroy() }
}

@Composable
fun StoryStudio(onSpeak: (String) -> Unit) {
    var story by remember { mutableStateOf("") }
    var style by remember { mutableStateOf("3D Cartoon") }
    var format by remember { mutableStateOf("16:9") }
    var scenes by remember { mutableStateOf(listOf<String>()) }
    Scaffold(topBar = { TopAppBar(title = { Text("AI Story Studio · v0.2") }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text("अपनी कहानी लिखें", style = MaterialTheme.typography.titleLarge) }
            item { OutlinedTextField(value = story, onValueChange = { story = it }, modifier = Modifier.fillMaxWidth(), minLines = 5, label = { Text("कहानी यहाँ पेस्ट करें") }) }
            item { Text("Visual Style") }
            item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = style == "3D Cartoon", onClick = { style = "3D Cartoon" }, label = { Text("3D Cartoon") })
                FilterChip(selected = style == "Realistic", onClick = { style = "Realistic" }, label = { Text("Realistic") })
            } }
            item { Text("Video Format") }
            item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = format == "16:9", onClick = { format = "16:9" }, label = { Text("16:9") })
                FilterChip(selected = format == "9:16", onClick = { format = "9:16" }, label = { Text("9:16") })
            } }
            item { Button(onClick = {
                scenes = story.split(Regex("(?<=[.!?।])\\s+|\\n+")).map { it.trim() }.filter { it.isNotBlank() }
            }, modifier = Modifier.fillMaxWidth()) { Text("कहानी को Scenes में बाँटें") } }
            items(scenes) { scene ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(scene, style = MaterialTheme.typography.bodyLarge)
                        Text("Visual prompt: $style style, $format frame. Show: $scene", style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = { onSpeak(scene) }) { Text("Hindi Voice सुनें") }
                    }
                }
            }
            item { Text("ध्यान दें: यह v0.2 prototype है। इसमें अभी Cloudflare image generation या MP4 export जुड़ा नहीं है.", style = MaterialTheme.typography.bodySmall) }
        }
    }
}
