package com.vk.keyboard

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * MainActivity — the setup/landing screen for VK Keyboard.
 *
 * Two steps:
 * 1. Set Up Keyboard: enable VK in system settings, then VK automatically
 *    opens the keyboard picker so the user can select it in one flow.
 * 2. Connect to PC over Wi-Fi (just type the PC's IP address).
 */
class MainActivity : AppCompatActivity() {

    // The port VK Companion always listens on (matches VK_PORT in
    // network_server.py on the Windows side).
    private val defaultPort = 65432

    private lateinit var keyboardStatusText: TextView
    private lateinit var connectionStatusText: TextView
    private lateinit var ipInput: EditText
    private lateinit var connectButton: Button
    private lateinit var prefs: SharedPreferences

    private var hasPromptedPickerThisSession = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("vk_prefs", Context.MODE_PRIVATE)

        keyboardStatusText = findViewById(R.id.keyboard_status_text)
        connectionStatusText = findViewById(R.id.connection_status_text)
        ipInput = findViewById(R.id.ip_input)
        connectButton = findViewById(R.id.btn_connect)

        ipInput.setText(prefs.getString("last_ip", ""))

        findViewById<Button>(R.id.btn_enable_keyboard).setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        connectButton.setOnClickListener {
            if (VKConnectionManager.isConnected) {
                VKConnectionManager.disconnect()
            } else {
                handleConnectClick()
            }
        }

        VKConnectionManager.setStatusListener { status, detail ->
            updateConnectionStatus(status, detail)
        }
    }

    override fun onResume() {
        super.onResume()
        updateKeyboardStatus()

        if (isVKEnabled() && !isVKCurrentDefault() && !hasPromptedPickerThisSession) {
            hasPromptedPickerThisSession = true
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }

        if (VKConnectionManager.isConnected) {
            updateConnectionStatus("connected", null)
        }
    }

    private fun handleConnectClick() {
        val input = ipInput.text.toString().trim()

        if (input.isEmpty()) {
            connectionStatusText.text = "Enter your PC's IP address"
            connectionStatusText.setTextColor(getColor(R.color.status_disconnected))
            return
        }

        val ip: String
        val port: Int
        if (input.contains(":")) {
            val parts = input.split(":")
            ip = parts[0]
            port = parts.getOrNull(1)?.toIntOrNull() ?: defaultPort
        } else {
            ip = input
            port = defaultPort
        }

        prefs.edit().putString("last_ip", input).apply()

        VKConnectionManager.connect(ip, port)
    }

    private fun updateConnectionStatus(status: String, detail: String?) {
        when (status) {
            "connecting" -> {
                connectionStatusText.text = getString(R.string.status_connecting)
                connectionStatusText.setTextColor(getColor(R.color.status_disconnected))
                connectButton.text = getString(R.string.btn_connect)
            }
            "connected" -> {
                connectionStatusText.text = getString(R.string.status_connected)
                connectionStatusText.setTextColor(getColor(R.color.status_connected))
                connectButton.text = getString(R.string.btn_disconnect)
            }
            "disconnected" -> {
                connectionStatusText.text = getString(R.string.status_not_connected)
                connectionStatusText.setTextColor(getColor(R.color.status_disconnected))
                connectButton.text = getString(R.string.btn_connect)
            }
            "error" -> {
                connectionStatusText.text = "${getString(R.string.status_error)}: $detail"
                connectionStatusText.setTextColor(getColor(R.color.status_disconnected))
                connectButton.text = getString(R.string.btn_connect)
            }
        }
    }

    private fun isVKEnabled(): Boolean {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        return imm.enabledInputMethodList.any { it.packageName == packageName }
    }

    private fun isVKCurrentDefault(): Boolean {
        val currentIme = Settings.Secure.getString(
            contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD
        ) ?: return false
        return currentIme.startsWith(packageName)
    }

    private fun updateKeyboardStatus() {
        if (isVKEnabled()) {
            keyboardStatusText.text = getString(R.string.keyboard_enabled)
            keyboardStatusText.setTextColor(getColor(R.color.status_connected))
        } else {
            keyboardStatusText.text = getString(R.string.keyboard_not_enabled)
            keyboardStatusText.setTextColor(getColor(R.color.status_disconnected))
        }
    }
}
