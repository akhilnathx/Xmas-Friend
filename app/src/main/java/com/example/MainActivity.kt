package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.KrisKringleDatabase
import com.example.data.KrisKringleRepository
import com.example.data.PreferencesRepository
import com.example.ui.KrisKringleApp
import com.example.ui.KrisKringleViewModel
import com.example.ui.theme.KrisKringleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = KrisKringleDatabase.getInstance(applicationContext)
        val repository = KrisKringleRepository(database.dao())
        val preferencesRepository = PreferencesRepository(applicationContext)
        val viewModel = ViewModelProvider(
            this,
            KrisKringleViewModel.Factory(repository, preferencesRepository),
        )[KrisKringleViewModel::class.java]

        setContent {
            KrisKringleTheme {
                KrisKringleApp(viewModel = viewModel)
            }
        }
    }
}
