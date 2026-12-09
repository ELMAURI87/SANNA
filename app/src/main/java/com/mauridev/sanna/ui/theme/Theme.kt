package com.mauridev.sanna.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val Night = Color(0xFF0A0A12)
val SurfaceGlass = Color(0xCC171827)
val Violet = Color(0xFF8B5CF6)
val Cyan = Color(0xFF4DE3D1)
val TextPrimary = Color(0xFFF5F3FF)
val TextMuted = Color(0xFFA8A7BC)
private val MauriColors = darkColorScheme(primary = Violet, secondary = Cyan, background = Night, surface = SurfaceGlass, onPrimary = Color.White, onBackground = TextPrimary, onSurface = TextPrimary)
object MauriShapes {
    val card = RoundedCornerShape(26.dp)
    val button = RoundedCornerShape(20.dp)
    val pill = RoundedCornerShape(50)
}
@Composable
fun MauriAsistTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = MauriColors, content = content)
}
