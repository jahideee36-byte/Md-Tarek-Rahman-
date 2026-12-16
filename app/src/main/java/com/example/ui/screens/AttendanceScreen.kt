package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entity.AttendanceRecord
import com.example.data.entity.AttendanceStatus
import com.example.domain.StudentWithMetrics
import com.example.ui.AppTab
import com.example.ui.SchoolViewModel
import com.example.ui.components.SchoolTopBar
import com.example.ui.theme.SchoolBorder
import com.example.ui.theme.SchoolCardBg
import com.example.ui.theme.SchoolGold
import com.example.ui.theme.SchoolNavyDark
import com.example.ui.theme.SchoolNavyLight
import com.example.ui.theme.SchoolNavyPrimary
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusExcusedBg
import com.example.ui.theme.StatusExcusedBlue
import com.example.ui.theme.StatusLateAmber
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentGreen

@Composable
fun AttendanceScreen(
    viewModel: SchoolViewModel,
    activeSpecBadge: String? = null,
    modifier: Modifier = Modifier
) {
    val classes by viewModel.allClasses.collectAsStateWithLifecycle()
    val selectedClassId by viewModel.selectedClassId.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val allAttendance by viewModel.allAttendance.collectAsStateWithLifecycle()
    val studentsWithMetrics by viewModel.studentsWithMetrics.collectAsStateWithLifecycle()

    // Map of studentId -> AttendanceRecord for the current selected date
    val dateAttendanceMap = allAttendance
        .filter { it.date == selectedDate }
        .associateBy { it.studentId }

    val presentCount = studentsWithMetrics.count {
        dateAttendanceMap[it.student.id]?.status == AttendanceStatus.PRESENT
    }
    val absentCount = studentsWithMetrics.count {
        dateAttendanceMap[it.student.id]?.status == AttendanceStatus.ABSENT
    }
    val lateCount = studentsWithMetrics.count {
        dateAttendanceMap[it.student.id]?.status == AttendanceStatus.LATE
    }
    val excusedCount = studentsWithMetrics.count {
        dateAttendanceMap[it.student.id]?.status == AttendanceStatus.EXCUSED
    }

    val totalStudents = studentsWithMetrics.size
    val attendanceRate = if (totalStudents > 0) {
        ((presentCount + (lateCount * 0.8f)) / totalStudents * 100f)
    } else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SchoolTopBar(
            title = "Student Attendance Roll Call",
            subtitle = "Assim M/L High School • Daily Tracker",
            activeSpecBadge = activeSpecBadge,
            onSettingsClick = { viewModel.setTab(AppTab.SETTINGS) },
            onHelpClick = { viewModel.openHelpDialog() }
        )

        // Date Controls Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SchoolNavyDark,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Event,
                        contentDescription = "Date",
                        tint = SchoolGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = selectedDate,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedButton(
                        onClick = { viewModel.setDateOffset(-1) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("prev_date_btn")
                    ) {
                        Text("Yesterday", fontSize = 11.sp)
                    }

                    Button(
                        onClick = { viewModel.setDateToToday() },
                        colors = ButtonDefaults.buttonColors(containerColor = SchoolGold),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("today_date_btn")
                    ) {
                        Text("Today", color = SchoolNavyDark, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Class Filter Chips Row
            item {
                Column {
                    Text(
                        text = "Select Class Section",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedClassId == 0L,
                                onClick = { viewModel.setSelectedClass(0L) },
                                label = { Text("All Classes") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SchoolNavyPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                        items(classes) { c ->
                            FilterChip(
                                selected = selectedClassId == c.id,
                                onClick = { viewModel.setSelectedClass(c.id) },
                                label = { Text(c.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SchoolNavyPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // Attendance Summary KPI Strip
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Attendance Rate: ${Math.round(attendanceRate * 10f) / 10f}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (attendanceRate >= 80) StatusPresentGreen else StatusAbsentRed
                            )
                            Text(
                                text = "$totalStudents Enrolled",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusBadge(label = "Present", count = presentCount, color = StatusPresentGreen, bg = StatusPresentBg, modifier = Modifier.weight(1f))
                            StatusBadge(label = "Absent", count = absentCount, color = StatusAbsentRed, bg = StatusAbsentBg, modifier = Modifier.weight(1f))
                            StatusBadge(label = "Late", count = lateCount, color = StatusLateAmber, bg = StatusLateBg, modifier = Modifier.weight(1f))
                            StatusBadge(label = "Excused", count = excusedCount, color = StatusExcusedBlue, bg = StatusExcusedBg, modifier = Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Fast Batch Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.markAllInClass(AttendanceStatus.PRESENT) },
                                colors = ButtonDefaults.buttonColors(containerColor = StatusPresentGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mark_all_present_btn"),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = "Check", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Mark All Present", fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = { viewModel.markAllInClass(AttendanceStatus.ABSENT) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusAbsentRed),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mark_all_absent_btn"),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Mark All Absent", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Student Roll Call Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Students Roll Call",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SchoolNavyDark
                    )
                    Text(
                        text = "Tap status to mark",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Student Roll Call List
            items(studentsWithMetrics) { item ->
                val currentRecord = dateAttendanceMap[item.student.id]
                val currentStatus = currentRecord?.status

                AttendanceStudentCard(
                    studentWithMetrics = item,
                    currentStatus = currentStatus,
                    onStatusSelected = { status ->
                        viewModel.markStudentAttendance(
                            studentId = item.student.id,
                            classId = item.student.classId,
                            status = status
                        )
                    },
                    onCardClick = { viewModel.viewStudentDetails(item) }
                )
            }
        }
    }
}

@Composable
fun StatusBadge(
    label: String,
    count: Int,
    color: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun AttendanceStudentCard(
    studentWithMetrics: StudentWithMetrics,
    currentStatus: AttendanceStatus?,
    onStatusSelected: (AttendanceStatus) -> Unit,
    onCardClick: () -> Unit
) {
    val student = studentWithMetrics.student
    val attendance = studentWithMetrics.attendanceSummary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("student_attendance_card_${student.rollNumber}")
            .clickable { onCardClick() },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Roll Number Circle Badge
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(SchoolNavyLight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${student.rollNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SchoolNavyPrimary
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Student Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = SchoolNavyDark
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${studentWithMetrics.className} • ${attendance.percentage.toInt()}% Att.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (attendance.isLowAttendance) StatusAbsentRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                    if (attendance.isLowAttendance) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "(Low)",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusAbsentRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            // Quick Status Buttons: [P] [A] [L] [E]
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                StatusButton(
                    text = "P",
                    isSelected = currentStatus == AttendanceStatus.PRESENT,
                    activeColor = StatusPresentGreen,
                    activeBg = StatusPresentBg,
                    tag = "btn_present_${student.rollNumber}",
                    onClick = { onStatusSelected(AttendanceStatus.PRESENT) }
                )
                StatusButton(
                    text = "A",
                    isSelected = currentStatus == AttendanceStatus.ABSENT,
                    activeColor = StatusAbsentRed,
                    activeBg = StatusAbsentBg,
                    tag = "btn_absent_${student.rollNumber}",
                    onClick = { onStatusSelected(AttendanceStatus.ABSENT) }
                )
                StatusButton(
                    text = "L",
                    isSelected = currentStatus == AttendanceStatus.LATE,
                    activeColor = StatusLateAmber,
                    activeBg = StatusLateBg,
                    tag = "btn_late_${student.rollNumber}",
                    onClick = { onStatusSelected(AttendanceStatus.LATE) }
                )
                StatusButton(
                    text = "E",
                    isSelected = currentStatus == AttendanceStatus.EXCUSED,
                    activeColor = StatusExcusedBlue,
                    activeBg = StatusExcusedBg,
                    tag = "btn_excused_${student.rollNumber}",
                    onClick = { onStatusSelected(AttendanceStatus.EXCUSED) }
                )
            }
        }
    }
}

@Composable
fun StatusButton(
    text: String,
    isSelected: Boolean,
    activeColor: Color,
    activeBg: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(34.dp)
            .testTag(tag)
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() },
        color = if (isSelected) activeColor else Color(0xFFF1F5F9),
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (isSelected) Color.White else Color(0xFF64748B)
            )
        }
    }
}
