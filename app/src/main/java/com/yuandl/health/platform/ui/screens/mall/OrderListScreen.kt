package com.yuandl.health.platform.ui.screens.mall

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.yuandl.health.platform.data.model.Order
import com.yuandl.health.platform.data.model.OrderStatus
import com.yuandl.health.platform.data.repository.MallBusinessRepository
import com.yuandl.health.platform.navigation.Screen
import com.yuandl.health.platform.ui.theme.AppPalette

/**
 * 我的订单列表页：
 * - 顶部状态筛选（FilterChip 横排，对齐社区页风格）；
 * - 订单卡片：时间 + 状态徽标 + 商品缩略图（复用 ProductImage）+ 金额 + 支付方式；
 * - 待支付可取消，已送达可确认收货，点击卡片进入订单详情。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderListScreen(navController: NavController, userId: String) {
    val allOrders by MallBusinessRepository.orders.collectAsState()
    // 仅展示当前登录用户的订单，避免不同账号互见订单（数据隔离）
    val orders = remember(allOrders, userId) { allOrders.filter { it.userId == userId } }
    var selectedTab by remember { mutableStateOf(0) }

    val tabs = listOf("全部", "待支付", "进行中", "已完成", "已取消")
    val filtered = remember(orders, selectedTab) {
        when (selectedTab) {
            1 -> orders.filter { it.status == OrderStatus.PENDING_PAYMENT }
            2 -> orders.filter {
                it.status in listOf(
                    OrderStatus.PAID, OrderStatus.PROCESSING,
                    OrderStatus.SHIPPED, OrderStatus.DELIVERED
                )
            }
            3 -> orders.filter { it.status == OrderStatus.COMPLETED }
            4 -> orders.filter { it.status == OrderStatus.CANCELLED }
            else -> orders
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("我的订单", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // 状态筛选
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { index, label ->
                    FilterChip(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(label) },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(bottom = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (orders.isEmpty()) "暂无订单，去商城逛逛吧" else "该状态下暂无订单",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (orders.isEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            OutlinedButton(
                                onClick = {
                                    navController.navigate(Screen.Mall.route) {
                                        popUpTo(Screen.Home.route)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("去逛商城")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { order ->
                        OrderCard(order) {
                            navController.navigate(Screen.OrderDetail.createRoute(order.id))
                        }
                    }
                }
            }
        }
    }
}

/** 订单状态 → 语义色（AppPalette 统一映射）。 */
private fun OrderStatus.color(): Color = when (this) {
    OrderStatus.PENDING_PAYMENT -> AppPalette.Warning
    OrderStatus.PAID, OrderStatus.PROCESSING,
    OrderStatus.SHIPPED, OrderStatus.DELIVERED -> AppPalette.Info
    OrderStatus.COMPLETED -> AppPalette.Success
    OrderStatus.CANCELLED -> AppPalette.Danger
}

/** 订单卡片：时间 + 状态徽标 + 商品行 + 金额，底部按状态给操作按钮。 */
@Composable
private fun OrderCard(order: Order, onClick: () -> Unit) {
    val product = MallBusinessRepository.getProductById(order.productId)
    val statusColor = order.status.color()

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            // 头部：订单号截断 + 时间 + 状态
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.createdAt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = order.status.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }

            Spacer(Modifier.height(10.dp))

            // 商品行：缩略图 + 名称/类型 + 数量 + 金额
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (product != null) {
                    ProductImage(
                        product = product,
                        modifier = Modifier.size(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        iconSize = 26.dp,
                        badgeSize = 34.dp
                    )
                    Spacer(Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.productName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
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
                Spacer(Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "¥${order.totalAmount.toInt()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = order.paymentMethod,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 底部操作：待支付 → 取消订单；已送达 → 确认收货
            if (order.status == OrderStatus.PENDING_PAYMENT || order.status == OrderStatus.DELIVERED) {
                Spacer(Modifier.height(10.dp))
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    if (order.status == OrderStatus.PENDING_PAYMENT) {
                        OutlinedButton(
                            onClick = { MallBusinessRepository.cancelOrder(order.id) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) { Text("取消订单", style = MaterialTheme.typography.labelMedium) }
                    }
                    if (order.status == OrderStatus.DELIVERED) {
                        Button(
                            onClick = { MallBusinessRepository.confirmReceipt(order.id) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                        ) { Text("确认收货", style = MaterialTheme.typography.labelMedium) }
                    }
                }
            }
        }
    }
}
