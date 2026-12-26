package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.preferences.ScreenAspectRatio
import com.example.ui.components.AddEditStudentDialog
import com.example.ui.components.HelpCenterDialog
import com.example.ui.components.OnlineAdmissionDialog
import com.example.ui.components.PortalLoginDialog
import com.example.ui.components.ReportCardDialog
import com.example.ui.components.StudentDetailsDialog
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.ClassRoutineScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GradesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.theme.SchoolGold
import com.example.ui.theme.SchoolNavyDark

@Composable
fun SchoolMainApp(
    viewModel: SchoolViewModel
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val activeReportCard by viewModel.activeReportCard.collectAsStateWithLifecycle()
    val showAddEditStudent by viewModel.showAddEditStudentDialog.collectAsStateWithLifecycle()
    val studentToEdit by viewModel.studentToEdit.collectAsStateWithLifecycle()
    val selectedStudentDetails by viewModel.selectedStudentDetails.collectAsStateWithLifecycle()
    val classes by viewModel.allClasses.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val displaySettings by viewModel.displaySettings.collectAsStateWithLifecycle()
    val showHelpDialog by viewModel.showHelpDialog.collectAsStateWithLifecycle()
    val helpSettings by viewModel.helpSettings.collectAsStateWithLifecycle()
    val portalSession by viewModel.portalSession.collectAsStateWithLifecycle()
    val showLoginDialog by viewModel.showLoginDialog.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val showOnlineAdmissionDialog by viewModel.showOnlineAdmissionDialog.collectAsStateWithLifecycle()
    val submittedAdmissionStudent by viewModel.lastSubmittedAdmissionStudent.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    BackHandler(enabled = currentTab != AppTab.DASHBOARD) {
        viewModel.setTab(AppTab.DASHBOARD)
    }

    val baseDensity = LocalDensity.current

    // Outer studio container handles Full Size vs 16:9 vs 4:8 viewport framing
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060B19))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        val isWideScreen = maxWidth >= 600.dp
        val isPcActive = displaySettings.resolveIsPc(isWideScreen)
        val activeRatio = displaySettings.activeAspectRatio(isPcActive)
        val activeResLabel = displaySettings.activeResolutionLabel(isPcActive)
        val densityScale = displaySettings.activeDensityScale(isPcActive)
        val activeSpecBadge = "${if (isPcActive) "PC" else "Mobile"} • $activeResLabel • ${activeRatio.label}"

        // Calculate exact viewport dimensions for Full Size, 16:9, or 4:8
        val targetRatio = activeRatio.ratio
        val (viewportWidth, viewportHeight) = if (targetRatio == null) {
            maxWidth to maxHeight
        } else {
            val containerRatio = maxWidth.value / maxHeight.value.coerceAtLeast(1f)
            if (containerRatio > targetRatio) {
                (maxHeight * targetRatio) to maxHeight
            } else {
                maxWidth to (maxWidth / targetRatio)
            }
        }

        val isFramed = activeRatio != ScreenAspectRatio.FULL_SIZE &&
            (viewportWidth < maxWidth - 2.dp || viewportHeight < maxHeight - 2.dp)

        // Use side NavigationRail when in PC mode OR when viewport height is compact (e.g. 16:9 on phone)
        val useNavigationRail = isPcActive || viewportHeight < 460.dp

        val scaledDensity = remember(baseDensity, densityScale) {
            Density(
                density = (baseDensity.density * densityScale).coerceIn(0.6f, 4.5f),
                fontScale = baseDensity.fontScale
            )
        }

        Box(
            modifier = Modifier
                .size(width = viewportWidth, height = viewportHeight)
                .then(
                    if (isFramed) {
                        Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, SchoolGold.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    } else {
                        Modifier
                    }
                )
                .background(MaterialTheme.colorScheme.background)
        ) {
            CompositionLocalProvider(LocalDensity provides scaledDensity) {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useNavigationRail) {
                            SchoolBottomBar(
                                currentTab = currentTab,
                                onSelectTab = { viewModel.setTab(it) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavigationRail) {
                            SchoolNavigationRail(
                                currentTab = currentTab,
                                isPcMode = isPcActive,
                                onSelectTab = { viewModel.setTab(it) }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Crossfade(targetState = currentTab, label = "ScreenTransition") { tab ->
                                when (tab) {
                                    AppTab.DASHBOARD -> DashboardScreen(
                                        viewModel = viewModel,
                                        isPcMode = isPcActive,
                                        activeSpecBadge = activeSpecBadge
                                    )
                                    AppTab.ATTENDANCE -> AttendanceScreen(
                                        viewModel = viewModel,
                                        activeSpecBadge = activeSpecBadge
                                    )
                                    AppTab.GRADES -> GradesScreen(
                                        viewModel = viewModel,
                                        activeSpecBadge = activeSpecBadge
                                    )
                                    AppTab.STUDENTS -> StudentsScreen(
                                        viewModel = viewModel,
                                        activeSpecBadge = activeSpecBadge
                                    )
                                    AppTab.ROUTINE -> ClassRoutineScreen(
                                        viewModel = viewModel,
                                        activeSpecBadge = activeSpecBadge,
                                        onBack = { viewModel.setTab(AppTab.DASHBOARD) }
                                    )
                                    AppTab.SETTINGS -> SettingsScreen(
                                        viewModel = viewModel,
                                        isWideScreen = isWideScreen
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Subtle viewport frame indicator pill when letterboxed/pillarboxed (16:9 or 4:8)
            if (isFramed) {
                Surface(
                    color = SchoolNavyDark.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(bottomStart = 8.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = "${activeRatio.label} • $activeResLabel",
                        color = SchoolGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }

    // Dialogs
    activeReportCard?.let { reportCard ->
        ReportCardDialog(
            reportCard = reportCard,
            onDismiss = { viewModel.closeReportCard() }
        )
    }

    if (showAddEditStudent) {
        AddEditStudentDialog(
            studentToEdit = studentToEdit,
            classes = classes,
            onDismiss = { viewModel.closeAddEditStudentDialog() },
            onSave = { student -> viewModel.saveStudent(student) }
        )
    }

    selectedStudentDetails?.let { details ->
        StudentDetailsDialog(
            studentWithMetrics = details,
            onDismiss = { viewModel.viewStudentDetails(null) },
            onEdit = {
                viewModel.viewStudentDetails(null)
                viewModel.openAddStudentDialog(details.student)
            },
            onDelete = {
                viewModel.deleteStudent(details.student)
                viewModel.viewStudentDetails(null)
            },
            onViewReportCard = {
                viewModel.viewReportCard(details.student.id)
            }
        )
    }

    if (showHelpDialog) {
        HelpCenterDialog(
            helpSettings = helpSettings,
            onDismiss = { viewModel.closeHelpDialog() },
            onNavigateToTab = { tab -> viewModel.setTab(tab) },
            onOpenEvaluation = { viewModel.openHalfYearlyAnnualEvaluation() },
            onOpenAdmission = { viewModel.openOnlineAdmissionDialog() },
            onOpenLogin = { viewModel.openLoginDialog() },
            onStatusMessage = { msg -> viewModel.showMessage(msg) }
        )
    }

    if (showLoginDialog) {
        PortalLoginDialog(
            session = portalSession,
            authError = authError,
            onDismiss = { viewModel.closeLoginDialog() },
            onSignIn = { id, pass, role -> viewModel.signInPortal(id, pass, role) },
            onRegister = { name, id, pass, role, phone ->
                viewModel.registerPortalAccount(name, id, pass, role, phone)
            },
            onSignOut = { viewModel.signOutPortal() },
            onOpenAdmission = { viewModel.openOnlineAdmissionDialog() },
            onOpenHelpSettings = { viewModel.setTab(AppTab.SETTINGS) },
            onClearError = { viewModel.clearAuthError() }
        )
    }

    if (showOnlineAdmissionDialog) {
        OnlineAdmissionDialog(
            classes = classes,
            submittedStudent = submittedAdmissionStudent,
            onDismiss = { viewModel.closeOnlineAdmissionDialog() },
            onSubmitAdmission = { submission -> viewModel.submitOnlineAdmission(submission) },
            onViewRoster = { viewModel.setTab(AppTab.STUDENTS) }
        )
    }
}

@Composable
private fun SchoolBottomBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationBar(
        containerColor = SchoolNavyDark,
        contentColor = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier.navigationBarsPadding()
    ) {
        val mobileNavTabs = listOf(
            AppTab.DASHBOARD,
            AppTab.ATTENDANCE,
            AppTab.GRADES,
            AppTab.STUDENTS,
            AppTab.SETTINGS
        )
        mobileNavTabs.forEach { tab ->
            val (icon, shortLabel, tag) = when (tab) {
                AppTab.DASHBOARD -> Triple(Icons.Default.Dashboard, "Home", "nav_tab_dashboard")
                AppTab.ATTENDANCE -> Triple(Icons.Default.AssignmentTurnedIn, "Attend", "nav_tab_attendance")
                AppTab.GRADES -> Triple(Icons.Default.Grade, "Grades", "nav_tab_grades")
                AppTab.STUDENTS -> Triple(Icons.Default.Group, "Students", "nav_tab_students")
                AppTab.ROUTINE -> Triple(Icons.Default.Schedule, "Routine", "nav_tab_routine")
                AppTab.SETTINGS -> Triple(Icons.Default.Settings, "Settings", "nav_tab_settings")
            }

            NavigationBarItem(
                selected = currentTab == tab,
                onClick = { onSelectTab(tab) },
                icon = { Icon(icon, contentDescription = tab.title) },
                label = {
                    Text(
                        text = shortLabel,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SchoolNavyDark,
                    selectedTextColor = SchoolGold,
                    indicatorColor = SchoolGold,
                    unselectedIconColor = Color.White.copy(alpha = 0.6f),
                    unselectedTextColor = Color.White.copy(alpha = 0.6f)
                ),
                modifier = Modifier.testTag(tag)
            )
        }
    }
}

@Composable
private fun SchoolNavigationRail(
    currentTab: AppTab,
    isPcMode: Boolean,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationRail(
        containerColor = SchoolNavyDark,
        contentColor = Color.White,
        modifier = Modifier.width(if (isPcMode) 82.dp else 68.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        AppTab.entries.forEach { tab ->
            val (icon, shortLabel, tag) = when (tab) {
                AppTab.DASHBOARD -> Triple(Icons.Default.Dashboard, "Home", "rail_tab_dashboard")
                AppTab.ATTENDANCE -> Triple(Icons.Default.AssignmentTurnedIn, "Attend", "rail_tab_attendance")
                AppTab.GRADES -> Triple(Icons.Default.Grade, "Grades", "rail_tab_grades")
                AppTab.STUDENTS -> Triple(Icons.Default.Group, "Students", "rail_tab_students")
                AppTab.ROUTINE -> Triple(Icons.Default.Schedule, "Routine", "rail_tab_routine")
                AppTab.SETTINGS -> Triple(Icons.Default.Settings, "Settings", "rail_tab_settings")
            }

            NavigationRailItem(
                selected = currentTab == tab,
                onClick = { onSelectTab(tab) },
                icon = { Icon(icon, contentDescription = tab.title) },
                label = {
                    Text(
                        text = shortLabel,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = SchoolNavyDark,
                    selectedTextColor = SchoolGold,
                    indicatorColor = SchoolGold,
                    unselectedIconColor = Color.White.copy(alpha = 0.65f),
                    unselectedTextColor = Color.White.copy(alpha = 0.65f)
                ),
                modifier = Modifier.testTag(tag)
            )
        }
    }
}
