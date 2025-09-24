package com.example.vibrationdetection

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.vibrationdetection.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    
    companion object {
        private const val TAG = "MainActivity"
    }
    
    private lateinit var binding: ActivityMainBinding
    private var isServiceRunning = false
    
    // 权限请求launcher
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.d(TAG, "通知权限已授予")
            startCameraMonitorService()
        } else {
            Log.w(TAG, "通知权限被拒绝")
            Toast.makeText(this, "需要通知权限来显示监控状态", Toast.LENGTH_LONG).show()
            // 即使没有通知权限也可以启动服务，但用户体验会差一些
            startCameraMonitorService()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        updateUI()
    }
    
    override fun onResume() {
        super.onResume()
        updateUI()
    }
    
    /**
     * 设置UI事件
     */
    private fun setupUI() {
        binding.btnToggleService.setOnClickListener {
            if (isServiceRunning) {
                stopCameraMonitorService()
            } else {
                checkPermissionsAndStartService()
            }
        }
        
        binding.btnTestVibration.setOnClickListener {
            testVibration()
        }
    }
    
    /**
     * 检查权限并启动服务
     */
    private fun checkPermissionsAndStartService() {
        // 检查Android 13+的通知权限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // 权限已授予
                    startCameraMonitorService()
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    // 显示权限说明
                    Toast.makeText(
                        this, 
                        "需要通知权限来显示相机监控状态，请在下个对话框中允许", 
                        Toast.LENGTH_LONG
                    ).show()
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                else -> {
                    // 直接请求权限
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            // Android 12及以下不需要通知权限
            startCameraMonitorService()
        }
    }
    
    /**
     * 启动相机监控服务
     */
    private fun startCameraMonitorService() {
        Log.i(TAG, "启动相机监控服务")
        
        val serviceIntent = Intent(this, CameraMonitorService::class.java).apply {
            action = CameraMonitorService.ACTION_START_MONITORING
        }
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
            
            isServiceRunning = true
            updateUI()
            Toast.makeText(this, "相机监控已启动", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e(TAG, "启动服务失败", e)
            Toast.makeText(this, "启动服务失败: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    /**
     * 停止相机监控服务
     */
    private fun stopCameraMonitorService() {
        Log.i(TAG, "停止相机监控服务")
        
        val serviceIntent = Intent(this, CameraMonitorService::class.java).apply {
            action = CameraMonitorService.ACTION_STOP_MONITORING
        }
        
        startService(serviceIntent)
        
        isServiceRunning = false
        updateUI()
        Toast.makeText(this, "相机监控已停止", Toast.LENGTH_SHORT).show()
    }
    
    /**
     * 测试震动功能
     */
    private fun testVibration() {
        Log.d(TAG, "测试震动")
        
        // 创建一个测试用的CameraWatch实例并直接触发震动
        val testWatch = TestCameraWatch(this)
        testWatch.triggerTestVibration()
        
        Toast.makeText(this, "震动测试完成", Toast.LENGTH_SHORT).show()
    }
    
    /**
     * 用于测试的CameraWatch子类
     */
    private class TestCameraWatch(context: Context) {
        private val cameraWatch = CameraWatch.from(context)
        
        fun triggerTestVibration() {
            // 通过创建一个具有公共测试方法的实例来测试震动
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            
            val timings = longArrayOf(0, 80, 60, 80, 60, 80)
            
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    Log.d(TAG, "使用 VibrationEffect 执行震动")
                    val effect = VibrationEffect.createWaveform(timings, -1)
                    vibrator?.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(80)
                }
            } catch (e: Exception) {
                Log.e(TAG, "震动测试失败", e)
            }
        }
        
        private val context = context.applicationContext
    }
    
    /**
     * 更新UI状态
     */
    private fun updateUI() {
        if (isServiceRunning) {
            binding.btnToggleService.text = "停止监控"
            binding.btnToggleService.setBackgroundColor(
                ContextCompat.getColor(this, android.R.color.holo_red_dark)
            )
            binding.tvStatus.text = "状态：正在监控相机"
            binding.tvStatus.setTextColor(
                ContextCompat.getColor(this, android.R.color.holo_green_dark)
            )
        } else {
            binding.btnToggleService.text = "开始监控"
            binding.btnToggleService.setBackgroundColor(
                ContextCompat.getColor(this, android.R.color.holo_green_dark)
            )
            binding.tvStatus.text = "状态：未监控"
            binding.tvStatus.setTextColor(
                ContextCompat.getColor(this, android.R.color.darker_gray)
            )
        }
    }
}
