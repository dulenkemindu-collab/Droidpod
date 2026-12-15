package com.example.ui.host

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.VirtualPhoneEntity
import com.example.data.repo.HostTelemetry
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.VioletAccent
import kotlin.math.roundToInt

fun wallpaperResForId(id: String): Int = when (id) {
    "sunset" -> R.drawable.wall_sunset_dunes_1797346849319
    "cyber" -> R.drawable.wall_cyber_prism_1797346851252
    else -> R.drawable.wall_aurora_cyan_1797346848547
}

fun wallpaperLabelForId(id: String): String = when (id) {
    "sunset" -> "Sunset Dunes"
    "cyber" -> "Cyber Prism"
    else -> "Aurora Cyan"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HostManagerScreen(
    phones: List<VirtualPhoneEntity>,
    telemetry: HostTelemetry,
    onLaunchVm: (VirtualPhoneEntity) -> Unit,
    onCreateVm: (
        name: String,
        preset: String,
        androidVer: String,
        ramGb: Int,
        storageGb: Int,
        wallpaperId: String,
        isDarkMode: Boolean,
        bezelFrameMode: Boolean,
        pinCode: String?,
        launchNow: Boolean
    ) -> Unit,
    onDeleteVm: (Long) -> Unit,
    onRefreshTelemetry: () -> Unit,
) {
    var showCreateSheet by remember { mutableStateOf(false) }
    var pendingDeleteVm by remember { mutableStateOf<VirtualPhoneEntity?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateSheet = true },
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("create_vm_fab"),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = "Create Virtual Phone") },
                text = { Text("New Phone") }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A1628),
                            MaterialTheme.colorScheme.background,
                            Color(0xFF060A12)
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            val isWide = maxWidth >= 680.dp
            val primaryVm = phones.firstOrNull()

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 900.dp),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 48.dp,
                        bottom = 112.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item {
                        HostHeaderBar(
                            telemetry = telemetry,
                            onRefreshTelemetry = onRefreshTelemetry
                        )
                    }

                    if (primaryVm != null) {
                        item {
                            HeroQuickLaunchCard(
                                vm = primaryVm,
                                onLaunch = { onLaunchVm(primaryVm) }
                            )
                        }
                    }

                    item {
                        HostTelemetryStrip(telemetry = telemetry)
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Virtual Phones",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${phones.size} isolated sandbox ${if (phones.size == 1) "instance" else "instances"} • Free instant launch",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (phones.isEmpty()) {
                        item {
                            EmptyVmPlaceholder(onCreateClick = { showCreateSheet = true })
                        }
                    } else if (isWide) {
                        val rows = phones.chunked(2)
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                pair.forEach { vm ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        VirtualPhoneCard(
                                            vm = vm,
                                            canDelete = phones.size > 1,
                                            onLaunch = { onLaunchVm(vm) },
                                            onDelete = { pendingDeleteVm = vm }
                                        )
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        items(phones, key = { it.id }) { vm ->
                            VirtualPhoneCard(
                                vm = vm,
                                canDelete = phones.size > 1,
                                onLaunch = { onLaunchVm(vm) },
                                onDelete = { pendingDeleteVm = vm }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCreateSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            CreateVmSheetContent(
                onDismiss = { showCreateSheet = false },
                onCreate = { name, preset, ver, ram, storage, wallpaper, dark, bezel, pin ->
                    showCreateSheet = false
                    onCreateVm(name, preset, ver, ram, storage, wallpaper, dark, bezel, pin, true)
                }
            )
        }
    }

    pendingDeleteVm?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteVm = null },
            title = { Text("Delete \"${target.name}\"?") },
            text = {
                Text("This permanently erases this virtual phone's sandboxed notes, files, bookmarks, and private photo vault.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteVm(target.id)
                        pendingDeleteVm = null
                    },
                    modifier = Modifier.testTag("confirm_delete_vm_button")
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteVm = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun HostHeaderBar(
    telemetry: HostTelemetry,
    onRefreshTelemetry: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.45f)),
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Smartphone,
                        contentDescription = "DroidPod Brand Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Column {
                Text(
                    text = "DroidPod",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Free Virtual Android Phone Launcher",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .clickable(onClick = onRefreshTelemetry)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (telemetry.isOnline) Icons.Default.Wifi else Icons.Default.WifiOff,
                    contentDescription = "Host Network Status",
                    tint = if (telemetry.isOnline) EmeraldMint else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${telemetry.batteryPercent}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh Telemetry",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroQuickLaunchCard(
    vm: VirtualPhoneEntity,
    onLaunch: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_vm_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = wallpaperResForId(vm.wallpaperId)),
                contentDescription = "${vm.name} wallpaper preview",
                contentScale = ContentScale.Crop,
                alpha = 0.32f,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xEE0B1324),
                                Color(0xCC0D1B33),
                                Color(0x660B1324)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = EmeraldMint.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "READY • FREE INSTANT BOOT",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldMint,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = vm.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${vm.androidVersionLabel} • ${vm.ramGb} GB RAM • ${vm.storageGb} GB Sandbox",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFCBD5E1)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = onLaunch,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanElectric,
                            contentColor = Color(0xFF002026)
                        ),
                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("launch_primary_vm_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Launch Virtual Phone",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Launch Phone",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Mini Phone Frame Preview
                Box(
                    modifier = Modifier
                        .size(width = 76.dp, height = 136.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.dp, CyanElectric.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .clickable(onClick = onLaunch)
                ) {
                    Image(
                        painter = painterResource(id = wallpaperResForId(vm.wallpaperId)),
                        contentDescription = "Virtual phone preview thumbnail",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (vm.pinCode != null) Icons.Default.Lock else Icons.Default.PlayArrow,
                            contentDescription = "Boot preview",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HostTelemetryStrip(telemetry: HostTelemetry) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HOST DEVICE TELEMETRY",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${telemetry.hostDeviceModel} • ${telemetry.hostAndroidVersion}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    TelemetryChip(
                        icon = Icons.Default.Memory,
                        label = "RAM Free",
                        value = "${telemetry.availableRamGb} / ${telemetry.totalRamGb}"
                    )
                }
                item {
                    TelemetryChip(
                        icon = Icons.Default.SdStorage,
                        label = "Host Free",
                        value = telemetry.freeStorageGb
                    )
                }
                item {
                    TelemetryChip(
                        icon = if (telemetry.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                        label = "Battery",
                        value = "${telemetry.batteryPercent}%${if (telemetry.isCharging) " ⚡" else ""}"
                    )
                }
                item {
                    TelemetryChip(
                        icon = Icons.Default.Security,
                        label = "CPU / ABI",
                        value = "${telemetry.cpuCores}c • ${telemetry.primaryAbi}"
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun VirtualPhoneCard(
    vm: VirtualPhoneEntity,
    canDelete: Boolean,
    onLaunch: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onLaunch)
            .testTag("vm_card_${vm.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 54.dp, height = 84.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            ) {
                Image(
                    painter = painterResource(id = wallpaperResForId(vm.wallpaperId)),
                    contentDescription = "${vm.name} thumbnail",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (vm.pinCode != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "PIN protected",
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = vm.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${vm.profilePreset} • ${vm.androidVersionLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SpecPill("${vm.ramGb} GB RAM")
                    SpecPill("${vm.storageGb} GB")
                    if (vm.bezelFrameMode) SpecPill("Frame")
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (canDelete) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_vm_${vm.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete ${vm.name}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Button(
                    onClick = onLaunch,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("launch_vm_${vm.id}")
                ) {
                    Text("Boot")
                }
            }
        }
    }
}

@Composable
private fun SpecPill(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun EmptyVmPlaceholder(onCreateClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PhoneAndroid,
                contentDescription = "No virtual phones",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "Create your first Virtual Phone",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Spin up an isolated Android workspace in seconds—free to launch anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onCreateClick) {
                Text("New Virtual Phone")
            }
        }
    }
}

@Composable
private fun CreateVmSheetContent(
    onDismiss: () -> Unit,
    onCreate: (
        name: String,
        preset: String,
        androidVer: String,
        ramGb: Int,
        storageGb: Int,
        wallpaperId: String,
        isDarkMode: Boolean,
        bezelFrameMode: Boolean,
        pinCode: String?,
    ) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var preset by remember { mutableStateOf("Pixel 9 Profile") }
    var androidVer by remember { mutableStateOf("Android 15") }
    var ramSlider by remember { mutableFloatStateOf(4f) }
    var storageGb by remember { mutableStateOf(64) }
    var wallpaperId by remember { mutableStateOf("aurora") }
    var isDarkMode by remember { mutableStateOf(true) }
    var bezelFrameMode by remember { mutableStateOf(false) }
    var pinCode by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Create Virtual Phone",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Phone Name") },
            placeholder = { Text("e.g., Gaming Rig, Privacy Phone") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vm_name_input")
        )

        Text("Device Profile", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("Pixel 9 Profile", "Isolated Workspace", "Minimal Focus", "Dev Sandbox")) { option ->
                FilterChip(
                    selected = preset == option,
                    onClick = { preset = option },
                    label = { Text(option) }
                )
            }
        }

        Text("Virtual OS Version", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Android 15", "Android 14").forEach { ver ->
                FilterChip(
                    selected = androidVer == ver,
                    onClick = { androidVer = ver },
                    label = { Text(ver) }
                )
            }
        }

        Column {
            Text(
                text = "Virtual RAM Quota: ${ramSlider.roundToInt()} GB",
                style = MaterialTheme.typography.labelLarge
            )
            Slider(
                value = ramSlider,
                onValueChange = { ramSlider = it },
                valueRange = 2f..8f,
                steps = 5
            )
        }

        Text("Sandbox Storage Quota", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(32, 64, 128).forEach { gb ->
                FilterChip(
                    selected = storageGb == gb,
                    onClick = { storageGb = gb },
                    label = { Text("$gb GB") }
                )
            }
        }

        Text("Wallpaper", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("aurora", "sunset", "cyber").forEach { id ->
                val selected = wallpaperId == id
                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 92.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) CyanElectric else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { wallpaperId = id }
                ) {
                    Image(
                        painter = painterResource(id = wallpaperResForId(id)),
                        contentDescription = wallpaperLabelForId(id),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Show Realistic Phone Frame", style = MaterialTheme.typography.bodyLarge)
            Switch(checked = bezelFrameMode, onCheckedChange = { bezelFrameMode = it })
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("OS Dark Mode", style = MaterialTheme.typography.bodyLarge)
            Switch(checked = isDarkMode, onCheckedChange = { isDarkMode = it })
        }

        OutlinedTextField(
            value = pinCode,
            onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinCode = it },
            label = { Text("Optional 4-Digit Lock PIN") },
            placeholder = { Text("Leave blank for instant unlock") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    onCreate(
                        name.ifBlank { "Virtual Phone" },
                        preset,
                        androidVer,
                        ramSlider.roundToInt(),
                        storageGb,
                        wallpaperId,
                        isDarkMode,
                        bezelFrameMode,
                        pinCode.takeIf { it.length == 4 }
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("confirm_create_vm_button")
            ) {
                Text("Create & Boot")
            }
        }
    }
}
