package com.mauridev.sanna

import android.app.AlertDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.provider.Settings
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mauridev.sanna.ui.theme.*
import kotlinx.coroutines.delay

class ComposeActivity : ComponentActivity() {
    private var threshold = 180
    private var statusText by mutableStateOf("Lectura local activa cuando concedas acceso a notificaciones")
    private val microphonePermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startVoiceService()
        else statusText = "Permiso de micrófono denegado. No se pueden escuchar comandos."
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        threshold = getSharedPreferences("settings", 0).getInt("threshold", 180)
        setContent { MauriAsistTheme {
            MauriHome(statusText, threshold,
                onAccess = { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                onTest = { SpeechQueue.get(this).speak("Hola. Esta es una prueba de lectura de MauriAsist.") },
                onPause = { SpeechQueue.get(this).pause() }, onResume = { SpeechQueue.get(this).resume() },
                onStop = { SpeechQueue.get(this).stop() }, onThreshold = { thresholdDialog() },
                onGemini = { geminiDialog() }, onPrivacy = { privacyDialog() },
                onService = { startVoiceService() })
        } }
    }
    private fun startVoiceService() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        try {
            val service = Intent(this, VoiceCommandService::class.java)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(service) else startService(service)
            statusText = "Control por voz preparado. Tras cada lectura escucharé durante 8 segundos."
        } catch (e: Exception) { statusText = "No se pudo iniciar el micrófono: " + (e.message ?: "permiso o restricción de Android") }
    }

