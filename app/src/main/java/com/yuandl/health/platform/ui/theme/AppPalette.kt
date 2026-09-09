package com.yuandl.health.platform.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 集中语义配色令牌（接口）。
 *
 * 把散落在各屏幕的 magic hex 收拢到一处，保证全项目配色一致。
 * 两套皮肤各有实现：[ModernMinimalPalette]（健康青绿语义）与 [TechDarkPalette]（霓虹语义），
 * 由顶层 [AppPalette] 按当前 [activeThemeStyle] 自动选择——屏幕代码无需任何改动。
 *
 * 约定：
 * - 品牌主色优先使用 MaterialTheme.colorScheme.primary（随主题变化）；
 * - 这里的语义色用于"固定含义"的标识（星级、状态、分类），随皮肤语义微调。
 */
interface AppPaletteSpec {
    val Star: Color          // 评分星 / 高亮金
    val Success: Color       // 成功 / 进行中
    val Danger: Color        // 危险 / 错误 / 取消
    val Warning: Color       // 警告 / 待处理
    val Info: Color          // 信息 / 品牌主色呼应
    val Purple: Color        // 分类 - 紫
    val Orange: Color        // 分类 - 深橙
    val Cyan: Color          // 分类 - 青
    val BlueGrey: Color      // 分类 - 蓝灰
    val Orange500: Color     // 体态评分中段（40~60 分）
    val categoryColors: List<Color>
}

/** 现代简约风语义色：温暖、自然、与青绿主色协调。 */
object ModernMinimalPalette : AppPaletteSpec {
    override val Star = Color(0xFFFFB020)
    override val Success = Color(0xFF0E9F6E)
    override val Danger = Color(0xFFDC2626)
    override val Warning = Color(0xFFF59E0B)
    override val Info = Color(0xFF14B8A6)
    override val Purple = Color(0xFF7C3AED)
    override val Orange = Color(0xFFF97316)
    override val Cyan = Color(0xFF06B6D4)
    override val BlueGrey = Color(0xFF64748B)
    override val Orange500 = Color(0xFFFB923C)
    override val categoryColors: List<Color> =
        listOf(Info, Success, Warning, Danger, Purple, Orange, Cyan, BlueGrey)
}

/** 科技暗黑风语义色：高饱和霓虹，与深空底色形成强对比。 */
object TechDarkPalette : AppPaletteSpec {
    override val Star = Color(0xFFFBBF24)
    override val Success = Color(0xFF34D399)
    override val Danger = Color(0xFFFF6B6B)
    override val Warning = Color(0xFFFBBF24)
    override val Info = Color(0xFF22D3EE)
    override val Purple = Color(0xFFA78BFA)
    override val Orange = Color(0xFFFB923C)
    override val Cyan = Color(0xFF22D3EE)
    override val BlueGrey = Color(0xFF94A3B8)
    override val Orange500 = Color(0xFFFBBF24)
    override val categoryColors: List<Color> =
        listOf(Info, Purple, Success, Orange, Cyan, BlueGrey, Danger, Star)
}

/**
 * 当前生效的语义配色。按 [activeThemeStyle] 选择，屏幕通过 `AppPalette.Xxx` 访问，
 * 切换皮肤时语义色自动同步，无需改动任何调用点。
 */
val AppPalette: AppPaletteSpec
    get() = if (activeThemeStyle == ThemeStyle.TechDark) TechDarkPalette else ModernMinimalPalette
