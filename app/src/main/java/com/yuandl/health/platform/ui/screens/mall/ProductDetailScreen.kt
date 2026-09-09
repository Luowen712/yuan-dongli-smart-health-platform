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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.yuandl.health.platform.data.repository.MallBusinessRepository
import com.yuandl.health.platform.data.repository.MallBusinessRepository.ProductItem
import com.yuandl.health.platform.navigation.Screen
import com.yuandl.health.platform.ui.theme.AppPalette
import kotlinx.coroutines.launch

/**
 * 商品详情页：图片占位 + 名称/评分 + 购买/租赁价格切换 + 描述 + 加购/立即购买。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(navController: NavController, productId: String) {
    val products by MallBusinessRepository.products.collectAsState()
    val product = products.find { it.id == productId }

    var isRentMode by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("商品详情", fontWeight = FontWeight.Bold) },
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
            if (product != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            MallBusinessRepository.addToCart(product, isRentMode)
                            scope.launch { snackbarHostState.showSnackbar("已加入购物车") }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        enabled = product.inStock,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("加入购物车")
                    }
                    Button(
                        onClick = {
                            MallBusinessRepository.startBuyNow(product, isRentMode)
                            navController.navigate(Screen.Checkout.route)
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        enabled = product.inStock,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("立即购买")
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (product == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("商品不存在或已下架", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            ProductHero(product)

            Spacer(Modifier.height(16.dp))

            // 购买 / 租赁切换
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { isRentMode = false },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isRentMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) { Text("购买") }
                Button(
                    onClick = { isRentMode = true },
                    modifier = Modifier.weight(1f),
                    enabled = product.rentPrice != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRentMode) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) { Text("租赁") }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = AppPalette.Star
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = String.format("%.1f", product.rating),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(12.dp))

            // 价格
            if (isRentMode && product.rentPrice != null) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "¥${product.rentPrice.toInt()}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = " /天",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    text = "¥${product.price.toInt()}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(16.dp))

            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(16.dp))

            Text("商品说明", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                text = product.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!product.inStock) {
                Spacer(Modifier.height(12.dp))
                Text("该商品暂时缺货", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun ProductHero(product: ProductItem) {
    ProductImage(
        product = product,
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),
        shape = RoundedCornerShape(16.dp),
        iconSize = 68.dp,
        badgeSize = 88.dp
    )
}
