package com.lume.organizer.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.lume.organizer.data.model.AppTheme

val GirlPrimary = Color(0xFFEC4899)
val GirlPrimaryLight = Color(0xFFF9A8D4)
val GirlSecondary = Color(0xFFF472B6)
val GirlAccent = Color(0xFFFBBF24)
val BoyPrimary = Color(0xFF3B82F6)
val BoyPrimaryLight = Color(0xFF93C5FD)
val BoySecondary = Color(0xFF60A5FA)
val BoyAccent = Color(0xFF34D399)

@Composable
fun LumeTheme(
    appTheme: AppTheme = AppTheme.SYSTEM,
    content: @Composable () -> Unit
) {
    val ctx = LocalContext.current
    val isDark = isSystemInDarkTheme()
    
    val colorScheme = when (appTheme) {
        AppTheme.GIRL -> lightColorScheme(
            primary = GirlPrimary, onPrimary = Color.White, primaryContainer = GirlPrimaryLight,
            secondary = GirlSecondary, secondaryContainer = GirlSecondary.copy(alpha = 0.3f),
            tertiary = GirlAccent, surface = Color(0xFFFFF0F5), onSurface = Color(0xFF1F2937),
            background = Color(0xFFFFFAFA), onBackground = Color(0xFF1F2937),
            surfaceVariant = Color(0xFFFFE4ED), outline = Color(0xFFFFB6C1))
        AppTheme.BOY -> lightColorScheme(
            primary = BoyPrimary, onPrimary = Color.White, primaryContainer = BoyPrimaryLight,
            secondary = BoySecondary, secondaryContainer = BoySecondary.copy(alpha = 0.3f),
            tertiary = BoyAccent, surface = Color(0xFFF0F5FF), onSurface = Color(0xFF1F2937),
            background = Color(0xFFFAFBFF), onBackground = Color(0xFF1F2937),
            surfaceVariant = Color(0xFFE0EFFF), outline = Color(0xFF93C5FD))
        else -> {
            if (appTheme == AppTheme.DARK || (appTheme == AppTheme.SYSTEM && isDark)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) dynamicDarkColorScheme(ctx)
                else darkColorScheme()
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) dynamicLightColorScheme(ctx)
                else lightColorScheme()
            }
        }
    }
    
    MaterialTheme(colorScheme = colorScheme, typography = AppTypography, content = content)
}
