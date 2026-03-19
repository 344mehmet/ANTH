package com.example.sshconnection

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sshconnection.ui.SshViewModel
import com.example.sshconnection.ui.theme.*
import java.io.File

class SshViewModelFactory(private val filesDir: File) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SshViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SshViewModel(filesDir) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SSHConnectionAppTheme {
                MainScreen(viewModel(factory = SshViewModelFactory(filesDir)))
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: SshViewModel) {
    val uiState by viewModel.uiState
    var hostname by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var command by remember { mutableStateOf("") }
    
    // Server state
    var serverUser by remember { mutableStateOf("admin") }
    var serverPass by remember { mutableStateOf("1234") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // Yerel Sunucu Bölümü
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Yerel SSH Sunucusu", style = MaterialTheme.typography.titleLarge)
                    Text(text = if (uiState.isServerRunning) "Durum: Çalışıyor (Port: 2222)" else "Durum: Durduruldu")
                    Spacer(modifier = Modifier.height(8.dp))
                    if (!uiState.isServerRunning) {
                        val context = androidx.compose.ui.platform.LocalContext.current
                        TextField(value = serverUser, onValueChange = { serverUser = it }, label = { Text("Sunucu Kullanıcı") })
                        TextField(value = serverPass, onValueChange = { serverPass = it }, label = { Text("Sunucu Şifre") })
                        Button(onClick = { viewModel.startServer(context, serverUser, serverPass) }) {
                            Text("Sunucuyu Başlat")
                        }
                    } else {
                        val context = androidx.compose.ui.platform.LocalContext.current
                        Button(onClick = { viewModel.stopServer(context) }) {
                            Text("Sunucuyu Durdur")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(24.dp))

            // Client Section
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!uiState.isConnected) {
                    Text(text = "Uzak SSH Bağlantısı", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    TextField(value = hostname, onValueChange = { hostname = it }, label = { Text("Sunucu IP") })
                    TextField(value = username, onValueChange = { username = it }, label = { Text("Kullanıcı Adı") })
                    TextField(value = password, onValueChange = { password = it }, label = { Text("Şifre") })
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.connect(hostname, 22, username, password) }, enabled = !uiState.isLoading) {
                        Text(if (uiState.isLoading) "Bağlanıyor..." else "Bağlan")
                    }
                } else {
                    Text(text = "Bağlı: $hostname", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        color = Color.Black,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = uiState.output,
                            color = TechAccent,
                            modifier = Modifier.padding(8.dp).verticalScroll(rememberScrollState()),
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextField(value = command, onValueChange = { command = it }, modifier = Modifier.weight(1f), label = { Text("Komut") })
                        Button(onClick = { viewModel.execute(command) }, modifier = Modifier.padding(start = 8.dp)) {
                            Text("Gönder")
                        }
                    }
                    Button(onClick = { viewModel.disconnect() }, modifier = Modifier.padding(top = 16.dp)) {
                        Text("Bağlantıyı Kes")
                    }
                }
            }
            
            if (uiState.isConnected) {
                Spacer(modifier = Modifier.height(16.dp))
                FileExplorer(viewModel = viewModel)
            }
            
            uiState.error?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
fun FileExplorer(viewModel: SshViewModel) {
    val uiState by viewModel.uiState
    
    LaunchedEffect(Unit) {
        viewModel.listLocalFiles()
        viewModel.listRemoteFiles()
    }

    Column {
        Text(text = "Dosya Yöneticisi (SFTP)", style = MaterialTheme.typography.titleLarge)
        Row(modifier = Modifier.fillMaxWidth()) {
            // Local Files
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Yerel", style = MaterialTheme.typography.titleSmall)
                uiState.localFiles.forEach { file ->
                    Text(
                        text = file.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    )
                }
            }
            // Remote Files
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Uzak", style = MaterialTheme.typography.titleSmall)
                uiState.remoteFiles.forEach { fileName ->
                    Text(
                        text = fileName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    )
                }
            }
        }
        Text(text = "(Yakında: Sürükle-Bırak veya Seç-Yükle desteği eklenecektir.)", style = MaterialTheme.typography.bodySmall)
    }
}
