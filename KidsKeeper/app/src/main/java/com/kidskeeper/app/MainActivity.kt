package com.kidskeeper.app

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kidskeeper.app.databinding.ActivityMainBinding
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            updateStatus()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnEnableAccessibility.setOnClickListener {
            openAccessibilitySettings()
        }

        binding.btnEnableAdmin.setOnClickListener {
            requestDeviceAdmin()
        }

        binding.btnStartLock.setOnClickListener {
            startLock()
        }

        binding.btnStopLock.setOnClickListener {
            // Require PIN to stop
            val intent = Intent(this, PinActivity::class.java)
            intent.putExtra("action", "stop_lock")
            startActivity(intent)
        }

        binding.btnSettings.setOnClickListener {
            val intent = Intent(this, PinActivity::class.java)
            intent.putExtra("action", "open_settings")
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
        handler.post(updateRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateRunnable)
    }

    private fun updateStatus() {
        val active = Prefs.isLockActive(this)
        binding.tvStatus.text = if (active) "Status: ACTIVE" else "Status: Inactive"
        binding.tvStatus.setTextColor(
            if (active) 0xFF2E7D32.toInt() else 0xFFC62828.toInt()
        )

        if (active) {
            val remaining = Prefs.getRemainingMillis(this)
            val hours = TimeUnit.MILLISECONDS.toHours(remaining)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(remaining) % 60
            val seconds = TimeUnit.MILLISECONDS.toSeconds(remaining) % 60
            binding.tvRemaining.text = "Time left: %02d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            binding.tvRemaining.text = ""
        }

        // Permission status
        val accessibilityEnabled = isAccessibilityServiceEnabled()
        binding.tvAccessibilityStatus.text = if (accessibilityEnabled) {
            "Accessibility: Enabled ✓"
        } else {
            "Accessibility: Not enabled ✗"
        }

        val adminEnabled = isDeviceAdminEnabled()
        binding.tvAdminStatus.text = if (adminEnabled) {
            "Device Admin: Enabled ✓"
        } else {
            "Device Admin: Not enabled ✗"
        }
    }

    private fun startLock() {
        if (!isAccessibilityServiceEnabled()) {
            Toast.makeText(this, "Please enable Accessibility Service first", Toast.LENGTH_LONG).show()
            return
        }

        val hoursText = binding.etHours.text?.toString()?.trim() ?: "0"
        val minutesText = binding.etMinutes.text?.toString()?.trim() ?: "0"

        val hours = hoursText.toIntOrNull() ?: 0
        val minutes = minutesText.toIntOrNull() ?: 0

        if (hours == 0 && minutes == 0) {
            Toast.makeText(this, "Please set a duration greater than 0", Toast.LENGTH_SHORT).show()
            return
        }

        val durationMillis = TimeUnit.HOURS.toMillis(hours.toLong()) +
                TimeUnit.MINUTES.toMillis(minutes.toLong())

        Prefs.startLock(this, durationMillis)

        // Start foreground service for better persistence
        val serviceIntent = Intent(this, LockForegroundService::class.java)
        startForegroundService(serviceIntent)

        // Also try to open Samsung Kids immediately
        try {
            val launchIntent = packageManager.getLaunchIntentForPackage("com.sec.android.app.kidshome")
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(launchIntent)
            }
        } catch (_: Exception) { }

        Toast.makeText(this, "Lock started", Toast.LENGTH_SHORT).show()
        updateStatus()
    }

    private fun openAccessibilitySettings() {
        try {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            startActivity(intent)
            Toast.makeText(this, "Find “KidsKeeper” and turn it ON", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Could not open Accessibility settings", Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestDeviceAdmin() {
        val component = ComponentName(this, KidsDeviceAdminReceiver::class.java)
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, component)
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "KidsKeeper needs Device Admin to make itself harder to uninstall while the lock is active.")
        }
        startActivity(intent)
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val expected = ComponentName(this, KidsAccessibilityService::class.java).flattenToString()
        return enabledServices.contains(expected)
    }

    private fun isDeviceAdminEnabled(): Boolean {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val component = ComponentName(this, KidsDeviceAdminReceiver::class.java)
        return dpm.isAdminActive(component)
    }
}
