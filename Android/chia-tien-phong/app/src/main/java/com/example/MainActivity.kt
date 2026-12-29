package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.RoomSplitRepository
import com.example.data.local.AppDatabase
import com.example.ui.AppViewModel
import com.example.ui.ChiaTienPhongApp
import com.example.ui.theme.ChiaTienPhongTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels {
        val database = AppDatabase.getInstance(applicationContext)
        val repository = RoomSplitRepository(
            memberDao = database.memberDao(),
            expenseDao = database.expenseDao(),
        )
        AppViewModel.Factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChiaTienPhongTheme {
                ChiaTienPhongApp(viewModel = viewModel)
            }
        }
    }
}
