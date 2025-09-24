package com.example.vibrationdetection

import android.content.Context
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.core.content.ContextCompat
import java.util.Collections

class CameraWatch private constructor(private val context: Context) {
    companion object {
        private const val TAG = "CameraWatch"
        
        fun from(context: Context) = CameraWatch(context.applicationContext)
    }
    
    private val cameraManager = context.getSystemService(CameraManager::class.java)
    private val mainExecutor = ContextCompat.getMainExecutor(context)

    // 记录当前"被占用"的相机集合
    private val busyCameras = Collections.synchronizedSet(mutableSetOf<String>())
    
    private var isListening = false

    private val availabilityCallback = object : CameraManager.AvailabilityCallback() {
        override fun onCameraUnavailable(cameraId: String) {
            Log.d(TAG, "相机 $cameraId 变为不可用")
            val wasEmpty = busyCameras.isEmpty()
            busyCameras.add(cameraId)
            
            // 从0个相机被占用变为有相机被占用时，触发震动
            if (wasEmpty && busyCameras.isNotEmpty()) {
                Log.i(TAG, "检测到相机启动，触发震动")
                vibrateTriple()
            }
        }

        override fun onCameraAvailable(cameraId: String) {
            Log.d(TAG, "相机 $cameraId 变为可用")
            busyCameras.remove(cameraId)
        }
    }

    /**
     * 开始监听相机可用性
     */
    fun startListening() {
        if (isListening) {
            Log.w(TAG, "已经在监听中，忽略重复启动")
            return
        }
        
        try {
            cameraManager.registerAvailabilityCallback(mainExecutor, availabilityCallback)
            isListening = true
            Log.i(TAG, "开始监听相机可用性")
        } catch (e: Exception) {
            Log.e(TAG, "注册相机监听失败", e)
        }
    }

    /**
     * 停止监听相机可用性
     */
    fun stopListening() {
        if (!isListening) {
            Log.w(TAG, "未在监听中，忽略停止操作")
            return
        }
        
        try {
            cameraManager.unregisterAvailabilityCallback(availabilityCallback)
            busyCameras.clear()
            isListening = false
            Log.i(TAG, "停止监听相机可用性")
        } catch (e: Exception) {
            Log.e(TAG, "注销相机监听失败", e)
        }
    }

    /**
     * 执行三次震动
     * 震动模式：震动80ms -> 停60ms -> 震动80ms -> 停60ms -> 震动80ms
     */
    private fun vibrateTriple() {
        try {
            // 震动时间数组：延迟0ms，震动80ms，间隔60ms，震动80ms，间隔60ms，震动80ms
            val timings = longArrayOf(0, 80, 60, 80, 60, 80)
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Android 12+ 使用 VibratorManager
                val vibratorManager = context.getSystemService(VibratorManager::class.java)
                vibratorManager?.defaultVibrator?.vibrate(
                    VibrationEffect.createWaveform(timings, -1)
                )
                Log.d(TAG, "使用 VibratorManager 执行震动")
            } else {
                // Android 12以下使用传统 Vibrator
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    // Android 8+ 支持 VibrationEffect
                    val effect = VibrationEffect.createWaveform(timings, -1)
                    vibrator.vibrate(effect)
                    Log.d(TAG, "使用 VibrationEffect 执行震动")
                } else {
                    // Android 8以下使用简单震动
                    vibrator.vibrate(80)
                    Log.d(TAG, "使用简单震动模式")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "执行震动失败", e)
        }
    }
    
    /**
     * 获取当前监听状态
     */
    fun isListening(): Boolean = isListening
    
    /**
     * 获取当前被占用的相机数量
     */
    fun getBusyCameraCount(): Int = busyCameras.size
}
