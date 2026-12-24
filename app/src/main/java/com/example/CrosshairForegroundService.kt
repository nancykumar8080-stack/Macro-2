package com.example

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class CrosshairForegroundService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var repository: CrosshairSettingsRepository
    private var crosshairView: CrosshairView? = null
    private var overlayParams: WindowManager.LayoutParams? = null
    private var isForegroundStarted = false

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(serviceJob + Dispatchers.Main.immediate)
    private var collectJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        repository = CrosshairSettingsRepository.getInstance(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopOverlayAndService()
                return START_NOT_STICKY
            }
            ACTION_START, null -> {
                if (!Settings.canDrawOverlays(this)) {
                    repository.setOverlayRunning(false)
                    stopSelf()
                    return START_NOT_STICKY
                }
                startAsForeground()
                showCrosshairOverlay()
                observeSettingsLive()
                repository.setOverlayRunning(true)
            }
        }
        return START_STICKY
    }

    private fun startAsForeground() {
        if (isForegroundStarted) return
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        isForegroundStarted = true
    }

    private fun showCrosshairOverlay() {
        if (crosshairView != null) return
        val initial = repository.settings.value
        val density = resources.displayMetrics.density
        val sizePx = (initial.overlaySizeDp * density).toInt()
        val view = CrosshairView(this).apply { applySettings(initial) }
        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
            x = (initial.offsetXDp * density).toInt()
            y = (initial.offsetYDp * density).toInt()
        }
        try {
            windowManager.addView(view, params)
            crosshairView = view
            overlayParams = params
        } catch (_: Exception) {
            repository.setOverlayRunning(false)
            stopSelf()
        }
    }

    private fun observeSettingsLive() {
        if (collectJob?.isActive == true) return
        collectJob = serviceScope.launch {
            repository.settings
                .collectLatest { applySettingsToOverlay(it) }
        }
    }

    private fun applySettingsToOverlay(settings: CrosshairSettings) {
        val view = crosshairView ?: return
        val params = overlayParams ?: return
        view.applySettings(settings)
        val density = resources.displayMetrics.density
        val newSizePx = (settings.overlaySizeDp * density).toInt()
        val newX = (settings.offsetXDp * density).toInt()
        val newY = (settings.offsetYDp * density).toInt()
        if (params.width != newSizePx || params.height != newSizePx || params.x != newX || params.y != newY) {
            params.width = newSizePx
            params.height = newSizePx
            params.x = newX
            params.y = newY
            try {
                windowManager.updateViewLayout(view, params)
            } catch (_: IllegalArgumentException) {
            }
        }
    }

    private fun stopOverlayAndService() {
        collectJob?.cancel()
        collectJob = null
        removeOverlayView()
        repository.setOverlayRunning(false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        isForegroundStarted = false
        stopSelf()
    }

    private fun removeOverlayView() {
        crosshairView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: IllegalArgumentException) {
            }
        }
        crosshairView = null
        overlayParams = null
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, CrosshairForegroundService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title_active))
            .setContentText(getString(R.string.notification_text_active))
            .setSmallIcon(R.drawable.ic_crosshair_notif)
            .setContentIntent(openIntent)
            .addAction(0, getString(R.string.notification_action_stop), stopIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_description)
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        collectJob?.cancel()
        serviceJob.cancel()
        removeOverlayView()
        repository.setOverlayRunning(false)
        isForegroundStarted = false
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "crosshair_overlay_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "com.example.action.START_CROSSHAIR"
        const val ACTION_STOP = "com.example.action.STOP_CROSSHAIR"

        fun start(context: Context) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, CrosshairForegroundService::class.java).apply { action = ACTION_START }
            )
        }

        fun stop(context: Context) {
            context.startService(
                Intent(context, CrosshairForegroundService::class.java).apply { action = ACTION_STOP }
            )
        }
    }
}
