package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AtelierDatabase
import com.example.data.AtelierRepository
import com.example.data.PlaceholderAiStyleRepository
import com.example.ui.AtelierApp
import com.example.ui.AtelierViewModel
import com.example.ui.theme.AtelierTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val database = AtelierDatabase.getInstance(applicationContext)
        val repository = AtelierRepository(database.atelierDao(), applicationContext)
        val aiRepository = PlaceholderAiStyleRepository()

        setContent {
            AtelierTheme {
                val atelierViewModel: AtelierViewModel = viewModel(
                    factory = AtelierViewModel.provideFactory(repository, aiRepository)
                )
                AtelierApp(viewModel = atelierViewModel)
            }
        }
    }
}
