package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.entity.ClassRoom
import com.example.data.entity.Student
import com.example.data.preferences.PortalRole
import com.example.data.preferences.PortalUserSession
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
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentGreen

data class OnlineAdmissionSubmission(
    val studentName: String,
    val classId: Long,
    val gender: String,
    val guardianName: String,
    val guardianPhone: String,
    val address: String,
    val bloodGroup: String
)

@Composable
fun OnlineAdmissionDialog(
    classes: List<ClassRoom>,
    submittedStudent: Student?,
    onDismiss: () -> Unit,
    onSubmitAdmission: (OnlineAdmissionSubmission) -> Unit,
    onViewRoster: () -> Unit
) {
    var studentName by remember { mutableStateOf("") }
    var selectedClassId by remember(classes) {
        mutableLongStateOf(classes.firstOrNull()?.id ?: 1L)
    }
    var gender by remember { mutableStateOf("Male") }
    var guardianName by remember { mutableStateOf("") }
    var guardianPhone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("Assim, Fulbaria, Mymensingh") }
    var bloodGroup by remember { mutableStateOf("O+") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp)
                .testTag("online_admission_dialog"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SchoolNavyLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.HowToReg,
                                contentDescription = "Online Admission",
                                tint = SchoolNavyPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "অনলাইন ভর্তি ফরম (E-Service)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SchoolNavyDark
                            )
                            Text(
                                text = "Assim M/L High School • 2027 Session",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_admission_dialog_btn")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (submittedStudent != null) {
                    val className = classes.find { it.id == submittedStudent.classId }?.name ?: "Assigned Class"
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admission_receipt_card"),
                        shape = RoundedCornerShape(14.dp),
                        color = StatusPresentBg,
                        border = BorderStroke(1.5.dp, StatusPresentGreen)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Success",
                                tint = StatusPresentGreen,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "ভর্তি আবেদন সফল হয়েছে!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = SchoolNavyDark
                            )
                            Text(
                                text = "Online Admission Submitted & Enrolled",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusPresentGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("Applicant: ${submittedStudent.name}", fontWeight = FontWeight.Bold, color = SchoolNavyDark)
                                    Text("Student ID: ${submittedStudent.studentId}", color = SchoolNavyPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("Class: $className • Assigned Roll: ${submittedStudent.rollNumber}", fontSize = 12.sp)
                                    Text("Guardian: ${submittedStudent.guardianName} (${submittedStudent.guardianPhone})", fontSize = 12.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Close")
                                }
                                Button(
                                    onClick = {
                                        onDismiss()
                                        onViewRoster()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SchoolNavyPrimary),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admission_view_roster_btn")
                                ) {
                                    Text("View Roster")
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        color = SchoolGoldContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ই-সেবা: Fill out the form below to enroll a new student directly into Assim M/L High School's Class 6–10 roster.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SchoolNavyDark,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = studentName,
                        onValueChange = {
                            studentName = it
                            errorMessage = null
                        },
                        label = { Text("Student Full Name (শিক্ষার্থীর নাম) *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admission_name_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Select Admission Class (শ্রেণি নির্বাচন)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = SchoolNavyDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(classes) { cls ->
                            FilterChip(
                                selected = selectedClassId == cls.id,
                                onClick = { selectedClassId = cls.id },
                                label = { Text(cls.name, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SchoolNavyPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("admission_class_${cls.id}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Male", "Female").forEach { option ->
                            FilterChip(
                                selected = gender == option,
                                onClick = { gender = option },
                                label = { Text(if (option == "Male") "Male (ছাত্র)" else "Female (ছাত্রী)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SchoolGold,
                                    selectedLabelColor = SchoolNavyDark
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = guardianName,
                        onValueChange = {
                            guardianName = it
                            errorMessage = null
                        },
                        label = { Text("Guardian Name (অভিভাবকের নাম) *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admission_guardian_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = guardianPhone,
                        onValueChange = {
                            guardianPhone = it
                            errorMessage = null
                        },
                        label = { Text("Mobile Number (মোবাইল নম্বর) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admission_phone_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Address (ঠিকানা)") },
                            singleLine = true,
                            modifier = Modifier.weight(1.7f)
                        )
                        OutlinedTextField(
                            value = bloodGroup,
                            onValueChange = { bloodGroup = it },
                            label = { Text("Blood") },
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    errorMessage?.let { err ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = StatusAbsentBg,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                color = StatusAbsentRed,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            when {
                                studentName.isBlank() -> errorMessage = "Student name is required."
                                guardianName.isBlank() -> errorMessage = "Guardian name is required."
                                guardianPhone.isBlank() -> errorMessage = "Guardian phone number is required."
                                else -> onSubmitAdmission(
                                    OnlineAdmissionSubmission(
                                        studentName = studentName.trim(),
                                        classId = selectedClassId,
                                        gender = gender,
                                        guardianName = guardianName.trim(),
                                        guardianPhone = guardianPhone.trim(),
                                        address = address.trim().ifBlank { "Assim, Fulbaria, Mymensingh" },
                                        bloodGroup = bloodGroup.trim().ifBlank { "O+" }
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SchoolNavyPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_online_admission_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.HowToReg,
                            contentDescription = "Submit Application",
                            tint = SchoolGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Submit Admission Form (আবেদন জমা দিন)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PortalLoginDialog(
    session: PortalUserSession,
    authError: String?,
    onDismiss: () -> Unit,
    onSignIn: (emailOrId: String, password: String, role: PortalRole) -> Unit,
    onRegister: (fullName: String, emailOrId: String, password: String, role: PortalRole, phone: String) -> Unit,
    onSignOut: () -> Unit,
    onOpenAdmission: () -> Unit,
    onOpenHelpSettings: () -> Unit,
    onClearError: () -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf(PortalRole.TEACHER) }
    var fullName by remember { mutableStateOf("") }
    var emailOrId by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp)
                .testTag("portal_login_dialog"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "School Portal",
                            tint = SchoolNavyPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (session.isLoggedIn) "Portal Account (প্রোফাইল)" else "School Portal Login (লগইন)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SchoolNavyDark
                            )
                            Text(
                                text = "আছিম বহুমূখী উচ্চ বিদ্যালয় • EIIN: 111393",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_login_dialog_btn")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (session.isLoggedIn) {
                    // Signed-In Profile View
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(listOf(SchoolNavyDark, SchoolNavyPrimary))
                            )
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(SchoolGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "Signed In User",
                                    tint = SchoolNavyDark,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = StatusPresentGreen,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "ACTIVE • ${session.role.titleEn} (${session.role.titleBn})",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = session.fullName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = session.emailOrId,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SchoolGold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenAdmission()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.HowToReg, contentDescription = "Admission", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("অনলাইন ভর্তি", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenHelpSettings()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Help Settings", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusAbsentRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("portal_logout_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out (লগআউট করুন)", fontWeight = FontWeight.Bold)
                    }
                } else {
                    // Sign In / Register Mode Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    isRegisterMode = false
                                    onClearError()
                                }
                                .testTag("login_mode_signin_tab"),
                            color = if (!isRegisterMode) SchoolNavyPrimary else Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Sign In (লগইন)",
                                color = if (!isRegisterMode) Color.White else SchoolNavyDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    isRegisterMode = true
                                    onClearError()
                                }
                                .testTag("login_mode_register_tab"),
                            color = if (isRegisterMode) SchoolNavyPrimary else Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Create Account (নিবন্ধন)",
                                color = if (isRegisterMode) Color.White else SchoolNavyDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Select Role (পদবি নির্বাচন করুন)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = SchoolNavyDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PortalRole.entries) { role ->
                            FilterChip(
                                selected = selectedRole == role,
                                onClick = { selectedRole = role },
                                label = { Text("${role.titleEn} (${role.titleBn})", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SchoolGold,
                                    selectedLabelColor = SchoolNavyDark
                                ),
                                modifier = Modifier.testTag("login_role_${role.name}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (isRegisterMode) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                onClearError()
                            },
                            label = { Text("Full Name (পূর্ণ নাম) *") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_fullname_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    OutlinedTextField(
                        value = emailOrId,
                        onValueChange = {
                            emailOrId = it
                            onClearError()
                        },
                        label = { Text("Email, Phone or Student ID *") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email or ID") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_email_input")
                    )

                    if (isRegisterMode) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Mobile Number (মোবাইল)") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            onClearError()
                        },
                        label = { Text("Password / PIN (min 4 chars) *") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password") },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input")
                    )

                    if (!isRegisterMode) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Quick School Staff Fill:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = false,
                                onClick = {
                                    selectedRole = PortalRole.HEADMASTER
                                    emailOrId = "admin@assimschool.edu.bd"
                                    password = "2027"
                                    onClearError()
                                },
                                label = { Text("Headmaster", fontSize = 11.sp) },
                                leadingIcon = {
                                    Icon(Icons.Default.AssignmentInd, contentDescription = "Headmaster", modifier = Modifier.size(14.dp))
                                },
                                modifier = Modifier.testTag("quick_fill_headmaster_chip")
                            )
                            FilterChip(
                                selected = false,
                                onClick = {
                                    selectedRole = PortalRole.TEACHER
                                    emailOrId = "teacher@assimschool.edu.bd"
                                    password = "2027"
                                    onClearError()
                                },
                                label = { Text("Teacher", fontSize = 11.sp) },
                                leadingIcon = {
                                    Icon(Icons.Default.Person, contentDescription = "Teacher", modifier = Modifier.size(14.dp))
                                },
                                modifier = Modifier.testTag("quick_fill_teacher_chip")
                            )
                        }
                    }

                    authError?.let { err ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = StatusAbsentBg,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                color = StatusAbsentRed,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (isRegisterMode) {
                                onRegister(fullName, emailOrId, password, selectedRole, phone)
                            } else {
                                onSignIn(emailOrId, password, selectedRole)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SchoolNavyPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("portal_login_submit_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Login,
                            contentDescription = "Login",
                            tint = SchoolGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isRegisterMode) "Register & Sign In" else "Sign In to Portal (লগইন)",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = SchoolBorder)

                    Text(
                        text = "Tip: Staff accounts use PIN 2027, or sign in with your own email/ID & PIN.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
