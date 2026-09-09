package com.yuandl.health.platform.ui.screens.mall

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.yuandl.health.platform.data.model.ProductCategory
import com.yuandl.health.platform.data.repository.MallBusinessRepository.ProductItem
import com.yuandl.health.platform.ui.theme.AppPalette

/**
 * 商城商品图（共享组件）。
 * - imageUrl 为空（本地 mock 阶段）：渐变底 + 分类专属图标 + 磨砂圆标，每个类目一眼可辨；
 * - imageUrl 非空：走 Coil 加载真实商品图，圆角裁切、无突兀白底。
 * 商城 / 商品详情 / 购物车三处共用，保证视觉一致。
 */
@Composable
fun ProductImage(
    product: ProductItem,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    iconSize: Dp = 48.dp,
    badgeSize: Dp = 64.dp
) {
    // 按类目动态取当前主题的语义色，保证渐变底随皮肤切换同步变化
    val base = product.category.color()
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(base, lerp(base, Color.Black, 0.24f)))),
        contentAlignment = Alignment.Center
    ) {
        if (product.imageUrl.isNotBlank()) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .size(badgeSize)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = product.category.icon(),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

/** 商品类目 → 专属图标映射。 */
private fun ProductCategory.icon(): ImageVector = when (this) {
    ProductCategory.MASSAGE_GUN -> Icons.Default.FitnessCenter
    ProductCategory.TENS_DEVICE -> Icons.Default.Bolt
    ProductCategory.KINESIOLOGY_TAPE -> Icons.Default.Healing
    ProductCategory.FOAM_ROLLER -> Icons.Default.Lens
    ProductCategory.RESISTANCE_BAND -> Icons.Default.Expand
    ProductCategory.HOT_PACK -> Icons.Default.LocalFireDepartment
    ProductCategory.COLD_PACK -> Icons.Default.AcUnit
    ProductCategory.BRACE -> Icons.Default.Shield
}

/** 商品类目 → 语义色映射：随主题（AppPalette）动态取色，供渐变底使用。 */
private fun ProductCategory.color(): Color = when (this) {
    ProductCategory.MASSAGE_GUN -> AppPalette.Info
    ProductCategory.TENS_DEVICE -> AppPalette.Success
    ProductCategory.KINESIOLOGY_TAPE -> AppPalette.Warning
    ProductCategory.FOAM_ROLLER -> AppPalette.Danger
    ProductCategory.RESISTANCE_BAND -> AppPalette.Purple
    ProductCategory.HOT_PACK -> AppPalette.Orange
    ProductCategory.COLD_PACK -> AppPalette.Cyan
    ProductCategory.BRACE -> AppPalette.BlueGrey
}
