package com.marwanisawi.specpc.preferences

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marwanisawi.specpc.data.SavedPcSpec
import com.marwanisawi.specpc.data.SpecOptions
import com.marwanisawi.specpc.network.GpuSearchItem
import com.marwanisawi.specpc.ui.theme.SpecPCTheme

@Composable
fun PcSpecsScreen(
    onBackClick: () -> Unit,
    viewModel: PcSpecsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    PcSpecsUI(
        state = state,
        onBackClick = onBackClick,
        onAddNewClick = viewModel::onAddNewClick,
        onEditClick = viewModel::onEditClick,
        onDeleteClick = viewModel::onDeletePc,
        onSetDefaultClick = viewModel::onSetDefault,
        onDismissEditor = viewModel::onDismissEditor,
        onNameChanged = viewModel::onNameChanged,
        onCpuQueryChanged = viewModel::onCpuQueryChanged,
        onCpuSelected = viewModel::onCpuSelected,
        onGpuQueryChanged = viewModel::onGpuQueryChanged,
        onGpuSelected = viewModel::onGpuSelected,
        onRamSelected = viewModel::onRamSelected,
        onDefaultToggled = viewModel::onDefaultToggled,
        onSavePc = viewModel::onSavePc
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PcSpecsUI(
    state: PcSpecsUiState,
    onBackClick: () -> Unit,
    onAddNewClick: () -> Unit,
    onEditClick: (SavedPcSpec) -> Unit,
    onDeleteClick: (String) -> Unit,
    onSetDefaultClick: (String) -> Unit,
    onDismissEditor: () -> Unit,
    onNameChanged: (String) -> Unit,
    onCpuQueryChanged: (String) -> Unit,
    onCpuSelected: (String) -> Unit,
    onGpuQueryChanged: (String) -> Unit,
    onGpuSelected: (GpuSearchItem) -> Unit,
    onRamSelected: (Int) -> Unit,
    onDefaultToggled: (Boolean) -> Unit,
    onSavePc: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = MaterialTheme.colorScheme.background)
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.width(width = 4.dp))
                Column {
                    Text(
                        text = "My Saved PCs",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                    Text(
                        text = if (state.savedPcs.isEmpty()) "Save rigs for quick chat forecasts"
                        else "${state.savedPcs.size} saved configuration(s)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddNewClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add PC")
            }
        }
    ) { innerPadding ->
        if (state.savedPcs.isEmpty()) {
            EmptyPcSpecsState(
                onAddClick = onAddNewClick,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.savedPcs, key = { it.id }) { pc ->
                    SavedPcCard(
                        pc = pc,
                        onSetDefault = { onSetDefaultClick(pc.id) },
                        onEdit = { onEditClick(pc) },
                        onDelete = { onDeleteClick(pc.id) }
                    )
                }
            }
        }
    }

    if (state.isEditorVisible) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissEditor,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            PcEditorSheetContent(
                state = state,
                onNameChanged = onNameChanged,
                onCpuQueryChanged = onCpuQueryChanged,
                onCpuSelected = onCpuSelected,
                onGpuQueryChanged = onGpuQueryChanged,
                onGpuSelected = onGpuSelected,
                onRamSelected = onRamSelected,
                onDefaultToggled = onDefaultToggled,
                onSave = onSavePc,
                onClose = onDismissEditor
            )
        }
    }
}

@Composable
private fun EmptyPcSpecsState(
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(brush = SpecPCTheme.extraColors.accentGradient),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Computer,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "No Saved PCs Yet",
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Save your desktop or laptop specs once and load them in one tap inside Chat.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onAddClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(6.dp))
            Text(text = "Add Your First PC", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SavedPcCard(
    pc: SavedPcSpec,
    onSetDefault: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (pc.isDefault) 1.5.dp else 1.dp,
            color = if (pc.isDefault) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(brush = SpecPCTheme.extraColors.accentGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = pc.name,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (pc.isDefault) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "Default",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
                IconButton(onClick = onSetDefault) {
                    Icon(
                        imageVector = if (pc.isDefault) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Set as default",
                        tint = if (pc.isDefault) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit PC",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete PC",
                        tint = SpecPCTheme.extraColors.statusCantRun
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))

            SpecDetailRow(label = "CPU", value = pc.cpu)
            Spacer(Modifier.height(4.dp))
            SpecDetailRow(label = "GPU", value = "${pc.gpu} (${pc.vramGb} GB VRAM)")
            Spacer(Modifier.height(4.dp))
            SpecDetailRow(label = "RAM", value = "${pc.ramGb} GB")
        }
    }
}

@Composable
private fun SpecDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PcEditorSheetContent(
    state: PcSpecsUiState,
    onNameChanged: (String) -> Unit,
    onCpuQueryChanged: (String) -> Unit,
    onCpuSelected: (String) -> Unit,
    onGpuQueryChanged: (String) -> Unit,
    onGpuSelected: (GpuSearchItem) -> Unit,
    onRamSelected: (Int) -> Unit,
    onDefaultToggled: (Boolean) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
            .padding(bottom = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (state.editingId == null) "Add New PC" else "Edit PC Specs",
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

        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = state.pcName,
            onValueChange = onNameChanged,
            label = { Text("PC Name") },
            placeholder = { Text("e.g. My Gaming Rig, Work Laptop") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )

        Spacer(Modifier.height(12.dp))
        HardwareSearchField(
            label = "CPU",
            placeholder = "Search e.g. i5-12400, Ryzen 5 5600",
            value = state.cpu,
            suggestions = state.cpuSuggestions,
            onValueChange = onCpuQueryChanged,
            onOptionSelected = onCpuSelected
        )

        Spacer(Modifier.height(12.dp))
        HardwareSearchField(
            label = "GPU",
            placeholder = "Search e.g. RTX 3060, GTX 1060",
            value = state.gpu,
            suggestions = state.gpuSuggestions.map { it.name },
            onValueChange = onGpuQueryChanged,
            onOptionSelected = { selectedName ->
                state.gpuSuggestions.find { it.name == selectedName }?.let(onGpuSelected)
            }
        )

        if (state.gpu.isNotBlank() && state.vramGb != null) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                    )
                    Text(
                        text = "Estimated VRAM: ${state.vramGb} GB (auto-detected)",
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = "RAM",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SpecOptions.ramOptionsGb.forEach { ram ->
                FilterChip(
                    selected = state.ramGb == ram,
                    onClick = { onRamSelected(ram) },
                    label = { Text("$ram GB", fontSize = 12.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Set as default PC",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Auto-fill this PC when opening Chat",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
            Switch(checked = state.isDefault, onCheckedChange = onDefaultToggled)
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onSave,
            enabled = state.canSave,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                text = if (state.editingId == null) "Save PC" else "Update PC",
                fontWeight = FontWeight.SemiBold,
                color = if (state.canSave) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HardwareSearchField(
    label: String,
    placeholder: String,
    value: String,
    suggestions: List<String>,
    onValueChange: (String) -> Unit,
    onOptionSelected: (String) -> Unit
) {
    var showList by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                showList = true
            },
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            singleLine = true,
            trailingIcon = {
                IconButton(onClick = { showList = !showList }) {
                    Icon(
                        imageVector = if (showList) Icons.Default.Close else Icons.Default.ArrowUpward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )

        if (showList) {
            Spacer(Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 180.dp)
            ) {
                if (suggestions.isEmpty()) {
                    Text(
                        text = "No matches found (check server connection)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.5.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                } else {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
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

@Preview(showBackground = true)
@Composable
private fun PcSpecsPreview() {
    SpecPCTheme {
        PcSpecsUI(
            state = PcSpecsUiState(
                savedPcs = listOf(
                    SavedPcSpec(
                        id = "1",
                        name = "Main Gaming Rig",
                        cpu = "AMD Ryzen 7 7800X3D",
                        gpu = "Nvidia GeForce RTX 4070 Super",
                        vramGb = 12,
                        ramGb = 32,
                        isDefault = true
                    ),
                    SavedPcSpec(
                        id = "2",
                        name = "College Laptop",
                        cpu = "Intel Core i5-12400H",
                        gpu = "Nvidia GeForce RTX 3060 Laptop",
                        vramGb = 6,
                        ramGb = 16,
                        isDefault = false
                    )
                )
            ),
            onBackClick = {},
            onAddNewClick = {},
            onEditClick = {},
            onDeleteClick = {},
            onSetDefaultClick = {},
            onDismissEditor = {},
            onNameChanged = {},
            onCpuQueryChanged = {},
            onCpuSelected = {},
            onGpuQueryChanged = {},
            onGpuSelected = {},
            onRamSelected = {},
            onDefaultToggled = {},
            onSavePc = {}
        )
    }
}