package com.example.sshconnection.ssh

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import java.io.File

/**
 * SSH Sunucusunu arka planda çalıştıran Foreground Service.
 * Android 14+ uyumluluğu için connectedDevice tipi kullanır.
 */
class SshServerService : Service() {
    private lateinit var serverManager: SshServerManager
    private val CHANNEL_ID = "SshServerChannel"

    override fun onCreate() {
        super.onCreate()
        serverManager = SshServerManager(filesDir)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val user = intent?.getStringExtra("USER") ?: "admin"
        val pass = intent?.getStringExtra("PASS") ?: "1234"
        
        val notification = createNotification("SSH Sunucusu Çalışıyor")
        startForeground(1, notification)
        
        serverManager.startServer(2222, user, pass)
        
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        serverManager.stopServer()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "SSH Server Service Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    private fun createNotification(content: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("ANTH SSH")
            .setContentText(content)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
    }
}
