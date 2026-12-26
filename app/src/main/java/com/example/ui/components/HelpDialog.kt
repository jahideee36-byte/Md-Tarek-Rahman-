package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.preferences.HelpSettings
import com.example.ui.AppTab
import com.example.ui.theme.SchoolBorder
import com.example.ui.theme.SchoolCardBg
import com.example.ui.theme.SchoolGold
import com.example.ui.theme.SchoolNavyDark
import com.example.ui.theme.SchoolNavyLight
import com.example.ui.theme.SchoolNavyPrimary
import com.example.ui.theme.StatusPresentGreen

private data class HelpTopic(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val actionLabel: String,
    val onAction: () -> Unit
)

@Composable
fun HelpCenterDialog(
    helpSettings: HelpSettings = HelpSettings(),
    onDismiss: () -> Unit,
    onNavigateToTab: (AppTab) -> Unit,
    onOpenEvaluation: () -> Unit = {},
    onOpenAdmission: () -> Unit = {},
    onOpenLogin: () -> Unit = {},
    onStatusMessage: (String) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Topics, 1 = ChatGPT / AI

    val topics = remember(helpSettings.showBilingualHints) {
        listOf(
            HelpTopic(
                id = "eservice_admission",
                title = if (helpSettings.showBilingualHints) {
                    "ই-সেবা: অনলাইন ভর্তি ফরম (Online Admission)"
                } else {
                    "E-Service: Online Admission Form"
                },
                description = "Submit new student applications for Class 6 to Class 10 directly online, assign Student ID & Roll Number, and save straight into the school roster.",
                icon = Icons.Default.HowToReg,
                actionLabel = "Open Admission Form",
                onAction = {
                    onDismiss()
                    onOpenAdmission()
                }
            ),
            HelpTopic(
                id = "login_account",
                title = if (helpSettings.showBilingualHints) {
                    "Portal Login & Account (লগইন)"
                } else {
                    "School Portal Login & Profile"
                },
                description = "Sign in as Headmaster, Teacher, Student, or Guardian to personalize your session, or create a new school portal account.",
                icon = Icons.AutoMirrored.Filled.Login,
                actionLabel = "Open Login",
                onAction = {
                    onDismiss()
                    onOpenLogin()
                }
            ),
            HelpTopic(
                id = "links_hotlines",
                title = if (helpSettings.showBilingualHints) {
                    "গুরুত্বপূর্ণ লিঙ্ক ও জরুরী হটলাইন (18 Links)"
                } else {
                    "Official Education Links & Emergency Hotlines"
                },
                description = "Access DPE, EMIS Student Profile, NCTB, SHED, BANBEIS, Teachers Portal, Muktopaath, Dainik Shiksha, plus 999 / 333 / 1098 / School Hotline 01731038694 on the Dashboard Portal.",
                icon = Icons.Default.Link,
                actionLabel = "Go to Portal",
                onAction = {
                    onDismiss()
                    onNavigateToTab(AppTab.DASHBOARD)
                }
            ),
            HelpTopic(
                id = "routine",
                title = "Class Routine 2027 (Class 6 – 10)",
                description = "View daily class schedules from Class 6 to Class 10 (Assembly 09:45 AM to 7th Period 04:00 PM), filter by teacher, or zoom into the official routine sheet.",
                icon = Icons.Default.Schedule,
                actionLabel = "Open Class Routine",
                onAction = {
                    onDismiss()
                    onNavigateToTab(AppTab.ROUTINE)
                }
            ),
            HelpTopic(
                id = "attendance",
                title = "Daily Attendance & Roll Call",
                description = "Mark students as Present (P), Absent (A), Late (L), or Excused (E). Use 'Mark All Present' for fast roll calls. Students under 75% appear on the alert list.",
                icon = Icons.Default.AssignmentTurnedIn,
                actionLabel = "Open Attendance",
                onAction = {
                    onDismiss()
                    onNavigateToTab(AppTab.ATTENDANCE)
                }
            ),
            HelpTopic(
                id = "grades",
                title = if (helpSettings.showBilingualHints) {
                    "অর্ধ-বার্ষিক/বার্ষিক মূল্যায়ন, Grades & Report Cards"
                } else {
                    "Half-Yearly / Annual Evaluation, Grades & Report Cards"
                },
                description = "Record Half-Yearly (অর্ধ-বার্ষিক) and Annual (বার্ষিক) marks (30% CA + 70% Exam), view combined GPA merit & promotion status, and open Report Cards.",
                icon = Icons.Default.Grade,
                actionLabel = "Open অর্ধ-বার্ষিক/বার্ষিক",
                onAction = {
                    onDismiss()
                    onOpenEvaluation()
                }
            ),
            HelpTopic(
                id = "students",
                title = "Student Directory & Enrollment",
                description = "Search by student name, Roll No, or ID. Tap '+' to enroll a new student or tap a student card to edit records or call their guardian.",
                icon = Icons.Default.Group,
                actionLabel = "Open Students",
                onAction = {
                    onDismiss()
                    onNavigateToTab(AppTab.STUDENTS)
                }
            ),
            HelpTopic(
                id = "display",
                title = "Help Setting, PC & Mobile Display Settings",
                description = "Customize Tarek Help Setting preferences, Portal Login, and PC (HD, Full HD 1080, 2K HD) / Mobile (HD 720, 480 HD, 240 HD) resolutions and 16:9 / Full / 4:8 sizes.",
                icon = Icons.Default.Computer,
                actionLabel = "Open Help Settings",
                onAction = {
                    onDismiss()
                    onNavigateToTab(AppTab.SETTINGS)
                }
            )
        )
    }

    val filteredTopics = remember(searchQuery, topics) {
        if (searchQuery.isBlank()) topics
        else topics.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 20.dp)
                .testTag("help_center_dialog"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SupportAgent,
                            contentDescription = "Help Center",
                            tint = SchoolNavyPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.help_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SchoolNavyDark
                            )
                            Text(
                                text = "Assim M/L High School • আছিম বহুমূখী উচ্চ বিদ্যালয়",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                onDismiss()
                                onNavigateToTab(AppTab.SETTINGS)
                            },
                            modifier = Modifier.testTag("help_dialog_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Help Settings",
                                tint = SchoolNavyPrimary
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_help_dialog_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Help",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (helpSettings.showTarekAssistantCard) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // Tarek Greeting Hero Card with User Photo
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tarek_help_hero_card"),
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(SchoolNavyDark, SchoolNavyPrimary)
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    Image(
                                        painter = painterResource(id = R.drawable.tarek_help_avatar),
                                        contentDescription = "Tarek Help Desk Avatar",
                                        contentScale = ContentScale.Crop,
                                        alignment = BiasAlignment(0.6f, -0.15f),
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .border(2.5.dp, SchoolGold, CircleShape)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(StatusPresentGreen)
                                            .border(2.dp, SchoolNavyDark, CircleShape)
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        color = SchoolGold,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "HELP DESK • ${stringResource(R.string.help_tarek_name).uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SchoolNavyDark,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = stringResource(R.string.help_tarek_greeting),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Text(
                                        text = "Select a topic below or search for quick guidance.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Mode Switcher: Help Topics vs ChatGPT / AI
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        label = {
                            Text(
                                text = stringResource(R.string.help_tab_topics),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.SupportAgent,
                                contentDescription = "Help Topics",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SchoolNavyPrimary,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = SchoolGold
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("help_tab_topics_chip")
                    )

                    FilterChip(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        label = {
                            Text(
                                text = stringResource(R.string.help_tab_chatgpt),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "ChatGPT AI",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SchoolNavyPrimary,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = SchoolGold
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("help_tab_chatgpt_chip")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (activeTab == 1) {
                    HelpAiChatSection(
                        onStatusMessage = onStatusMessage
                    )
                } else {
                    // Filter Topics Search Field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search help topics...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search Help",
                                tint = SchoolNavyPrimary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("help_search_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Help Topics List
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        if (filteredTopics.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No matching help topics found.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(filteredTopics, key = { it.id }) { topic ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { topic.onAction() }
                                    .testTag("help_topic_${topic.id}"),
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, SchoolBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(SchoolNavyLight),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = topic.icon,
                                                contentDescription = topic.title,
                                                tint = SchoolNavyPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = topic.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = SchoolNavyDark,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = topic.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 17.sp
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.End,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = topic.actionLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = SchoolNavyPrimary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = topic.actionLabel,
                                            tint = SchoolNavyPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onNavigateToTab(AppTab.SETTINGS)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("help_open_settings_btn")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Help Settings", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Help Setting")
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = SchoolNavyPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("help_done_btn")
                    ) {
                        Text("Close Help")
                    }
                }
            }
        }
    }
}
