package com.marwanisawi.specpc.chat

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marwanisawi.specpc.data.ChatMessage
import com.marwanisawi.specpc.data.ChatUiState
import com.marwanisawi.specpc.data.PcSpec
import com.marwanisawi.specpc.data.SavedPcSpec
import com.marwanisawi.specpc.data.ServerStatus
import com.marwanisawi.specpc.data.SpecOptions
import com.marwanisawi.specpc.network.GpuSearchItem
import com.marwanisawi.specpc.ui.theme.SpecPCTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem

@Composable
fun ChatScreen(chatViewModel: ChatViewModel = viewModel()) {
    val state by chatViewModel.uiState.collectAsStateWithLifecycle()

    ChatUI(
        state = state,
        onBannerClick = chatViewModel::onBannerClick,
        onSheetDismissed = chatViewModel::onSheetDismissed,
        onCpuQueryChanged = chatViewModel::onCpuQueryChanged,
        onCpuSelected = chatViewModel::onCpuSelected,
        onGpuQueryChanged = chatViewModel::onGpuQueryChanged,
        onGpuSelected = chatViewModel::onGpuSelected,
        onRamSelected = chatViewModel::onRamSelected,
        onTargetInputChanged = chatViewModel::onTargetInputChanged,
        onGameSelected = chatViewModel::onGameSelected,
        onSpecSubmitted = chatViewModel::onSpecSubmitted,
        onSavedPcSelected = chatViewModel::onSavedPcSelected,
    )
}

@Composable
fun ChatUI(
    state: ChatUiState,
    onBannerClick: () -> Unit,
    onSheetDismissed: () -> Unit,
    onCpuQueryChanged: (String) -> Unit,
    onCpuSelected: (String) -> Unit,
    onGpuQueryChanged: (String) -> Unit,
    onGpuSelected: (GpuSearchItem) -> Unit,
    onRamSelected: (Int) -> Unit,
    onTargetInputChanged: (String) -> Unit,
    onGameSelected: (String) -> Unit,
    onSpecSubmitted: () -> Unit,
    onSavedPcSelected: (SavedPcSpec) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ChatTopBar(serverStatus = state.serverStatus)
            SpecBanner(
                hasActiveDraft = state.draftSpec.cpu.isNotBlank() || state.draftSpec.gpu.isNotBlank(),
                onClick = onBannerClick
            )
            MessagesList(
                messages = state.messages,
                isAiTyping = state.isAiTyping,
                modifier = Modifier.weight(weight = 1f)
            )
        }

        SpecBottomSheet(
            state = state,
            onCpuQueryChanged = onCpuQueryChanged,
            onCpuSelected = onCpuSelected,
            onGpuQueryChanged = onGpuQueryChanged,
            onGpuSelected = onGpuSelected,
            onRamSelected = onRamSelected,
            onTargetInputChanged = onTargetInputChanged,
            onGameSelected = onGameSelected,
            onDismissed = onSheetDismissed,
            onSubmitted = onSpecSubmitted,
            onSavedPcSelected = onSavedPcSelected
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ChatPreview() {
    SpecPCTheme {
        val fakeSpec = PcSpec(
            cpu = "AMD Ryzen 7 7800X3D",
            gpu = "Nvidia GeForce RTX 4070 Super",
            ramGb = 32,
            vramGb = 12,
            targetTitle = "Cyberpunk 2077"
        )
        val fakeMessages = listOf(
            ChatMessage.User(
                id = "u1",
                text = "Forecast request for Cyberpunk 2077\n" +
                        "• CPU: ${fakeSpec.cpu}\n" +
                        "• GPU: ${fakeSpec.gpu} (${fakeSpec.vramGb} GB VRAM)\n" +
                        "• RAM: ${fakeSpec.ramGb} GB",
                specSnapshot = fakeSpec
            ),
            ChatMessage.Ai(
                id = "a1",
                text = "Verdict for Cyberpunk 2077: Recommended\nSmooth performance on high settings."
            )
        )

        ChatUI(
            state = ChatUiState(
                messages = fakeMessages,
                isSpecSheetVisible = false,
                isAiTyping = true,
                serverStatus = ServerStatus.READY
            ),
            onBannerClick = {},
            onSheetDismissed = {},
            onCpuQueryChanged = {},
            onCpuSelected = {},
            onGpuQueryChanged = {},
            onGpuSelected = {},
            onRamSelected = {},
            onTargetInputChanged = {},
            onGameSelected = {},
            onSpecSubmitted = {},
            onSavedPcSelected = {}
        )
    }
}

@Composable
private fun ChatTopBar(serverStatus: ServerStatus) {
    val extra = SpecPCTheme.extraColors
    val (dotColor, label) = when (serverStatus) {
        ServerStatus.READY -> extra.statusRecommended to "Model Ready"
        ServerStatus.UPDATING -> extra.statusMinimum to "Model Updating..."
        ServerStatus.CONNECTING -> MaterialTheme.colorScheme.onSurfaceVariant to "Connecting..."
        ServerStatus.OFFLINE -> extra.statusCantRun to "Server Offline"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "SpecPC",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp
            )
            Text(
                text = "AI Performance Forecaster",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(size = 7.dp)
                    .clip(CircleShape)
                    .background(color = dotColor)
            )
            Spacer(Modifier.width(width = 6.dp))
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun SpecBanner(hasActiveDraft: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(size = 18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(size = 38.dp)
                    .clip(shape = RoundedCornerShape(size = 12.dp))
                    .background(brush = SpecPCTheme.extraColors.accentGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Memory,
                    contentDescription = null,
                    tint = Color.White
                )
            }
            Spacer(Modifier.width(width = 12.dp))
            Column(modifier = Modifier.weight(weight = 1f)) {
                Text(
                    text = if (hasActiveDraft) "Continue your PC spec" else "Add your PC specs",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Tap to select CPU, GPU, RAM & target game",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowUpward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(size = 16.dp)
            )
        }
    }
}

@Composable
private fun MessagesList(
    messages: List<ChatMessage>,
    isAiTyping: Boolean,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(key1 = messages.size, key2 = isAiTyping) {
        val lastIndex =
            (messages.size - 1 + if (isAiTyping) 1 else 0).coerceAtLeast(minimumValue = 0)
        if (messages.isNotEmpty() || isAiTyping) listState.animateScrollToItem(lastIndex)
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(space = 10.dp)
    ) {
        items(messages, key = { it.id }) { message ->
            when (message) {
                is ChatMessage.User -> UserBubble(message)
                is ChatMessage.Ai -> AiBubble(message)
            }
        }
        if (isAiTyping) {
            item(key = "typing-indicator") { TypingBubble() }
        }
    }
}

@Composable
private fun UserBubble(message: ChatMessage.User) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomEnd = 4.dp,
                        bottomStart = 18.dp
                    )
                )
                .background(brush = SpecPCTheme.extraColors.accentGradient)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = message.text,
                color = Color.White,
                fontSize = 13.5.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun AiBubble(message: ChatMessage.Ai) {
    val forecast = message.forecast
    if (forecast == null) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            Box(
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .clip(
                        shape = RoundedCornerShape(
                            topStart = 4.dp,
                            topEnd = 18.dp,
                            bottomEnd = 18.dp,
                            bottomStart = 18.dp
                        )
                    )
                    .background(color = MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(
                            topStart = 4.dp,
                            topEnd = 18.dp,
                            bottomEnd = 18.dp,
                            bottomStart = 18.dp
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = message.text,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp
                )
            }
        }
        return
    }
    val extra = SpecPCTheme.extraColors
    val verdictColor = when (forecast.verdictCode) {
        2 -> extra.statusRecommended
        1 -> extra.statusMinimum
        else -> extra.statusCantRun
    }
    val topConfidence = when (forecast.verdictCode) {
        2 -> forecast.confidence.recommended
        1 -> forecast.confidence.minimum
        else -> forecast.confidence.cantRun
    }
    Surface(
        shape = RoundedCornerShape(
            topStart = 4.dp,
            topEnd = 20.dp,
            bottomEnd = 20.dp,
            bottomStart = 20.dp
        ),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(all = 14.dp),
            verticalArrangement = Arrangement.spacedBy(space = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = message.gameTitle ?: "Forecast Result",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(weight = 1f)
                )
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = forecast.cpuTier,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(space = 6.dp)
            ) {
                forecast.comparison.take(n = 4).forEach { item ->
                    val passed = item.status.equals(other = "PASS", ignoreCase = true)
                    val colColor = if (passed) extra.statusRecommended else extra.statusCantRun
                    val shortLabel = when {
                        item.component.contains(other = "CPU", ignoreCase = true) -> "CPU"
                        item.component.contains(other = "VRAM", ignoreCase = true) -> "VRAM"
                        item.component.contains(other = "GPU", ignoreCase = true) -> "GPU"
                        else -> "RAM"
                    }

                    Surface(
                        shape = RoundedCornerShape(size = 12.dp),
                        color = colColor.copy(alpha = 0.14f),
                        border = BorderStroke(width = 1.dp, color = colColor.copy(alpha = 0.55f)),
                        modifier = Modifier.weight(weight = 1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(space = 4.dp)
                        ) {
                            Text(
                                text = shortLabel,
                                color = colColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Text(
                                text = item.yourPc.substringBefore(delimiter = " ("),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (passed) "PASS" else "FAIL",
                                color = colColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(size = 14.dp),
                color = verdictColor.copy(alpha = 0.15f),
                border = BorderStroke(width = 1.dp, color = verdictColor.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(space = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = forecast.verdict.uppercase(),
                            color = verdictColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "${topConfidence}% confidence",
                            color = verdictColor,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    }
                    Text(
                        text = forecast.subtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }

            forecast.estimatedFps1080p?.let { fps ->
                val avgFps = (fps.medium + fps.max) / 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(space = 8.dp)
                ) {
                    FpsStatTile(
                        label = "Avg FPS",
                        value = "~$avgFps",
                        highlight = true,
                        modifier = Modifier.weight(weight = 1f)
                    )
                    FpsStatTile(
                        label = "Medium",
                        value = "~${fps.medium}",
                        highlight = false,
                        modifier = Modifier.weight(weight = 1f)
                    )
                    FpsStatTile(
                        label = "Max",
                        value = "~${fps.max}",
                        highlight = false,
                        modifier = Modifier.weight(weight = 1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FpsStatTile(
    label: String,
    value: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(size = 12.dp),
        color =
            if (highlight) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                color =
                    if (highlight) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                color =
                    if (highlight) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TypingBubble() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Box(
            modifier = Modifier
                .clip(
                    shape = RoundedCornerShape(
                        topStart = 4.dp,
                        topEnd = 18.dp,
                        bottomEnd = 18.dp,
                        bottomStart = 18.dp
                    )
                )
                .background(color = MaterialTheme.colorScheme.surfaceVariant)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(
                        topStart = 4.dp,
                        topEnd = 18.dp,
                        bottomEnd = 18.dp,
                        bottomStart = 18.dp
                    )
                )
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(space = 5.dp)) {
                val transition = rememberInfiniteTransition(label = "typing")
                repeat(times = 3) { index ->
                    val scale by transition.animateFloat(
                        initialValue = 0.4f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(
                                durationMillis = 600,
                                delayMillis = index * 150,
                                easing = FastOutSlowInEasing
                            ),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dot$index"
                    )
                    Box(
                        modifier = Modifier
                            .size(size = 7.dp)
                            .background(
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f + scale * 0.5f),
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun SpecBottomSheet(
    state: ChatUiState,
    onCpuQueryChanged: (String) -> Unit,
    onCpuSelected: (String) -> Unit,
    onGpuQueryChanged: (String) -> Unit,
    onGpuSelected: (GpuSearchItem) -> Unit,
    onRamSelected: (Int) -> Unit,
    onTargetInputChanged: (String) -> Unit,
    onGameSelected: (String) -> Unit,
    onDismissed: () -> Unit,
    onSubmitted: () -> Unit,
    onSavedPcSelected: (SavedPcSpec) -> Unit
) {
    if (!state.isSpecSheetVisible) return

    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenHeightPx = with(receiver = density) { configuration.screenHeightDp.dp.toPx() }
    val offsetY = remember { Animatable(initialValue = screenHeightPx) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(key1 = Unit) {
        offsetY.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    fun closeThenRun(after: () -> Unit) {
        scope.launch {
            offsetY.animateTo(
                targetValue = screenHeightPx,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
            after()
        }
    }

    val scrimAlpha by animateFloatAsState(
        targetValue = (1f - (offsetY.value / screenHeightPx)).coerceIn(0f, 1f) * 0.6f,
        label = "scrimAlpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { closeThenRun(after = onDismissed) }
        )

        Surface(
            modifier = Modifier
                .align(alignment = Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .offset { IntOffset(x = 0, y = offsetY.value.roundToInt()) }
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                ),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            SpecSheetContent(
                state = state,
                onCpuQueryChanged = onCpuQueryChanged,
                onCpuSelected = onCpuSelected,
                onGpuQueryChanged = onGpuQueryChanged,
                onGpuSelected = onGpuSelected,
                onRamSelected = onRamSelected,
                onTargetInputChanged = onTargetInputChanged,
                onGameSelected = onGameSelected,
                onClose = { closeThenRun(after = onDismissed) },
                onSend = { closeThenRun(after = onSubmitted) },
                onSavedPcSelected = onSavedPcSelected
            )
        }
    }
}

@Composable
private fun SpecSheetContent(
    state: ChatUiState,
    onCpuQueryChanged: (String) -> Unit,
    onCpuSelected: (String) -> Unit,
    onGpuQueryChanged: (String) -> Unit,
    onGpuSelected: (GpuSearchItem) -> Unit,
    onRamSelected: (Int) -> Unit,
    onTargetInputChanged: (String) -> Unit,
    onGameSelected: (String) -> Unit,
    onClose: () -> Unit,
    onSend: () -> Unit,
    onSavedPcSelected: (SavedPcSpec) -> Unit
) {
    val draftSpec = state.draftSpec
    val canSend = draftSpec.cpu.isNotBlank() &&
            draftSpec.gpu.isNotBlank() &&
            draftSpec.vramGb != null &&
            state.targetInput.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(state = rememberScrollState())
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
            .padding(bottom = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 12.dp, bottom = 8.dp)
                .width(width = 40.dp)
                .height(height = 4.dp)
                .align(alignment = Alignment.CenterHorizontally)
                .clip(shape = RoundedCornerShape(size = 2.dp))
                .background(color = MaterialTheme.colorScheme.outlineVariant)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PC Specification",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(height = 12.dp))
        SavedPcPickerButton(
            savedPcs = state.savedPcs,
            selectedPcId = state.selectedSavedPcId,
            onPcSelected = onSavedPcSelected
        )
        Spacer(Modifier.height(height = 12.dp))

        SearchableSpecField(
            label = "CPU",
            placeholder = "Search e.g. i5-12400, Ryzen 5 5600",
            value = draftSpec.cpu,
            suggestions = state.cpuSuggestions,
            onValueChange = onCpuQueryChanged,
            onOptionSelected = onCpuSelected
        )

        Spacer(Modifier.height(height = 12.dp))
        SearchableSpecField(
            label = "GPU",
            placeholder = "Search e.g. RTX 3060, GTX 1060",
            value = draftSpec.gpu,
            suggestions = state.gpuSuggestions.map { it.name },
            onValueChange = onGpuQueryChanged,
            onOptionSelected = { selectedName ->
                state.gpuSuggestions.find { it.name == selectedName }?.let(block = onGpuSelected)
            }
        )

        if (draftSpec.gpu.isNotBlank() && draftSpec.vramGb != null) {
            Spacer(Modifier.height(height = 8.dp))
            Surface(
                shape = RoundedCornerShape(size = 10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(space = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(color = MaterialTheme.colorScheme.secondary)
                    )
                    Text(
                        text = "Estimated VRAM: ${draftSpec.vramGb} GB (auto-detected)",
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(height = 16.dp))
        Text(
            text = "RAM",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(height = 8.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(space = 8.dp)
        ) {
            SpecOptions.ramOptionsGb.forEach { ram ->
                SpecChip(
                    label = "$ram GB",
                    selected = draftSpec.ramGb == ram,
                    onClick = { onRamSelected(ram) }
                )
            }
        }

        Spacer(Modifier.height(height = 16.dp))
        SearchableSpecField(
            label = "Target game",
            placeholder = "Search e.g. Cyberpunk 2077",
            value = state.targetInput,
            suggestions = state.gameSuggestions,
            onValueChange = onTargetInputChanged,
            onOptionSelected = onGameSelected
        )

        Spacer(Modifier.height(height = 20.dp))
        Button(
            onClick = onSend,
            enabled = canSend,
            modifier = Modifier
                .fillMaxWidth()
                .height(height = 52.dp),
            shape = RoundedCornerShape(size = 16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                text = "Generate Forecast",
                fontWeight = FontWeight.SemiBold,
                color = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SearchableSpecField(
    label: String,
    placeholder: String,
    value: String,
    suggestions: List<String>,
    onValueChange: (String) -> Unit,
    onOptionSelected: (String) -> Unit
) {
    var showList by remember { mutableStateOf(value = false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                showList = true
            },
            label = { Text(text = label) },
            placeholder = { Text(text = placeholder) },
            singleLine = true,
            trailingIcon = {
                IconButton(onClick = { showList = !showList }) {
                    Icon(
                        imageVector = if (showList) Icons.Default.Close else Icons.Default.ArrowUpward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(size = 18.dp)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )

        if (showList) {
            Spacer(Modifier.height(height = 4.dp))
            Surface(
                shape = RoundedCornerShape(size = 12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 180.dp)
            ) {
                if (suggestions.isEmpty()) {
                    Text(
                        text = "No matches found (check server connection)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.5.sp,
                        modifier = Modifier.padding(all = 14.dp)
                    )
                } else {
                    Column(modifier = Modifier.verticalScroll(state = rememberScrollState())) {
                        suggestions.forEachIndexed { index, option ->
                            Text(
                                text = option,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.5.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onOptionSelected(option)
                                        showList = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 11.dp)
                            )
                            if (index < suggestions.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label, fontSize = 12.5.sp) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = Color.White
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
private fun SavedPcPickerButton(
    savedPcs: List<SavedPcSpec>,
    selectedPcId: String?,
    onPcSelected: (SavedPcSpec) -> Unit
) {
    var expanded by remember { mutableStateOf(value = false) }
    val selectedPc = savedPcs.find { it.id == selectedPcId }

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(size = 14.dp),
            color = if (selectedPc != null)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            border = BorderStroke(
                width = 1.dp,
                color = if (selectedPc != null)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Computer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(size = 20.dp)
                )
                Spacer(Modifier.width(width = 10.dp))
                Column(modifier = Modifier.weight(weight = 1f)) {
                    Text(
                        text = selectedPc?.name ?: "Choose Saved PC",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (selectedPc != null) {
                            "${selectedPc.cpu} • ${selectedPc.gpu} • ${selectedPc.ramGb} GB"
                        } else if (savedPcs.isEmpty()) {
                            "No saved PCs yet — add one in Saved PCs"
                        } else {
                            "Auto-fill CPU, GPU & RAM in one tap"
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(fraction = 0.88f)
        ) {
            if (savedPcs.isEmpty()) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "No saved PCs found",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    },
                    onClick = { expanded = false }
                )
            } else {
                savedPcs.forEach { pc ->
                    val isSelected = pc.id == selectedPcId
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = if (pc.isDefault) "${pc.name} (Default)" else pc.name,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${pc.cpu} • ${pc.gpu} (${pc.vramGb}GB) • ${pc.ramGb}GB RAM",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        trailingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(size = 18.dp)
                                )
                            }
                        } else null,
                        onClick = {
                            onPcSelected(pc)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}