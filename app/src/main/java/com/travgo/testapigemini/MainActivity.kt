package com.travgo.testapigemini



import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.travgo.testapigemini.ui.theme.TestApiGeminiTheme
import com.google.firebase.ai.*
import com.google.firebase.ai.type.GenerationConfig
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var model: GenerativeModel




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Firebase first
        FirebaseApp.initializeApp(this)

        // Now safely get the default FirebaseApp
        val firebaseApp = FirebaseApp.getInstance()

        model = FirebaseAI.getInstance(firebaseApp)
            .generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig {
                    candidateCount = 1
                    maxOutputTokens = 200
                    temperature = 1.0f
                    topK = 0
                    topP = 1.0f
                }
            )

        enableEdgeToEdge()
        setContent {
            TestApiGeminiTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ImageGeneratorScreen(
                        modifier = Modifier.padding(innerPadding),
                        onGenerate = { prompt, onResult ->
                            lifecycleScope.launch {
                                val bitmap = generateImage(prompt)
                                onResult(bitmap)
                            }
                        }
                    )
                }
            }
        }
    }


    // Generate image using Gemini
    private suspend fun generateImage(prompt: String): Bitmap? {
        return try {
            val response = model.generateContent(prompt)
            response.candidates.first().content.parts
                .filterIsInstance<ImagePart>()
                .firstOrNull()?.image
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

@Composable
fun ImageGeneratorScreen(
    modifier: Modifier = Modifier,
    onGenerate: (String, (Bitmap?) -> Unit) -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    var image by remember { mutableStateOf<Bitmap?>(null) }

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text("Enter your prompt") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { onGenerate(prompt) { result -> image = result } },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generate Image")
        }

        image?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ImageGeneratorPreview() {
    TestApiGeminiTheme {
        ImageGeneratorScreen { _, _ -> }
    }
}
