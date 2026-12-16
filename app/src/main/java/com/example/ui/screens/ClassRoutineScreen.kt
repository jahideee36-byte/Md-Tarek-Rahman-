package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.ClassRoutineRepository2027
import com.example.data.RoutineClassLevel
import com.example.data.RoutineEntry
import com.example.data.RoutinePeriodSlot
import com.example.ui.AppTab
import com.example.ui.SchoolViewModel
import com.example.ui.theme.SchoolBorder
import com.example.ui.theme.SchoolCardBg
import com.example.ui.theme.SchoolGold
import com.example.ui.theme.SchoolGoldContainer
import com.example.ui.theme.SchoolGoldDark
import com.example.ui.theme.SchoolNavyDark
import com.example.ui.theme.SchoolNavyLight
import com.example.ui.theme.SchoolNavyPrimary
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentGreen

private enum class RoutineViewMode(val label: String) {
    BY_CLASS("By Class (6–10)"),
    BY_TEACHER("By Teacher"),
    OFFICIAL_SHEET("Official Sheet")
}

@Composable
fun ClassRoutineScreen(
    viewModel: SchoolViewModel,
    activeSpecBadge: String? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onBack()
    }

    var viewMode by remember { mutableStateOf(RoutineViewMode.BY_CLASS) }
    var selectedClass by remember { mutableStateOf(RoutineClassLevel.CLASS_6) }
    val teachers = remember { ClassRoutineRepository2027.allTeachers() }
    var selectedTeacher by remember { mutableStateOf(teachers.firstOrNull().orEmpty()) }
    var showFullSheetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Routine Top Bar with Back Arrow
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SchoolNavyPrimary,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("routine_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Dashboard",
                        tint = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Class Routine 2027 (ক্লাস রুটিন)",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Assim M/L High School • Class 6 to Class 10",
                        style = MaterialTheme.typography.bodySmall,
                        color = SchoolGold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (activeSpecBadge != null) {
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.setTab(AppTab.SETTINGS) }
                    ) {
                        Text(
                            text = activeSpecBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = SchoolGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.openHelpDialog() },
                    modifier = Modifier.testTag("routine_help_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = "Help Center",
                        tint = SchoolGold
                    )
                }

                IconButton(
                    onClick = { viewModel.setTab(AppTab.SETTINGS) },
                    modifier = Modifier.testTag("routine_settings_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Display Settings",
                        tint = Color.White
                    )
                }
            }
        }

        // Mode Switcher Bar
        Surface(
            color = SchoolCardBg,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(RoutineViewMode.entries) { mode ->
                    FilterChip(
                        selected = viewMode == mode,
                        onClick = { viewMode = mode },
                        label = {
                            Text(
                                text = mode.label,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        },
                        leadingIcon = {
                            val icon = when (mode) {
                                RoutineViewMode.BY_CLASS -> Icons.Default.Class
                                RoutineViewMode.BY_TEACHER -> Icons.Default.Person
                                RoutineViewMode.OFFICIAL_SHEET -> Icons.Default.Image
                            }
                            Icon(
                                imageVector = icon,
                                contentDescription = mode.label,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SchoolNavyPrimary,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = SchoolGold
                        ),
                        modifier = Modifier.testTag("routine_mode_${mode.name}")
                    )
                }
            }
        }

        when (viewMode) {
            RoutineViewMode.BY_CLASS -> {
                ClassWiseRoutineContent(
                    selectedClass = selectedClass,
                    onSelectClass = { selectedClass = it },
                    onOpenOfficialSheet = { showFullSheetDialog = true }
                )
            }

            RoutineViewMode.BY_TEACHER -> {
                TeacherWiseRoutineContent(
                    teachers = teachers,
                    selectedTeacher = selectedTeacher,
                    onSelectTeacher = { selectedTeacher = it }
                )
            }

            RoutineViewMode.OFFICIAL_SHEET -> {
                OfficialSheetContent(
                    onOpenFullScreen = { showFullSheetDialog = true }
                )
            }
        }
    }

    if (showFullSheetDialog) {
        OfficialRoutineFullScreenDialog(
            onDismiss = { showFullSheetDialog = false }
        )
    }
}

@Composable
private fun ClassWiseRoutineContent(
    selectedClass: RoutineClassLevel,
    onSelectClass: (RoutineClassLevel) -> Unit,
    onOpenOfficialSheet: () -> Unit
) {
    val entriesForClass = remember(selectedClass) {
        ClassRoutineRepository2027.entriesForClass(selectedClass)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Class 6 - Class 10 Filter Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(RoutineClassLevel.entries) { level ->
                    val isSelected = selectedClass == level
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectClass(level) },
                        label = {
                            Text(
                                text = "${level.title} (${level.banglaTitle})",
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SchoolGold,
                            selectedLabelColor = SchoolNavyDark
                        ),
                        modifier = Modifier.testTag("routine_class_chip_${level.grade}")
                    )
                }
            }
        }

        // Class Overview Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SchoolNavyDark),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedClass.title} • ${selectedClass.banglaTitle}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "09:45 AM – 04:00 PM • 7 Academic Periods",
                            style = MaterialTheme.typography.bodySmall,
                            color = SchoolGold,
                            fontSize = 11.sp
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenOfficialSheet,
                        border = BorderStroke(1.dp, SchoolGold.copy(alpha = 0.7f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("view_official_sheet_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "View Sheet",
                            tint = SchoolGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Sheet",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Periods 0 (Assembly), 1..4, 99 (Tiffin Break), 5..7
        items(ClassRoutineRepository2027.periods, key = { it.periodNumber }) { slot ->
            if (slot.isBreakOrAssembly) {
                BreakOrAssemblyCard(slot = slot)
            } else {
                val periodEntries = entriesForClass.filter { it.periodNumber == slot.periodNumber }
                ClassPeriodCard(
                    slot = slot,
                    entries = periodEntries
                )
            }
        }
    }
}

@Composable
private fun BreakOrAssemblyCard(slot: RoutinePeriodSlot) {
    val isAssembly = slot.periodNumber == 0
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("routine_slot_${slot.periodNumber}"),
        shape = RoundedCornerShape(12.dp),
        color = if (isAssembly) SchoolNavyLight else SchoolGoldContainer,
        border = BorderStroke(1.dp, if (isAssembly) SchoolNavyPrimary.copy(alpha = 0.25f) else SchoolGold.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isAssembly) Icons.Default.School else Icons.Default.Coffee,
                    contentDescription = slot.periodLabel,
                    tint = if (isAssembly) SchoolNavyPrimary else SchoolGoldDark,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "${slot.periodLabel} (${slot.banglaPeriod})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SchoolNavyDark,
                        fontSize = 13.sp
                    )
                    Text(
                        text = if (isAssembly) "Morning National Anthem & Daily Briefing" else "Midday Tiffin & Prayer Break",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
            }

            Surface(
                color = if (isAssembly) SchoolNavyPrimary else SchoolGoldDark,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = slot.timeRange,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ClassPeriodCard(
    slot: RoutinePeriodSlot,
    entries: List<RoutineEntry>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("routine_period_card_${slot.periodNumber}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
        border = BorderStroke(1.dp, SchoolBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(SchoolNavyPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${slot.periodNumber}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${slot.periodLabel} • ${slot.banglaPeriod}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SchoolNavyDark
                        )
                    }
                }

                Surface(
                    color = SchoolNavyLight,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Time",
                            tint = SchoolNavyPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = slot.timeRange,
                            style = MaterialTheme.typography.labelSmall,
                            color = SchoolNavyPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (entries.isEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No scheduled class in this slot",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                entries.forEachIndexed { index, entry ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = SchoolBorder
                        )
                    }
                    RoutineEntryRow(entry = entry)
                }
            }
        }
    }
}

@Composable
private fun RoutineEntryRow(entry: RoutineEntry) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.subject,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = SchoolNavyDark
                )
                Text(
                    text = entry.banglaSubject,
                    style = MaterialTheme.typography.bodySmall,
                    color = SchoolNavyPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                )
            }

            Surface(
                color = StatusPresentBg,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = entry.daysNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusPresentGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Teacher",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "${entry.teacherName} (${entry.teacherRole})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun TeacherWiseRoutineContent(
    teachers: List<String>,
    selectedTeacher: String,
    onSelectTeacher: (String) -> Unit
) {
    val entries = remember(selectedTeacher) {
        ClassRoutineRepository2027.entriesForTeacher(selectedTeacher)
            .sortedBy { it.periodNumber }
    }
    val periodSlotMap = remember {
        ClassRoutineRepository2027.periods.associateBy { it.periodNumber }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Select Teacher",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = SchoolNavyDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(teachers) { teacher ->
                    val isSelected = teacher == selectedTeacher
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectTeacher(teacher) },
                        label = {
                            Text(
                                text = teacher,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SchoolGold,
                            selectedLabelColor = SchoolNavyDark
                        ),
                        modifier = Modifier.testTag("teacher_chip_${teacher.take(12)}")
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SchoolNavyDark)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = selectedTeacher,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${entries.size} Scheduled Class Assignments (Class 6 – 10)",
                        style = MaterialTheme.typography.bodySmall,
                        color = SchoolGold
                    )
                }
            }
        }

        items(entries) { entry ->
            val slot = periodSlotMap[entry.periodNumber]
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
                border = BorderStroke(1.dp, SchoolBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = SchoolNavyPrimary,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "${entry.classLevel.title} (${entry.classLevel.banglaTitle})",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        if (slot != null) {
                            Text(
                                text = "${slot.periodLabel} • ${slot.timeRange}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = SchoolNavyPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.subject,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = SchoolNavyDark
                            )
                            Text(
                                text = entry.banglaSubject,
                                style = MaterialTheme.typography.bodySmall,
                                color = SchoolNavyPrimary
                            )
                        }

                        Surface(
                            color = StatusPresentBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = entry.daysNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusPresentGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficialSheetContent(
    onOpenFullScreen: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
            border = BorderStroke(1.dp, SchoolBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Official Class Routine 2027 Sheet",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SchoolNavyDark
                    )
                    Text(
                        text = "Pinch or use buttons to zoom • ক্লাস রুটিন ২০২৭",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { scale = (scale - 0.5f).coerceAtLeast(1f) },
                        modifier = Modifier.testTag("sheet_zoom_out_btn")
                    ) {
                        Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out", tint = SchoolNavyPrimary)
                    }
                    IconButton(
                        onClick = { scale = (scale + 0.5f).coerceAtMost(4f) },
                        modifier = Modifier.testTag("sheet_zoom_in_btn")
                    ) {
                        Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In", tint = SchoolNavyPrimary)
                    }
                    IconButton(
                        onClick = {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        },
                        modifier = Modifier.testTag("sheet_zoom_reset_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset Zoom", tint = SchoolNavyPrimary)
                    }
                    IconButton(
                        onClick = onOpenFullScreen,
                        modifier = Modifier.testTag("sheet_fullscreen_btn")
                    ) {
                        Icon(Icons.Default.Fullscreen, contentDescription = "Full Screen", tint = SchoolNavyDark)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val newScale = (scale * zoom).coerceIn(1f, 4f)
                        scale = newScale
                        if (newScale > 1f) {
                            offsetX += pan.x
                            offsetY += pan.y
                        } else {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.class_routine_2027_real),
                contentDescription = "Official Assim M/L High School Class Routine 2027 Sheet",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offsetX,
                        translationY = offsetY
                    )
                    .testTag("official_routine_sheet_image")
            )
        }
    }
}

@Composable
private fun OfficialRoutineFullScreenDialog(
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SchoolNavyDark)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "আছিম বহুমূখী উচ্চ বিদ্যালয় • ক্লাস রুটিন ২০২৭",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Class 6 – Class 10 Official Master Sheet",
                            color = SchoolGold,
                            fontSize = 11.sp
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { scale = (scale + 0.5f).coerceAtMost(4f) }) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In", tint = SchoolGold)
                        }
                        IconButton(onClick = {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White)
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_sheet_dialog_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 4f)
                                scale = newScale
                                if (newScale > 1f) {
                                    offsetX += pan.x
                                    offsetY += pan.y
                                } else {
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.class_routine_2027_real),
                        contentDescription = "Official Class Routine 2027",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offsetX,
                                translationY = offsetY
                            )
                    )
                }
            }
        }
    }
}
