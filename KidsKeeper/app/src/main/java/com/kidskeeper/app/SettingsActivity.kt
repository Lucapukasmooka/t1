package com.kidskeeper.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kidskeeper.app.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnChangePin.setOnClickListener {
            val current = binding.etCurrentPin.text?.toString()?.trim() ?: ""
            val newPin = binding.etNewPin.text?.toString()?.trim() ?: ""

            if (current != Prefs.getPin(this)) {
                Toast.makeText(this, "Current PIN is incorrect", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPin.length < 4) {
                Toast.makeText(this, "New PIN must be at least 4 digits", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Prefs.setPin(this, newPin)
            Toast.makeText(this, "PIN changed successfully", Toast.LENGTH_SHORT).show()
            binding.etCurrentPin.text?.clear()
            binding.etNewPin.text?.clear()
        }
    }
}
