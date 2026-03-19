package com.example.sshconnection.ssh

import org.apache.sshd.server.SshServer
import org.apache.sshd.server.keypair.SimpleGeneratorHostKeyProvider
import org.apache.sshd.server.shell.ProcessShellFactory
import java.io.File
import java.io.IOException

/**
 * Android için SSH Sunucusu yöneticisi.
 * Apache MINA SSHD kütüphanesini kullanır.
 */
class SshServerManager(private val filesDir: File) {
    private var sshd: SshServer? = null

    fun startServer(port: Int = 2222, username: String, password: String): Boolean {
        return try {
            sshd = SshServer.setUpDefaultServer().apply {
                this.port = port
                // Host key üretimi ve saklanması
                keyPairProvider = SimpleGeneratorHostKeyProvider(File(filesDir, "hostkey.ser").toPath())
                
                // Basit şifre doğrulaması (Gerçek projede SecureStorage kullanılmalıdır)
                setPasswordAuthenticator { u, p, _ ->
                    u == username && p == password
                }
                
                // Kabuk desteği: Android emülatör veya fiziksel cihaz kabuğuna erişim sağlar.
                // NOT: Gerçek bir uygulamada SELinux ve yetki kısıtlamaları nedeniyle kısıtlı bir kabuk sunulmalıdır.
                shellFactory = ProcessShellFactory("/system/bin/sh", "-i")
            }
            sshd?.start()
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    fun stopServer() {
        try {
            sshd?.stop()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun isRunning(): Boolean {
        return sshd?.isOpen ?: false
    }
}
