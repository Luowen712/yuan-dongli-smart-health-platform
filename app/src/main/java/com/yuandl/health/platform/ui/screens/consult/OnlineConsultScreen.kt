package com.yuandl.health.platform.ui.screens.consult
import com.yuandl.health.platform.ui.theme.AppPalette

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 在线咨询界面 - 症状描述、紧急程度、治疗师选择、聊天界面
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnlineConsultScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    var currentStep by remember { mutableIntStateOf(1) }
    var symptomDescription by remember { mutableStateOf("") }
    var selectedUrgency by remember { mutableStateOf<UrgencyLevel?>(null) }
    var selectedTherapist by remember { mutableStateOf<ConsultTherapist?>(null) }
    val messages = remember { mutableStateListOf<ConsultMessage>() }
    var newMessage by remember { mutableStateOf("") }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        when (currentStep) {
                            1 -> "症状描述"
                            2 -> "选择紧急程度"
                            3 -> "选择治疗师"
                            else -> "在线咨询"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { 
                        if (currentStep > 1) currentStep-- else navController.popBackStack() 
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentStep) {
                1 -> {
                    SymptomDescriptionStep(
                        description = symptomDescription,
                        onDescriptionChange = { symptomDescription = it },
                        onNext = { if (symptomDescription.isNotEmpty()) currentStep = 2 }
                    )
                }
                2 -> {
                    UrgencySelectionStep(
                        selectedUrgency = selectedUrgency,
                        onSelect = { selectedUrgency = it },
                        onNext = { if (selectedUrgency != null) currentStep = 3 }
                    )
                }
                3 -> {
                    TherapistSelectionStep(
                        selectedTherapist = selectedTherapist,
                        onSelect = { selectedTherapist = it },
                        onStartConsult = { 
                            if (selectedTherapist != null) {
                                // 初始化聊天记录
                                messages.add(
                                    ConsultMessage(
                                        content = "您好，我是${selectedTherapist!!.name}医生，请问有什么可以帮您的？",
                                        isFromUser = false,
                                        timestamp = "10:00"
                                    )
                                )
                                currentStep = 4
                            }
                        }
                    )
                }
                4 -> {
                    ChatInterface(
                        messages = messages,
                        newMessage = newMessage,
                        onMessageChange = { newMessage = it },
                        onSend = {
                            if (newMessage.isNotBlank()) {
                                messages.add(
                                    ConsultMessage(
                                        content = newMessage,
                                        isFromUser = true,
                                        timestamp = "10:01"
                                    )
                                )
                                newMessage = ""
                                
                                // 模拟医生回复
                                scope.launch {
                                    delay(1000)
                                    messages.add(
                                        ConsultMessage(
                                            content = "感谢您的描述。根据您提供的信息，建议您注意休息，避免剧烈运动。如果有持续不适，请及时就医。",
                                            isFromUser = false,
                                            timestamp = "10:02"
                                        )
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * 症状描述步骤
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SymptomDescriptionStep(
    description: String,
    onDescriptionChange: (String) -> Unit,
    onNext: () -> Unit
) {
    val commonSymptoms = listOf(
        "颈肩疼痛", "腰背酸痛", "关节不适", "运动损伤", 
        "术后康复", "姿势矫正", "肌肉紧张", "其他"
    )
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                text = "请描述您的症状",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "请详细描述您的症状，包括：\n• 疼痛部位和性质\n• 症状持续时间\n• 是否影响日常活动\n• 既往病史",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
        
        item {
            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                placeholder = { Text("请详细描述您的症状...") },
                maxLines = 10
            )
        }
        
        item {
            Text(
                text = "常见症状标签",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                commonSymptoms.forEach { symptom ->
                    SuggestionChip(
                        onClick = { 
                            val newDesc = if (description.isEmpty()) symptom else "$description, $symptom"
                            onDescriptionChange(newDesc)
                        },
                        label = { Text(symptom) }
                    )
                }
            }
        }
        
        item {
            Button(
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = description.isNotEmpty()
            ) {
                Icon(Icons.Default.ArrowForward, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("下一步", style = MaterialTheme.typography.titleMedium)
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * 紧急程度选择步骤
 */
enum class UrgencyLevel(val displayName: String, val description: String, val color: Color, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    LOW("低", "非紧急，可等待安排", AppPalette.Success, Icons.Default.Schedule),
    MEDIUM("中", "较急，希望尽快安排", AppPalette.Warning, Icons.Default.PriorityHigh),
    HIGH("高", "紧急，需要立即咨询", AppPalette.Danger, Icons.Default.Warning)
}

@Composable
fun UrgencySelectionStep(
    selectedUrgency: UrgencyLevel?,
    onSelect: (UrgencyLevel) -> Unit,
    onNext: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                text = "选择紧急程度",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        
        items(UrgencyLevel.values().toList()) { level ->
            UrgencyCard(
                level = level,
                isSelected = selectedUrgency == level,
                onClick = { onSelect(level) }
            )
        }
        
        item {
            Button(
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = selectedUrgency != null
            ) {
                Icon(Icons.Default.ArrowForward, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("下一步", style = MaterialTheme.typography.titleMedium)
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun UrgencyCard(level: UrgencyLevel, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) level.color.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected) ButtonDefaults.outlinedButtonBorder.copy(
            width = 2.dp,
            brush = androidx.compose.ui.graphics.SolidColor(level.color)
        ) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                level.icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = level.color
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${level.displayName}紧急",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = level.color
                )
                Text(
                    text = level.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isSelected) {
                Icon(
                    Icons.Default.Done,
                    contentDescription = null,
                    tint = level.color
                )
            }
        }
    }
}

/**
 * 治疗师选择步骤
 */
data class ConsultTherapist(
    val id: String,
    val name: String,
    val title: String,
    val specialty: String,
    val rating: Float,
    val avatarColor: Color
)

@Composable
fun TherapistSelectionStep(
    selectedTherapist: ConsultTherapist?,
    onSelect: (ConsultTherapist) -> Unit,
    onStartConsult: () -> Unit
) {
    val therapists = getMockConsultTherapists()
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                text = "选择治疗师",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        
        items(therapists) { therapist ->
            ConsultTherapistCard(
                therapist = therapist,
                isSelected = selectedTherapist == therapist,
                onSelect = { onSelect(therapist) }
            )
        }
        
        item {
            Button(
                onClick = onStartConsult,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = selectedTherapist != null
            ) {
                Icon(Icons.Default.Forum, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("开始咨询", style = MaterialTheme.typography.titleMedium)
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ConsultTherapistCard(therapist: ConsultTherapist, isSelected: Boolean, onSelect: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = therapist.avatarColor,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = therapist.name.take(1),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = therapist.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${therapist.title} · ${therapist.specialty}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = AppPalette.Star
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = String.format("%.1f", therapist.rating),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            
            if (isSelected) {
                Icon(
                    Icons.Default.Done,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * 聊天界面
 */
data class ConsultMessage(
    val content: String,
    val isFromUser: Boolean,
    val timestamp: String
)

@Composable
fun ChatInterface(
    messages: List<ConsultMessage>,
    newMessage: String,
    onMessageChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // 聊天消息列表
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            reverseLayout = true
        ) {
            items(messages.reversed()) { message ->
                MessageBubble(message)
            }
        }
        
        // 输入栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newMessage,
                onValueChange = onMessageChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("输入消息...") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = { onSend() }
                ),
                maxLines = 3,
                shape = RoundedCornerShape(24.dp)
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            IconButton(
                onClick = onSend,
                enabled = newMessage.isNotBlank(),
                modifier = Modifier
                    .background(
                        color = if (newMessage.isNotBlank()) MaterialTheme.colorScheme.primary else Color.Gray,
                        shape = CircleShape
                    )
            ) {
                Icon(
                    Icons.Default.Send,
                    contentDescription = "发送",
                    tint = if (newMessage.isNotBlank()) MaterialTheme.colorScheme.onPrimary else Color.White
                )
            }
        }
    }
}

@Composable
fun MessageBubble(message: ConsultMessage) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = if (message.isFromUser) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = if (message.isFromUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (message.isFromUser) 16.dp else 4.dp,
                        bottomEnd = if (message.isFromUser) 4.dp else 16.dp
                    )
                )
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = message.content,
                color = if (message.isFromUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(
            text = message.timestamp,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}

/**
 * 获取模拟咨询治疗师数据
 */
fun getMockConsultTherapists(): List<ConsultTherapist> {
    return listOf(
        ConsultTherapist(
            id = "1",
            name = "李明",
            title = "高级康复师",
            specialty = "运动康复",
            rating = 4.8f,
            avatarColor = AppPalette.Info
        ),
        ConsultTherapist(
            id = "2",
            name = "王芳",
            title = "物理治疗师",
            specialty = "疼痛管理",
            rating = 4.9f,
            avatarColor = AppPalette.Success
        ),
        ConsultTherapist(
            id = "3",
            name = "张伟",
            title = "运动康复师",
            specialty = "运动损伤",
            rating = 4.7f,
            avatarColor = AppPalette.Warning
        )
    )
}
