package com.example.noteez

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.noteez.ui.PairingScreen
import com.example.noteez.ui.PairingViewModel
import com.example.noteez.ui.theme.NoteEzTheme
import androidx.activity.SystemBarStyle

class MainActivity : ComponentActivity() {
    private val viewModel: PairingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            NoteEzTheme {
                val state by viewModel.state.collectAsState()
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    PairingScreen(
                        state = state,
                        onCodeChange = viewModel::onCodeChange,
                        onPair = viewModel::pair,
                        onRetry = viewModel::checkConnection,
                        onUnpair = { viewModel.unpair() },
                        modifier = Modifier.padding(padding)
                    )
                }
            }
        }
    }
}