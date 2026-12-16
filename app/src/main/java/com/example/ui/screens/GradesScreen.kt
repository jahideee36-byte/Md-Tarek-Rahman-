package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AssessmentTerm
import com.example.data.HalfYearlyAnnualRepository
import com.example.data.entity.ClassRoom
import com.example.data.entity.GradeRecord
import com.example.data.entity.Student
import com.example.data.entity.Subject
import com.example.domain.CombinedEvaluationSummary
import com.example.domain.GradingEngine
import com.example.ui.AppTab
import com.example.ui.SchoolViewModel
import com.example.ui.components.SchoolTopBar
import com.example.ui.theme.SchoolBorder
import com.example.ui.theme.SchoolCardBg
import com.example.ui.theme.SchoolGold
import com.example.ui.theme.SchoolGoldContainer
import com.example.ui.theme.SchoolGoldDark
import com.example.ui.theme.SchoolNavyDark
import com.example.ui.theme.SchoolNavyLight
import com.example.ui.theme.SchoolNavyPrimary
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradesScreen(
    viewModel: SchoolViewModel,
    activeSpecBadge: String? = null,
    modifier: Modifier = Modifier
) {
    val classes by viewModel.allClasses.collectAsStateWithLifecycle()
    val subjects by viewModel.allSubjects.collectAsStateWithLifecycle()
    val allGrades by viewModel.allGrades.collectAsStateWithLifecycle()
    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
    val selectedClassId by viewModel.selectedClassId.collectAsStateWithLifecycle()
    val selectedExamName by viewModel.selectedExamName.collectAsStateWithLifecycle()
    val activeSubTab by viewModel.selectedGradesSubTab.collectAsStateWithLifecycle()

    var selectedSubjectId by remember { mutableStateOf(1L) }
    var examDropdownExpanded by remember { mutableStateOf(false) }
    var subjectDropdownExpanded by remember { mutableStateOf(false) }
    var evalViewSchedule by remember { mutableStateOf(false) }
    var scheduleTerm by remember { mutableStateOf(AssessmentTerm.HALF_YEARLY) }

    val effectiveClassId = if (selectedClassId == 0L) (classes.firstOrNull()?.id ?: 1L) else selectedClassId
    val filteredStudents = allStudents.filter { it.classId == effectiveClassId }
    val currentSubject = subjects.find { it.id == selectedSubjectId } ?: subjects.firstOrNull() ?: Subject(id = 1, name = "General Mathematics", code = "MATH-103")

    // Grades for current exam, subject, and class
    val existingMarks = remember(allGrades, selectedExamName, selectedSubjectId) {
        allGrades.filter { it.examName == selectedExamName && it.subjectId == selectedSubjectId }
            .associateBy { it.studentId }
    }

    // Editable marks state
    val marksInputMap = remember(existingMarks, filteredStudents) {
        mutableStateMapOf<Long, String>().apply {
            filteredStudents.forEach { s ->
                val mark = existingMarks[s.id]?.marksObtained
                if (mark != null) {
                    put(s.id, mark.toInt().toString())
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SchoolTopBar(
            title = "Academic Grades & Report Cards",
            subtitle = "Assim M/L High School • Exam Evaluation",
            activeSpecBadge = activeSpecBadge,
            onSettingsClick = { viewModel.setTab(AppTab.SETTINGS) },
            onHelpClick = { viewModel.openHelpDialog() }
        )

        // Sub Tabs: Enter Marks vs Class Rankings vs অর্ধ-বার্ষিক / বার্ষিক মূল্যায়ন
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = SchoolNavyPrimary,
            contentColor = Color.White
        ) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { viewModel.setGradesSubTab(0) },
                text = { Text("Gradebook", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1) },
                modifier = Modifier.testTag("tab_gradebook_entry")
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { viewModel.setGradesSubTab(1) },
                text = { Text("Report Cards", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1) },
                modifier = Modifier.testTag("tab_class_rankings")
            )
            Tab(
                selected = activeSubTab == 2,
                onClick = { viewModel.setGradesSubTab(2) },
                text = { Text("অর্ধ/বার্ষিক মূল্যায়ন", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1) },
                modifier = Modifier.testTag("tab_half_yearly_annual")
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Exam & Class Selectors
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Exam Dropdown
                            ExposedDropdownMenuBox(
                                expanded = examDropdownExpanded,
                                onExpandedChange = { examDropdownExpanded = it },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = selectedExamName,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Exam Term") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = examDropdownExpanded) },
                                    modifier = Modifier.menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = examDropdownExpanded,
                                    onDismissRequest = { examDropdownExpanded = false }
                                ) {
                                    HalfYearlyAnnualRepository.allExamTermOptions.forEach { exam ->
                                        DropdownMenuItem(
                                            text = { Text(exam, fontSize = 13.sp) },
                                            onClick = {
                                                viewModel.setSelectedExam(exam)
                                                examDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Subject Dropdown (For gradebook entry)
                            if (activeSubTab == 0) {
                                ExposedDropdownMenuBox(
                                    expanded = subjectDropdownExpanded,
                                    onExpandedChange = { subjectDropdownExpanded = it },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    OutlinedTextField(
                                        value = currentSubject.name,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Subject") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectDropdownExpanded) },
                                        modifier = Modifier.menuAnchor()
                                    )
                                    ExposedDropdownMenu(
                                        expanded = subjectDropdownExpanded,
                                        onDismissRequest = { subjectDropdownExpanded = false }
                                    ) {
                                        subjects.forEach { sub ->
                                            DropdownMenuItem(
                                                text = { Text(sub.name) },
                                                onClick = {
                                                    selectedSubjectId = sub.id
                                                    subjectDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Class Filter Chips
                        Text(
                            text = "Filter Class",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(classes) { c ->
                                FilterChip(
                                    selected = effectiveClassId == c.id,
                                    onClick = { viewModel.setSelectedClass(c.id) },
                                    label = { Text(c.name, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SchoolNavyPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (activeSubTab == 0) {
                // Gradebook Entry Tab
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Recording Marks for ${currentSubject.name}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = SchoolNavyDark
                            )
                            Text(
                                text = "Max Marks: 100 • Pass Marks: 33",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(filteredStudents) { student ->
                    val enteredStr = marksInputMap[student.id] ?: ""
                    val markVal = enteredStr.toDoubleOrNull() ?: 0.0
                    val result = GradingEngine.calculateSubjectResult(currentSubject, markVal, 100.0)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grade_row_${student.rollNumber}"),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(SchoolNavyLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${student.rollNumber}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SchoolNavyPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = student.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "ID: ${student.studentId}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Marks Input Box
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = enteredStr,
                                    onValueChange = { newVal ->
                                        val filtered = newVal.filter { c -> c.isDigit() || c == '.' }
                                        val num = filtered.toDoubleOrNull()
                                        if (num == null || num <= 100.0) {
                                            marksInputMap[student.id] = filtered
                                            if (num != null) {
                                                viewModel.saveGrade(
                                                    studentId = student.id,
                                                    subjectId = currentSubject.id,
                                                    classId = student.classId,
                                                    examName = selectedExamName,
                                                    marks = num
                                                )
                                            }
                                        }
                                    },
                                    placeholder = { Text("0") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .width(72.dp)
                                        .testTag("mark_input_${student.rollNumber}")
                                )

                                // Calculated Grade Pill
                                Surface(
                                    color = if (enteredStr.isNotBlank() && result.isPassed) StatusPresentBg else if (enteredStr.isNotBlank()) StatusAbsentBg else Color(0xFFF1F5F9),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.width(52.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (enteredStr.isNotBlank()) result.letterGrade else "-",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (enteredStr.isNotBlank() && result.isPassed) StatusPresentGreen else if (enteredStr.isNotBlank()) StatusAbsentRed else Color.Gray
                                        )
                                        Text(
                                            text = if (enteredStr.isNotBlank()) "${result.gradePoint}" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (activeSubTab == 1) {
                // Class Results, Leaderboard & Full Report Cards
                val classGrades = allGrades.filter { it.classId == effectiveClassId && it.examName == selectedExamName }

                item {
                    ClassAnalyticsBanner(
                        examName = selectedExamName,
                        totalStudents = filteredStudents.size,
                        classGrades = classGrades
                    )
                }

                item {
                    Text(
                        text = "Student Academic Cards ($selectedExamName)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SchoolNavyDark
                    )
                }

                items(filteredStudents) { student ->
                    val sGrades = classGrades.filter { it.studentId == student.id }
                    val totalMarks = sGrades.sumOf { it.marksObtained }
                    val hasGrades = sGrades.isNotEmpty()
                    val gpa = if (hasGrades) {
                        val points = sGrades.map {
                            GradingEngine.calculateSubjectResult(Subject(name = "", code = ""), it.marksObtained, it.maxMarks).gradePoint
                        }
                        points.average()
                    } else 0.0
                    val isFailing = sGrades.any { it.marksObtained < 33.0 }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("result_card_${student.rollNumber}")
                            .clickable { viewModel.viewReportCard(student.id, selectedExamName) },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(SchoolNavyLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${student.rollNumber}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SchoolNavyPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = student.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (hasGrades) "Total Marks: ${totalMarks.toInt()} (${sGrades.size} subjects)" else "No marks recorded",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (hasGrades && !isFailing) "GPA ${String.format("%.2f", gpa)}" else if (hasGrades) "GPA 0.00 (F)" else "N/A",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isFailing) StatusAbsentRed else SchoolNavyPrimary
                                    )
                                    Surface(
                                        color = if (!hasGrades) Color(0xFFF1F5F9) else if (isFailing) StatusAbsentBg else StatusPresentBg,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = if (!hasGrades) "Pending" else if (isFailing) "FAILED" else "PASSED",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (!hasGrades) Color.Gray else if (isFailing) StatusAbsentRed else StatusPresentGreen,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Icon(
                                    imageVector = Icons.Default.Assignment,
                                    contentDescription = "View Report Card",
                                    tint = SchoolGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Tab 2: অর্ধ-বার্ষিক / বার্ষিক মূল্যায়ন (Half-Yearly & Annual Evaluation)
                val halfYearlyGrades = allGrades.filter {
                    it.classId == effectiveClassId && (
                        it.examName == AssessmentTerm.HALF_YEARLY.dbExamName ||
                            it.examName == "Midterm Examination"
                        )
                }
                val annualGrades = allGrades.filter {
                    it.classId == effectiveClassId && (
                        it.examName == AssessmentTerm.ANNUAL.dbExamName ||
                            it.examName == "Final Examination"
                        )
                }

                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("half_yearly_annual_header_card"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SchoolNavyDark)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Surface(
                                color = SchoolGold,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "২০২৭ মূল্যায়ন • CLASS 6 – CLASS 10",
                                    color = SchoolNavyDark,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "অর্ধ-বার্ষিক ও বার্ষিক মূল্যায়ন",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Continuous Assessment (30%) + Summative Exam (70%) • Pass: 33%",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.setSelectedExam(AssessmentTerm.HALF_YEARLY.dbExamName)
                                        viewModel.setGradesSubTab(0)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SchoolGold, contentColor = SchoolNavyDark),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("enter_half_yearly_marks_btn")
                                ) {
                                    Icon(Icons.Default.EditNote, contentDescription = "Half-Yearly Marks", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("অর্ধ-বার্ষিক নম্বর", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }

                                OutlinedButton(
                                    onClick = {
                                        viewModel.setSelectedExam(AssessmentTerm.ANNUAL.dbExamName)
                                        viewModel.setGradesSubTab(0)
                                    },
                                    border = BorderStroke(1.dp, SchoolGold.copy(alpha = 0.8f)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("enter_annual_marks_btn")
                                ) {
                                    Icon(Icons.Default.EditNote, contentDescription = "Annual Marks", tint = SchoolGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("বার্ষিক নম্বর", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                // Switch between Combined Merit List & Exam Schedule/Rubric
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !evalViewSchedule,
                            onClick = { evalViewSchedule = false },
                            leadingIcon = { Icon(Icons.Default.FactCheck, contentDescription = "Combined Merit", modifier = Modifier.size(16.dp)) },
                            label = { Text("মূল্যায়ন ফলাফল (Merit)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SchoolNavyPrimary,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = SchoolGold
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("eval_mode_merit_chip")
                        )
                        FilterChip(
                            selected = evalViewSchedule,
                            onClick = { evalViewSchedule = true },
                            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Exam Schedule", modifier = Modifier.size(16.dp)) },
                            label = { Text("রুটিন ও মানবণ্টন", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SchoolNavyPrimary,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = SchoolGold
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("eval_mode_schedule_chip")
                        )
                    }
                }

                if (!evalViewSchedule) {
                    val combinedList = filteredStudents.map { student ->
                        val hyRecords = halfYearlyGrades.filter { it.studentId == student.id }
                        val anRecords = annualGrades.filter { it.studentId == student.id }
                        GradingEngine.calculateCombinedEvaluation(student, hyRecords, anRecords)
                    }

                    items(combinedList, key = { it.student.id }) { summary ->
                        CombinedEvaluationStudentCard(
                            summary = summary,
                            onOpenHalfYearlyReport = {
                                val hyTerm = if (halfYearlyGrades.any { it.studentId == summary.student.id && it.examName == AssessmentTerm.HALF_YEARLY.dbExamName }) {
                                    AssessmentTerm.HALF_YEARLY.dbExamName
                                } else {
                                    "Midterm Examination"
                                }
                                viewModel.viewReportCard(summary.student.id, hyTerm)
                            },
                            onOpenAnnualReport = {
                                val anTerm = if (annualGrades.any { it.studentId == summary.student.id && it.examName == AssessmentTerm.ANNUAL.dbExamName }) {
                                    AssessmentTerm.ANNUAL.dbExamName
                                } else {
                                    "Final Examination"
                                }
                                viewModel.viewReportCard(summary.student.id, anTerm)
                            }
                        )
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AssessmentTerm.entries.forEach { term ->
                                FilterChip(
                                    selected = scheduleTerm == term,
                                    onClick = { scheduleTerm = term },
                                    label = { Text("${term.titleBangla} (${term.seasonPeriod})", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SchoolGold,
                                        selectedLabelColor = SchoolNavyDark
                                    ),
                                    modifier = Modifier.testTag("eval_schedule_term_${term.name}")
                                )
                            }
                        }
                    }

                    val scheduleSlots = HalfYearlyAnnualRepository.scheduleForTerm(scheduleTerm)
                    items(scheduleSlots, key = { it.id }) { slot ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
                            border = BorderStroke(1.dp, SchoolBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = SchoolNavyLight, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "${slot.dateLabel} • ${slot.timeLabel}",
                                            color = SchoolNavyPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = slot.classRange,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SchoolGoldDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = slot.subjectBangla,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SchoolNavyDark
                                )
                                Text(
                                    text = slot.subjectEnglish,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(color = SchoolGoldContainer, shape = RoundedCornerShape(5.dp)) {
                                        Text(
                                            text = "ধারাবাহিক (CA): ${slot.continuousMarks}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SchoolNavyDark,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(color = StatusPresentBg, shape = RoundedCornerShape(5.dp)) {
                                        Text(
                                            text = "লিখিত/সামষ্টিক: ${slot.summativeMarks} • মোট ${slot.totalMarks} (পাস ${slot.passMarks})",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = StatusPresentGreen,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CombinedEvaluationStudentCard(
    summary: CombinedEvaluationSummary,
    onOpenHalfYearlyReport: () -> Unit,
    onOpenAnnualReport: () -> Unit
) {
    val badgeBg = when (summary.promotionStatus) {
        "PROMOTED" -> StatusPresentBg
        "NEEDS REVIEW" -> StatusAbsentBg
        else -> StatusLateBg
    }
    val badgeColor = when (summary.promotionStatus) {
        "PROMOTED" -> StatusPresentGreen
        "NEEDS REVIEW" -> StatusAbsentRed
        else -> SchoolGoldDark
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("combined_eval_card_${summary.student.rollNumber}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
        border = BorderStroke(1.dp, SchoolBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SchoolNavyLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${summary.student.rollNumber}",
                            fontWeight = FontWeight.Bold,
                            color = SchoolNavyPrimary,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = summary.student.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = SchoolNavyDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ID: ${summary.student.studentId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = when (summary.promotionStatus) {
                            "PROMOTED" -> "উত্তীর্ণ (Promoted)"
                            "NEEDS REVIEW" -> "পুনঃমূল্যায়ন"
                            else -> "অপেক্ষমান"
                        },
                        color = badgeColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenHalfYearlyReport() }
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("অর্ধ-বার্ষিক", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = summary.halfYearlyGpa?.let { "GPA ${String.format("%.2f", it)}" } ?: "Not Graded",
                            fontWeight = FontWeight.Bold,
                            color = SchoolNavyPrimary,
                            fontSize = 12.sp
                        )
                        summary.halfYearlyAverage?.let {
                            Text("Avg ${it}%", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Surface(
                    color = Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenAnnualReport() }
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("বার্ষিক", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = summary.annualGpa?.let { "GPA ${String.format("%.2f", it)}" } ?: "Not Graded",
                            fontWeight = FontWeight.Bold,
                            color = SchoolNavyPrimary,
                            fontSize = 12.sp
                        )
                        summary.annualAverage?.let {
                            Text("Avg ${it}%", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Surface(
                    color = SchoolNavyLight,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(0.95f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("সম্মিলিত GPA", fontSize = 10.sp, color = SchoolNavyPrimary, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = summary.combinedGpa?.let { String.format("%.2f", it) } ?: "—",
                            fontWeight = FontWeight.ExtraBold,
                            color = SchoolNavyDark,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClassAnalyticsBanner(
    examName: String,
    totalStudents: Int,
    classGrades: List<GradeRecord>
) {
    val studentTotals = classGrades.groupBy { it.studentId }.mapValues { (_, grades) ->
        grades.sumOf { it.marksObtained }
    }
    val highestScore = studentTotals.values.maxOrNull() ?: 0.0
    val averageScore = if (studentTotals.isNotEmpty()) studentTotals.values.average() else 0.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SchoolNavyDark)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Class Performance Summary • $examName",
                style = MaterialTheme.typography.titleSmall,
                color = SchoolGold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Class Average", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                    Text("${averageScore.toInt()} pts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Column {
                    Text("Highest Score", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                    Text("${highestScore.toInt()} pts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SchoolGold)
                }
                Column {
                    Text("Graded Students", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                    Text("${studentTotals.size} of $totalStudents", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
