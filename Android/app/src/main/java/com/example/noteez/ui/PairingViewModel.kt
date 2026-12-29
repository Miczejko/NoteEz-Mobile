package com.example.noteez.ui

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteez.data.ApiException
import com.example.noteez.data.ApiKeyStore
import com.example.noteez.data.NoteEzApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONException
import java.io.IOException

data class PairingState(
    val paired: Boolean = false,
    val code: String = "",
    val loading: Boolean = false,
    val noteCount: Int? = null,
    val error: String? = null
)

class PairingViewModel(application: Application) : AndroidViewModel(application) {
    private val store = ApiKeyStore(application)
    private val api = NoteEzApi()

    private val _state = MutableStateFlow(PairingState(paired = store.load() != null))
    val state = _state.asStateFlow()

    init {
        if (_state.value.paired) checkConnection()
    }

    fun onCodeChange(input: String) {
        val code = input.uppercase().filter { it.isLetterOrDigit() }.take(16)
        _state.update { it.copy(code = code, error = null) }
    }

    fun pair() {
        val code = _state.value.code
        if (_state.value.loading || code.length < 4) return
        _state.update { it.copy(loading = true, error = null) }

        viewModelScope.launch {
            try {
                val deviceName = Build.MODEL.take(64).ifBlank { "Android" }
                store.save(api.claim(code, deviceName))
                _state.value = PairingState(paired = true)
                checkConnection()
            } catch (e: ApiException) {
                showError(e.message)
            } catch (e: IOException) {
                showError("Brak połączenia z serwerem.")
            } catch (e: JSONException) {
                showError("Nieoczekiwana odpowiedź serwera.")
            }
        }
    }

    fun checkConnection() {
        val apiKey = store.load() ?: return unpair()
        _state.update { it.copy(loading = true, error = null) }

        viewModelScope.launch {
            try {
                val count = api.noteCount(apiKey)
                _state.update { it.copy(loading = false, noteCount = count) }
            } catch (e: ApiException) {
                if (e.status == 401) {
                    unpair("Urządzenie zostało odłączone. Sparuj je ponownie.")
                } else {
                    showError(e.message)
                }
            } catch (e: IOException) {
                showError("Brak połączenia z serwerem.")
            } catch (e: JSONException) {
                showError("Nieoczekiwana odpowiedź serwera.")
            }
        }
    }

    fun unpair(reason: String? = null) {
        store.clear()
        _state.value = PairingState(error = reason)
    }

    private fun showError(message: String?) {
        _state.update { it.copy(loading = false, error = message) }
    }
}