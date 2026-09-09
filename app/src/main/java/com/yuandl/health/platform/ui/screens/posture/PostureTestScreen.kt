package com.yuandl.health.platform.ui.screens.posture

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.yuandl.health.platform.navigation.Screen
import com.yuandl.health.platform.ui.components.PrimaryButton
import com.yuandl.health.platform.ui.components.SectionHeader
import com.yuandl.health.platform.ui.components.SurfaceCard
import com.yuandl.health.platform.ui.components.UiTokens
import com.yuandl.health.platform.ui.theme.AppPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostureTestScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var frontImageCaptured by remember { mutableStateOf(false) }
    var sideImageCaptured by remember { mutableStateOf(false) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var currentStep by remember { mutableIntStateOf(1) }

    // 相机运行时权限：未授权时展示引导卡，不进入拍摄流程
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedOnce by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) permissionDeniedOnce = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("AI体态自测", fontWeight = FontWeight.Bold)
                        Text("约 2 分钟完成", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, "返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(UiTokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            if (!hasCameraPermission) {
                CameraPermissionCard(
                    deniedOnce = permissionDeniedOnce,
                    onRequest = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onOpenSettings = {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null)
                                )
                            )
                        }
                    }
                )
            } else {
            SurfaceCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.primary, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    Spacer(Modifier.width(UiTokens.SpaceMd))
                    Column {
                        Text("让身体回到更好的状态", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(Modifier.height(3.dp))
                        Text("照片仅用于本次评估，结果仅作健康参考。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .78f))
                    }
                }
            }

            AssessmentStepper(currentStep)

            AnimatedVisibility(visible = currentStep == 1, enter = fadeIn(tween(280)) + scaleIn(initialScale = .98f)) {
                PhotoCaptureStep("拍摄正面照片", "请正对镜头自然站立，双脚并拢，双手自然下垂。", frontImageCaptured, { frontImageCaptured = true }, { currentStep = 2 }, eyebrow = "01 / 正面")
            }
            AnimatedVisibility(visible = currentStep == 2, enter = fadeIn(tween(280)) + scaleIn(initialScale = .98f)) {
                PhotoCaptureStep("拍摄右侧面照片", "保持身体放松，不要刻意挺胸或收腹，确保全身在取景框内。", sideImageCaptured, { sideImageCaptured = true }, { currentStep = 3 }, { currentStep = 1 }, "02 / 侧面")
            }
            AnimatedVisibility(visible = currentStep == 3, enter = fadeIn(tween(280)) + scaleIn(initialScale = .98f)) {
                AnalysisStep(isAnalyzing) {
                    if (isAnalyzing) return@AnalysisStep
                    isAnalyzing = true
                    scope.launch {
                        delay(3000)
                        isAnalyzing = false
                        navController.navigate(Screen.PostureReport.route)
                    }
                }
            }
            PhotoTipsCard()
            }
        }
    }
}

/** 相机权限引导卡：说明用途 + 授权按钮；被拒绝过则引导去系统设置。 */
@Composable
private fun CameraPermissionCard(
    deniedOnce: Boolean,
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit
) {
    SurfaceCard(containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMd)
        ) {
            Box(
                modifier = Modifier.size(64.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.PhotoCamera,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = "需要相机权限",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "拍摄正面与侧面照片用于 AI 体态分析，照片仅用于本次评估，不会保存或上传。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            if (deniedOnce) {
                Text(
                    text = "您已拒绝过授权，如需使用拍照自测，请前往系统设置开启相机权限。",
                    style = MaterialTheme.typography.bodySmall,
                    color = AppPalette.Warning,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSm)) {
                if (deniedOnce) {
                    OutlinedButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.height(UiTokens.ControlHeight),
                        shape = RoundedCornerShape(UiTokens.RadiusMd)
                    ) { Text("去系统设置") }
                }
                Button(
                    onClick = onRequest,
                    modifier = Modifier.height(UiTokens.ControlHeight),
                    shape = RoundedCornerShape(UiTokens.RadiusMd)
                ) { Text(if (deniedOnce) "再次尝试授权" else "授权相机") }
            }
        }
    }
}

@Composable
fun AssessmentStepper(currentStep: Int) {
    val labels = listOf("正面照片", "侧面照片", "生成报告")
    SurfaceCard(containerColor = MaterialTheme.colorScheme.surface) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            labels.forEachIndexed { index, label ->
                val step = index + 1
                val active = step <= currentStep
                val current = step == currentStep
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier.size(32.dp)
                            .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            .border(if (current) 3.dp else 0.dp, MaterialTheme.colorScheme.primary.copy(alpha = .18f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (step < currentStep) Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                        else Text(step.toString(), color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(label, style = MaterialTheme.typography.labelSmall, color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (current) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}

@Composable
fun PhotoCaptureStep(
    title: String,
    description: String,
    isCaptured: Boolean,
    onCapture: () -> Unit,
    onNext: () -> Unit,
    onPrevious: (() -> Unit)? = null,
    eyebrow: String = ""
) {
    Column(verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMd)) {
        SectionHeader(title = title, subtitle = description)
        if (eyebrow.isNotBlank()) Text(eyebrow.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        CameraPreviewCard(onCapture = onCapture, isCaptured = isCaptured)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSm)) {
            if (onPrevious != null) OutlinedButton(onClick = onPrevious, modifier = Modifier.weight(1f).height(UiTokens.ControlHeight)) { Text("上一步") }
            Button(
                onClick = onNext,
                enabled = isCaptured,
                modifier = Modifier.weight(1f).height(UiTokens.ControlHeight),
                shape = RoundedCornerShape(UiTokens.RadiusMd),
                colors = ButtonDefaults.buttonColors(disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant, disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant)
            ) { Text(if (isCaptured) "继续" else "请先拍照") }
        }
    }
}

@Composable
fun CameraPreviewCard(onCapture: () -> Unit, isCaptured: Boolean) {
    val scale by animateFloatAsState(if (isCaptured) 1.05f else 1f, tween(240), label = "capture_scale")
    Box(
        modifier = Modifier.fillMaxWidth().height(350.dp)
            .background(Color(0xFF152024), RoundedCornerShape(UiTokens.RadiusLg))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusLg))
    ) {
        CameraPreview()
        Box(modifier = Modifier.fillMaxSize().padding(18.dp)) {
            Text("请将全身置于框内", modifier = Modifier.align(Alignment.TopCenter).background(Color.Black.copy(alpha = .45f), RoundedCornerShape(UiTokens.Pill)).padding(horizontal = 12.dp, vertical = 7.dp), color = Color.White, style = MaterialTheme.typography.labelMedium)
            Box(modifier = Modifier.align(Alignment.Center).size(190.dp, 275.dp).border(1.5.dp, Color.White.copy(alpha = .72f), RoundedCornerShape(92.dp)))
            Text(if (isCaptured) "已完成拍摄，可继续" else "保持自然站姿", modifier = Modifier.align(Alignment.BottomCenter), color = Color.White.copy(alpha = .88f), style = MaterialTheme.typography.labelMedium)
        }
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).offset(y = 30.dp).scale(scale),
            shape = CircleShape,
            color = if (isCaptured) AppPalette.Success else MaterialTheme.colorScheme.primary,
            shadowElevation = UiTokens.ElevationFloating
        ) {
            IconButton(onClick = onCapture, modifier = Modifier.size(64.dp)) {
                Icon(if (isCaptured) Icons.Default.CheckCircle else Icons.Default.PhotoCamera, contentDescription = if (isCaptured) "已拍摄" else "拍照", tint = if (isCaptured) Color.White else MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(30.dp))
            }
        }
    }
}

@Composable
fun CameraPreview() {
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                try {
                    val provider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                    provider.unbindAll()
                    provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview)
                } catch (_: Exception) {
                    runCatching {
                        val provider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                        provider.unbindAll()
                        provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview)
                    }
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun AnalysisStep(isAnalyzing: Boolean, onStartAnalysis: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "analysis_pulse")
    val pulse by transition.animateFloat(1f, 1.08f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "analysis_scale")
    Column(verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMd), horizontalAlignment = Alignment.CenterHorizontally) {
        SectionHeader(title = "照片已准备好", subtitle = "AI 会从站姿对称性、头颈位置和骨盆角度进行初步分析")
        SurfaceCard(modifier = Modifier.fillMaxWidth(), containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.size(88.dp).scale(if (isAnalyzing) pulse else 1f).background(MaterialTheme.colorScheme.primary.copy(alpha = .12f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.BarChart, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(42.dp))
                }
                Spacer(Modifier.height(UiTokens.SpaceMd))
                Text(if (isAnalyzing) "正在生成你的报告" else "准备生成体态报告", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Spacer(Modifier.height(4.dp))
                Text(if (isAnalyzing) "正在比对关键姿态点，请稍候…" else "分析完成后，你会看到重点问题与改善建议。", textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .78f))
            }
        }
        if (isAnalyzing) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp), strokeWidth = 3.dp)
        } else {
            PrimaryButton(text = "开始生成报告", onClick = onStartAnalysis, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun PhotoTipsCard() {
    val tips = listOf("穿着贴身衣物，避免宽松衣服影响分析", "保持自然站姿，不要刻意挺胸或收腹", "双脚并拢，双手自然下垂", "确保光线充足，避免背光", "拍摄时保持手机稳定，照片清晰")
    SurfaceCard(containerColor = MaterialTheme.colorScheme.surface) {
        SectionHeader(title = "拍摄小贴士", subtitle = "准备充分，结果会更稳定")
        Spacer(Modifier.height(UiTokens.SpaceSm))
        tips.forEach { tip ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lightbulb, null, modifier = Modifier.size(17.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(UiTokens.SpaceSm))
                Text(tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
