package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.AppDatabase
import com.example.data.repository.KhataRepository
import com.example.ui.KhataViewModel
import com.example.ui.screens.KhataMainScreen
import com.example.ui.theme.CustomerKhataTheme

class MainActivity : ComponentActivity() {

    private val database by lazy { AppDatabase.getDatabase(applicationContext) }
    private val repository by lazy { KhataRepository(database.customerDao()) }
    private val viewModel by viewModels<KhataViewModel> {
        KhataViewModel.provideFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CustomerKhataTheme {
                KhataMainScreen(viewModel = viewModel)
            }
        }
    }
}
