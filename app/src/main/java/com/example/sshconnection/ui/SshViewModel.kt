package com.example.sshconnection.ui

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sshconnection.ssh.SshClientManager
import com.example.sshconnection.ssh.SshServerManager
import com.example.sshconnection.ssh.SshServerService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

data class SshUiState(
    val isConnected: Boolean = false,
    val isServerRunning: Boolean = false,
    val isLoading: Boolean = false,
    val output: String = "",
    val localFiles: List<File> = emptyList(),
    val remoteFiles: List<String> = emptyList(),
    val error: String? = null
)

class SshViewModel(private val filesDir: File) : ViewModel() {
    private val clientManager = SshClientManager()
    private val serverManager = SshServerManager(filesDir)
    
    private val _uiState = mutableStateOf(SshUiState())
    val uiState: State<SshUiState> = _uiState

    fun connect(hostname: String, port: Int = 22, username: String, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val success = clientManager.connect(hostname, port, username, password)
            _uiState.value = _uiState.value.copy(
                isConnected = success,
                isLoading = false,
                error = if (success) null else "Bağlantı hatası oluştu."
            )
        }
    }

    fun execute(command: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = clientManager.executeCommand(command)
            _uiState.value = _uiState.value.copy(
                output = result,
                isLoading = false
            )
        }
    }

    fun disconnect() {
        viewModelScope.launch(Dispatchers.IO) {
            clientManager.disconnect()
            _uiState.value = SshUiState()
        }
    }

    fun listLocalFiles() {
        val files = filesDir.listFiles()?.toList() ?: emptyList()
        _uiState.value = _uiState.value.copy(localFiles = files)
    }

    fun listRemoteFiles(path: String = ".") {
        viewModelScope.launch(Dispatchers.IO) {
            if (!clientManager.isConnected) return@launch
            val files = clientManager.listFiles(path)
            _uiState.value = _uiState.value.copy(remoteFiles = files)
        }
    }

    fun startServer(context: android.content.Context, username: String, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val intent = android.content.Intent(context, SshServerService::class.java).apply {
                putExtra("USER", username)
                putExtra("PASS", password)
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            _uiState.value = _uiState.value.copy(isServerRunning = true)
        }
    }

    fun stopServer(context: android.content.Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val intent = android.content.Intent(context, SshServerService::class.java)
            context.stopService(intent)
            _uiState.value = _uiState.value.copy(isServerRunning = false)
        }
    }

    override fun onCleared() {
        super.onCleared()
        clientManager.disconnect()
        serverManager.stopServer()
    }
}
