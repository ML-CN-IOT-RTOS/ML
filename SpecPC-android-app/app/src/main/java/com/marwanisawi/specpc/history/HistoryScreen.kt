package com.marwanisawi.specpc.history

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marwanisawi.specpc.ui.theme.SpecPCTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class CompatibilityVerdict(val label: String) {
    RECOMMENDED(label = "Recommended"),
    MINIMUM(label = "Minimum"),
    CANT_RUN(label = "Can't Run")
}

data class ChatHistoryItem(
    val id: String,
    val gameTitle: String,
    val cpuName: String,
    val gpuName: String,
    val ramGb: Int,
    val verdict: CompatibilityVerdict,
    val estimatedFps: Int?,
    val lastMessagePreview: String,
    val timestampLabel: String
)

data class HistoryUiState(
    val items: List<ChatHistoryItem> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: CompatibilityVerdict? = null
) {
    val filteredItems: List<ChatHistoryItem>
        get() = items.filter { item ->
            val matchesFilter = selectedFilter == null || item.verdict == selectedFilter
            val matchesQuery = searchQuery.isBlank() ||
                    item.gameTitle.contains(other = searchQuery, ignoreCase = true) ||
                    item.cpuName.contains(other = searchQuery, ignoreCase = true) ||
                    item.gpuName.contains(other = searchQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }
}

class HistoryViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(value = HistoryUiState(items = sampleHistoryItems()))
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onFilterSelected(filter: CompatibilityVerdict?) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun onDeleteItem(chatId: String) {
        _uiState.update { state ->
            state.copy(items = state.items.filterNot { it.id == chatId })
        }
    }
}

@Composable
fun HistoryScreen(
    onBackClick: () -> Unit,
    onChatSelected: (chatId: String) -> Unit,
    onStartNewChatClick: () -> Unit,
    historyViewModel: HistoryViewModel = viewModel()
) {
    val state by historyViewModel.uiState.collectAsStateWithLifecycle()

    HistoryUI(
        state = state,
        onBackClick = onBackClick,
        onSearchQueryChanged = historyViewModel::onSearchQueryChanged,
        onFilterSelected = historyViewModel::onFilterSelected,
        onChatSelected = onChatSelected,
        onDeleteItem = historyViewModel::onDeleteItem,
        onStartNewChatClick = onStartNewChatClick
    )
}

@Composable
fun HistoryUI(
    state: HistoryUiState,
    onBackClick: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onFilterSelected: (CompatibilityVerdict?) -> Unit,
    onChatSelected: (String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onStartNewChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleItems = state.filteredItems

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HistoryHeader(
            totalCount = state.items.size,
            onBackClick = onBackClick
        )

        HistorySearchBar(
            query = state.searchQuery,
            onQueryChanged = onSearchQueryChanged
        )

        VerdictFilterRow(
            selected = state.selectedFilter,
            onSelected = onFilterSelected
        )

        Spacer(Modifier.height(6.dp))

        // 4. History List or Empty State
        if (visibleItems.isEmpty()) {
            EmptyHistoryState(
                isFiltered = state.searchQuery.isNotBlank() || state.selectedFilter != null,
                onStartNewChatClick = onStartNewChatClick,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(visibleItems, key = { it.id }) { item ->
                    HistoryCard(
                        item = item,
                        onClick = { onChatSelected(item.id) },
                        onDeleteClick = { onDeleteItem(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryHeader(
    totalCount: Int,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = 12.dp)
        ) {
            Surface(
                onClick = onBackClick,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(size = 40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Column {
                Text(
                    text = "Chat History",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
                Text(
                    text = "$totalCount saved forecasts",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun HistorySearchBar(
    query: String,
    onQueryChanged: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChanged,
        placeholder = { Text("Search game, CPU, or GPU...", fontSize = 13.5.sp) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChanged("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(size = 16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
private fun VerdictFilterRow(
    selected: CompatibilityVerdict?,
    onSelected: (CompatibilityVerdict?) -> Unit
) {
    val options: List<Pair<String, CompatibilityVerdict?>> = listOf(
        "All" to null,
        CompatibilityVerdict.RECOMMENDED.label to CompatibilityVerdict.RECOMMENDED,
        CompatibilityVerdict.MINIMUM.label to CompatibilityVerdict.MINIMUM,
        CompatibilityVerdict.CANT_RUN.label to CompatibilityVerdict.CANT_RUN
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(state = rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(space = 8.dp)
    ) {
        options.forEach { (label, verdict) ->
            val isSelected = selected == verdict
            FilterChip(
                selected = isSelected,
                onClick = { onSelected(verdict) },
                label = { Text(text = label, fontSize = 12.5.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    selectedBorderColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

@Composable
private fun HistoryCard(
    item: ChatHistoryItem,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val extra = SpecPCTheme.extraColors
    val verdictColor = when (item.verdict) {
        CompatibilityVerdict.RECOMMENDED -> extra.statusRecommended
        CompatibilityVerdict.MINIMUM     -> extra.statusMinimum
        CompatibilityVerdict.CANT_RUN    -> extra.statusCantRun
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(all = 16.dp),
            verticalArrangement = Arrangement.spacedBy(space = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.gameTitle,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(weight = 1f)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.timestampLabel,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.5.sp
                    )
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Delete chat",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Verdict + Estimated FPS Pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = verdictColor.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(verdictColor)
                        )
                        Text(
                            text = item.verdict.label,
                            color = verdictColor,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    }
                }

                if (item.estimatedFps != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "~${item.estimatedFps} FPS (1080p)",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Hardware Spec Summary
            Text(
                text = "${item.cpuName}  •  ${item.gpuName}  •  ${item.ramGb} GB",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Last Message Preview + Open Chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.lastMessagePreview,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Open chat",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun EmptyHistoryState(
    isFiltered: Boolean,
    onStartNewChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(all = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (isFiltered) "No matching chats" else "No forecast history yet",
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
        )
        Spacer(Modifier.height(height = 6.dp))
        Text(
            text = if (isFiltered)
                "Try a different game name or clear the filter."
            else
                "Run your first compatibility check and it will be saved here automatically.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp
        )
        if (!isFiltered) {
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onStartNewChatClick,
                shape = RoundedCornerShape(size = 14.dp)
            ) {
                Text("Start New Chat")
            }
        }
    }
}

private fun sampleHistoryItems() = listOf(
    ChatHistoryItem(
        id = "chat_1",
        gameTitle = "Cyberpunk 2077",
        cpuName = "AMD Ryzen 7 7800X3D",
        gpuName = "NVIDIA RTX 4070 Super",
        ramGb = 32,
        verdict = CompatibilityVerdict.RECOMMENDED,
        estimatedFps = 112,
        lastMessagePreview = "Smooth performance on High settings (1080p).",
        timestampLabel = "2h ago"
    ),
    ChatHistoryItem(
        id = "chat_2",
        gameTitle = "Hogwarts Legacy",
        cpuName = "Intel Core i5-10400F",
        gpuName = "NVIDIA GTX 1660 Super",
        ramGb = 16,
        verdict = CompatibilityVerdict.MINIMUM,
        estimatedFps = 54,
        lastMessagePreview = "Playable on Medium settings; GPU is the main limit.",
        timestampLabel = "Yesterday"
    ),
    ChatHistoryItem(
        id = "chat_3",
        gameTitle = "Alan Wake 2",
        cpuName = "Intel Core i3-8100",
        gpuName = "NVIDIA GTX 1050 Ti",
        ramGb = 8,
        verdict = CompatibilityVerdict.CANT_RUN,
        estimatedFps = null,
        lastMessagePreview = "Below minimum VRAM (4 GB) and GPU requirements.",
        timestampLabel = "Dec 14"
    )
)

@Preview(name = "History - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "History - Light", showBackground = true)
@Composable
fun HistoryPreview() {
    SpecPCTheme {
        HistoryUI(
            state = HistoryUiState(items = sampleHistoryItems()),
            onBackClick = {},
            onSearchQueryChanged = {},
            onFilterSelected = {},
            onChatSelected = {},
            onDeleteItem = {},
            onStartNewChatClick = {}
        )
    }
}

