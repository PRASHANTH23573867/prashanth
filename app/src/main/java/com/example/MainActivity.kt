package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.TutorAiService
import com.example.ai.configureAppCheck
import com.example.data.StudentPreferencesRepository
import com.example.ui.VidyaTutorApp
import com.example.ui.theme.VidyaTutorTheme
import com.example.viewmodel.TutorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val aiService = TutorAiService()
        val prefsRepository = StudentPreferencesRepository(applicationContext)
        val viewModelFactory = TutorViewModel.Factory(aiService, prefsRepository)

        setContent {
            VidyaTutorTheme {
                val tutorViewModel: TutorViewModel = viewModel(factory = viewModelFactory)
                VidyaTutorApp(viewModel = tutorViewModel)
            }
        }
    }
}
