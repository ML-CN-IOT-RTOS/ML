package com.marwanisawi.specpc.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val isSheetOpen by viewModel.isSheetOpen.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    ChatUI(
        messages = messages,
        isSheetOpen = isSheetOpen,
        sheetState = sheetState,
        onBannerClick = { viewModel.openBottomSheet() },
        onSheetDismiss = { viewModel.closeBottomSheet() },
        onSendSpecs = { specs ->
            scope.launch {
                sheetState.hide()
                viewModel.closeBottomSheet()
                viewModel.submitHardwareSpecs(specs)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatUI(
    messages: List<ChatMessage>,
    isSheetOpen: Boolean,
    sheetState: SheetState,
    onBannerClick: () -> Unit,
    onSheetDismiss: () -> Unit,
    onSendSpecs: (HardwareSpecs) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopBanner(onClick = onBannerClick)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                reverseLayout = true
            ) {
                items(messages.reversed()) { message ->
                    ChatMessageBubble(message = message)
                    Spacer(modifier = Modifier.height(height = 8.dp))
                }
            }
        }
        if (isSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = onSheetDismiss,
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
                dragHandle = { BottomSheetDefaults.DragHandle() }
            ) {
                HardwareSpecificationForm(onSendSpecs = onSendSpecs)
            }
        }
    }
}

@Preview(showBackground = true)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatPreview() {
    val mockMessages = listOf(
        ChatMessage(
            id = "1",
            text = "Welcome to SpecPC. Please provide your hardware details.",
            isUser = false
        ),
        ChatMessage(
            id = "2",
            text = "Intel Core i7-11th Gen H, RTX 3060, 16GB RAM\nTarget: Forza Horizon 6",
            isUser = true
        ),
        ChatMessage(
            id = "3",
            text = "Analyzing performance and predicting temperatures...",
            isUser = false,
            isLoading = true
        )
    )

    val sheetState = rememberModalBottomSheetState()

    MaterialTheme {
        ChatUI(
            messages = mockMessages,
            isSheetOpen = false,
            sheetState = sheetState,
            onBannerClick = {},
            onSheetDismiss = {},
            onSendSpecs = {}
        )
    }
}

@Composable
fun TopBanner(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(all = 16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(size = 16.dp),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(all = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Hardware,
                contentDescription = "Hardware Icon",
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.width(width = 12.dp))
            Text(
                text = "Tap to enter PC Specifications",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun ChatMessageBubble(message: ChatMessage) {
    val backgroundColor =
        if (message.isUser) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant

    val textColor =
        if (message.isUser) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant

    val alignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
    val shape =
        if (message.isUser) RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomEnd = 4.dp,
            bottomStart = 20.dp
        )
        else RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomEnd = 20.dp,
            bottomStart = 4.dp
        )

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(fraction = 0.85f)
                .clip(shape)
                .background(backgroundColor)
                .padding(all = 16.dp),
            horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (message.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(size = 24.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(width = 12.dp))
                Text(text = message.text, color = textColor, fontSize = 15.sp)
            } else Text(text = message.text, color = textColor, fontSize = 15.sp)
        }
    }
}

@Composable
fun HardwareSpecificationForm(onSendSpecs: (HardwareSpecs) -> Unit) {
    var cpu by remember { mutableStateOf(value = "") }
    var gpu by remember { mutableStateOf(value = "") }
    var ram by remember { mutableStateOf(value = "") }
    var game by remember { mutableStateOf(value = "") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 24.dp)
            .navigationBarsPadding()
    ) {
        Text(
            text = "Configure Workload",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(height = 16.dp))

        OutlinedTextField(
            value = cpu,
            onValueChange = { cpu = it },
            label = { Text(text = "CPU Model") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(height = 8.dp))

        OutlinedTextField(
            value = gpu,
            onValueChange = { gpu = it },
            label = { Text(text = "GPU Model") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(height = 8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = ram,
                onValueChange = { ram = it },
                label = { Text(text = "RAM (GB)") },
                modifier = Modifier.weight(weight = 1f),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(width = 8.dp))
            OutlinedTextField(
                value = game,
                onValueChange = { game = it },
                label = { Text(text = "Target Game/Software") },
                modifier = Modifier.weight(weight = 1f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(height = 24.dp))

        Button(
            onClick = {
                onSendSpecs(HardwareSpecs(cpu, gpu, ram, game))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(size = 12.dp)
        ) {
            Icon(imageVector = Icons.Default.Send, contentDescription = "Send")
            Spacer(modifier = Modifier.width(width = 8.dp))
            Text(text = "Analyze Performance", fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(height = 16.dp))
    }
}