package com.example.jarvis

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.hardware.camera2.CameraManager
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var speech: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private lateinit var status: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var listening = false
    private var torchOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        tts = TextToSpeech(this, this)
        buildScreen()
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Speech recognition is unavailable on this device."
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA), 41)
        } else {
            startListening()
        }
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            setBackgroundColor(0xFF050B18.toInt())
        }
        val title = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 34f
            letterSpacing = 0.18f
            gravity = Gravity.CENTER
            setTextColor(0xFF42C8FF.toInt())
        }
        val subtitle = TextView(this).apply {
            text = "PERSONAL VOICE ASSISTANT"
            textSize = 12f
            gravity = Gravity.CENTER
            letterSpacing = 0.16f
            setTextColor(0xFF91B9D0.toInt())
        }
        status = TextView(this).apply {
            text = "INITIALIZING..."
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 48, 0, 48)
        }
        val hint = TextView(this).apply {
            text = "Say: Hey Jarvis, open YouTube\\nTry: turn on the flashlight / volume up / battery status"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(0xFF91B9D0.toInt())
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(hint)
        setContentView(root)
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            tts?.setSpeechRate(0.95f)
            speak("Jarvis is online. Say Hey Jarvis.")
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, results)
        if (requestCode == 41) {
            val micGranted = checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            if (micGranted) startListening()
            else status.text = "Microphone permission is required."
        }
    }

    private fun startListening() {
        if (isFinishing || checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) return
        if (speech == null) speech = SpeechRecognizer.createSpeechRecognizer(this)
        speech?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                listening = true
                status.text = "LISTENING — SAY “HEY JARVIS”"
            }
            override fun onBeginningOfSpeech() { status.text = "HEARING YOU..." }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { listening = false }
            override fun onError(error: Int) { listening = false; restartSoon() }
            override fun onResults(results: Bundle?) {
                val heard = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull().orEmpty()
                handleHeard(heard)
                restartSoon()
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        try { speech?.startListening(intent) } catch (_: Exception) { restartSoon() }
    }

    private fun restartSoon() {
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({ if (!isFinishing) startListening() }, 900)
    }

    private fun handleHeard(raw: String) {
        val phrase = raw.lowercase(Locale.US).trim()
        if (phrase.isBlank()) return
        status.text = "HEARD: $raw"
        val wake = phrase.contains("hey jarvis") ||
    phrase.startsWith("jarvis") ||
    phrase.contains("flashlight") ||
    phrase.contains("torch") ||
    phrase.contains("senter")
        if (!wake) return
        val command = phrase.replace("hey jarvis", "").replaceFirst(Regex("^jarvis"), "").trim()
        if (command.isBlank()) {
            speak("Yes. How can I help?")
            return
        }
        command.contains("flashlight") ||
command.contains("torch") ||
command.contains("senter") -> setTorch(true)
            command.contains("youtube") -> openApp("com.google.android.youtube", "YouTube")
            command.contains("whatsapp") -> openApp("com.whatsapp", "WhatsApp")
            command.contains("chrome") || command.contains("browser") -> openApp("com.android.chrome", "Chrome")
            command.contains("flashlight") || command.contains("torch") -> setTorch(!torchOn)
            command.contains("volume up") || command.contains("increase volume") ->
                adjustVolume(AudioManager.ADJUST_RAISE)
            command.contains("volume down") || command.contains("decrease volume") ->
                adjustVolume(AudioManager.ADJUST_LOWER)
            command.contains("mute") -> {
                (getSystemService(Context.AUDIO_SERVICE) as AudioManager)
                    .adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0)
                speak("Media volume muted.")
            }
            command.contains("battery") -> batteryStatus()
            command.contains("settings") -> {
                speak("Opening settings.")
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
            }
            else -> speak("I can open YouTube, WhatsApp, or Chrome, control the flashlight and volume, and check battery status.")
        }
    }

    private fun openApp(packageName: String, label: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) {
            speak("Opening $label.")
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launch)
        } else speak("$label is not installed.")
    }

    private fun setTorch(enabled: Boolean) {
        try {
            val manager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = manager.cameraIdList.firstOrNull { manager.getCameraCharacteristics(it)
                .get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true }
            if (cameraId == null) { speak("This device has no flashlight."); return }
            manager.setTorchMode(cameraId, enabled)
            torchOn = enabled
            speak(if (enabled) "Flashlight on." else "Flashlight off.")
        } catch (_: Exception) { speak("I cannot control the flashlight right now.") }
    }

    private fun adjustVolume(direction: Int) {
        val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI)
        speak(if (direction == AudioManager.ADJUST_RAISE) "Volume up." else "Volume down.")
    }

    private fun batteryStatus() {
        val battery = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        speak("Battery level is $level percent.")
    }

    private fun speak(message: String) {
        status.text = message.uppercase(Locale.US)
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_${System.currentTimeMillis()}")
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        try { speech?.destroy() } catch (_: Exception) {}
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
