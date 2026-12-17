package com.kidskeeper.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kidskeeper.app.databinding.ActivityPinBinding

class PinActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPinBinding
    private var action: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        action = intent.getStringExtra("action") ?: ""

        binding.btnSubmitPin.setOnClickListener {
            val entered = binding.etPin.text?.toString()?.trim() ?: ""
            val correct = Prefs.getPin(this)

            if (entered == correct) {
                when (action) {
                    "stop_lock" -> {
                        Prefs.stopLock(this)
                        // Stop the foreground service
                        stopService(Intent(this, LockForegroundService::class.java))
                        Toast.makeText(this, "Lock stopped", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    "open_settings" -> {
                        startActivity(Intent(this, SettingsActivity::class.java))
                        finish()
                    }
                    else -> finish()
                }
            } else {
                binding.tvPinError.visibility = View.VISIBLE
                binding.tvPinError.text = "Incorrect PIN"
                binding.etPin.text?.clear()
            }
        }
    }
}
