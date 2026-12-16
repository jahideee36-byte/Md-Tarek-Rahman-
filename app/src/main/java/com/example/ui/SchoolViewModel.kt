package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.SchoolDatabase
import com.example.data.entity.AttendanceRecord
import com.example.data.entity.AttendanceStatus
import com.example.data.entity.ClassRoom
import com.example.data.entity.GradeRecord
import com.example.data.entity.Student
import com.example.data.entity.Subject
import com.example.data.preferences.AuthActionResult
import com.example.data.preferences.DeviceProfileMode
import com.example.data.preferences.DisplaySettings
import com.example.data.preferences.DisplaySettingsRepository
import com.example.data.preferences.HelpSettings
import com.example.data.preferences.MobileResolution
import com.example.data.preferences.PcResolution
import com.example.data.preferences.PortalAuthRepository
import com.example.data.preferences.PortalRole
import com.example.data.preferences.PortalUserSession
import com.example.data.preferences.ScreenAspectRatio
import com.example.data.repository.SchoolRepository
import com.example.domain.GradingEngine
import com.example.domain.StudentReportCard
import com.example.domain.StudentWithMetrics
import com.example.ui.components.OnlineAdmissionSubmission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppTab(val title: String) {
    DASHBOARD("Dashboard"),
    ATTENDANCE("Attendance"),
    GRADES("Grades & GPA"),
    STUDENTS("Students"),
    ROUTINE("Routine 6-10"),
    SETTINGS("Settings")
}

data class DashboardKpis(
    val totalStudents: Int = 0,
    val todayAttendanceRate: Float = 0f,
    val todayPresentCount: Int = 0,
    val todayAbsentCount: Int = 0,
    val todayLateCount: Int = 0,
    val lowAttendanceAlertCount: Int = 0,
    val overallAverageGpa: Double = 0.0,
    val activeClassesCount: Int = 0
)

data class ClassAttendanceOverview(
    val classRoom: ClassRoom,
    val totalStudents: Int,
    val presentCount: Int,
    val absentCount: Int,
    val attendanceRate: Float
)

class SchoolViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SchoolRepository
    private val settingsRepository: DisplaySettingsRepository
    private val portalAuthRepository: PortalAuthRepository
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    // Current navigation tab
    private val _currentTab = MutableStateFlow(AppTab.DASHBOARD)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    // Filters & Selections
    private val _selectedClassId = MutableStateFlow<Long>(0L) // 0L means All
    val selectedClassId: StateFlow<Long> = _selectedClassId.asStateFlow()

    private val _selectedDate = MutableStateFlow(dateFormat.format(Date()))
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _selectedExamName = MutableStateFlow("Midterm Examination")
    val selectedExamName: StateFlow<String> = _selectedExamName.asStateFlow()

    private val _selectedGradesSubTab = MutableStateFlow(0)
    val selectedGradesSubTab: StateFlow<Int> = _selectedGradesSubTab.asStateFlow()

    private val _selectedSubjectId = MutableStateFlow<Long>(0L)
    val selectedSubjectId: StateFlow<Long> = _selectedSubjectId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Dialog & Detail states
    private val _activeReportCard = MutableStateFlow<StudentReportCard?>(null)
    val activeReportCard: StateFlow<StudentReportCard?> = _activeReportCard.asStateFlow()

    private val _studentToEdit = MutableStateFlow<Student?>(null)
    val studentToEdit: StateFlow<Student?> = _studentToEdit.asStateFlow()

    private val _showAddEditStudentDialog = MutableStateFlow(false)
    val showAddEditStudentDialog: StateFlow<Boolean> = _showAddEditStudentDialog.asStateFlow()

    private val _selectedStudentDetails = MutableStateFlow<StudentWithMetrics?>(null)
    val selectedStudentDetails: StateFlow<StudentWithMetrics?> = _selectedStudentDetails.asStateFlow()

    private val _showHelpDialog = MutableStateFlow(false)
    val showHelpDialog: StateFlow<Boolean> = _showHelpDialog.asStateFlow()

    private val _showLoginDialog = MutableStateFlow(false)
    val showLoginDialog: StateFlow<Boolean> = _showLoginDialog.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _showOnlineAdmissionDialog = MutableStateFlow(false)
    val showOnlineAdmissionDialog: StateFlow<Boolean> = _showOnlineAdmissionDialog.asStateFlow()

    private val _lastSubmittedAdmissionStudent = MutableStateFlow<Student?>(null)
    val lastSubmittedAdmissionStudent: StateFlow<Student?> = _lastSubmittedAdmissionStudent.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        val database = SchoolDatabase.getDatabase(application, viewModelScope)
        repository = SchoolRepository(database.schoolDao())
        settingsRepository = DisplaySettingsRepository(application)
        portalAuthRepository = PortalAuthRepository(application)
    }

    val displaySettings: StateFlow<DisplaySettings> by lazy {
        settingsRepository.settingsFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DisplaySettings())
    }

    val portalSession: StateFlow<PortalUserSession> by lazy {
        portalAuthRepository.sessionFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PortalUserSession())
    }

    val helpSettings: StateFlow<HelpSettings> by lazy {
        portalAuthRepository.helpSettingsFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HelpSettings())
    }

    val allClasses: StateFlow<List<ClassRoom>> = repository.allClasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSubjects: StateFlow<List<Subject>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStudents: StateFlow<List<Student>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAttendance: StateFlow<List<AttendanceRecord>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGrades: StateFlow<List<GradeRecord>> = repository.allGrades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val filterFlow = combine(_selectedClassId, _searchQuery) { classId, query ->
        classId to query
    }
    private val dataRecordsFlow = combine(repository.allAttendance, repository.allGrades) { att, grd ->
        att to grd
    }

    // Filtered students with attendance & academic metrics
    val studentsWithMetrics: StateFlow<List<StudentWithMetrics>> = combine(
        filterFlow,
        repository.allStudents,
        repository.allClasses,
        dataRecordsFlow
    ) { (classId, query), students, classes, (attendance, grades) ->
        val classMap = classes.associateBy { it.id }

        val filtered = students.filter { student ->
            val matchesClass = (classId == 0L || student.classId == classId)
            val matchesQuery = query.isBlank() ||
                    student.name.contains(query, ignoreCase = true) ||
                    student.studentId.contains(query, ignoreCase = true) ||
                    student.rollNumber.toString().contains(query)
            matchesClass && matchesQuery
        }

        filtered.map { student ->
            val summary = GradingEngine.calculateAttendanceSummary(student.id, attendance)
            val studentGrades = grades.filter { it.studentId == student.id }
            val gpa = if (studentGrades.isNotEmpty()) {
                val points = studentGrades.map {
                    GradingEngine.calculateSubjectResult(
                        Subject(name = "", code = ""),
                        it.marksObtained,
                        it.maxMarks
                    ).gradePoint
                }
                Math.round(points.average() * 100.0) / 100.0
            } else null

            val grade = when {
                gpa == null -> null
                gpa >= 5.0 -> "A+"
                gpa >= 4.0 -> "A"
                gpa >= 3.5 -> "A-"
                gpa >= 3.0 -> "B"
                gpa >= 2.0 -> "C"
                gpa >= 1.0 -> "D"
                else -> "F"
            }

            StudentWithMetrics(
                student = student,
                className = classMap[student.classId]?.name ?: "Class ${student.classId}",
                attendanceSummary = summary,
                latestGpa = gpa,
                latestGrade = grade
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dashboard KPIs
    val dashboardKpis: StateFlow<DashboardKpis> = combine(
        repository.allStudents,
        repository.allClasses,
        repository.allAttendance,
        repository.allGrades
    ) { students, classes, attendance, grades ->
        val todayStr = dateFormat.format(Date())
        val todayRecords = attendance.filter { it.date == todayStr }
        val presentCount = todayRecords.count { it.status == AttendanceStatus.PRESENT }
        val absentCount = todayRecords.count { it.status == AttendanceStatus.ABSENT }
        val lateCount = todayRecords.count { it.status == AttendanceStatus.LATE }

        val todayRate = if (todayRecords.isNotEmpty()) {
            ((presentCount + (lateCount * 0.8f)) / todayRecords.size) * 100f
        } else {
            0f
        }

        // Students with low attendance (< 75%)
        val lowAttendanceCount = students.count { student ->
            val summary = GradingEngine.calculateAttendanceSummary(student.id, attendance)
            summary.isLowAttendance
        }

        // Overall GPA
        val avgGpa = if (grades.isNotEmpty()) {
            val points = grades.map {
                GradingEngine.calculateSubjectResult(
                    Subject(name = "", code = ""),
                    it.marksObtained,
                    it.maxMarks
                ).gradePoint
            }
            Math.round(points.average() * 100.0) / 100.0
        } else 0.0

        DashboardKpis(
            totalStudents = students.size,
            todayAttendanceRate = Math.round(todayRate * 10f) / 10f,
            todayPresentCount = presentCount,
            todayAbsentCount = absentCount,
            todayLateCount = lateCount,
            lowAttendanceAlertCount = lowAttendanceCount,
            overallAverageGpa = avgGpa,
            activeClassesCount = classes.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardKpis())

    // Class-wise attendance breakdown for selected date
    val classAttendanceOverviews: StateFlow<List<ClassAttendanceOverview>> = combine(
        _selectedDate,
        repository.allClasses,
        repository.allStudents,
        repository.allAttendance
    ) { date, classes, students, attendance ->
        val dateRecords = attendance.filter { it.date == date }

        classes.map { c ->
            val classStudents = students.filter { it.classId == c.id }
            val classRecords = dateRecords.filter { it.classId == c.id }
            val present = classRecords.count { it.status == AttendanceStatus.PRESENT }
            val absent = classRecords.count { it.status == AttendanceStatus.ABSENT }
            val late = classRecords.count { it.status == AttendanceStatus.LATE }

            val rate = if (classStudents.isNotEmpty()) {
                val markedPresent = present + (late * 0.8f)
                (markedPresent / classStudents.size) * 100f
            } else 0f

            ClassAttendanceOverview(
                classRoom = c,
                totalStudents = classStudents.size,
                presentCount = present,
                absentCount = absent,
                attendanceRate = Math.round(rate * 10f) / 10f
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Navigation and tab controls
    fun setTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun setSelectedClass(classId: Long) {
        _selectedClassId.value = classId
    }

    fun setSelectedDate(date: String) {
        _selectedDate.value = date
    }

    fun setSelectedExam(exam: String) {
        _selectedExamName.value = exam
    }

    fun setGradesSubTab(tabIndex: Int) {
        _selectedGradesSubTab.value = tabIndex.coerceIn(0, 2)
    }

    fun openHalfYearlyAnnualEvaluation(examName: String? = null) {
        if (examName != null) {
            _selectedExamName.value = examName
        }
        _selectedGradesSubTab.value = 2
        _currentTab.value = AppTab.GRADES
    }

    fun setSelectedSubject(subjectId: Long) {
        _selectedSubjectId.value = subjectId
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    // Attendance Actions
    fun markStudentAttendance(
        studentId: Long,
        classId: Long,
        status: AttendanceStatus,
        remarks: String = ""
    ) {
        viewModelScope.launch {
            repository.saveAttendanceRecord(
                studentId = studentId,
                classId = classId,
                date = _selectedDate.value,
                status = status,
                remarks = remarks
            )
            _statusMessage.value = "Attendance updated for student"
        }
    }

    fun toggleStudentAttendance(studentId: Long, classId: Long, currentStatus: AttendanceStatus?) {
        val nextStatus = when (currentStatus) {
            AttendanceStatus.PRESENT -> AttendanceStatus.ABSENT
            AttendanceStatus.ABSENT -> AttendanceStatus.LATE
            AttendanceStatus.LATE -> AttendanceStatus.EXCUSED
            AttendanceStatus.EXCUSED -> AttendanceStatus.PRESENT
            null -> AttendanceStatus.PRESENT
        }
        markStudentAttendance(studentId, classId, nextStatus)
    }

    fun markAllInClass(status: AttendanceStatus) {
        viewModelScope.launch {
            val targetClassId = _selectedClassId.value
            val targetStudents = if (targetClassId != 0L) {
                allStudents.value.filter { it.classId == targetClassId }
            } else {
                allStudents.value
            }

            if (targetStudents.isNotEmpty()) {
                val classGroups = targetStudents.groupBy { it.classId }
                classGroups.forEach { (cId, sList) ->
                    repository.markAllAttendance(sList, cId, _selectedDate.value, status)
                }
                _statusMessage.value = "Marked all ${status.name.lowercase()} (${targetStudents.size} students)"
            }
        }
    }

    // Grades Actions
    fun saveGrade(
        studentId: Long,
        subjectId: Long,
        classId: Long,
        examName: String,
        marks: Double,
        comments: String = ""
    ) {
        viewModelScope.launch {
            repository.saveGrade(
                studentId = studentId,
                subjectId = subjectId,
                classId = classId,
                examName = examName,
                marksObtained = marks,
                maxMarks = 100.0,
                comments = comments
            )
            _statusMessage.value = "Grade record saved"
        }
    }

    // Student CRUD
    fun openAddStudentDialog(student: Student? = null) {
        _studentToEdit.value = student
        _showAddEditStudentDialog.value = true
    }

    fun closeAddEditStudentDialog() {
        _studentToEdit.value = null
        _showAddEditStudentDialog.value = false
    }

    fun saveStudent(student: Student) {
        viewModelScope.launch {
            repository.saveStudent(student)
            closeAddEditStudentDialog()
            _statusMessage.value = if (student.id == 0L) "Student enrolled successfully" else "Student updated"
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            if (_selectedStudentDetails.value?.student?.id == student.id) {
                _selectedStudentDetails.value = null
            }
            _statusMessage.value = "Student record deleted"
        }
    }

    fun viewStudentDetails(studentWithMetrics: StudentWithMetrics?) {
        _selectedStudentDetails.value = studentWithMetrics
    }

    fun viewReportCard(studentId: Long, examName: String = _selectedExamName.value) {
        viewModelScope.launch {
            val report = repository.generateReportCard(studentId, examName)
            _activeReportCard.value = report
        }
    }

    fun closeReportCard() {
        _activeReportCard.value = null
    }

    // Date helper shortcuts
    fun setDateToToday() {
        _selectedDate.value = dateFormat.format(Date())
    }

    fun setDateOffset(dayOffset: Int) {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, dayOffset)
        _selectedDate.value = dateFormat.format(cal.time)
    }

    // Display Settings (PC & Mobile separate settings)
    fun setDeviceMode(mode: DeviceProfileMode) {
        viewModelScope.launch {
            settingsRepository.setDeviceMode(mode)
            _statusMessage.value = "Switched to ${mode.label}"
        }
    }

    fun setPcResolution(resolution: PcResolution) {
        viewModelScope.launch {
            settingsRepository.setPcResolution(resolution)
            _statusMessage.value = "PC Quality: ${resolution.label} (${resolution.dimensions})"
        }
    }

    fun setPcAspectRatio(ratio: ScreenAspectRatio) {
        viewModelScope.launch {
            settingsRepository.setPcAspectRatio(ratio)
            _statusMessage.value = "PC Screen Size: ${ratio.label}"
        }
    }

    fun setMobileResolution(resolution: MobileResolution) {
        viewModelScope.launch {
            settingsRepository.setMobileResolution(resolution)
            _statusMessage.value = "Mobile Quality: ${resolution.label} (${resolution.dimensions})"
        }
    }

    fun setMobileAspectRatio(ratio: ScreenAspectRatio) {
        viewModelScope.launch {
            settingsRepository.setMobileAspectRatio(ratio)
            _statusMessage.value = "Mobile Screen Size: ${ratio.label}"
        }
    }

    fun resetDisplaySettings() {
        viewModelScope.launch {
            settingsRepository.resetDefaults()
            _statusMessage.value = "Display settings reset to defaults"
        }
    }

    // Help Center Dialog
    fun openHelpDialog() {
        _showHelpDialog.value = true
    }

    fun closeHelpDialog() {
        _showHelpDialog.value = false
    }

    // Help Settings
    fun updateHelpSettings(
        showBilingualHints: Boolean? = null,
        showTarekAssistantCard: Boolean? = null,
        showHotlineQuickAccess: Boolean? = null
    ) {
        viewModelScope.launch {
            portalAuthRepository.updateHelpSettings(
                showBilingualHints = showBilingualHints,
                showTarekAssistantCard = showTarekAssistantCard,
                showHotlineQuickAccess = showHotlineQuickAccess
            )
            _statusMessage.value = "Help settings updated"
        }
    }

    // Portal Login & Auth
    fun openLoginDialog() {
        _authError.value = null
        _showLoginDialog.value = true
    }

    fun closeLoginDialog() {
        _authError.value = null
        _showLoginDialog.value = false
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun signInPortal(emailOrId: String, password: String, role: PortalRole) {
        viewModelScope.launch {
            when (val result = portalAuthRepository.signIn(emailOrId, password, role)) {
                is AuthActionResult.Success -> {
                    _authError.value = null
                    _showLoginDialog.value = false
                    _statusMessage.value = "Welcome, ${result.session.fullName} (${result.session.role.titleEn})"
                }
                is AuthActionResult.Error -> {
                    _authError.value = result.message
                }
            }
        }
    }

    fun registerPortalAccount(
        fullName: String,
        emailOrId: String,
        password: String,
        role: PortalRole,
        phone: String
    ) {
        viewModelScope.launch {
            when (val result = portalAuthRepository.registerAccount(fullName, emailOrId, password, role, phone)) {
                is AuthActionResult.Success -> {
                    _authError.value = null
                    _showLoginDialog.value = false
                    _statusMessage.value = "Account created & signed in: ${result.session.fullName}"
                }
                is AuthActionResult.Error -> {
                    _authError.value = result.message
                }
            }
        }
    }

    fun signOutPortal() {
        viewModelScope.launch {
            portalAuthRepository.signOut()
            _showLoginDialog.value = false
            _statusMessage.value = "Signed out of school portal"
        }
    }

    // E-Service: Online Admission Form
    fun openOnlineAdmissionDialog() {
        _lastSubmittedAdmissionStudent.value = null
        _showOnlineAdmissionDialog.value = true
    }

    fun closeOnlineAdmissionDialog() {
        _lastSubmittedAdmissionStudent.value = null
        _showOnlineAdmissionDialog.value = false
    }

    fun submitOnlineAdmission(submission: OnlineAdmissionSubmission) {
        viewModelScope.launch {
            val existingInClass = allStudents.value.filter { it.classId == submission.classId }
            val nextRoll = (existingInClass.maxOfOrNull { it.rollNumber } ?: 0) + 1
            val uniqueSuffix = (System.currentTimeMillis() % 10000).toString().padStart(4, '0')
            val newStudent = Student(
                studentId = "AML-2027-$uniqueSuffix",
                rollNumber = nextRoll,
                classId = submission.classId,
                name = submission.studentName,
                gender = submission.gender,
                guardianName = submission.guardianName,
                guardianPhone = submission.guardianPhone,
                address = submission.address,
                bloodGroup = submission.bloodGroup,
                isActive = true
            )
            repository.saveStudent(newStudent)
            _lastSubmittedAdmissionStudent.value = newStudent
            _statusMessage.value = "Online admission submitted for ${newStudent.name}"
        }
    }

    fun showMessage(message: String) {
        _statusMessage.value = message
    }
}
