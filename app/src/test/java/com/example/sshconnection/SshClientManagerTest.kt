package com.example.sshconnection

import com.example.sshconnection.ssh.SshClientManager
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File

class SshClientManagerTest {

    @Test
    fun testDisconnectWithoutConnection() {
        val clientManager = SshClientManager()
        // Bağımsız bir bağlantı olmadan disconnect çağrıldığında çökmemeli
        clientManager.disconnect()
        assertFalse(clientManager.isConnected)
    }

    @Test
    fun testIsConnectedInitiallyFalse() {
        val clientManager = SshClientManager()
        assertFalse(clientManager.isConnected)
    }
}
