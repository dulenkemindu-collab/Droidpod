package com.example.ui.os.apps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.VirtualPhoneEntity
import com.example.data.repo.HostTelemetry
import com.example.ui.host.wallpaperLabelForId
import com.example.ui.host.wallpaperResForId
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VirtualCalculatorApp() {
    var display by remember { mutableStateOf("0") }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var clearOnNextDigit by remember { mutableStateOf(false) }

    fun formatResult(value: Double): String {
        return if (value % 1.0 == 0.0 && value in -1e12..1e12) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.6f", value).trimEnd('0').trimEnd('.')
        }
    }

    fun evaluate(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "-" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }

    fun onKey(label: String) {
        when (label) {
            "C" -> {
                display = "0"
                pendingOp = null
                firstOperand = null
                clearOnNextDigit = false
            }
            "⌫" -> {
                display = if (display.length <= 1 || display == "Error") "0" else display.dropLast(1)
            }
            "±" -> {
                if (display != "0" && display != "Error") {
                    display = if (display.startsWith("-")) display.drop(1) else "-$display"
                }
            }
            "%" -> {
                val v = display.toDoubleOrNull() ?: return
                display = formatResult(v / 100.0)
            }
            "+", "-", "×", "÷" -> {
                val curr = display.toDoubleOrNull() ?: 0.0
                if (firstOperand != null && pendingOp != null && !clearOnNextDigit) {
                    val res = evaluate(firstOperand!!, curr, pendingOp!!)
                    firstOperand = res
                    display = if (res.isNaN()) "Error" else formatResult(res)
                } else {
                    firstOperand = curr
                }
                pendingOp = label
                clearOnNextDigit = true
            }
            "=" -> {
                val a = firstOperand ?: return
                val op = pendingOp ?: return
                val b = display.toDoubleOrNull() ?: return
                val res = evaluate(a, b, op)
                display = if (res.isNaN()) "Error" else formatResult(res)
                firstOperand = null
                pendingOp = null
                clearOnNextDigit = true
            }
            "." -> {
                if (clearOnNextDigit) {
                    display = "0."
                    clearOnNextDigit = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }
            else -> {
                if (clearOnNextDigit || display == "0" || display == "Error") {
                    display = label
                    clearOnNextDigit = false
                } else if (display.length < 14) {
                    display += label
                }
            }
        }
    }

    val rows = listOf(
        listOf("C", "±", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "⌫", "=")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            if (pendingOp != null && firstOperand != null) {
                Text(
                    text = "${formatResult(firstOperand!!)} $pendingOp",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = display,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 46.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier.testTag("calc_display")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { key ->
                        val isOp = key in setOf("÷", "×", "-", "+", "=")
                        val isUtil = key in setOf("C", "±", "%")
                        Button(
                            onClick = { onKey(key) },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    key == "=" -> MaterialTheme.colorScheme.primary
                                    isOp -> MaterialTheme.colorScheme.primaryContainer
                                    isUtil -> MaterialTheme.colorScheme.surfaceVariant
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                contentColor = when {
                                    key == "=" -> MaterialTheme.colorScheme.onPrimary
                                    isOp -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            ),
                            contentPadding = PaddingValues(vertical = 18.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = key,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VirtualClockApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Stopwatch
    var swRunning by remember { mutableStateOf(false) }
    var swElapsedMs by remember { mutableLongStateOf(0L) }
    val laps = remember { mutableStateListOf<String>() }

    // Timer
    var timerRunning by remember { mutableStateOf(false) }
    var timerRemainingSec by remember { mutableIntStateOf(60) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000)
        }
    }

    LaunchedEffect(swRunning) {
        while (swRunning) {
            delay(100)
            swElapsedMs += 100
        }
    }

    LaunchedEffect(timerRunning) {
        while (timerRunning && timerRemainingSec > 0) {
            delay(1000)
            timerRemainingSec -= 1
            if (timerRemainingSec == 0) timerRunning = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Clock") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Stopwatch") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Timer") })
        }

        when (selectedTab) {
            0 -> {
                val timeStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(nowMs))
                val dateStr = SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()).format(Date(nowMs))
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = timeStr,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 46.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            1 -> {
                val mins = (swElapsedMs / 60000)
                val secs = (swElapsedMs / 1000) % 60
                val tenths = (swElapsedMs / 100) % 10
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = String.format(Locale.US, "%02d:%02d.%d", mins, secs, tenths),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { swRunning = !swRunning }) {
                            Text(if (swRunning) "Pause" else "Start")
                        }
                        OutlinedButton(onClick = {
                            if (swRunning) {
                                laps.add(0, String.format(Locale.US, "Lap %d  •  %02d:%02d.%d", laps.size + 1, mins, secs, tenths))
                            } else {
                                swElapsedMs = 0L
                                laps.clear()
                            }
                        }) {
                            Text(if (swRunning) "Lap" else "Reset")
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(laps) { lap ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = lap,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
            else -> {
                val m = timerRemainingSec / 60
                val s = timerRemainingSec % 60
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = String.format(Locale.US, "%02d:%02d", m, s),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30 to "30s", 60 to "1m", 300 to "5m").forEach { (sec, label) ->
                            FilterChip(
                                selected = timerRemainingSec == sec && !timerRunning,
                                onClick = {
                                    timerRunning = false
                                    timerRemainingSec = sec
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = {
                            if (timerRemainingSec == 0) timerRemainingSec = 60
                            timerRunning = !timerRunning
                        }) {
                            Text(if (timerRunning) "Pause" else "Start")
                        }
                        OutlinedButton(onClick = {
                            timerRunning = false
                            timerRemainingSec = 60
                        }) {
                            Text("Reset")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VirtualSettingsApp(
    vm: VirtualPhoneEntity,
    telemetry: HostTelemetry,
    notesCount: Int,
    filesCount: Int,
    photosCount: Int,
    onUpdateVm: ((VirtualPhoneEntity) -> VirtualPhoneEntity) -> Unit,
    onFactoryReset: () -> Unit,
    onExitToHost: () -> Unit,
) {
    var nameInput by remember(vm.name) { mutableStateOf(vm.name) }
    var pinInput by remember(vm.pinCode) { mutableStateOf(vm.pinCode.orEmpty()) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Virtual Phone Settings", style = MaterialTheme.typography.titleLarge)

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Device Identity", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Virtual Phone Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = {
                    if (nameInput.isNotBlank()) {
                        onUpdateVm { it.copy(name = nameInput.trim()) }
                    }
                }) {
                    Text("Save Name")
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Display & Appearance", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("OS Dark Mode")
                    Switch(
                        checked = vm.isDarkMode,
                        onCheckedChange = { dark -> onUpdateVm { it.copy(isDarkMode = dark) } }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Realistic Phone Frame Mode")
                    Switch(
                        checked = vm.bezelFrameMode,
                        onCheckedChange = { frame -> onUpdateVm { it.copy(bezelFrameMode = frame) } }
                    )
                }
                Text("Wallpaper", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("aurora", "sunset", "cyber").forEach { id ->
                        val selected = vm.wallpaperId == id
                        Box(
                            modifier = Modifier
                                .size(width = 64.dp, height = 96.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) CyanElectric else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onUpdateVm { it.copy(wallpaperId = id) } }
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
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Lock Screen Security", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinInput = it },
                    label = { Text("4-Digit PIN (blank = no PIN)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            if (pinInput.length == 4) {
                                onUpdateVm { it.copy(pinCode = pinInput) }
                            }
                        },
                        enabled = pinInput.length == 4
                    ) { Text("Set PIN") }
                    OutlinedButton(onClick = {
                        pinInput = ""
                        onUpdateVm { it.copy(pinCode = null) }
                    }) { Text("Clear PIN") }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Sandbox Specs & Storage", style = MaterialTheme.typography.titleMedium)
                Text("Profile: ${vm.profilePreset} (${vm.androidVersionLabel})", style = MaterialTheme.typography.bodyMedium)
                Text("Allocated Quota: ${vm.ramGb} GB RAM • ${vm.storageGb} GB Disk", style = MaterialTheme.typography.bodyMedium)
                Text("Stored Items: $notesCount notes • $filesCount fs nodes • $photosCount photos", style = MaterialTheme.typography.bodyMedium)
                Text("Host Hardware: ${telemetry.hostDeviceModel} (${telemetry.primaryAbi})", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { showResetConfirm = true },
                modifier = Modifier.weight(1f)
            ) {
                Text("Factory Reset VM", color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = onExitToHost,
                modifier = Modifier.weight(1f)
            ) {
                Text("Power Off to Host")
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Factory Reset ${vm.name}?") },
            text = { Text("All notes, virtual files, bookmarks, and vault photos inside this virtual phone will be wiped and restored to defaults.") },
            confirmButton = {
                TextButton(onClick = {
                    onFactoryReset()
                    showResetConfirm = false
                }) { Text("Reset", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
