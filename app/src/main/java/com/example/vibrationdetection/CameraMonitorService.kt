package com.example.vibrationdetection

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat

class CameraMonitorService : Service() {
    
    companion object {
        private const val TAG = "CameraMonitorService"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "camera_monitor_channel"
        private const val CHANNEL_NAME = "相机监控服务"
        
        const val ACTION_START_MONITORING = "start_monitoring"
        const val ACTION_STOP_MONITORING = "stop_monitoring"
    }
    
    private lateinit var cameraWatch: CameraWatch
    private lateinit var notificationManager: NotificationManager
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "服务创建")
        
        cameraWatch = CameraWatch.from(this)
        notificationManager = getSystemService(NotificationManager::class.java)
        
        createNotificationChannel()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "收到启动命令: ${intent?.action}")
        
        when (intent?.action) {
            ACTION_START_MONITORING -> {
                startMonitoring()
            }
            ACTION_STOP_MONITORING -> {
                stopMonitoring()
            }
            else -> {
                // 默认启动监控
                startMonitoring()
            }
        }
        
        // 如果服务被系统杀死，尝试重启
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
    
    override fun onDestroy() {
        Log.d(TAG, "服务销毁")
        cameraWatch.stopListening()
        super.onDestroy()
    }
    
    /**
     * 开始监控相机
     */
    private fun startMonitoring() {
        Log.i(TAG, "开始相机监控")
        
        // 启动前台服务
        val notification = createNotification("正在监控相机使用情况")
        startForeground(NOTIFICATION_ID, notification)
        
        // 开始监听相机
        cameraWatch.startListening()
        
        // 更新通知
        updateNotification("相机监控已启动")
    }
    
    /**
     * 停止监控相机
     */
    private fun stopMonitoring() {
        Log.i(TAG, "停止相机监控")
        
        cameraWatch.stopListening()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }
    
    /**
     * 创建通知渠道（Android 8.0+）
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "用于显示相机监控服务状态"
                setShowBadge(false)
                setSound(null, null)
            }
            
            notificationManager.createNotificationChannel(channel)
            Log.d(TAG, "通知渠道已创建")
        }
    }
    
    /**
     * 创建通知
     */
    private fun createNotification(content: String): Notification {
        // 点击通知打开主界面
        val mainIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val mainPendingIntent = PendingIntent.getActivity(
            this, 0, mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // 停止服务的操作
        val stopIntent = Intent(this, CameraMonitorService::class.java).apply {
            action = ACTION_STOP_MONITORING
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 1, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("相机监控")
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_camera_notification)
            .setContentIntent(mainPendingIntent)
            .addAction(R.drawable.ic_stop, "停止", stopPendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }
    
    /**
     * 更新通知内容
     */
    private fun updateNotification(content: String) {
        val notification = createNotification(content)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}
