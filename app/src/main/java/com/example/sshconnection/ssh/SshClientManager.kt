package com.example.sshconnection.ssh

import net.schmizz.sshj.SSHClient
import net.schmizz.sshj.transport.verification.PromiscuousVerifier
import net.schmizz.sshj.sftp.SFTPClient
import java.io.File
import java.io.IOException

class SshClientManager {
    private val client = SSHClient()

    init {
        // Güvenlik uyarısı: Gerçek uygulamada anahtar doğrulaması yapılmalıdır.
        // Test amaçlı tüm anahtarları kabul ediyoruz.
        client.addHostKeyVerifier(PromiscuousVerifier())
    }

    fun connect(hostname: String, port: Int = 22, username: String, password: String): Boolean {
        return try {
            client.connect(hostname, port)
            client.authPassword(username, password)
            client.isConnected && client.isAuthenticated
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    fun executeCommand(command: String): String {
        if (!client.isConnected) return "Bağlantı yok."
        
        return try {
            val session = client.startSession()
            val cmd = session.exec(command)
            // UTF-8 karakter desteği ve akış yönetimi
            val output = cmd.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            cmd.join()
            session.close()
            output
        } catch (e: IOException) {
            e.printStackTrace()
            "Hata: ${e.message}"
        }
    }

    fun uploadFile(localPath: String, remotePath: String): Boolean {
        if (!client.isConnected) return false
        return try {
            val sftp = client.newSFTPClient()
            sftp.put(localPath, remotePath)
            sftp.close()
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    fun downloadFile(remotePath: String, localPath: String): Boolean {
        if (!client.isConnected) return false
        return try {
            val sftp = client.newSFTPClient()
            sftp.get(remotePath, localPath)
            sftp.close()
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    fun listFiles(remotePath: String): List<String> {
        if (!client.isConnected) return emptyList()
        return try {
            val sftp = client.newSFTPClient()
            val files = sftp.ls(remotePath).map { it.name }
            sftp.close()
            files
        } catch (e: IOException) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun disconnect() {
        try {
            if (client.isConnected) {
                client.disconnect()
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}
