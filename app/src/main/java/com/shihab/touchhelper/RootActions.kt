package com.shihab.touchhelper

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

object RootActions {
    data class Result(val ok: Boolean, val output: String = "", val error: String = "")

    suspend fun run(command: String): Result = withContext(Dispatchers.IO) {
        try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", command))
            val out = BufferedReader(InputStreamReader(process.inputStream)).readText().trim()
            val err = BufferedReader(InputStreamReader(process.errorStream)).readText().trim()
            val code = process.waitFor()
            if (code == 0) Result(true, out, err) else Result(false, out, err.ifEmpty { "exit $code" })
        } catch (e: Exception) {
            Result(false, error = e.message ?: "root command failed")
        }
    }

    suspend fun getBrightness(): Int? {
        val r = run("settings get system screen_brightness")
        return r.output.trim().toIntOrNull()
    }

    suspend fun setBrightness(value: Int): Result {
        val v = value.coerceIn(0, 255)
        val r = run("settings put system screen_brightness_mode 0; settings put system screen_brightness $v")
        return if (r.ok) Result(true, v.toString()) else r
    }

    suspend fun changeBrightness(delta: Int): Result {
        val current = getBrightness() ?: 120
        return setBrightness(current + delta)
    }

    suspend fun expandQuickSettings(): Result = run("cmd statusbar expand-settings")
    suspend fun expandNotifications(): Result = run("cmd statusbar expand-notifications")
    suspend fun collapsePanels(): Result = run("cmd statusbar collapse")

    suspend fun isAutoRotateEnabled(): Boolean {
        val r = run("settings get system accelerometer_rotation")
        return r.output.trim() == "1"
    }

    suspend fun toggleAutoRotate(): Result {
        val enabled = isAutoRotateEnabled()
        val next = if (enabled) 0 else 1
        val r = run("settings put system accelerometer_rotation $next")
        return if (r.ok) Result(true, if (next == 1) "on" else "off") else r
    }
}
