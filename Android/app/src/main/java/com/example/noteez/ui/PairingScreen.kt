package com.example.noteez.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

@Composable
fun PairingScreen(
    state: PairingState,
    onCodeChange: (String) -> Unit,
    onPair: () -> Unit,
    onRetry: () -> Unit,
    onUnpair: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (state.paired) {
            Text("Urządzenie sparowane", style = MaterialTheme.typography.headlineSmall)
            state.noteCount?.let { Text("Liczba notatek: $it") }
        } else {
            Text("Sparuj urządzenie", style = MaterialTheme.typography.headlineSmall)
            Text("Wygeneruj kod na noteez.online/devices")
            OutlinedTextField(
                value = state.code,
                onValueChange = onCodeChange,
                label = { Text("Kod parowania") },
                singleLine = true,
                enabled = !state.loading,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    autoCorrectEnabled = false
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        if (state.loading) {
            CircularProgressIndicator()
        } else if (state.paired) {
            if (state.error != null) {
                Button(onClick = onRetry) { Text("Spróbuj ponownie") }
            }
            OutlinedButton(onClick = onUnpair) { Text("Rozłącz") }
            Text(
                "Po rozłączeniu odwołaj urządzenie także na stronie.",
                style = MaterialTheme.typography.bodySmall
            )
        } else {
            Button(onClick = onPair, enabled = state.code.length >= 4) { Text("Połącz") }
        }
    }
}