package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.entity.ClassRoom
import com.example.data.entity.Student
import com.example.ui.theme.SchoolCardBg
import com.example.ui.theme.SchoolNavyPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditStudentDialog(
    studentToEdit: Student?,
    classes: List<ClassRoom>,
    onDismiss: () -> Unit,
    onSave: (Student) -> Unit
) {
    var name by remember { mutableStateOf(studentToEdit?.name ?: "") }
    var studentId by remember { mutableStateOf(studentToEdit?.studentId ?: "AML-26-${(100..999).random()}") }
    var rollNumberStr by remember { mutableStateOf(studentToEdit?.rollNumber?.toString() ?: "1") }
    var selectedClassId by remember { mutableStateOf(studentToEdit?.classId ?: (classes.firstOrNull()?.id ?: 1L)) }
    var gender by remember { mutableStateOf(studentToEdit?.gender ?: "Male") }
    var guardianName by remember { mutableStateOf(studentToEdit?.guardianName ?: "") }
    var guardianPhone by remember { mutableStateOf(studentToEdit?.guardianPhone ?: "") }
    var address by remember { mutableStateOf(studentToEdit?.address ?: "Fulbaria, Mymensingh") }
    var bloodGroup by remember { mutableStateOf(studentToEdit?.bloodGroup ?: "B+") }

    var classDropdownExpanded by remember { mutableStateOf(false) }
    var genderDropdownExpanded by remember { mutableStateOf(false) }

    val isEditing = studentToEdit != null

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("add_student_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (isEditing) "Edit Student Details" else "Enroll New Student",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = SchoolNavyPrimary
                )
                Text(
                    text = "Assim M/L High School Register",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Student Full Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_name_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = studentId,
                        onValueChange = { studentId = it },
                        label = { Text("Student ID") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("student_id_input")
                    )

                    OutlinedTextField(
                        value = rollNumberStr,
                        onValueChange = { rollNumberStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Roll No *") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("student_roll_input")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Class Selection Dropdown
                ExposedDropdownMenuBox(
                    expanded = classDropdownExpanded,
                    onExpandedChange = { classDropdownExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val currentClass = classes.find { it.id == selectedClassId }
                    OutlinedTextField(
                        value = currentClass?.name ?: "Select Class",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Class & Section *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = classDropdownExpanded,
                        onDismissRequest = { classDropdownExpanded = false }
                    ) {
                        classes.forEach { classItem ->
                            DropdownMenuItem(
                                text = { Text(classItem.name) },
                                onClick = {
                                    selectedClassId = classItem.id
                                    classDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Gender Selection
                ExposedDropdownMenuBox(
                    expanded = genderDropdownExpanded,
                    onExpandedChange = { genderDropdownExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Gender") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = genderDropdownExpanded,
                        onDismissRequest = { genderDropdownExpanded = false }
                    ) {
                        listOf("Male", "Female").forEach { g ->
                            DropdownMenuItem(
                                text = { Text(g) },
                                onClick = {
                                    gender = g
                                    genderDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = guardianName,
                    onValueChange = { guardianName = it },
                    label = { Text("Guardian Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = guardianPhone,
                    onValueChange = { guardianPhone = it },
                    label = { Text("Guardian Contact Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address / Village") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                val student = Student(
                                    id = studentToEdit?.id ?: 0L,
                                    studentId = studentId.ifBlank { "AML-${System.currentTimeMillis() % 10000}" },
                                    rollNumber = rollNumberStr.toIntOrNull() ?: 1,
                                    classId = selectedClassId,
                                    name = name.trim(),
                                    gender = gender,
                                    guardianName = guardianName.trim(),
                                    guardianPhone = guardianPhone.trim(),
                                    address = address.trim(),
                                    bloodGroup = bloodGroup,
                                    isActive = true
                                )
                                onSave(student)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SchoolNavyPrimary),
                        enabled = name.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_student_btn")
                    ) {
                        Text(if (isEditing) "Save Changes" else "Enroll")
                    }
                }
            }
        }
    }
}
