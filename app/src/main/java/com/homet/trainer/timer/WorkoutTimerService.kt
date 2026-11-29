package com.homet.trainer.timer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.homet.trainer.MainActivity
import com.homet.trainer.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * 운동 타이머 포그라운드 서비스.
 *
 * 화면이 꺼지거나 다른 앱으로 가도 타이머·TTS가 이어지도록 프로세스를 살려 두고,
 * 알림에서 현재 동작·남은 시간을 보여 주며 [일시정지/계속]·[다음] 버튼을 제공한다.
 * 화면(Compose)이 [WorkoutTimerHub]에 올린 내용을 그대로 알림으로 그린다.
 */
class WorkoutTimerService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observeJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var foregroundStarted = false

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE_PAUSE -> WorkoutTimerHub.send(WorkoutTimerCommand.TOGGLE_PAUSE)
            ACTION_SKIP -> WorkoutTimerHub.send(WorkoutTimerCommand.SKIP)
            ACTION_START, null -> Unit
        }
        if (!foregroundStarted) {
            foregroundStarted = true
            acquireWakeLock()
            startForegroundSafely(WorkoutTimerHub.state.value ?: idleInfo())
        } else {
            notify(WorkoutTimerHub.state.value ?: idleInfo())
        }
        observe()
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        observeJob?.cancel()
        scope.cancel()
        releaseWakeLock()
        foregroundStarted = false
        super.onDestroy()
    }

    private fun observe() {
        if (observeJob != null) return
        var received = false
        observeJob = scope.launch {
            WorkoutTimerHub.state.collectLatest { info ->
                if (info == null) {
                    // 화면이 운동을 끝내고 알림 내용을 비우면 서비스를 내린다.
                    if (received) stopForegroundAndSelf()
                } else {
                    received = true
                    notify(info)
                }
            }
        }
    }

    private fun notify(info: WorkoutNotificationInfo) {
        if (!foregroundStarted) return
        runCatching { startForegroundSafely(info) }
    }

    private fun startForegroundSafely(info: WorkoutNotificationInfo) {
        val notification = buildNotification(info)
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        runCatching { ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type) }
    }

    private fun stopForegroundAndSelf() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        foregroundStarted = false
        releaseWakeLock()
        stopSelf()
    }

    private fun buildNotification(info: WorkoutNotificationInfo): Notification {
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val toggleLabel = if (info.paused) "계속" else "일시정지"
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_workout)
            .setContentTitle(info.title)
            .setContentText(info.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(info.body))
            .setContentIntent(openApp)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setProgress(100, info.progress, false)
            .addAction(0, toggleLabel, actionIntent(ACTION_TOGGLE_PAUSE, 1))
            .addAction(0, "다음", actionIntent(ACTION_SKIP, 2))
            .build()
    }

    private fun actionIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, WorkoutTimerService::class.java).setAction(action)
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "운동 타이머",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "운동 중 남은 시간과 다음 동작을 알려 줍니다"
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun acquireWakeLock() {
        val power = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
        val lock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "homet:workout-timer")
        runCatching {
            lock.setReferenceCounted(false)
            lock.acquire(MAX_WAKE_LOCK_MILLIS)
        }
        wakeLock = lock
    }

    private fun releaseWakeLock() {
        val lock = wakeLock ?: return
        wakeLock = null
        runCatching { if (lock.isHeld) lock.release() }
    }

    private fun idleInfo(): WorkoutNotificationInfo = WorkoutNotificationInfo(
        moveName = "홈트 코치",
        setIndex = 1,
        totalSets = 1,
        phase = TimerPhase.WORK
    )

    companion object {
        const val CHANNEL_ID = "homet_workout_timer"
        const val NOTIFICATION_ID = 4102
        const val ACTION_START = "com.homet.trainer.action.START_TIMER"
        const val ACTION_TOGGLE_PAUSE = "com.homet.trainer.action.TOGGLE_PAUSE"
        const val ACTION_SKIP = "com.homet.trainer.action.SKIP"
        private const val MAX_WAKE_LOCK_MILLIS = 3L * 60 * 60 * 1000

        /** 운동 화면이 뜨면 서비스를 올린다(알림 권한이 없어도 타이머는 계속 돈다). */
        fun start(context: Context) {
            val intent = Intent(context, WorkoutTimerService::class.java).setAction(ACTION_START)
            runCatching { ContextCompat.startForegroundService(context, intent) }
        }

        /** 운동 화면이 사라지면 서비스를 내린다. */
        fun stop(context: Context) {
            WorkoutTimerHub.publish(null)
            runCatching { context.stopService(Intent(context, WorkoutTimerService::class.java)) }
        }
    }
}
