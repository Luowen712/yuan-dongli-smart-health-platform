package com.yuandl.health.platform.ui.screens.community

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import com.yuandl.health.platform.data.model.Comment
import com.yuandl.health.platform.data.model.CommunityPost
import com.yuandl.health.platform.data.repository.CommunityBusinessRepository
import com.yuandl.health.platform.ui.components.Tag
import com.yuandl.health.platform.ui.theme.AppPalette

/**
 * 社区界面 - 朋友圈式动态流 + 封面区 + 全屏发布
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(navController: NavController) {
    val posts by CommunityBusinessRepository.posts.collectAsState()
    var showPublish by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { CommunityBusinessRepository.seedPosts(mockCommunityPosts()) }

    val categories = listOf("推荐", "科普", "问答", "打卡")
    var selectedCategory by remember { mutableStateOf("推荐") }
    val filteredPosts = remember(posts, selectedCategory) {
        when (selectedCategory) {
            "推荐" -> posts
            "科普" -> posts.filter { it.tags.any { t -> t.contains("科普") } }
            "问答" -> posts.filter { it.tags.any { t -> t.contains("问答") } || it.comments.isNotEmpty() }
            "打卡" -> posts.filter { it.tags.any { t -> t.contains("打卡") } }
            else -> posts
        }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 封面区（渐变背景 + 返回 + 相机发布 + 右下角头像）
            item {
                CoverHeader(
                    onBack = { navController.popBackStack() },
                    onPublish = { showPublish = true }
                )
            }

            // 分类 Tab
            item {
                LazyRow(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            leadingIcon = if (selectedCategory == cat) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }
            }

            // 动态流
            itemsIndexed(filteredPosts) { index, post ->
                PostCard(
                    post = post,
                    onLike = { CommunityBusinessRepository.toggleLike(post.id, "current_user") },
                    onComment = { text ->
                        CommunityBusinessRepository.addComment(
                            post.id,
                            Comment(
                                id = "c-${System.currentTimeMillis()}",
                                authorId = "current_user",
                                authorName = "我",
                                authorAvatar = "",
                                content = text,
                                createdAt = "刚刚"
                            )
                        )
                    }
                )
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
            }

            if (filteredPosts.isEmpty()) {
                item {
                    Text(
                        text = "该分类下暂无内容",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    if (showPublish) {
        PublishDialog(
            onDismiss = { showPublish = false },
            onPublish = { content, location ->
                CommunityBusinessRepository.publishPost(
                    CommunityPost(
                        id = System.currentTimeMillis().toString(),
                        authorId = "current_user",
                        authorName = "我",
                        authorAvatar = "",
                        title = "",
                        content = content,
                        images = emptyList(),
                        location = location,
                        tags = listOf("分享"),
                        likes = 0,
                        comments = emptyList(),
                        isLiked = false,
                        createdAt = "刚刚"
                    )
                )
                showPublish = false
            }
        )
    }
}

/**
 * 封面区：渐变背景 + 返回 + 相机发布 + 右下角头像
 */
@Composable
private fun CoverHeader(onBack: () -> Unit, onPublish: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
    ) {
        // 封面渐变背景
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
        )
        // 顶部按钮：返回 + 相机发布
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = Color.White)
            }
            Text(
                text = "健康社区",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            IconButton(onClick = onPublish) {
                Icon(Icons.Default.PhotoCamera, contentDescription = "发表", tint = Color.White)
            }
        }
        // 右下角头像
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(y = 20.dp)
                .padding(end = 16.dp)
                .size(56.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(2.dp, Color.White)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "我",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * 朋友圈式动态卡片：头像左、昵称+内容+九宫格+时间+互动右
 */
@Composable
fun PostCard(
    post: CommunityPost,
    onLike: () -> Unit,
    onComment: (String) -> Unit
) {
    val context = LocalContext.current
    var showActions by remember { mutableStateOf(false) }
    var showCommentBox by remember { mutableStateOf(false) }
    var commentInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // 头像
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = AppPalette.categoryColors[Math.floorMod(post.authorName.hashCode(), AppPalette.categoryColors.size)],
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = post.authorName.take(1),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                // 昵称
                Text(
                    text = post.authorName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                // 打卡徽标
                if (post.tags.any { it.contains("打卡") }) {
                    Spacer(Modifier.height(4.dp))
                    Tag(
                        text = "康复打卡",
                        containerColor = AppPalette.Success.copy(alpha = 0.16f),
                        contentColor = AppPalette.Success
                    )
                }
                // 标题
                if (post.title.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(post.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                // 内容
                Spacer(Modifier.height(4.dp))
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                // 标签
                if (post.tags.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        post.tags.forEach { tag -> Tag("#$tag") }
                    }
                }
                // 时间 + 位置 + ··· 互动
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = post.createdAt + if (post.location.isNotBlank()) " · ${post.location}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { showActions = !showActions }
                    ) {
                        Text(
                            text = "···",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                // 互动按钮区
                if (showActions) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ActionItem(
                            icon = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            label = if (post.isLiked) "已赞" else "赞",
                            tint = if (post.isLiked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            onClick = onLike
                        )
                        ActionItem(
                            icon = Icons.Outlined.ChatBubbleOutline,
                            label = "评论",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            onClick = { showCommentBox = !showCommentBox }
                        )
                        ActionItem(
                            icon = Icons.Outlined.Share,
                            label = "分享",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            onClick = { Toast.makeText(context, "分享功能开发中", Toast.LENGTH_SHORT).show() }
                        )
                    }
                }
                // 赞名单
                if (post.likes > 0) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${post.likes} 人觉得很赞",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                // 评论列表
                if (post.comments.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        post.comments.forEach { comment ->
                            Text(
                                text = "${comment.authorName}：${comment.content}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                // 评论输入
                if (showCommentBox) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextField(
                            value = commentInput,
                            onValueChange = { commentInput = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("评论...", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                        Spacer(Modifier.width(6.dp))
                        TextButton(onClick = {
                            if (commentInput.isNotBlank()) {
                                onComment(commentInput)
                                commentInput = ""
                                showCommentBox = false
                            }
                        }) {
                            Text("发送")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

/**
 * 全屏发布页：取消/发表 + 文字 + 位置
 */
@Composable
fun PublishDialog(
    onDismiss: () -> Unit,
    onPublish: (content: String, location: String) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 顶部栏
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Spacer(Modifier.weight(1f))
                    Text("发表动态", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = { onPublish(content, location) },
                        enabled = content.isNotBlank()
                    ) { Text("发表") }
                }
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                // 文字输入
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    placeholder = { Text("这一刻的想法...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
                Spacer(Modifier.height(16.dp))
                // 位置
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { location = if (location.isBlank()) "北京市朝阳区" else "" }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (location.isBlank()) "所在位置" else location,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (location.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

/**
 * 社区预置 mock 动态：首次进入时 seed 到仓库，之后状态由仓库维护。
 */
private fun mockCommunityPosts(): List<CommunityPost> {
    return listOf(
        CommunityPost(
            id = "1",
            authorId = "user1",
            authorName = "张三",
            authorAvatar = "",
            title = "",
            content = "经过3个月的康复训练，我的肩颈疼痛明显减轻了。最重要的是坚持每天做康复师教的拉伸动作，不要偷懒！大家加油！",
            images = emptyList(),
            location = "上海市浦东新区",
            tags = listOf("康复打卡", "肩颈疼痛"),
            likes = 45,
            comments = listOf(
                Comment("c1", "user2", "李四", "", "太棒了！我也在坚持做", "2小时前"),
                Comment("c2", "user3", "王五", "", "请问做的是什么拉伸？", "1小时前")
            ),
            isLiked = false,
            createdAt = "3小时前"
        ),
        CommunityPost(
            id = "2",
            authorId = "user2",
            authorName = "李四",
            authorAvatar = "",
            title = "泡沫轴放松小腿",
            content = "每天训练后用泡沫轴滚小腿 3 分钟，第二天酸痛感明显降低，推荐给跑步的朋友。",
            images = emptyList(),
            location = "北京市朝阳区",
            tags = listOf("康复打卡"),
            likes = 28,
            comments = emptyList(),
            isLiked = false,
            createdAt = "5小时前"
        ),
        CommunityPost(
            id = "3",
            authorId = "user4",
            authorName = "赵六",
            authorAvatar = "",
            title = "",
            content = "请问腰肌劳损适合做平板支撑吗？有康复师能解答一下吗？",
            images = emptyList(),
            location = "广州市天河区",
            tags = listOf("问答"),
            likes = 6,
            comments = listOf(
                Comment("c3", "user5", "康复师老周", "", "急性期不建议，先做温和的桥式训练，缓解后再逐步加强核心。", "30分钟前")
            ),
            isLiked = false,
            createdAt = "8小时前"
        )
    )
}
