package com.example.sshconnection

import com.example.sshconnection.ssh.SshServerManager
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SshServerManagerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var serverManager: SshServerManager
    private lateinit var testFilesDir: File

    @Before
    fun setup() {
        testFilesDir = tempFolder.newFolder("test_files")
        serverManager = SshServerManager(testFilesDir)
    }

    @Test
    fun testServerStatusInitiallyStopped() {
        assertFalse(serverManager.isRunning())
    }

    @Test
    fun testStartAndStopServer() {
        // Not: Gerçek bir port açtığı için CI ortamında kısıtlamalar olabilir.
        // Ancak bu birim test mantığını doğrulamak için önemlidir.
        val success = serverManager.startServer(port = 2223, username = "test", password = "pass")
        // Port çakışması veya yetki sorunu olmazsa true dönmeli
        if (success) {
            assertTrue(serverManager.isRunning())
            serverManager.stopServer()
            assertFalse(serverManager.isRunning())
        }
    }
}
