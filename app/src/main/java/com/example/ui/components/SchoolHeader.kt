package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.SchoolGold
import com.example.ui.theme.SchoolNavyDark
import com.example.ui.theme.SchoolNavyPrimary
import com.example.ui.theme.SchoolNavySecondary

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.IconButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.data.SchoolWebResourcesRepository
import com.example.ui.theme.SchoolMarqueeBg
import com.example.ui.theme.SchoolMarqueeRed

@Composable
fun SchoolTopBar(
    title: String,
    subtitle: String = "Assim M/L High School",
    activeSpecBadge: String? = null,
    isLoggedIn: Boolean = false,
    onLoginClick: (() -> Unit)? = null,
    onSettingsClick: (() -> Unit)? = null,
    onHelpClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SchoolNavyPrimary,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = "School Emblem",
                    tint = SchoolGold,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f),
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
                        .padding(start = 8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .then(if (onSettingsClick != null) Modifier.clickable { onSettingsClick() } else Modifier)
                ) {
                    Text(
                        text = activeSpecBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = SchoolGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        maxLines = 1
                    )
                }
            }

            if (onLoginClick != null) {
                IconButton(
                    onClick = onLoginClick,
                    modifier = Modifier.testTag("topbar_login_btn")
                ) {
                    Icon(
                        imageVector = if (isLoggedIn) Icons.Default.AccountCircle else Icons.AutoMirrored.Filled.Login,
                        contentDescription = if (isLoggedIn) "Portal Account" else "Portal Login",
                        tint = if (isLoggedIn) Color(0xFF34D399) else Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            if (onHelpClick != null) {
                IconButton(
                    onClick = onHelpClick,
                    modifier = Modifier.testTag("topbar_help_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = "Help Center",
                        tint = SchoolGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            if (onSettingsClick != null) {
                IconButton(onClick = onSettingsClick) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Display Settings",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

private data class CampusSlide(
    val resId: Int,
    val caption: String
)

@Composable
fun CampusHeroBanner(
    modifier: Modifier = Modifier
) {
    val slides = remember {
        listOf(
            CampusSlide(R.drawable.campus_building_real, "Main Academic Building • Assim, Fulbaria"),
            CampusSlide(R.drawable.campus_assembly_real, "Morning Assembly • Assim M/L High School"),
            CampusSlide(R.drawable.campus_students_real, "Student Gathering • Campus Ground"),
            CampusSlide(R.drawable.campus_art_real, "Student Art & Graffiti • আছিম বহুমূখী উচ্চ বিদ্যালয়")
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (true) {
            delay(4500L)
            val nextPage = (pagerState.currentPage + 1) % slides.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            Image(
                painter = painterResource(id = slides[page].resId),
                contentDescription = slides[page].caption,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        // Gradient overlay for contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            SchoolNavyDark.copy(alpha = 0.25f),
                            SchoolNavyDark.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        // Top Happy New 2027 Welcome Badge
        Surface(
            color = SchoolGold,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Celebration,
                    contentDescription = "Happy New 2027",
                    tint = SchoolNavyDark,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "HAPPY NEW 2027 • WELCOME",
                    style = MaterialTheme.typography.labelSmall,
                    color = SchoolNavyDark,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp
                )
            }
        }

        // Previous / Next Pager Controls
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                color = SchoolNavyDark.copy(alpha = 0.65f),
                shape = CircleShape,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable {
                        scope.launch {
                            val prev = (pagerState.currentPage - 1 + slides.size) % slides.size
                            pagerState.animateScrollToPage(prev)
                        }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Previous Photo",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Surface(
                color = SchoolNavyDark.copy(alpha = 0.65f),
                shape = CircleShape,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable {
                        scope.launch {
                            val next = (pagerState.currentPage + 1) % slides.size
                            pagerState.animateScrollToPage(next)
                        }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Next Photo",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Overlay text
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
        ) {
            Text(
                text = "শিক্ষাই আলো • আছিম বহুমূখী উচ্চ বিদ্যালয় • স্থাপিতঃ ১৯৪৭ ইং",
                style = MaterialTheme.typography.labelMedium,
                color = SchoolGold,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "ASSIM M/L HIGH SCHOOL",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
            )

            Text(
                text = "Estd. 1947 • EIIN: 111393 • MPO: 4007091301 • Assim, Fulbaria",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                slides.indices.forEach { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .height(5.dp)
                            .width(if (isSelected) 18.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) SchoolGold else Color.White.copy(alpha = 0.45f))
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = slides[pagerState.currentPage].caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun WelcomeMarqueeTicker(
    onStatusMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tickerText = stringResource(id = R.string.school_marquee_notice)
    var userPaused by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }
    val isScrolling = !userPaused && !isHovered

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("welcome_marquee_banner")
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            PointerEventType.Enter -> isHovered = true
                            PointerEventType.Exit -> isHovered = false
                        }
                    }
                }
            },
        shape = RoundedCornerShape(10.dp),
        color = SchoolMarqueeBg,
        border = BorderStroke(1.dp, SchoolMarqueeRed.copy(alpha = 0.35f)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = SchoolMarqueeRed,
                shape = RoundedCornerShape(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Announcement",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "নোটিশ",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        runCatching {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(SchoolWebResourcesRepository.OFFICIAL_SCHOOL_SECTION_URL)
                            )
                            context.startActivity(intent)
                        }.onFailure {
                            onStatusMessage("Unable to open official website")
                        }
                    }
                    .padding(vertical = 8.dp)
                    .testTag("welcome_marquee_link")
            ) {
                Text(
                    text = tickerText,
                    style = MaterialTheme.typography.titleSmall,
                    color = SchoolMarqueeRed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee(
                        iterations = if (isScrolling) Int.MAX_VALUE else 0,
                        velocity = 40.dp
                    )
                )
            }

            IconButton(
                onClick = { userPaused = !userPaused },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("welcome_marquee_pause_btn")
            ) {
                Icon(
                    imageVector = if (isScrolling) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isScrolling) "Pause notice scroll" else "Resume notice scroll",
                    tint = SchoolMarqueeRed,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
