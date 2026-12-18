package com.example.widget

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import android.view.KeyEvent

/**
 * Direct-first, Play-Policy compliant hardware & connectivity controls launcher.
 *
 * - Wi-Fi: Directly toggles ON/OFF via WifiManager on Android 9 and below; on Android 10+ (where
 *   Google OS restricts silent third-party Wi-Fi switching), launches the native floating
 *   1-tap Wi-Fi bottom sheet overlay (`Settings.Panel.ACTION_WIFI`) without opening full Settings.
 * - Bluetooth: Launches Android's native 1-tap `ACTION_REQUEST_ENABLE` overlay when Bluetooth is OFF
 *   so 1 tap turns Bluetooth ON right over your screen; opens Bluetooth sheet when already ON.
 * - Internet: Opens Android's native floating 1-tap Internet connectivity bottom sheet
 *   (`Settings.Panel.ACTION_INTERNET_CONNECTIVITY`) for instant Wi-Fi + Mobile Data switching.
 * - Audio / Buds: Directly toggles Media Mute/Unmute and shows Android's native in-place Volume HUD
 *   or dispatches Play/Pause directly via `AudioManager` with zero Settings navigation.
 */
object SystemControlsLauncher {

    /**
     * Toggles Wi-Fi directly where Android OS allows (< API 29), or opens the native floating
     * 1-tap Wi-Fi toggle sheet on Android 10+.
     * Returns a short status message for in-app feedback.
     */
    @Suppress("DEPRECATION")
    fun toggleOrOpenWifi(context: Context): String {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        if (wm != null && Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            val target = !wm.isWifiEnabled
            val ok = runCatching { wm.setWifiEnabled(target) }.getOrDefault(false)
            if (ok) {
                return if (target) "Wi-Fi turned ON" else "Wi-Fi turned OFF"
            }
        }
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_WIFI)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }
        launchSafely(context, intent, Intent(Settings.ACTION_WIFI_SETTINGS))
        return "Opened quick Wi-Fi toggle panel"
    }

    /**
     * Opens Android's native floating Internet bottom sheet (Wi-Fi + Cellular 1-tap toggle).
     */
    fun toggleOrOpenInternet(context: Context): String {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
            Intent(Settings.ACTION_WIRELESS_SETTINGS)
        }
        launchSafely(context, intent, Intent(Settings.ACTION_WIRELESS_SETTINGS))
        return "Opened quick Internet toggle panel"
    }

    /**
     * When Bluetooth is OFF, pops Android's native 1-tap "Turn on Bluetooth" dialog right over
     * the current screen. When already ON, opens Bluetooth controls to switch off or manage Buds.
     */
    fun toggleOrOpenBluetooth(context: Context): String {
        val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val isEnabled = runCatching { bm?.adapter?.isEnabled == true }.getOrDefault(false)
        if (!isEnabled && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            val enableIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            val launched = launchSafelyResult(context, enableIntent)
            if (launched) {
                return "Tap Allow to turn Bluetooth ON"
            }
        }
        launchSafely(context, Intent(Settings.ACTION_BLUETOOTH_SETTINGS), Intent(Settings.ACTION_SETTINGS))
        return if (isEnabled) "Bluetooth is ON — opened quick controls" else "Opened Bluetooth controls"
    }

    /**
     * Directly toggles media mute/unmute AND surfaces Android's native floating Volume HUD in place
     * without leaving your current screen.
     */
    fun toggleMuteWithVolumeHud(context: Context): String {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        if (am != null) {
            val toggled = runCatching {
                val curVol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
                if (curVol > 0) {
                    am.adjustStreamVolume(
                        AudioManager.STREAM_MUSIC,
                        AudioManager.ADJUST_MUTE,
                        AudioManager.FLAG_SHOW_UI
                    )
                    "Media audio muted"
                } else {
                    am.adjustStreamVolume(
                        AudioManager.STREAM_MUSIC,
                        AudioManager.ADJUST_UNMUTE,
                        AudioManager.FLAG_SHOW_UI
                    )
                    "Media audio unmuted"
                }
            }.getOrNull()
            if (toggled != null) return toggled
        }
        openVolumeAudioPanel(context)
        return "Opened audio panel"
    }

    fun toggleMediaPlayPause(context: Context): String {
        val ok = runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return@runCatching false
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
            true
        }.getOrDefault(false)
        return if (ok) "Toggled Play / Pause" else "No active media session"
    }

    fun openWifiPanel(context: Context) {
        toggleOrOpenWifi(context)
    }

    fun openInternetPanel(context: Context) {
        toggleOrOpenInternet(context)
    }

    fun openBluetoothSettings(context: Context) {
        toggleOrOpenBluetooth(context)
    }

    fun openVolumeAudioPanel(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_VOLUME)
        } else {
            Intent(Settings.ACTION_SOUND_SETTINGS)
        }
        launchSafely(context, intent, Intent(Settings.ACTION_SOUND_SETTINGS))
    }

    private fun launchSafelyResult(context: Context, intent: Intent): Boolean {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun launchSafely(context: Context, primary: Intent, fallback: Intent) {
        if (!launchSafelyResult(context, primary)) {
            launchSafelyResult(context, fallback)
        }
    }
}
