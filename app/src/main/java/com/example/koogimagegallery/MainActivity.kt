package com.example.koogimagegallery

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.koogimagegallery.BuildConfig
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Build

// Koog Imports
import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.reflect.asTools
import ai.koog.prompt.executor.llms.all.simpleGoogleAIExecutor
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.prompt.llm.OllamaModels
import ai.koog.prompt.executor.clients.google.GoogleModels
import ai.koog.prompt.executor.ollama.client.OllamaClient
import ai.koog.agents.ext.agent.reActStrategy
import ai.koog.prompt.llm.LLModel
import ai.koog.prompt.llm.LLMProvider
import ai.koog.prompt.executor.llms.SingleLLMPromptExecutor

// Tools
import com.example.koogimagegallery.GalleryTools
import io.ktor.server.config.configLoaders

class MainActivity : ComponentActivity() {

    // Determine the permission to request based on Android version
    private val READ_MEDIA_PERMISSION = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    // Register the permission request launcher
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // Permission granted. Proceed to run the agent.
                runAgent()
            } else {
                // Permission denied. Log it and maybe show a message.
                Log.e("KoogTest", "Media permission denied by user.")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if permission is already granted
        if (ContextCompat.checkSelfPermission(this, READ_MEDIA_PERMISSION) == PackageManager.PERMISSION_GRANTED) {
            runAgent()
        } else {
            // Request permission
            requestPermissionLauncher.launch(READ_MEDIA_PERMISSION)
        }
    }

    // Move your agent logic into a separate function
    private fun runAgent() {
        lifecycleScope.launch {
            try {
                Log.d("KoogTest", "Initializing ReAct Agent...")

                val myTools = ToolRegistry {
                    tools(GalleryTools(applicationContext).asTools())
                }

                val ollamaClient = OllamaClient(baseUrl = "http://192.168.0.7:11434")


                val agent = AIAgent(
                    promptExecutor = SingleLLMPromptExecutor(ollamaClient),
                    systemPrompt = "You are a highly logical and strategic Gallery Assistant. You must use the ReAct strategy to answer complex requests about photos.",
                    llmModel = LLModel(
                        provider = LLMProvider.Ollama,
                        id = "qwen3-vl:235b-cloud",
                        capabilities = emptyList(),
                        contextLength = 4000
                    ),
                    toolRegistry = myTools,
                    // NEW: Use the ReAct strategy for multi-step reasoning
                    strategy = reActStrategy()
                )

                Log.d("KoogTest", "Asking a multi-step question...")
                // The agent must first find the total count, then find the two most recent.
                val response = agent.run("Tell me the total number of photos and list the paths of the two most recent ones.")

                Log.d("KoogTest", "Response: $response")

            } catch (e: Exception) {
                Log.e("KoogTest", "Error running agent: ${e.message}", e)
            }
        }
    }
}