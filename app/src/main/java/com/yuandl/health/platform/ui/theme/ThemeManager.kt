package com.yuandl.health.platform.ui.theme

import android.content.Context
import android.content.SharedPreferences

/**
 * 主题切换管理器：
 * - [initialize] 在 MainActivity.onCreate 同步恢复上次选择（SharedPreferences 同步读，无启动闪烁）；
 * - [switchTheme] 切换内存态（全项目 Composable 立即重组生效）并持久化。
 */
object ThemeManager {
    private const val PREFS_NAME = "yuandl_theme"
    private const val KEY_STYLE = "theme_style"

    private var prefs: SharedPreferences? = null

    /** 启动时恢复持久化的主题（未设置过则保持 ModernMinimal 默认）。 */
    fun initialize(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs?.getString(KEY_STYLE, null)
            ?.let { runCatching { ThemeStyle.valueOf(it) }.getOrNull() }
        if (saved != null && saved != activeThemeStyle) {
            applyThemeStyle(saved)
        }
    }

    /** 运行时切换主题：立即生效 + 持久化。 */
    fun switchTheme(style: ThemeStyle) {
        applyThemeStyle(style)
        prefs?.edit()?.putString(KEY_STYLE, style.name)?.apply()
    }
}
