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
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.domain.StudentWithMetrics
import com.example.ui.AppTab
import com.example.ui.SchoolViewModel
import com.example.ui.components.CampusHeroBanner
import com.example.ui.components.MetricKpiCard
import com.example.ui.components.QuickActionChip
import com.example.ui.components.SchoolPortalSection
import com.example.ui.components.SchoolTopBar
import com.example.ui.components.WelcomeMarqueeTicker
import com.example.ui.theme.SchoolCardBg
import com.example.ui.theme.SchoolGold
import com.example.ui.theme.SchoolGoldDark
import com.example.ui.theme.SchoolNavyDark
import com.example.ui.theme.SchoolNavyPrimary
import com.example.ui.theme.SchoolNavySecondary
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusLateAmber
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentGreen

@Composable
fun DashboardScreen(
    viewModel: SchoolViewModel,
    isPcMode: Boolean = false,
    activeSpecBadge: String? = null,
    modifier: Modifier = Modifier
) {
    val kpis by viewModel.dashboardKpis.collectAsStateWithLifecycle()
    val classOverviews by viewModel.classAttendanceOverviews.collectAsStateWithLifecycle()
    val studentsWithMetrics by viewModel.studentsWithMetrics.collectAsStateWithLifecycle()
    val portalSession by viewModel.portalSession.collectAsStateWithLifecycle()
    val helpSettings by viewModel.helpSettings.collectAsStateWithLifecycle()

    val topStudents = studentsWithMetrics
        .filter { it.latestGpa != null && it.latestGpa > 0.0 }
        .sortedByDescending { it.latestGpa }
        .take(4)

    val lowAttendanceStudents = studentsWithMetrics
        .filter { it.attendanceSummary.isLowAttendance }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SchoolTopBar(
            title = "Assim M/L High School",
            subtitle = if (portalSession.isLoggedIn) {
                "${portalSession.fullName} • ${portalSession.role.titleEn}"
            } else {
                "Campus Dashboard & E-Services"
            },
            activeSpecBadge = activeSpecBadge,
            isLoggedIn = portalSession.isLoggedIn,
            onLoginClick = { viewModel.openLoginDialog() },
            onSettingsClick = { viewModel.setTab(AppTab.SETTINGS) },
            onHelpClick = { viewModel.openHelpDialog() }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Campus Banner
            item {
                CampusHeroBanner()
            }

            // Scrolling Red Welcome Marquee Ticker (#D71313)
            item {
                WelcomeMarqueeTicker(
                    onStatusMessage = { msg -> viewModel.showMessage(msg) }
                )
            }

            // Quick Action Shortcuts
            item {
                Column {
                    Text(
                        text = "Quick Management Actions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SchoolNavyDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            QuickActionChip(
                                label = "অনলাইন ভর্তি ফরম",
                                icon = Icons.Default.HowToReg,
                                tag = "action_online_admission",
                                onClick = { viewModel.openOnlineAdmissionDialog() }
                            )
                        }
                        item {
                            QuickActionChip(
                                label = if (portalSession.isLoggedIn) "Profile" else "Login (লগইন)",
                                icon = Icons.AutoMirrored.Filled.Login,
                                tag = "action_portal_login",
                                onClick = { viewModel.openLoginDialog() }
                            )
                        }
                        item {
                            QuickActionChip(
                                label = "Class Routine (6–10)",
                                icon = Icons.Default.Schedule,
                                tag = "action_class_routine",
                                onClick = { viewModel.setTab(AppTab.ROUTINE) }
                            )
                        }
                        item {
                            QuickActionChip(
                                label = "Daily Roll Call",
                                icon = Icons.Default.AssignmentTurnedIn,
                                tag = "action_take_attendance",
                                onClick = { viewModel.setTab(AppTab.ATTENDANCE) }
                            )
                        }
                        item {
                            QuickActionChip(
                                label = "Gradebook & GPA",
                                icon = Icons.Default.Grade,
                                tag = "action_record_grades",
                                onClick = { viewModel.setTab(AppTab.GRADES) }
                            )
                        }
                        item {
                            QuickActionChip(
                                label = "অর্ধ-বার্ষিক/বার্ষিক",
                                icon = Icons.Default.FactCheck,
                                tag = "action_half_yearly_annual",
                                onClick = { viewModel.openHalfYearlyAnnualEvaluation() }
                            )
                        }
                        item {
                            QuickActionChip(
                                label = "Enroll Student",
                                icon = Icons.Default.PersonAdd,
                                tag = "action_add_student",
                                onClick = { viewModel.openAddStudentDialog() }
                            )
                        }
                        item {
                            QuickActionChip(
                                label = "Student Roster",
                                icon = Icons.Default.Group,
                                tag = "action_view_students",
                                onClick = { viewModel.setTab(AppTab.STUDENTS) }
                            )
                        }
                        item {
                            QuickActionChip(
                                label = "Display Settings",
                                icon = Icons.Default.Settings,
                                tag = "action_open_settings",
                                onClick = { viewModel.setTab(AppTab.SETTINGS) }
                            )
                        }
                    }
                }
            }

            // Key Performance Indicator (KPI) Grid
            item {
                Column {
                    Text(
                        text = "Today's School Snapshot",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SchoolNavyDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (isPcMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricKpiCard(
                                title = "Today's Attendance",
                                value = "${kpis.todayAttendanceRate}%",
                                subtitle = "${kpis.todayPresentCount} Present • ${kpis.todayAbsentCount} Absent",
                                icon = Icons.Default.AssignmentTurnedIn,
                                iconTint = StatusPresentGreen,
                                iconBg = StatusPresentBg,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.setTab(AppTab.ATTENDANCE) }
                            )
                            MetricKpiCard(
                                title = "Enrolled Students",
                                value = "${kpis.totalStudents}",
                                subtitle = "${kpis.activeClassesCount} Active Classes",
                                icon = Icons.Default.Group,
                                iconTint = SchoolNavyPrimary,
                                iconBg = Color(0xFFEFF6FF),
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.setTab(AppTab.STUDENTS) }
                            )
                            MetricKpiCard(
                                title = "Average GPA",
                                value = String.format("%.2f", kpis.overallAverageGpa),
                                subtitle = "Midterm Examination",
                                icon = Icons.Default.Grade,
                                iconTint = SchoolGoldDark,
                                iconBg = Color(0xFFFEF3C7),
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.setTab(AppTab.GRADES) }
                            )
                            MetricKpiCard(
                                title = "Attendance Alerts",
                                value = "${kpis.lowAttendanceAlertCount}",
                                subtitle = "Students < 75% rate",
                                icon = Icons.Default.Warning,
                                iconTint = StatusAbsentRed,
                                iconBg = StatusAbsentBg,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricKpiCard(
                                title = "Today's Attendance",
                                value = "${kpis.todayAttendanceRate}%",
                                subtitle = "${kpis.todayPresentCount} Present • ${kpis.todayAbsentCount} Absent",
                                icon = Icons.Default.AssignmentTurnedIn,
                                iconTint = StatusPresentGreen,
                                iconBg = StatusPresentBg,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.setTab(AppTab.ATTENDANCE) }
                            )

                            MetricKpiCard(
                                title = "Enrolled Students",
                                value = "${kpis.totalStudents}",
                                subtitle = "${kpis.activeClassesCount} Active Classes",
                                icon = Icons.Default.Group,
                                iconTint = SchoolNavyPrimary,
                                iconBg = Color(0xFFEFF6FF),
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.setTab(AppTab.STUDENTS) }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricKpiCard(
                                title = "Average GPA",
                                value = String.format("%.2f", kpis.overallAverageGpa),
                                subtitle = "Midterm Examination",
                                icon = Icons.Default.Grade,
                                iconTint = SchoolGoldDark,
                                iconBg = Color(0xFFFEF3C7),
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.setTab(AppTab.GRADES) }
                            )

                            MetricKpiCard(
                                title = "Attendance Alerts",
                                value = "${kpis.lowAttendanceAlertCount}",
                                subtitle = "Students < 75% rate",
                                icon = Icons.Default.Warning,
                                iconTint = StatusAbsentRed,
                                iconBg = StatusAbsentBg,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Low Attendance Warning Card (if any)
            if (lowAttendanceStudents.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = StatusAbsentBg),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusAbsentRed.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Alert",
                                    tint = StatusAbsentRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Low Attendance Attention List (${lowAttendanceStudents.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusAbsentRed
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            lowAttendanceStudents.take(3).forEach { s ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable { viewModel.viewStudentDetails(s) },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${s.student.name} (Roll: ${s.student.rollNumber})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SchoolNavyDark
                                        )
                                        Text(
                                            text = "${s.className} • Guardian: ${s.student.guardianName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = StatusAbsentRed,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "${s.attendanceSummary.percentage}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Class-wise Today's Attendance Progress
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Class-Wise Attendance Progress",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = SchoolNavyDark
                            )
                            Text(
                                text = "Today",
                                style = MaterialTheme.typography.labelSmall,
                                color = SchoolNavyPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        classOverviews.forEach { overview ->
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = overview.classRoom.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${overview.presentCount}/${overview.totalStudents} (${overview.attendanceRate}%)",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (overview.attendanceRate >= 80) StatusPresentGreen else if (overview.attendanceRate >= 60) StatusLateAmber else StatusAbsentRed
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (overview.attendanceRate / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = if (overview.attendanceRate >= 80) StatusPresentGreen else if (overview.attendanceRate >= 60) StatusLateAmber else StatusAbsentRed,
                                    trackColor = Color(0xFFE2E8F0)
                                )
                            }
                        }
                    }
                }
            }

            // Academic Leaderboard / Top Scorers
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = "Leaderboard",
                                    tint = SchoolGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Academic Honor Roll",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SchoolNavyDark
                                )
                            }
                            Text(
                                text = "Midterm",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        topStudents.forEachIndexed { index, s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clickable { viewModel.viewReportCard(s.student.id) },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (index) {
                                                    0 -> SchoolGold
                                                    1 -> Color(0xFF94A3B8)
                                                    2 -> Color(0xFFB45309)
                                                    else -> SchoolNavyPrimary
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "#${index + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = s.student.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${s.className} • Roll ${s.student.rollNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "GPA ${String.format("%.2f", s.latestGpa)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SchoolNavyPrimary
                                    )
                                    Text(
                                        text = "Grade ${s.latestGrade}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StatusPresentGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Official Assim M/L High School Portal, E-Services, Important Links, Hotlines & Gallery
            item {
                SchoolPortalSection(
                    portalSession = portalSession,
                    showHotlineQuickAccess = helpSettings.showHotlineQuickAccess,
                    onOpenRoutine = { viewModel.setTab(AppTab.ROUTINE) },
                    onOpenEvaluation = { viewModel.openHalfYearlyAnnualEvaluation() },
                    onOpenOnlineAdmission = { viewModel.openOnlineAdmissionDialog() },
                    onOpenLogin = { viewModel.openLoginDialog() },
                    onOpenHelp = { viewModel.openHelpDialog() },
                    onStatusMessage = { msg -> viewModel.showMessage(msg) }
                )
            }
        }
    }
}
