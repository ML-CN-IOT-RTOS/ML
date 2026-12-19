package com.marwanisawi.specpc.chat

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marwanisawi.specpc.data.ChatMessage
import com.marwanisawi.specpc.data.ChatUiState
import com.marwanisawi.specpc.data.PcSpec
import com.marwanisawi.specpc.data.SpecOptions
import com.marwanisawi.specpc.ui.theme.SpecPCTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ChatScreen(chatViewModel: ChatViewModel = viewModel()) {
    val state by chatViewModel.uiState.collectAsStateWithLifecycle()

    ChatUI(
        state = state,
        onBannerClick = chatViewModel::onBannerClick,
        onSheetDismissed = chatViewModel::onSheetDismissed,
        onCpuSelected = chatViewModel::onCpuSelected,
        onGpuSelected = chatViewModel::onGpuSelected,
        onRamSelected = chatViewModel::onRamSelected,
        onTargetInputChanged = chatViewModel::onTargetInputChanged,
        onSpecSubmitted = chatViewModel::onSpecSubmitted
    )
}

@Composable
fun ChatUI(
    state: ChatUiState,
    onBannerClick: () -> Unit,
    onSheetDismissed: () -> Unit,
    onCpuSelected: (String) -> Unit,
    onGpuSelected: (String) -> Unit,
    onRamSelected: (Int) -> Unit,
    onTargetInputChanged: (String) -> Unit,
    onSpecSubmitted: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ChatTopBar()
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
            visible = state.isSpecSheetVisible,
            draftSpec = state.draftSpec,
            targetInput = state.targetInput,
            onCpuSelected = onCpuSelected,
            onGpuSelected = onGpuSelected,
            onRamSelected = onRamSelected,
            onTargetInputChanged = onTargetInputChanged,
            onDismissed = onSheetDismissed,
            onSubmitted = onSpecSubmitted
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0C12)
@Composable
fun ChatPreview() {
    MaterialTheme {
        val fakeSpec = PcSpec(
            cpu = "AMD Ryzen 7 7800X3D",
            gpu = "NVIDIA RTX 4070 Super",
            ramGb = 32,
            vramGb = 12,
            targetTitle = "Cyberpunk 2077"
        )
        val fakeMessages = listOf(
            ChatMessage.User(
                id = "u1",
                text = "Forecast request for Cyberpunk 2077\n" +
                        "• CPU: ${fakeSpec.cpu}\n• GPU: ${fakeSpec.gpu}\n" +
                        "• RAM: ${fakeSpec.ramGb} GB\n• Storage: ${fakeSpec.storageType}",
                specSnapshot = fakeSpec
            ),
            ChatMessage.Ai(
                id = "a1",
                text = "Based on the RTX 4070 Super and Ryzen 7 7800X3D, Cyberpunk 2077 " +
                        "should run at an estimated 112 FPS (1080p, High settings) — rated Very Good."
            )
        )

        ChatUI(
            state = ChatUiState(
                messages = fakeMessages,
                isSpecSheetVisible = false,
                isAiTyping = true
            ),
            onBannerClick = {},
            onSheetDismissed = {},
            onCpuSelected = {},
            onGpuSelected = {},
            onRamSelected = {},
            onStorageSelected = {},
            onTargetInputChanged = {},
            onSpecSubmitted = {}
        )
    }
}

@Composable
private fun ChatTopBar() {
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
                    .background(color = MaterialTheme.colorScheme.secondary)
            )
            Spacer(Modifier.width(width = 6.dp))
            Text(
                text = "Model Ready",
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
                Icon(Icons.Default.Memory, contentDescription = null, tint = Color.White)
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
                    text = "Tap to select CPU, GPU, RAM & target title",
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
                .clip(shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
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
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp)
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
}

@Composable
private fun TypingBubble() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Box(
            modifier = Modifier
                .clip(shape = RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp))
                .background(color = MaterialTheme.colorScheme.surfaceVariant)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp)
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
                            .size(7.dp)
                            .background(
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f + scale * 0.5f),
                                CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun SpecBottomSheet(
    visible: Boolean,
    draftSpec: PcSpec,
    targetInput: String,
    onCpuSelected: (String) -> Unit,
    onGpuSelected: (String) -> Unit,
    onRamSelected: (Int) -> Unit,
    onStorageSelected: (String) -> Unit,
    onTargetInputChanged: (String) -> Unit,
    onDismissed: () -> Unit,
    onSubmitted: () -> Unit
) {
    if (!visible) return

    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }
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
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
            after()
        }
    }

    val scrimAlpha by animateFloatAsState(
        targetValue = (1f - (offsetY.value / screenHeightPx)).coerceIn(0f, 1f) * 0.6f,
        label = "scrimAlpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Scrim — tap to dismiss without submitting.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { closeThenRun(onDismissed) }
        )

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .offset { IntOffset(x = 0, y = offsetY.value.roundToInt()) }
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                ),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            SpecSheetContent(
                draftSpec = draftSpec,
                targetInput = targetInput,
                onCpuSelected = onCpuSelected,
                onGpuSelected = onGpuSelected,
                onRamSelected = onRamSelected,
                onStorageSelected = onStorageSelected,
                onTargetInputChanged = onTargetInputChanged,
                onClose = { closeThenRun(onDismissed) },
                onSend = { closeThenRun(onSubmitted) }
            )
        }
    }
}

@Composable
private fun SpecSheetContent(
    draftSpec: PcSpec,
    targetInput: String,
    onCpuSelected: (String) -> Unit,
    onGpuSelected: (String) -> Unit,
    onRamSelected: (Int) -> Unit,
    onTargetInputChanged: (String) -> Unit,
    onClose: () -> Unit,
    onSend: () -> Unit
) {
    val canSend = draftSpec.copy(targetTitle = targetInput.trim()).isComplete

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

        Spacer(Modifier.height(height = 14.dp))
        SpecDropdownField(
            label = "CPU",
            options = SpecOptions.cpus,
            selected = draftSpec.cpu,
            onSelected = onCpuSelected
        )

        Spacer(Modifier.height(height = 12.dp))
        SpecDropdownField(
            label = "GPU",
            options = SpecOptions.gpus,
            selected = draftSpec.gpu,
            onSelected = onGpuSelected
        )

        if (draftSpec.gpu.isNotBlank() && draftSpec.vramGb != null) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(size = 10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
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
        Row(horizontalArrangement = Arrangement.spacedBy(space = 8.dp)) {
            SpecOptions.ramOptionsGb.forEach { ram ->
                SpecChip(
                    label = "$ram GB",
                    selected = draftSpec.ramGb == ram,
                    onClick = { onRamSelected(ram) }
                )
            }
        }

        Spacer(Modifier.height(height = 16.dp))
        OutlinedTextField(
            value = targetInput,
            onValueChange = onTargetInputChanged,
            label = { Text(text = "Target game or software") },
            placeholder = { Text(text = "e.g. Cyberpunk 2077") },
            singleLine = true,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpecDropdownField(
    label: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(value = false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier.background(color = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(text = label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(color = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = option, color = MaterialTheme.colorScheme.onSurface) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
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