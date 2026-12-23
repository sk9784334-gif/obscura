package com.obscura.agenthub

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import java.io.File

class EngineService : Service() {
    private var proc: Process? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopEngine()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_RESTART -> {
                stopEngine()
                startForeground(NOTIF_ID, buildNotification("Obscura engine starting"))
                startEngine()
                return START_STICKY
            }
            else -> {
                startForeground(NOTIF_ID, buildNotification("Obscura engine starting"))
                if (proc?.isAlive != true) startEngine()
                return START_STICKY
            }
        }
    }

    private fun startEngine() {
        val nativeDir = applicationInfo.nativeLibraryDir
        val bin = File(nativeDir, "libobscura.so")
        val log = File(filesDir, "engine.log")
        if (!bin.exists()) {
            writeStatus("error: engine binary missing at ${bin.absolutePath}")
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return
        }
        try {
            val pb = ProcessBuilder(
                bin.absolutePath, "--stealth", "mcp", "--http", "--host", "127.0.0.1", "--port", "8080"
            )
            pb.directory(filesDir)
            pb.environment()["LD_LIBRARY_PATH"] = nativeDir
            pb.environment()["HOME"] = filesDir.absolutePath
            pb.environment()["TMPDIR"] = cacheDir.absolutePath
            pb.redirectErrorStream(true)
            pb.redirectOutput(ProcessBuilder.Redirect.appendTo(log))
            proc = pb.start()
            writeStatus("running: 127.0.0.1:8080 (stealth on)")
            getSystemService(NotificationManager::class.java)
                .notify(NOTIF_ID, buildNotification("Obscura engine running · 127.0.0.1:8080"))
        } catch (e: Exception) {
            writeStatus("error: ${e.message}")
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun stopEngine() {
        proc?.destroy()
        proc?.waitFor()
        proc = null
        writeStatus("stopped")
    }

    private fun writeStatus(text: String) {
        File(filesDir, "engine.status").writeText(text)
    }

    private fun buildNotification(text: String): Notification {
        val channelId = "obscura_engine"
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(channelId, "Obscura Engine", NotificationManager.IMPORTANCE_LOW)
        )
        return Notification.Builder(this, channelId)
            .setContentTitle("Obscura")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        stopEngine()
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.obscura.agenthub.STOP_ENGINE"
        const val ACTION_RESTART = "com.obscura.agenthub.RESTART_ENGINE"
        private const val NOTIF_ID = 1
    }
}
