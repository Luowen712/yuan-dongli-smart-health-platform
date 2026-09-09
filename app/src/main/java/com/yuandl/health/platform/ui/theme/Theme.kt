package com.yuandl.health.platform.ui.theme

import android.app.Activity
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/**
 * 皮肤方案枚举。
 *
 * 切换全项目视觉风格：运行时通过 [ThemeManager]（"我的"页入口）切换，立即生效并持久化；
 * 也可在 [ThemeManager.initialize] 的默认值处修改启动默认皮肤。
 *
 * 两套方案仅改变视觉呈现（配色 / 形状 / 字体 / 图标风格），
 * 所有功能模块与交互逻辑完全不变——屏幕早已通过 colorScheme / AppPalette / UiTokens 取色。
 */
enum class ThemeStyle { ModernMinimal, TechDark }

private val _activeThemeStyle = mutableStateOf(ThemeStyle.ModernMinimal)

/**
 * 当前生效的皮肤（运行时可切换）。
 * 读取处（YuanDlTheme / AppPalette / UiKit）均在 Composable 内访问，切换后自动重组生效。
 */
val activeThemeStyle: ThemeStyle
    get() = _activeThemeStyle.value

/** 仅修改内存态（持久化由 [ThemeManager.switchTheme] 负责）。 */
internal fun applyThemeStyle(style: ThemeStyle) {
    _activeThemeStyle.value = style
}

// =====================================================================
// 方案 A：现代简约风（Modern Minimal）—— 浅色 · 健康青绿
// 关键词：干净、通透、留白充足、可信赖的健康品牌感。
// =====================================================================
private val ModernMinimalColorScheme = lightColorScheme(
    primary = Color(0xFF14B8A6),          // 主色：青绿（健康/疗愈）
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6F3EE),
    onPrimaryContainer = Color(0xFF00382F),
    inversePrimary = Color(0xFF5BD0C0),

    secondary = Color(0xFF0EA5E9),         // 辅助：天空蓝（信息/链接）
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDEAFB),
    onSecondaryContainer = Color(0xFF001E2D),

    tertiary = Color(0xFFF59E0B),          // 强调：暖琥珀（活力/提醒）
    onTertiary = Color(0xFF3A2A00),
    tertiaryContainer = Color(0xFFFFE8B0),
    onTertiaryContainer = Color(0xFF3A2A00),

    background = Color(0xFFF6F8F7),        // 背景：带一丝绿意的浅灰白
    onBackground = Color(0xFF1A1F1D),
    surface = Color(0xFFFFFFFF),           // 卡片：纯白
    onSurface = Color(0xFF1A1F1D),
    surfaceVariant = Color(0xFFECF1EF),
    onSurfaceVariant = Color(0xFF5B6B66),

    outline = Color(0xFFDCE3E0),
    outlineVariant = Color(0xFFEDF1EF),

    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFCE8E6),
    onErrorContainer = Color(0xFF410002),

    inverseSurface = Color(0xFF1F2422),
    inverseOnSurface = Color(0xFFF1F0F4)
)

private val ModernMinimalShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(32.dp)
)

// =====================================================================
// 方案 B：科技暗黑风（Tech Dark）—— 深色 · 霓虹青紫
// 关键词：深空底色、霓虹高光、高对比、智能健康科技的未来感。
// =====================================================================
private val TechDarkColorScheme = darkColorScheme(
    primary = Color(0xFF22D3EE),          // 主色：霓虹青
    onPrimary = Color(0xFF042D33),
    primaryContainer = Color(0xFF0A4A55),
    onPrimaryContainer = Color(0xFFA8F0FB),
    inversePrimary = Color(0xFF5BD0C0),

    secondary = Color(0xFF8B5CF6),         // 辅助：霓虹紫
    onSecondary = Color(0xFF2A1063),
    secondaryContainer = Color(0xFF3B2A6B),
    onSecondaryContainer = Color(0xFFD9CCFF),

    tertiary = Color(0xFF34D399),          // 强调：霓虹绿
    onTertiary = Color(0xFF003826),
    tertiaryContainer = Color(0xFF0A6E4E),
    onTertiaryContainer = Color(0xFFC6F0DD),

    background = Color(0xFF0A0E17),        // 背景：深空蓝黑
    onBackground = Color(0xFFE6EDF6),
    surface = Color(0xFF111726),           // 卡片：深蓝灰
    onSurface = Color(0xFFE6EDF6),
    surfaceVariant = Color(0xFF1A2233),
    onSurfaceVariant = Color(0xFFAEB9CC),

    outline = Color(0xFF2A3346),
    outlineVariant = Color(0xFF1E2636),

    error = Color(0xFFFF6B6B),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),

    inverseSurface = Color(0xFFDDE6F2),
    inverseOnSurface = Color(0xFF111726)
)

private val TechDarkShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
)

/**
 * 科技暗黑风专属排版：更紧凑的字号行高、归零字距，营造"技术感/数据感"。
 * 现代简约风复用 Type.kt 中通透的 [Typography]。
 */
private val TechDarkTypography = Typography(
    displayLarge = Typography().displayLarge.copy(lineHeight = 38.sp, letterSpacing = 0.sp),
    displayMedium = Typography().displayMedium.copy(lineHeight = 32.sp, letterSpacing = 0.sp),
    headlineLarge = Typography().headlineLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold),
    headlineMedium = Typography().headlineMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, letterSpacing = 0.sp),
    titleLarge = Typography().titleLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, letterSpacing = 0.sp),
    titleMedium = Typography().titleMedium.copy(letterSpacing = 0.sp),
    bodyLarge = Typography().bodyLarge.copy(letterSpacing = 0.sp),
    bodyMedium = Typography().bodyMedium.copy(letterSpacing = 0.sp),
    labelLarge = Typography().labelLarge.copy(letterSpacing = 0.sp),
    labelMedium = Typography().labelMedium.copy(letterSpacing = 0.sp)
)

object YuanDlAnim {
    val cardSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )
    val fadeTween = tween<Float>(400)
    val scaleTween = tween<Float>(300)
}

/**
 * 全项目统一主题入口。
 * @param style 皮肤方案，默认读取 [activeThemeStyle]（即 Theme.kt 顶部那一行开关）。
 */
@Composable
fun YuanDlTheme(
    style: ThemeStyle = activeThemeStyle,
    content: @Composable () -> Unit
) {
    val isDark = style == ThemeStyle.TechDark
    val colorScheme = if (isDark) TechDarkColorScheme else ModernMinimalColorScheme
    val typography = if (isDark) TechDarkTypography else Typography()
    val shapes = if (isDark) TechDarkShapes else ModernMinimalShapes

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = shapes,
        content = content
    )
}
