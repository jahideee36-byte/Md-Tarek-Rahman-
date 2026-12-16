package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.EmergencyHotlineItem
import com.example.data.ImportantPortalLink
import com.example.data.LinkCategory
import com.example.data.SchoolWebResourcesRepository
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

private enum class PortalSection(val label: String) {
    E_SERVICES("ই-সেবা • ভর্তি"),
    IMPORTANT_LINKS("গুরুত্বপূর্ণ লিঙ্ক"),
    HOTLINES("জরুরী হটলাইন"),
    NOTICES("Notices"),
    RESOURCES("Labs & Library")
}

private data class PortalGalleryPhoto(
    val resId: Int,
    val title: String,
    val subtitle: String
)

@Composable
fun SchoolPortalSection(
    portalSession: PortalUserSession = PortalUserSession(),
    showHotlineQuickAccess: Boolean = true,
    onOpenRoutine: () -> Unit = {},
    onOpenEvaluation: () -> Unit = {},
    onOpenOnlineAdmission: () -> Unit = {},
    onOpenLogin: () -> Unit = {},
    onOpenHelp: () -> Unit = {},
    onStatusMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeSection by remember { mutableStateOf(PortalSection.E_SERVICES) }
    var selectedLinkCategory by remember { mutableStateOf<LinkCategory?>(null) }
    var linkSearchQuery by remember { mutableStateOf("") }
    var enlargedPhoto by remember { mutableStateOf<PortalGalleryPhoto?>(null) }

    val openUrl: (String, String) -> Unit = { url, label ->
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }.onFailure {
            onStatusMessage("Unable to open $label ($url)")
        }
    }

    val dialNumber: (String, String) -> Unit = { number, label ->
        runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
            context.startActivity(intent)
        }.onFailure {
            onStatusMessage("Dialer unavailable for $label ($number)")
        }
    }

    val photos = remember {
        listOf(
            PortalGalleryPhoto(R.drawable.campus_building_real, "Academic Building", "আছিম বহুমূখী উচ্চ বিদ্যালয় ক্যাম্পাস"),
            PortalGalleryPhoto(R.drawable.campus_assembly_real, "Morning Assembly", "Students in school uniform"),
            PortalGalleryPhoto(R.drawable.campus_students_real, "Student Gathering", "Assim M/L High School ground"),
            PortalGalleryPhoto(R.drawable.campus_art_real, "Campus Art & Graffiti", "২৪ এর গ্রাফিতি ও চিত্রাঙ্কন")
        )
    }

    val filteredLinks = remember(selectedLinkCategory, linkSearchQuery) {
        SchoolWebResourcesRepository.importantLinks.filter { item ->
            val matchesCat = selectedLinkCategory == null || item.category == selectedLinkCategory
            val matchesSearch = linkSearchQuery.isBlank() ||
                item.titleBangla.contains(linkSearchQuery, ignoreCase = true) ||
                item.titleEnglish.contains(linkSearchQuery, ignoreCase = true)
            matchesCat && matchesSearch
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Official Assim M/L High School Web Portal Card (E-Services, Admission, Links, Hotlines, Login)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("school_portal_card"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = "School Portal",
                            tint = SchoolNavyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "আছিম বহুমূখী উচ্চ বিদ্যালয় পোর্টাল",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = SchoolNavyDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "ই-সেবা • গুরুত্বপূর্ণ লিঙ্ক • জরুরী হটলাইন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                        }
                    }

                    // Compact Login / Profile Pill
                    Surface(
                        color = if (portalSession.isLoggedIn) StatusPresentBg else SchoolGold,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenLogin() }
                            .testTag("portal_header_login_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (portalSession.isLoggedIn) Icons.Default.AccountCircle else Icons.AutoMirrored.Filled.Login,
                                contentDescription = "Portal Login",
                                tint = if (portalSession.isLoggedIn) StatusPresentGreen else SchoolNavyDark,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (portalSession.isLoggedIn) portalSession.role.titleEn else "Login",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (portalSession.isLoggedIn) StatusPresentGreen else SchoolNavyDark,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PortalSection.entries) { section ->
                        FilterChip(
                            selected = activeSection == section,
                            onClick = { activeSection = section },
                            label = { Text(section.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SchoolNavyPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("portal_chip_${section.name}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                when (activeSection) {
                    PortalSection.E_SERVICES -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // E-Service: Online Admission Card
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SchoolNavyLight,
                                border = BorderStroke(1.dp, SchoolNavyPrimary.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = SchoolGold,
                                            shape = RoundedCornerShape(5.dp)
                                        ) {
                                            Text(
                                                text = "ই-সেবা",
                                                color = SchoolNavyDark,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.sp,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "অনলাইন ভর্তি ফরম (Online Admission Form)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = SchoolNavyDark
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = "Apply online for Class 6 to Class 10 admission and generate an official student ID & Roll Number immediately.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = onOpenOnlineAdmission,
                                            colors = ButtonDefaults.buttonColors(containerColor = SchoolNavyPrimary),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("portal_online_admission_btn"),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.HowToReg,
                                                contentDescription = "Online Admission Form",
                                                tint = SchoolGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text("অনলাইন ভর্তি ফরম", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }

                                        OutlinedButton(
                                            onClick = onOpenRoutine,
                                            border = BorderStroke(1.dp, SchoolNavyPrimary),
                                            modifier = Modifier
                                                .weight(0.85f)
                                                .testTag("portal_eservice_routine_btn"),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Schedule,
                                                contentDescription = "Routine",
                                                tint = SchoolNavyPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("রুটিন ৬–১০", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                    }
                                }
                            }

                            // E-Service: Login & Account Card
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (portalSession.isLoggedIn) StatusPresentBg else Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, if (portalSession.isLoggedIn) StatusPresentGreen.copy(alpha = 0.45f) else SchoolBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenLogin() }
                                    .testTag("portal_login_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (portalSession.isLoggedIn) {
                                                "Logged In: ${portalSession.fullName}"
                                            } else {
                                                "School Portal Login (লগইন করুন)"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = SchoolNavyDark
                                        )
                                        Text(
                                            text = if (portalSession.isLoggedIn) {
                                                "${portalSession.role.titleEn} (${portalSession.role.titleBn}) • ${portalSession.emailOrId}"
                                            } else {
                                                "Sign in as Headmaster, Teacher, Student, or Guardian"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Surface(
                                        color = SchoolNavyPrimary,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = if (portalSession.isLoggedIn) "Profile" else "Login",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            // Quick E-Service Shortcuts (অর্ধ-বার্ষিক/বার্ষিক মূল্যায়ন, বাংলাদেশ জাতীয় তথ্য বাতায়ন, উপবৃত্তি, Help)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onOpenEvaluation,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("eservice_evaluation_btn"),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.FactCheck, contentDescription = "Evaluation", modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("অর্ধ-বার্ষিক/বার্ষিক", fontSize = 11.sp, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { openUrl("https://bangladesh.gov.bd/", "বাংলাদেশ জাতীয় তথ্য বাতায়ন") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("eservice_bd_gov_btn"),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.Public, contentDescription = "Bangladesh National Portal", modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("bangladesh.gov.bd", fontSize = 11.sp, maxLines = 1)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { openUrl("https://bcc.gov.bd/", "বাংলাদেশ কম্পিউটার কাউন্সিল (বিসিসি)") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("eservice_bcc_btn"),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.Computer, contentDescription = "Bangladesh Computer Council", modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("বিসিসি (BCC)", fontSize = 11.sp, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { openUrl("https://hsp.pmeat.gov.bd/HSP-MIS/login", "উপবৃত্তি ডাটা এন্ট্রি") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("eservice_stipend_btn"),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    Text("উপবৃত্তি ডাটা এন্ট্রি", fontSize = 11.sp, maxLines = 1)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        openUrl(
                                            SchoolWebResourcesRepository.OFFICIAL_SCHOOL_SECTION_URL,
                                            "আছিম বহুমূখী উচ্চ বিদ্যালয় ওয়েব পোর্টাল"
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("eservice_school_web_btn"),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.Public, contentDescription = "Official School Website", modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("assimhs.edu.bd", fontSize = 11.sp, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onOpenHelp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("eservice_help_btn"),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.SupportAgent, contentDescription = "Help", modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tarek Help", fontSize = 11.sp, maxLines = 1)
                                }
                            }
                        }
                    }

                    PortalSection.IMPORTANT_LINKS -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ImportantLinkRow(
                                link = SchoolWebResourcesRepository.officialSchoolWebLink,
                                onClick = {
                                    openUrl(
                                        SchoolWebResourcesRepository.officialSchoolWebLink.url,
                                        SchoolWebResourcesRepository.officialSchoolWebLink.titleBangla
                                    )
                                }
                            )
                            OutlinedTextField(
                                value = linkSearchQuery,
                                onValueChange = { linkSearchQuery = it },
                                placeholder = { Text("Search গুরুত্বপূর্ণ লিঙ্ক (e.g. বোর্ড, ব্যানবেইস, মুক্তপাঠ)...", fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search links", tint = SchoolNavyPrimary) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("important_links_search_input")
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedLinkCategory == null,
                                        onClick = { selectedLinkCategory = null },
                                        label = { Text("All (${SchoolWebResourcesRepository.importantLinks.size})", fontSize = 11.sp) }
                                    )
                                }
                                items(LinkCategory.entries) { cat ->
                                    FilterChip(
                                        selected = selectedLinkCategory == cat,
                                        onClick = { selectedLinkCategory = cat },
                                        label = { Text(cat.title, fontSize = 11.sp) }
                                    )
                                }
                            }

                            filteredLinks.forEach { link ->
                                ImportantLinkRow(
                                    link = link,
                                    onClick = { openUrl(link.url, link.titleBangla) }
                                )
                            }
                        }
                    }

                    PortalSection.HOTLINES -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = StatusAbsentBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, StatusAbsentRed.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = "Emergency", tint = StatusAbsentRed, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "জরুরী হটলাইন — Tap any hotline number to dial immediately.",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SchoolNavyDark,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            SchoolWebResourcesRepository.emergencyHotlines.forEach { item ->
                                EmergencyHotlineRow(
                                    item = item,
                                    onDial = { dialNumber(item.number, item.titleBangla) }
                                )
                            }
                        }
                    }

                    PortalSection.NOTICES -> {
                        PortalNoticeRow(
                            badge = "2027",
                            title = "Happy New Year 2027 • Academic Session",
                            detail = "Welcome to Assim M/L High School (আছিম বহুমূখী উচ্চ বিদ্যালয়ে আপনাকে স্বাগতম). Classes & regular attendance tracking active."
                        )
                        PortalNoticeRow(
                            badge = "ROUTINE",
                            title = "Class Routine 2027 (ক্লাস রুটিন ৬ষ্ঠ – ১০ম)",
                            detail = "Full period schedule (09:45 AM – 04:00 PM) for Class 6, 7, 8, 9 & 10 with teacher assignments and official routine sheet."
                        )
                        Button(
                            onClick = onOpenRoutine,
                            colors = ButtonDefaults.buttonColors(containerColor = SchoolNavyPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .testTag("portal_open_routine_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "Open Class Routine",
                                tint = SchoolGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Open Class Routine (Class 6 – 10)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        PortalNoticeRow(
                            badge = "EXAM",
                            title = "Academic & Board Exam Routine / সিলেবাস",
                            detail = "Midterm & Final Examination marks and GPA report cards are published in Grades & GPA."
                        )
                    }

                    PortalSection.RESOURCES -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResourceLabItem(Icons.Default.Computer, "ICT Lab (আইসিটি ল্যাব)", "Modern computers & digital classroom tools")
                            OutlinedButton(
                                onClick = { openUrl("https://bcc.gov.bd/", "বাংলাদেশ কম্পিউটার কাউন্সিল (বিসিসি)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("resources_bcc_btn"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.Computer, contentDescription = "BCC Portal", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("বাংলাদেশ কম্পিউটার কাউন্সিল (বিসিসি)", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            ResourceLabItem(Icons.Default.Science, "Physics & Chemistry Lab", "পদার্থবিদ্যা ও রসায়ন বিজ্ঞান পরীক্ষাগার")
                            ResourceLabItem(Icons.Default.Biotech, "Biology Lab (জীববিজ্ঞান ল্যাব)", "Practical science apparatus & specimens")
                            ResourceLabItem(Icons.Default.LocalLibrary, "School Library (লাইব্রেরী)", "Academic textbooks, NCTB guides & literature")
                        }
                    }
                }
            }
        }

        // 2. Quick Emergency Hotline Strip (if enabled in Help Settings)
        if (showHotlineQuickAccess) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_hotline_strip_card"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                border = BorderStroke(1.dp, SchoolGold.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "জরুরী হটলাইন (Emergency Hotlines)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SchoolNavyDark
                        )
                        Text(
                            text = "Tap to Call",
                            style = MaterialTheme.typography.labelSmall,
                            color = SchoolGoldDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SchoolWebResourcesRepository.emergencyHotlines) { hotline ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (hotline.isSchoolDirect) SchoolNavyPrimary else Color.White,
                                border = BorderStroke(1.dp, if (hotline.isSchoolDirect) SchoolNavyPrimary else StatusAbsentRed.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { dialNumber(hotline.number, hotline.titleBangla) }
                                    .testTag("quick_hotline_${hotline.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = hotline.titleBangla,
                                        tint = if (hotline.isSchoolDirect) SchoolGold else StatusAbsentRed,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = hotline.number,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = if (hotline.isSchoolDirect) Color.White else SchoolNavyDark
                                        )
                                        Text(
                                            text = hotline.titleBangla,
                                            fontSize = 10.sp,
                                            color = if (hotline.isSchoolDirect) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Campus Photo Gallery Strip (4 real school photos)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = "Photo Gallery",
                        tint = SchoolNavyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Campus Photo Gallery (ফটো গ্যালারী)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SchoolNavyDark
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(photos) { photo ->
                        Column(
                            modifier = Modifier
                                .width(155.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { enlargedPhoto = photo }
                        ) {
                            Image(
                                painter = painterResource(id = photo.resId),
                                contentDescription = photo.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = photo.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = SchoolNavyDark,
                                maxLines = 1
                            )
                            Text(
                                text = photo.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 4. Headmaster & Official Contact Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("headmaster_contact_card"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SchoolNavyDark),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SchoolGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Headmaster",
                            tint = SchoolNavyDark,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "HEADMASTER (প্রধান শিক্ষক)",
                            style = MaterialTheme.typography.labelSmall,
                            color = SchoolGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        )
                        Text(
                            text = "Md. Abdur Rezzak (মোঃ আব্দুর রেজ্জাক)",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Assim M/L High School • EIIN: 111393",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = Color.White.copy(alpha = 0.15f)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Address",
                        tint = SchoolGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Assim, Fulbaria, Mymensingh • MPO Code: 4007091301",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { dialNumber("01731038694", "School Office Hotline") },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SchoolGold),
                        border = BorderStroke(1.dp, SchoolGold.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("call_school_hotline_btn"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Hotline", modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("01731038694", fontSize = 11.sp, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:s111393ahs@gmail.com"))
                                context.startActivity(intent)
                            }.onFailure {
                                onStatusMessage("Email app unavailable for s111393ahs@gmail.com")
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("email_school_btn"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Email, contentDescription = "Email", modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Email School", fontSize = 11.sp, maxLines = 1)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        openUrl(
                            SchoolWebResourcesRepository.OFFICIAL_SCHOOL_SECTION_URL,
                            "আছিম বহুমূখী উচ্চ বিদ্যালয় ওয়েবসাইট"
                        )
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SchoolGold),
                    border = BorderStroke(1.dp, SchoolGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("official_website_contact_btn"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Public, contentDescription = "School Website", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Official Website • assimhs.edu.bd (page_id=149)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }

    enlargedPhoto?.let { photo ->
        Dialog(
            onDismissRequest = { enlargedPhoto = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(0.92f),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SchoolNavyDark)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(photo.title, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(photo.subtitle, color = SchoolGold, fontSize = 11.sp)
                        }
                        IconButton(onClick = { enlargedPhoto = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Image(
                        painter = painterResource(id = photo.resId),
                        contentDescription = photo.title,
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun ImportantLinkRow(
    link: ImportantPortalLink,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .testTag("important_link_${link.id}"),
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, SchoolBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(SchoolNavyLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Link,
                    contentDescription = link.titleBangla,
                    tint = SchoolNavyPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = link.titleBangla,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = SchoolNavyDark
                )
                Text(
                    text = link.titleEnglish,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open ${link.titleBangla}",
                tint = SchoolNavyPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun EmergencyHotlineRow(
    item: EmergencyHotlineItem,
    onDial: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onDial() }
            .testTag("hotline_row_${item.id}"),
        shape = RoundedCornerShape(10.dp),
        color = if (item.isSchoolDirect) SchoolNavyLight else Color(0xFFFEF2F2),
        border = BorderStroke(1.dp, if (item.isSchoolDirect) SchoolNavyPrimary.copy(alpha = 0.35f) else StatusAbsentRed.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.titleBangla,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = SchoolNavyDark
                )
                Text(
                    text = "${item.titleEnglish} • ${item.description}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = if (item.isSchoolDirect) SchoolNavyPrimary else StatusAbsentRed,
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = "Call ${item.number}", tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = item.number,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun PortalNoticeRow(
    badge: String,
    title: String,
    detail: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SchoolBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = SchoolGold,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = SchoolNavyDark,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = SchoolNavyDark
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun ResourceLabItem(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF8FAFC))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(SchoolNavyLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = SchoolNavyPrimary, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = SchoolNavyDark)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
