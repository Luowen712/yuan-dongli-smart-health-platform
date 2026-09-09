package com.yuandl.health.platform.ui.screens.personal

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.yuandl.health.platform.data.model.PainLevel
import android.graphics.Color as AndroidColor
import com.yuandl.health.platform.ui.components.UiTokens
import com.yuandl.health.platform.ui.theme.AppPalette

/**
 * Personal record hub. Keeps all existing tabs and routes, but replaces the
 * default TabRow with a compact segmented control consistent with the new UI kit.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalServiceScreen(
    navController: NavController,
    initialTab: Int = 0
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    val tabs = listOf("疼痛记录", "关节活动度", "康复打卡")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tabs[selectedTab], style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = UiTokens.ScreenPadding, vertical = UiTokens.SpaceSm),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = UiTokens.ElevationSm),
                shape = RoundedCornerShape(UiTokens.RadiusLg)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabs.forEachIndexed { index, title ->
                        val selected = selectedTab == index
                        Text(
                            text = title,
                            modifier = Modifier.weight(1f)
                                .clip(RoundedCornerShape(UiTokens.RadiusMd))
                                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .clickable { selectedTab = index }
                                .padding(vertical = 10.dp),
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            when (selectedTab) {
                0 -> PainRecordTab()
                1 -> RangeOfMotionTab()
                else -> RehabilitationCheckInTab(onOpenPainRecord = { selectedTab = 0 })
            }
        }
    }
}

/**
 * 疼痛记录标签页
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PainRecordTab() {
    var selectedPainLevel by remember { mutableIntStateOf(2) }
    var selectedBodyPart by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var showSubmittedDialog by remember { mutableStateOf(false) }
    
    val bodyParts = listOf("颈部", "肩部", "背部", "腰部", "髋部", "膝部", "踝部", "肘部")
    val currentLevel = PainLevel.values().first { it.value == selectedPainLevel }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = UiTokens.ScreenPadding),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
    ) {
        item {
            PainStatusCard(level = currentLevel, bodyPart = selectedBodyPart)
        }

        item {
            // 疼痛等级选择
            Text(
                text = "选择疼痛等级",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PainLevel.values().forEach { level ->
                    PainLevelSelector(
                        level = level,
                        isSelected = selectedPainLevel == level.value,
                        onClick = { selectedPainLevel = level.value }
                    )
                }
            }
        }
        
        item {
            // 身体部位选择
            Text(
                text = "选择疼痛部位",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                bodyParts.chunked(4).forEach { rowParts ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowParts.forEach { part ->
                            BodyPartButton(
                                part = part,
                                isSelected = selectedBodyPart == part,
                                onClick = { selectedBodyPart = part },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        repeat(4 - rowParts.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        
        item {
            // 描述输入
            Text(
                text = "补充描述（可选）",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("描述疼痛的具体情况...") },
                maxLines = 3
            )
        }
        
        item {
            // 提交按钮
            Button(
                onClick = {
                    showSubmittedDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(UiTokens.ControlHeight)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("提交记录")
            }
        }
        
        item {
            // 历史记录
            Text(
                text = "历史记录",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        val mockHistory = getMockPainRecords()
        items(mockHistory) { record ->
            PainRecordCard(record)
        }
        
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
    
    if (showSubmittedDialog) {
        AlertDialog(
            onDismissRequest = { showSubmittedDialog = false },
            title = { Text("记录成功") },
            text = { Text("您的疼痛记录已保存，医生将在下次就诊时查看") },
            confirmButton = {
                TextButton(onClick = { showSubmittedDialog = false }) {
                    Text("确定")
                }
            }
        )
    }
}

/**
 * 当前不适状态摘要卡片
 */
@Composable
private fun PainStatusCard(level: PainLevel, bodyPart: String) {
    val accent = parseHexColor(level.colorHex)
    val containerColor = accent.copy(alpha = 0.12f).compositeOver(MaterialTheme.colorScheme.surface)
    val status = if (bodyPart.isBlank()) "${level.displayName} - 请选择部位" else "${level.displayName} - $bodyPart"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = UiTokens.ElevationSm),
        shape = RoundedCornerShape(UiTokens.RadiusLg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(UiTokens.BlockPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = accent.copy(alpha = 0.18f).compositeOver(containerColor)
            ) {
                Icon(
                    imageVector = Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp),
                    tint = accent
                )
            }
            Spacer(modifier = Modifier.width(UiTokens.SpaceMd))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "当前不适状态",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = status,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "持续记录有助于观察恢复变化",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(UiTokens.Pill),
                color = accent.copy(alpha = 0.16f).compositeOver(containerColor)
            ) {
                Text(
                    text = "${level.value}/4",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }
    }
}

@Composable
fun PainLevelSelector(level: PainLevel, isSelected: Boolean, onClick: () -> Unit) {
    val selectionScale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.92f,
        animationSpec = tween(durationMillis = 180),
        label = "pain-level-scale"
    )
    val levelColor = parseHexColor(level.colorHex)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .scale(selectionScale)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = if (isSelected) levelColor else Color.Gray.copy(alpha = 0.3f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = level.value.toString(),
                color = if (isSelected) Color.White else Color.Gray,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = level.displayName,
            style = MaterialTheme.typography.bodySmall,
            color = if (isSelected) levelColor else Color.Gray,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/**
 * 身体部位按钮
 */
@Composable
fun BodyPartButton(
    part: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = part,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * 疼痛记录卡片
 */
data class PainRecordItem(
    val date: String,
    val level: PainLevel,
    val bodyPart: String,
    val description: String
)

@Composable
fun PainRecordCard(record: PainRecordItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(UiTokens.RadiusLg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = parseHexColor(record.level.colorHex).copy(alpha = 0.2f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = record.level.value.toString(),
                    color = parseHexColor(record.level.colorHex),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${record.bodyPart} - ${record.level.displayName}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                if (record.description.isNotEmpty()) {
                    Text(
                        text = record.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = record.date,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 关节活动度标签页
 */
@Composable
fun RangeOfMotionTab() {
    var selectedJoint by remember { mutableStateOf("肩部") }
    var flexionValue by remember { mutableStateOf("") }
    var extensionValue by remember { mutableStateOf("") }
    var abductionValue by remember { mutableStateOf("") }
    var romRecords by remember { mutableStateOf(getMockROMRecords()) }
    var showSubmittedDialog by remember { mutableStateOf(false) }
    
    val joints = listOf("肩部", "肘部", "腕部", "髋部", "膝部", "踝部")
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = UiTokens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
    ) {
        item {
            // 关节选择
            Text(
                text = "选择关节",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(joints) { joint ->
                    OutlinedButton(
                        onClick = { selectedJoint = joint },
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(joint)
                    }
                }
            }
        }
        
        item {
            // 测量指南
            MeasurementGuideCard(joint = selectedJoint)
        }
        
        item {
            // 输入字段
            Text(
                text = "输入活动度数据（角度）",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            OutlinedTextField(
                value = flexionValue,
                onValueChange = { flexionValue = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("前屈角度") },
                placeholder = { Text("正常范围：0-180°") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = extensionValue,
                onValueChange = { extensionValue = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("后伸角度") },
                placeholder = { Text("正常范围：0-60°") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = abductionValue,
                onValueChange = { abductionValue = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("外展角度") },
                placeholder = { Text("正常范围：0-180°") }
            )
        }
        
        item {
            // 提交按钮
            Button(
                onClick = {
                    val flexion = flexionValue.toIntOrNull() ?: 0
                    val extension = extensionValue.toIntOrNull() ?: 0
                    val abduction = abductionValue.toIntOrNull() ?: 0
                    val record = ROMRecord(
                        date = "刚刚",
                        joint = selectedJoint,
                        flexion = flexion,
                        extension = extension,
                        abduction = abduction
                    )
                    romRecords = listOf(record) + romRecords
                    flexionValue = ""
                    extensionValue = ""
                    abductionValue = ""
                    showSubmittedDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(UiTokens.ControlHeight)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("保存记录")
            }
        }
        
        item {
            // 历史记录
            Text(
                text = "历史记录",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        
        items(romRecords) { record ->
            ROMRecordCard(record)
        }
        
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showSubmittedDialog) {
        AlertDialog(
            onDismissRequest = { showSubmittedDialog = false },
            title = { Text("记录成功") },
            text = { Text("关节活动度记录已保存") },
            confirmButton = {
                TextButton(onClick = { showSubmittedDialog = false }) { Text("确定") }
            }
        )
    }
}

/**
 * 测量指南卡片
 */
@Composable
fun MeasurementGuideCard(joint: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        shape = RoundedCornerShape(UiTokens.RadiusLg)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${joint}测量指南",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = getMeasurementGuide(joint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
fun getMeasurementGuide(joint: String): String {
    return when (joint) {
        "肩部" -> "1. 前屈：手臂从身体前方抬起\n2. 后伸：手臂从身体后方向后伸展\n3. 外展：手臂从身体侧方抬起"
        "肘部" -> "1. 屈曲：前臂向大臂靠拢\n2. 伸展：前臂远离大臂伸直"
        "髋部" -> "1. 前屈：大腿向腹部靠拢\n2. 后伸：大腿向后伸展\n3. 外展：大腿向侧方展开"
        "膝部" -> "1. 屈曲：小腿向大臂靠拢\n2. 伸展：小腿伸直"
        else -> "请根据关节自然活动范围进行测量"
    }
}

/**
 * 关节活动度记录数据类
 */
data class ROMRecord(
    val date: String,
    val joint: String,
    val flexion: Int,
    val extension: Int,
    val abduction: Int
)

@Composable
fun ROMRecordCard(record: ROMRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(UiTokens.RadiusLg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = record.joint,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = record.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("前屈", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${record.flexion}°", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("后伸", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${record.extension}°", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("外展", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${record.abduction}°", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * 康复打卡标签页
 */
@Composable
fun RehabilitationCheckInTab(
    onOpenPainRecord: () -> Unit
) {
    var exercises by remember { mutableStateOf(getMockExercises()) }
    var showSubmittedDialog by remember { mutableStateOf(false) }
    val completedCount = exercises.count { it.isCompleted }
    val hasCompletedExercise = completedCount > 0
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = UiTokens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
    ) {
        item {
            // 打卡统计卡片
            CheckInStatsCard(completedCount = completedCount, totalCount = exercises.size)
        }
        
        item {
            // 日历连续打卡显示
            CalendarStreakCard()
        }

        item {
            PainRecordEntryCard(onClick = onOpenPainRecord)
        }
        
        item {
            // 训练列表
            Text(
                text = "今日训练",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        
        items(exercises) { exercise ->
            ExerciseCard(
                exercise = exercise,
                isChecked = exercise.isCompleted,
                onCheckClick = {
                    exercises = exercises.map { currentExercise ->
                        if (currentExercise.name == exercise.name) {
                            currentExercise.copy(isCompleted = !currentExercise.isCompleted)
                        } else {
                            currentExercise
                        }
                    }
                }
            )
        }
        
        item {
            // 一键打卡按钮
            Button(
                onClick = { showSubmittedDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(UiTokens.ControlHeight),
                enabled = hasCompletedExercise,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Icon(Icons.Default.Done, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("完成今日打卡", style = MaterialTheme.typography.titleMedium)
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showSubmittedDialog) {
        AlertDialog(
            onDismissRequest = { showSubmittedDialog = false },
            title = { Text("打卡成功") },
            text = {
                Text("已记录 $completedCount/${exercises.size} 项训练完成情况，请继续保持。")
            },
            confirmButton = {
                TextButton(onClick = { showSubmittedDialog = false }) {
                    Text("确定")
                }
            }
        )
    }
}

/**
 * 打卡统计卡片
 */
@Composable
fun CheckInStatsCard(completedCount: Int, totalCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        shape = RoundedCornerShape(UiTokens.RadiusLg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem("今日完成", "$completedCount/$totalCount", Icons.Default.DoneAll)
            StatItem("本月打卡", "18天", Icons.Default.CalendarMonth)
            StatItem("总打卡", "45天", Icons.Default.Star)
        }
    }
}

@Composable
fun PainRecordEntryCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(UiTokens.RadiusLg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.EditNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "记录疼痛情况",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "快速进入疼痛记录页面，补充当前疼痛等级与部位",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun StatItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = AppPalette.Success
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
        )
    }
}

/**
 * 日历连续打卡卡片
 */
@Composable
fun CalendarStreakCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(UiTokens.RadiusLg)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "本月打卡记录",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            // 简化的日历显示
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                (1..14).forEach { day ->
                    val isChecked = day <= 7 || day == 10 || day == 12
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                color = if (isChecked) MaterialTheme.colorScheme.secondary else Color.Transparent,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isChecked) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * 训练项目数据类
 */
data class ExerciseItem(
    val name: String,
    val sets: Int,
    val reps: Int,
    val description: String,
    val isCompleted: Boolean
)

@Composable
fun ExerciseCard(exercise: ExerciseItem, isChecked: Boolean, onCheckClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable(onClick = onCheckClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isChecked) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(UiTokens.RadiusLg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isChecked,
                onCheckedChange = { onCheckClick() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${exercise.sets}组 × ${exercise.reps}次",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = exercise.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 获取模拟疼痛记录
 */
fun getMockPainRecords(): List<PainRecordItem> {
    return listOf(
        PainRecordItem("2024-05-14", PainLevel.MODERATE, "肩部", "长时间办公后肩部酸痛"),
        PainRecordItem("2024-05-13", PainLevel.MILD, "颈部", "轻微僵硬"),
        PainRecordItem("2024-05-12", PainLevel.SEVERE, "腰部", "弯腰时疼痛明显"),
        PainRecordItem("2024-05-10", PainLevel.MILD, "膝部", "运动后轻微不适")
    )
}

/**
 * 获取模拟关节活动度记录
 */
fun getMockROMRecords(): List<ROMRecord> {
    return listOf(
        ROMRecord("2024-05-14", "肩部", 160, 50, 170),
        ROMRecord("2024-05-13", "肩部", 155, 45, 165),
        ROMRecord("2024-05-12", "膝部", 130, 0, 0),
        ROMRecord("2024-05-10", "髋部", 110, 25, 40)
    )
}

/**
 * 获取模拟训练项目
 */
fun getMockExercises(): List<ExerciseItem> {
    return listOf(
        ExerciseItem("颈部旋转训练", 3, 10, "缓慢旋转头部，左右各10次", true),
        ExerciseItem("肩部拉伸", 2, 15, "双臂交叉拉伸，保持15秒", true),
        ExerciseItem("核心强化", 3, 20, "平板支撑，每组20秒", false),
        ExerciseItem("骨盆倾斜练习", 3, 12, "仰卧位骨盆前后倾斜", false),
        ExerciseItem("胸肌拉伸", 2, 30, "门框拉伸，保持30秒", false)
    )
}

private fun parseHexColor(colorHex: String): Color {
    return runCatching {
        Color(AndroidColor.parseColor(colorHex))
    }.getOrElse {
        Color.Gray
    }
}
