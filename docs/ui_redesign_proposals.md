# 整体 UI 重新设计方案对比

> 本 redesign **仅改变视觉呈现**（配色 / 形状 / 字体 / 图标风格），所有功能模块与交互逻辑完全不变。
> 实现方式：全项目屏幕早已通过 `MaterialTheme.colorScheme` / `AppPalette` / `UiTokens` 取色，
> 因此把主题做成「可切换的双方案」，即可让所有界面自动换肤，无需改动任何业务代码。

切换入口（单点控制）：`app/.../ui/theme/Theme.kt` 顶部

```kotlin
enum class ThemeStyle { ModernMinimal, TechDark }
val activeThemeStyle: ThemeStyle = ThemeStyle.ModernMinimal  // ← 改这一行即整体换肤
```

---

## 方案 A：现代简约风（Modern Minimal · 浅色 · 健康青绿）

**设计关键词**：干净、通透、留白充足、可信赖的健康品牌感。面向大众用户、康复场景的"安心"气质。

### 色调搭配
| 角色 | 色值 | 用途 |
|---|---|---|
| Primary 主色 | `#14B8A6` 青绿 | 按钮、选中态、品牌标识（健康/疗愈） |
| onPrimary | `#FFFFFF` | 主色上的文字/图标 |
| PrimaryContainer | `#D6F3EE` | 图标底色、浅色高亮块 |
| Secondary 辅助 | `#0EA5E9` 天空蓝 | 信息、链接、次级操作 |
| Tertiary 强调 | `#F59E0B` 暖琥珀 | 活力提示、徽标 |
| Background 背景 | `#F6F8F7` 带绿意的浅灰白 | 页面底色 |
| Surface 卡片 | `#FFFFFF` 纯白 | 卡片/列表项 |
| onSurface 文字 | `#1A1F1D` 近黑 | 正文 |
| Error 危险 | `#DC2626` | 取消/错误 |

语义色（固定含义）：星标金 `#FFFFB020`、成功绿 `#FF0E9F6E`、危险红 `#FFDC2626`、警告琥珀 `#FFF59E0B`。

### 图标样式
统一由 `UiKit.IconContainer` 渲染为 **柔和填充底芯片**：浅色 `primaryContainer` 圆角底色 + 主色图标，
圆角 `20.dp`，观感温和、亲和，呼应"健康疗愈"氛围。

### 排版特点
复用 `Type.kt` 通透排版：字号舒展、行高宽松、字距自然，标题不刻意加重，
整体呼吸感强、易读性高，适合长文与中老年用户。

### 形状 & 布局
形状圆角偏大（`small 12 / medium 16 / large 24 / extraLarge 32 dp`），偏"友好圆润"；
布局以 **纯白卡片浮于浅绿灰背景** 为主，区块间距充足，信息层级靠留白与卡片阴影区分。

---

## 方案 B：科技暗黑风（Tech Dark · 深色 · 霓虹青紫）

**设计关键词**：深空底色、霓虹高光、高对比、智能健康科技的"未来感"。面向年轻用户、数据驱动场景。

### 色调搭配
| 角色 | 色值 | 用途 |
|---|---|---|
| Primary 主色 | `#22D3EE` 霓虹青 | 按钮、选中态、品牌标识（科技/智能） |
| onPrimary | `#042D33` 深青黑 | 主色上的文字/图标 |
| PrimaryContainer | `#0A4A55` | 图标底色、深色高亮块 |
| Secondary 辅助 | `#8B5CF6` 霓虹紫 | 信息、链接、次级操作 |
| Tertiary 强调 | `#34D399` 霓虹绿 | 活力提示、徽标 |
| Background 背景 | `#0A0E17` 深空蓝黑 | 页面底色 |
| Surface 卡片 | `#111726` 深蓝灰 | 卡片/列表项 |
| onSurface 文字 | `#E6EDF6` 冷白 | 正文 |
| Error 危险 | `#FF6B6B` 霓虹红 | 取消/错误 |

语义色：星标金 `#FFFBBF24`、成功绿 `#FF34D399`、危险红 `#FFFF6B6B`、警告 `#FFFBBF24`，
整体为高饱和霓虹，与深空底色形成强对比。

### 图标样式
同一 `IconContainer` 在暗黑方案下自动切换为 **透明底 + 霓虹描边环**：青/紫描边圆环 + 同色图标，
无填充底色，观感锐利、科技，呼应"数据/智能"调性。

### 排版特点
专属 `TechDarkTypography`：标题 `ExtraBold`、字距归零、行高收紧，营造"技术感/数据感"；
正文紧凑，信息密度更高，适合仪表盘/指标类界面。

### 形状 & 布局
形状更锐利（`small 8 / medium 10 / large 16 / extraLarge 20 dp`），偏"精密利落"；
布局以 **深蓝灰卡片浮于深空蓝黑背景** 为主，靠霓虹描边与高对比区分层级，氛围冷静、聚焦。

---

## 两方案对比一览

| 维度 | A 现代简约风 | B 科技暗黑风 |
|---|---|---|
| 基调 | 浅色 / 通透 | 深色 / 高对比 |
| 主色 | 青绿 `#14B8A6` | 霓虹青 `#22D3EE` |
| 辅助色 | 天空蓝 | 霓虹紫 |
| 图标风格 | 柔和填充底芯片 | 霓虹描边环 |
| 字体 | 舒展、行高宽松 | 紧凑、ExtraBold、零字距 |
| 圆角 | 大（16/24/32）友好 | 小（10/16/20）锐利 |
| 氛围 | 安心 / 疗愈 / 亲和 | 未来 / 科技 / 数据 |
| 适用场景 | 大众康复、中老年用户 | 年轻用户、指标仪表盘 |
| 当前状态 | ✅ `activeThemeStyle` 默认值 | 切换即可启用 |

---

## 交付文件
- `ui/theme/Theme.kt`：双方案 ColorScheme / Shapes / Typography + 单点切换开关
- `ui/theme/AppPalette.kt`：主题感知语义色（`AppPaletteSpec` + 两套实现）
- `ui/components/UiKit.kt`：`IconContainer` 主题感知图标风格
- `res/values/colors.xml`、`themes.xml`：原生层主色对齐默认方案

## 如何上线某套方案
1. 打开 `Theme.kt`，将 `activeThemeStyle` 改为 `ThemeStyle.ModernMinimal` 或 `ThemeStyle.TechDark`。
2. 若希望**运行时让用户切换**，可将 `activeThemeStyle` 改为 `var` 并由 `SessionManager`（DataStore）持久化，
   在「设置」页提供切换开关——这属于可选增强，本次未做以免改动业务逻辑。
