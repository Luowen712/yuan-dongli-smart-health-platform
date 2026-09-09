package com.yuandl.health.platform.ui.screens.mall

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.yuandl.health.platform.data.model.Order
import com.yuandl.health.platform.data.model.OrderStatus
import com.yuandl.health.platform.data.repository.MallBusinessRepository
import com.yuandl.health.platform.ui.theme.AppPalette

/**
 * 订单详情页：
 * 状态区（大图标 + 提示语）→ 商品卡 → 金额卡 → 收货信息卡 → 支付与订单信息卡，
 * 底部按状态提供「取消订单 / 确认收货」操作。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(navController: NavController, orderId: String, userId: String) {
    val orders by MallBusinessRepository.orders.collectAsState()
    // 仅能查看属于当前登录用户的订单详情，避免越权访问
    val order = orders.find { it.id == orderId && it.userId == userId }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("订单详情", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            if (order != null && (order.status == OrderStatus.PENDING_PAYMENT || order.status == OrderStatus.DELIVERED)) {
                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (order.status == OrderStatus.PENDING_PAYMENT) {
                            OutlinedButton(
                                onClick = {
                                    MallBusinessRepository.cancelOrder(order.id)
                                    navController.popBackStack()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(44.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) { Text("取消订单") }
                            Spacer(Modifier.width(12.dp))
                        }
                        if (order.status == OrderStatus.DELIVERED) {
                            Button(
                                onClick = {
                                    MallBusinessRepository.confirmReceipt(order.id)
                                    navController.popBackStack()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(44.dp)
                            ) { Text("确认收货") }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (order == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("订单不存在或已被删除", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusCard(order)
                ProductInfoCard(order)
                AmountCard(order)
                AddressInfoCard(order)
                OrderMetaCard(order)
            }
        }
    }
}

/** 状态 → (图标, 提示语)。 */
private fun OrderStatus.meta(): Pair<ImageVector, String> = when (this) {
    OrderStatus.PENDING_PAYMENT -> Icons.Default.Schedule to "订单待支付，请在完成支付后等待发货"
    OrderStatus.PAID -> Icons.Default.CheckCircle to "支付成功，商家正在备货"
    OrderStatus.PROCESSING -> Icons.Default.Autorenew to "订单处理中，请耐心等待"
    OrderStatus.SHIPPED -> Icons.Default.LocalShipping to "商品已发出，正在配送途中"
    OrderStatus.DELIVERED -> Icons.Default.Inbox to "商品已送达，请确认收货"
    OrderStatus.COMPLETED -> Icons.Default.TaskAlt to "交易完成，感谢您的信任"
    OrderStatus.CANCELLED -> Icons.Default.Cancel to "订单已取消，欢迎再次选购"
}

/** 订单状态 → 语义色（与订单列表一致）。 */
private fun OrderStatus.color(): Color = when (this) {
    OrderStatus.PENDING_PAYMENT -> AppPalette.Warning
    OrderStatus.PAID, OrderStatus.PROCESSING,
    OrderStatus.SHIPPED, OrderStatus.DELIVERED -> AppPalette.Info
    OrderStatus.COMPLETED -> AppPalette.Success
    OrderStatus.CANCELLED -> AppPalette.Danger
}

/** 状态区：柔和色底 + 大图标 + 状态名 + 提示语。 */
@Composable
private fun StatusCard(order: Order) {
    val statusColor = order.status.color()
    val (icon, hint) = order.status.meta()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(statusColor.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = statusColor, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = order.status.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** 商品卡：缩略图 + 名称 + 类型/数量 + 金额。 */
@Composable
private fun ProductInfoCard(order: Order) {
    val product = MallBusinessRepository.getProductById(order.productId)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (product != null) {
                ProductImage(
                    product = product,
                    modifier = Modifier.size(64.dp),
                    shape = RoundedCornerShape(14.dp),
                    iconSize = 30.dp,
                    badgeSize = 40.dp
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.productName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (order.orderType.displayName == "租赁") {
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        }
                    ) {
                        Text(
                            text = order.orderType.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (order.orderType.displayName == "租赁") {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "x${order.quantity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "¥${order.totalAmount.toInt()}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/** 金额卡：商品金额 / 运费 / 合计。 */
@Composable
private fun AmountCard(order: Order) {
    InfoCard(title = "金额明细") {
        InfoRow("商品金额", "¥${order.totalAmount.toInt()}")
        InfoRow("运费", "¥0")
        Divider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("合计", style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "¥${order.totalAmount.toInt()}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/** 收货信息卡。 */
@Composable
private fun AddressInfoCard(order: Order) {
    InfoCard(title = "收货信息") {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = order.address,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** 支付与订单信息卡：订单编号 / 下单时间 / 支付方式 / 物流单号（如有）。 */
@Composable
private fun OrderMetaCard(order: Order) {
    InfoCard(title = "订单信息") {
        InfoRow("订单编号", order.id)
        InfoRow("下单时间", order.createdAt)
        InfoRow("支付方式", order.paymentMethod)
        if (order.trackingNumber != null) {
            InfoRow("物流单号", order.trackingNumber)
        }
    }
}

/** 通用信息卡容器。 */
@Composable
private fun InfoCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
