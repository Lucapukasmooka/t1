package com.kidskeeper.app

import android.content.Context
import android.content.SharedPreferences

object Prefs {
    private const val PREFS_NAME = "kids_keeper_prefs"
    private const val KEY_PIN = "pin"
    private const val KEY_LOCK_ACTIVE = "lock_active"
    private const val KEY_LOCK_END_TIME = "lock_end_time"

    private fun prefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getPin(context: Context): String {
        return prefs(context).getString(KEY_PIN, "1234") ?: "1234"
    }

    fun setPin(context: Context, pin: String) {
        prefs(context).edit().putString(KEY_PIN, pin).apply()
    }

    fun isLockActive(context: Context): Boolean {
        val endTime = prefs(context).getLong(KEY_LOCK_END_TIME, 0L)
        val active = prefs(context).getBoolean(KEY_LOCK_ACTIVE, false)
        return active && System.currentTimeMillis() < endTime
    }

    fun getLockEndTime(context: Context): Long {
        return prefs(context).getLong(KEY_LOCK_END_TIME, 0L)
    }

    fun startLock(context: Context, durationMillis: Long) {
        val endTime = System.currentTimeMillis() + durationMillis
        prefs(context).edit()
            .putBoolean(KEY_LOCK_ACTIVE, true)
            .putLong(KEY_LOCK_END_TIME, endTime)
            .apply()
    }

    fun stopLock(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_LOCK_ACTIVE, false)
            .putLong(KEY_LOCK_END_TIME, 0L)
            .apply()
    }

    fun getRemainingMillis(context: Context): Long {
        val end = getLockEndTime(context)
        val remaining = end - System.currentTimeMillis()
        return if (remaining > 0) remaining else 0L
    }
}
