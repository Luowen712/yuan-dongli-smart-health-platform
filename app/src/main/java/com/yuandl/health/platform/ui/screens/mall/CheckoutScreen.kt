package com.yuandl.health.platform.ui.screens.mall

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.yuandl.health.platform.data.model.Order
import com.yuandl.health.platform.data.repository.MallBusinessRepository
import com.yuandl.health.platform.data.repository.MallBusinessRepository.CartItem
import com.yuandl.health.platform.navigation.Screen

/**
 * 确认订单页（独立下单页）：
 * 承接「立即购买」与「购物车结算」两个入口，复用同一视觉与结算清单。
 * 地址可编辑、支付方式 mock 单选、提交后生成订单并弹窗反馈。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(navController: NavController, userId: String) {
    val items by MallBusinessRepository.checkoutItems.collectAsState()

    var receiver by remember { mutableStateOf("张三") }
    var phone by remember { mutableStateOf("138****1234") }
    var address by remember { mutableStateOf("上海市浦东新区张江路88号 3号楼 502室") }
    var showAddressDialog by remember { mutableStateOf(false) }

    var paymentMethod by remember { mutableStateOf("微信支付") }

    var lastOrder by remember { mutableStateOf<Order?>(null) }
    var showSuccess by remember { mutableStateOf(false) }
    var submitting by remember { mutableStateOf(false) }

    val totalCount = items.sumOf { it.quantity }
    val totalAmount = items.sumOf { item ->
        val unit = if (item.isRent) item.product.rentPrice ?: item.product.price else item.product.price
        unit * item.quantity
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("确认订单", fontWeight = FontWeight.Bold) },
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
            if (items.isNotEmpty()) {
                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "合计",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "¥${totalAmount.toInt()}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = {
                                if (submitting) return@Button
                                submitting = true
                                lastOrder = MallBusinessRepository.createCheckoutOrder(
                                    "$receiver $phone $address",
                                    paymentMethod,
                                    userId
                                )
                                showSuccess = true
                            },
                            enabled = !submitting,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text(if (submitting) "提交中…" else "提交订单")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (items.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("没有待结算的商品", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { AddressCard(receiver, phone, address) { showAddressDialog = true } }
                item { ItemsCard(items) }
                item { DeliveryCard() }
                item { AmountCard(totalAmount) }
                item { PaymentCard(paymentMethod) { paymentMethod = it } }
            }
        }
    }

    if (showAddressDialog) {
        AddressDialog(
            initialReceiver = receiver,
            initialPhone = phone,
            initialAddress = address,
            onDismiss = { showAddressDialog = false },
            onConfirm = { r, p, a ->
                receiver = r
                phone = p
                address = a
                showAddressDialog = false
            }
        )
    }

    if (showSuccess && lastOrder != null) {
        AlertDialog(
            onDismissRequest = { showSuccess = false; navController.popBackStack() },
            title = { Text("下单成功") },
            text = { Text("订单 ${lastOrder?.id} 已提交，可在我的订单中查看") },
            confirmButton = {
                TextButton(onClick = {
                    showSuccess = false
                    navController.navigate(Screen.OrderList.route) {
                        popUpTo(Screen.Mall.route)
                    }
                }) {
                    Text("查看订单", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSuccess = false; navController.popBackStack() }) {
                    Text("返回")
                }
            }
        )
    }
}

/** 收货地址卡：收货人 + 电话 + 地址，点击编辑。 */
@Composable
private fun AddressCard(receiver: String, phone: String, address: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = receiver,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = phone,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Default.KeyboardArrowRight,
                contentDescription = "编辑地址",
                tint = MaterialTheme.colorScheme.outline
            )
        }
    }
}

/** 商品清单卡：只读展示待结算商品（购买/租赁标签 + 单价×数量 + 小计）。 */
@Composable
private fun ItemsCard(items: List<CartItem>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
            items.forEachIndexed { index, item ->
                val unitPrice = if (item.isRent) item.product.rentPrice ?: item.product.price else item.product.price
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProductImage(
                        product = item.product,
                        modifier = Modifier.size(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        iconSize = 24.dp,
                        badgeSize = 32.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.product.name,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (item.isRent) {
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            }
                        ) {
                            Text(
                                text = if (item.isRent) "租赁" else "购买",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (item.isRent) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "¥${unitPrice.toInt()} × ${item.quantity}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "¥${(unitPrice * item.quantity).toInt()}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (index < items.size - 1) {
                    Divider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

/** 配送方式卡：快递配送（免运费）。 */
@Composable
private fun DeliveryCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Send,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "快递配送（免运费）",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** 金额明细卡：商品金额 / 运费 / 合计。 */
@Composable
private fun AmountCard(totalAmount: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "商品金额",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "¥${totalAmount.toInt()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "运费",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "¥0",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "合计",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "¥${totalAmount.toInt()}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/** 支付方式卡：微信支付 / 支付宝 mock 单选。 */
@Composable
private fun PaymentCard(selected: String, onSelect: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
            PaymentRow("微信支付", Color(0xFF07C160), selected == "微信支付") { onSelect("微信支付") }
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            PaymentRow("支付宝", Color(0xFF1677FF), selected == "支付宝") { onSelect("支付宝") }
        }
    }
}

@Composable
private fun PaymentRow(label: String, brandColor: Color, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(20.dp).background(brandColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label.take(1),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.primary, CircleShape)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.outline, CircleShape)
                )
            }
        }
    }
}

/** 收货地址编辑弹窗：收货人 / 电话 / 地址三字段。 */
@Composable
private fun AddressDialog(
    initialReceiver: String,
    initialPhone: String,
    initialAddress: String,
    onDismiss: () -> Unit,
    onConfirm: (receiver: String, phone: String, address: String) -> Unit
) {
    var receiver by remember { mutableStateOf(initialReceiver) }
    var phone by remember { mutableStateOf(initialPhone) }
    var address by remember { mutableStateOf(initialAddress) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("收货地址") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = receiver,
                    onValueChange = { receiver = it },
                    label = { Text("收货人") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("联系电话") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("详细地址") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(receiver, phone, address) }) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
