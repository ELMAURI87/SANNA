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
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 701)
            return
        }
        try {
            val service = Intent(this, VoiceCommandService::class.java)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(service) else startService(service)
            statusText = "Control por voz preparado. Tras cada lectura escucharé durante 8 segundos."
        } catch (e: Exception) { statusText = "No se pudo iniciar el micrófono: " + (e.message ?: "permiso o restricción de Android") }
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 701 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) startVoiceService()
        else if (requestCode == 701) statusText = "Permiso de micrófono denegado. No se pueden escuchar comandos."
    }

    private fun thresholdDialog() {
        val input = EditText(this).apply { inputType = InputType.TYPE_CLASS_NUMBER; setText(threshold.toString()) }
        AlertDialog.Builder(this).setTitle("Umbral de mensaje largo").setMessage("Configura el número de caracteres para considerar largo un mensaje.")
            .setView(input).setPositiveButton("Guardar") { _, _ ->
                threshold = (input.text.toString().toIntOrNull() ?: threshold).coerceAtLeast(20)
                getSharedPreferences("settings", 0).edit().putInt("threshold", threshold).apply()
            }.setNegativeButton("Cancelar", null).show()
    }
    private fun geminiDialog() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(36, 0, 36, 0) }
        val key = EditText(this).apply { hint = "API key de Gemini"; inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD }
        box.addView(key, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        box.addView(TextView(this).apply { text = "La clave se guarda cifrada en el dispositivo. Gemini no se invoca automáticamente en esta versión."; setTextColor(android.graphics.Color.LTGRAY); textSize = 14f })
        AlertDialog.Builder(this).setTitle("Gemini opcional").setView(box)
            .setPositiveButton("Guardar clave") { _, _ -> try {
                val value = key.text.toString().trim(); require(value.isNotEmpty()); SecretStore.save(this, value)
                statusText = "Clave guardada cifrada; integración Gemini pendiente."
            } catch (_: Exception) { statusText = "No se pudo guardar la clave." } }
            .setNeutralButton("Desactivar") { _, _ -> SecretStore.clear(this); statusText = "Gemini desactivado." }
            .setNegativeButton("Cancelar", null).show()
    }
    private fun privacyDialog() {
        val history = if (getSharedPreferences("history", 0).all.isEmpty()) "No hay historial local." else "Hay entradas de vistas previas procesadas localmente."
        AlertDialog.Builder(this).setTitle("Privacidad e historial").setMessage("$history\n\nSolo se procesa la vista previa que Android expone.")
            .setPositiveButton("Borrar historial") { _, _ -> getSharedPreferences("history", 0).edit().clear().apply() }
            .setNegativeButton("Cerrar", null).show()
    }
}

@Composable private fun MauriHome(status: String, threshold: Int, onAccess: () -> Unit, onTest: () -> Unit,
    onPause: () -> Unit, onResume: () -> Unit, onStop: () -> Unit, onThreshold: () -> Unit,
    onGemini: () -> Unit, onPrivacy: () -> Unit, onService: () -> Unit) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(80); entered = true }
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF090A12), Color(0xFF111126), Color(0xFF080B14))))) {
        Box(Modifier.size(300.dp).offset(x = 170.dp, y = (-100).dp).blur(90.dp).background(Color(0x665D38C9), CircleShape))
        Box(Modifier.size(240.dp).align(Alignment.BottomStart).offset(x = (-100).dp, y = 80.dp).blur(90.dp).background(Color(0x4430A9D5), CircleShape))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp)) {
            AnimatedVisibility(entered, enter = fadeIn(tween(550)) + slideInVertically(tween(550)) { it / 5 }) {
                Column {
                    HeroHeader3D(); Spacer(Modifier.height(18.dp)); StatusPill(status)
                    Spacer(Modifier.height(26.dp)); SectionLabel("PANEL PRINCIPAL"); Spacer(Modifier.height(12.dp))
                    GlassCard(Modifier.fillMaxWidth()) {
                        Primary3DButton("Configurar acceso a notificaciones", Icons.Rounded.NotificationsActive, onAccess)
                        Spacer(Modifier.height(12.dp))
                        Secondary3DButton("Leer una prueba en español", Icons.Rounded.PlayCircle, onTest)
                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF24233B)).padding(5.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            SegmentButton("Pausar", Icons.Rounded.Pause, Modifier.weight(1f), onPause)
                            SegmentButton("Reanudar", Icons.Rounded.PlayArrow, Modifier.weight(1f), onResume)
                            SegmentButton("Detener", Icons.Rounded.Stop, Modifier.weight(1f), onStop)
                        }
                    }
                    Spacer(Modifier.height(25.dp)); SectionLabel("CONFIGURACIÓN"); Spacer(Modifier.height(12.dp))
                    SettingsItem3D(Icons.Rounded.Tune, "Umbral largo: $threshold caracteres", "Define cuándo una vista previa se considera extensa", onThreshold)
                    SettingsItem3D(Icons.Rounded.AutoAwesome, "Configurar Gemini (opcional)", "Clave protegida; uso bajo tu decisión", onGemini)
                    SettingsItem3D(Icons.Rounded.History, "Historial local y privacidad", "Consulta o elimina los datos locales", onPrivacy)
                    SettingsItem3D(Icons.Rounded.Mic, "Iniciar servicio manual en primer plano", "Escucha comandos durante 8 segundos después de cada lectura", onService)
                    Spacer(Modifier.height(16.dp))
                    Text("Solo se procesa la vista previa que Android expone. No se leen chats completos, mensajes eliminados ni archivos multimedia. Gemini no se invoca automáticamente en esta versión.",
                        color = TextMuted, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(horizontal = 4.dp))
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}
@Composable fun HeroHeader3D() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(76.dp).shadow(22.dp, RoundedCornerShape(25.dp)).clip(RoundedCornerShape(25.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF9B5CFF), Color(0xFF4169E1), Color(0xFF36D9D0))))
            .border(1.dp, Color(0x88FFFFFF), RoundedCornerShape(25.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.GraphicEq, null, tint = Color.White, modifier = Modifier.size(43.dp))
        }
        Spacer(Modifier.width(17.dp))
        Column {
            Text("MauriAsist", fontSize = 31.sp, fontWeight = FontWeight.Bold, color = TextPrimary,
                style = MaterialTheme.typography.headlineLarge.copy(shadow = Shadow(Color(0x995F4BCE), blurRadius = 18f)))
            Text("Tu bandeja de voz, local y bajo tu control", color = TextMuted, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}
@Composable fun StatusPill(text: String) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val alpha by transition.animateFloat(.35f, 1f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "alpha")
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Color(0x3322C99A))
        .border(1.dp, Color(0x664DE3B1), RoundedCornerShape(50)).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).graphicsLayer { this.alpha = alpha }.background(Color(0xFF4DE3A5), CircleShape))
        Spacer(Modifier.width(10.dp)); Text(text, color = Color(0xFF7BE8C7), fontSize = 12.sp, lineHeight = 17.sp)
        Spacer(Modifier.weight(1f)); Icon(Icons.Rounded.GraphicEq, null, tint = Color(0xFF4DE3D1), modifier = Modifier.size(20.dp))
    }
}
@Composable fun SectionLabel(text: String) = Text(text, color = Color(0xFFAAA9C2), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.8.sp)
@Composable fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.shadow(18.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
        .background(Brush.linearGradient(listOf(Color(0xE622263B), Color(0xD9141727))))
        .border(1.dp, Brush.linearGradient(listOf(Color(0x665E6CE8), Color(0x3338D7D1))), RoundedCornerShape(26.dp))
        .padding(16.dp), content = content)
}
@Composable fun Primary3DButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    Button(onClick, Modifier.fillMaxWidth().heightIn(min = 60.dp).shadow(12.dp, RoundedCornerShape(19.dp)),
        shape = RoundedCornerShape(19.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent), contentPadding = PaddingValues(0.dp)) {
        Row(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF8557F4), Color(0xFF4B69DC), Color(0xFF277FC4)))).padding(horizontal = 12.dp, vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = Color.White); Spacer(Modifier.width(8.dp)); Text(text, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}
@Composable fun Secondary3DButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    OutlinedButton(onClick, Modifier.fillMaxWidth().heightIn(min = 56.dp), shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0xFF6D79E8)), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDCD9FF))) {
        Icon(icon, null); Spacer(Modifier.width(9.dp)); Text(text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
@Composable fun SegmentButton(text: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    TextButton(onClick, modifier.heightIn(min = 54.dp), contentPadding = PaddingValues(horizontal = 2.dp, vertical = 8.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = Color(0xFFC8C6E8), modifier = Modifier.size(18.dp))
            Text(text, color = Color(0xFFE7E5F5), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
@Composable fun SettingsItem3D(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp).shadow(9.dp, RoundedCornerShape(21.dp)).clip(RoundedCornerShape(21.dp))
        .background(Brush.linearGradient(listOf(Color(0xDD20243A), Color(0xCC151827))))
        .border(1.dp, Color(0x333D80C9), RoundedCornerShape(21.dp)).clickable(onClick = onClick).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(45.dp).clip(RoundedCornerShape(15.dp)).background(Brush.linearGradient(listOf(Color(0xFF744CE0), Color(0xFF287E9E)))), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(23.dp))
        }
        Spacer(Modifier.width(13.dp)); Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp)); Text(subtitle, color = TextMuted, fontSize = 10.sp, lineHeight = 14.sp)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFF9A9BC1))
    }
}
