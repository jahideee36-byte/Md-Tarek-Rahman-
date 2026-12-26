package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Crop169
import androidx.compose.material.icons.filled.CropPortrait
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.preferences.DeviceProfileMode
import com.example.data.preferences.DisplaySettings
import com.example.data.preferences.HelpSettings
import com.example.data.preferences.MobileResolution
import com.example.data.preferences.PcResolution
import com.example.data.preferences.PortalUserSession
import com.example.data.preferences.ScreenAspectRatio
import com.example.ui.SchoolViewModel
import com.example.ui.components.SchoolTopBar
import com.example.ui.theme.SchoolBorder
import com.example.ui.theme.SchoolCardBg
import com.example.ui.theme.SchoolGold
import com.example.ui.theme.SchoolGoldDark
import com.example.ui.theme.SchoolNavyDark
import com.example.ui.theme.SchoolNavyLight
import com.example.ui.theme.SchoolNavyPrimary
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentGreen

@Composable
fun SettingsScreen(
    viewModel: SchoolViewModel,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.displaySettings.collectAsStateWithLifecycle()
    val portalSession by viewModel.portalSession.collectAsStateWithLifecycle()
    val helpSettings by viewModel.helpSettings.collectAsStateWithLifecycle()
    val isPcActive = settings.resolveIsPc(isWideScreen)
    val activeRatio = settings.activeAspectRatio(isPcActive)
    val activeResLabel = settings.activeResolutionLabel(isPcActive)
    val activeDims = settings.activeDimensions(isPcActive)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SchoolTopBar(
            title = "Display & Device Settings",
            subtitle = "PC & Mobile Resolution, Size (16:9 / Full / 4:8)",
            activeSpecBadge = "${if (isPcActive) "PC" else "Mobile"} • $activeResLabel • ${activeRatio.label}",
            onHelpClick = { viewModel.openHelpDialog() }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Live Status & Device Profile Switcher
            item {
                LiveProfileBannerCard(
                    settings = settings,
                    isPcActive = isPcActive,
                    activeRatio = activeRatio,
                    activeResLabel = activeResLabel,
                    activeDims = activeDims,
                    onModeSelected = { viewModel.setDeviceMode(it) }
                )
            }

            // 1B. School Portal Login & Account Card
            item {
                PortalAccountSettingCard(
                    session = portalSession,
                    onOpenLogin = { viewModel.openLoginDialog() },
                    onSignOut = { viewModel.signOutPortal() }
                )
            }

            // 2. Separate PC & Mobile Settings Cards
            // In PC / wide mode, display PC and Mobile settings side-by-side!
            if (isPcActive) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        PcSettingsCard(
                            selectedResolution = settings.pcResolution,
                            selectedAspectRatio = settings.pcAspectRatio,
                            isCurrentlyActive = true,
                            onResolutionSelect = { viewModel.setPcResolution(it) },
                            onAspectRatioSelect = { viewModel.setPcAspectRatio(it) },
                            modifier = Modifier.weight(1f)
                        )

                        MobileSettingsCard(
                            selectedResolution = settings.mobileResolution,
                            selectedAspectRatio = settings.mobileAspectRatio,
                            isCurrentlyActive = false,
                            onResolutionSelect = { viewModel.setMobileResolution(it) },
                            onAspectRatioSelect = { viewModel.setMobileAspectRatio(it) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                item {
                    MobileSettingsCard(
                        selectedResolution = settings.mobileResolution,
                        selectedAspectRatio = settings.mobileAspectRatio,
                        isCurrentlyActive = true,
                        onResolutionSelect = { viewModel.setMobileResolution(it) },
                        onAspectRatioSelect = { viewModel.setMobileAspectRatio(it) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    PcSettingsCard(
                        selectedResolution = settings.pcResolution,
                        selectedAspectRatio = settings.pcAspectRatio,
                        isCurrentlyActive = false,
                        onResolutionSelect = { viewModel.setPcResolution(it) },
                        onAspectRatioSelect = { viewModel.setPcAspectRatio(it) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 3. Help Setting Card (Tarek + Configurable Help Preferences)
            item {
                HelpSupportSettingCard(
                    helpSettings = helpSettings,
                    onToggleBilingual = { viewModel.updateHelpSettings(showBilingualHints = it) },
                    onToggleTarekCard = { viewModel.updateHelpSettings(showTarekAssistantCard = it) },
                    onToggleHotlineQuick = { viewModel.updateHelpSettings(showHotlineQuickAccess = it) },
                    onOpenHelp = { viewModel.openHelpDialog() }
                )
            }

            // 4. Reset Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = { viewModel.resetDisplaySettings() },
                        modifier = Modifier.testTag("reset_display_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Reset",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Display Defaults")
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveProfileBannerCard(
    settings: DisplaySettings,
    isPcActive: Boolean,
    activeRatio: ScreenAspectRatio,
    activeResLabel: String,
    activeDims: String,
    onModeSelected: (DeviceProfileMode) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SchoolNavyDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = SchoolGold,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (isPcActive) "ACTIVE: PC WORKSTATION" else "ACTIVE: MOBILE VIEW",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = SchoolNavyDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            fontSize = 10.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$activeResLabel • ${activeRatio.label}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Target: $activeDims • ${activeRatio.description}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }

                // Visual Aspect Ratio Frame Preview
                Box(
                    modifier = Modifier
                        .size(width = 72.dp, height = 54.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val previewModifier = when (activeRatio) {
                        ScreenAspectRatio.RATIO_16_9 -> Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                        ScreenAspectRatio.RATIO_4_8 -> Modifier
                            .height(42.dp)
                            .aspectRatio(4f / 8f)
                        ScreenAspectRatio.FULL_SIZE -> Modifier.fillMaxSize()
                    }
                    Box(
                        modifier = previewModifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(SchoolGold.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (activeRatio == ScreenAspectRatio.FULL_SIZE) "FULL" else activeRatio.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = SchoolNavyDark,
                            fontSize = 8.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Device Layout Profile",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f),
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DeviceProfileMode.entries.forEach { mode ->
                    val selected = settings.deviceMode == mode
                    val icon = when (mode) {
                        DeviceProfileMode.AUTO -> Icons.Default.AutoAwesome
                        DeviceProfileMode.PC -> Icons.Default.Computer
                        DeviceProfileMode.MOBILE -> Icons.Default.PhoneAndroid
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onModeSelected(mode) }
                            .testTag("mode_btn_${mode.name}"),
                        color = if (selected) SchoolGold else Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = mode.shortLabel,
                                tint = if (selected) SchoolNavyDark else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = mode.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) SchoolNavyDark else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PcSettingsCard(
    selectedResolution: PcResolution,
    selectedAspectRatio: ScreenAspectRatio,
    isCurrentlyActive: Boolean,
    onResolutionSelect: (PcResolution) -> Unit,
    onAspectRatioSelect: (ScreenAspectRatio) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.testTag("pc_settings_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
        border = BorderStroke(
            width = if (isCurrentlyActive) 2.dp else 1.dp,
            color = if (isCurrentlyActive) SchoolNavyPrimary else SchoolBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCurrentlyActive) 4.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SchoolNavyLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Computer,
                            contentDescription = "PC Settings",
                            tint = SchoolNavyPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "PC Settings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SchoolNavyDark
                        )
                        Text(
                            text = "Desktop & Large Screen Quality",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isCurrentlyActive) {
                    Surface(
                        color = StatusPresentBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "ACTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = StatusPresentGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = SchoolBorder)

            SectionHeader(icon = Icons.Default.HighQuality, title = "PC Resolution (HD / Full 1080 / 2K HD)")
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PcResolution.entries.forEach { res ->
                    QualityOptionChip(
                        title = res.label,
                        subtitle = res.dimensions,
                        selected = selectedResolution == res,
                        onClick = { onResolutionSelect(res) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pc_res_${res.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            SectionHeader(icon = Icons.Default.AspectRatio, title = "PC Screen Size (16:9 / Full Size / 4:8)")
            Spacer(modifier = Modifier.height(8.dp))

            AspectRatioSelectorRow(
                selectedRatio = selectedAspectRatio,
                onSelect = onAspectRatioSelect,
                tagPrefix = "pc_size"
            )
        }
    }
}

@Composable
private fun MobileSettingsCard(
    selectedResolution: MobileResolution,
    selectedAspectRatio: ScreenAspectRatio,
    isCurrentlyActive: Boolean,
    onResolutionSelect: (MobileResolution) -> Unit,
    onAspectRatioSelect: (ScreenAspectRatio) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.testTag("mobile_settings_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
        border = BorderStroke(
            width = if (isCurrentlyActive) 2.dp else 1.dp,
            color = if (isCurrentlyActive) SchoolNavyPrimary else SchoolBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCurrentlyActive) 4.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = "Mobile Settings",
                            tint = SchoolGoldDark,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Mobile Settings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SchoolNavyDark
                        )
                        Text(
                            text = "Phone & Compact Display Quality",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isCurrentlyActive) {
                    Surface(
                        color = StatusPresentBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "ACTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = StatusPresentGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = SchoolBorder)

            SectionHeader(icon = Icons.Default.HighQuality, title = "Mobile Resolution (HD 720 / 480 HD / 240 HD)")
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MobileResolution.entries.forEach { res ->
                    QualityOptionChip(
                        title = res.label,
                        subtitle = res.dimensions,
                        selected = selectedResolution == res,
                        onClick = { onResolutionSelect(res) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mobile_res_${res.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            SectionHeader(icon = Icons.Default.AspectRatio, title = "Mobile Screen Size (16:9 / Full Size / 4:8)")
            Spacer(modifier = Modifier.height(8.dp))

            AspectRatioSelectorRow(
                selectedRatio = selectedAspectRatio,
                onSelect = onAspectRatioSelect,
                tagPrefix = "mobile_size"
            )
        }
    }
}

@Composable
private fun SectionHeader(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = SchoolNavyPrimary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = SchoolNavyDark
        )
    }
}

@Composable
private fun QualityOptionChip(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) SchoolNavyPrimary else Color(0xFFF8FAFC),
        label = "QualityBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) SchoolNavyPrimary else SchoolBorder,
        label = "QualityBorder"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() },
        color = bgColor,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = SchoolGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) Color.White else SchoolNavyDark,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = if (selected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AspectRatioSelectorRow(
    selectedRatio: ScreenAspectRatio,
    onSelect: (ScreenAspectRatio) -> Unit,
    tagPrefix: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ScreenAspectRatio.entries.forEach { ratio ->
            val selected = selectedRatio == ratio
            val icon = when (ratio) {
                ScreenAspectRatio.RATIO_16_9 -> Icons.Default.Crop169
                ScreenAspectRatio.FULL_SIZE -> Icons.Default.Fullscreen
                ScreenAspectRatio.RATIO_4_8 -> Icons.Default.CropPortrait
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelect(ratio) }
                    .testTag("${tagPrefix}_${ratio.name}"),
                color = if (selected) SchoolNavyPrimary else Color(0xFFF8FAFC),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (selected) SchoolNavyPrimary else SchoolBorder)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = ratio.label,
                        tint = if (selected) SchoolGold else SchoolNavyPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ratio.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else SchoolNavyDark,
                        maxLines = 1
                    )
                    Text(
                        text = when (ratio) {
                            ScreenAspectRatio.RATIO_16_9 -> "Widescreen"
                            ScreenAspectRatio.FULL_SIZE -> "Edge-to-Edge"
                            ScreenAspectRatio.RATIO_4_8 -> "Tall 4:8"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = if (selected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun PortalAccountSettingCard(
    session: PortalUserSession,
    onOpenLogin: () -> Unit,
    onSignOut: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_portal_account_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
        border = BorderStroke(1.dp, if (session.isLoggedIn) StatusPresentGreen.copy(alpha = 0.5f) else SchoolBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (session.isLoggedIn) StatusPresentBg else SchoolNavyLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (session.isLoggedIn) Icons.Default.AccountCircle else Icons.AutoMirrored.Filled.Login,
                        contentDescription = "Portal Account",
                        tint = if (session.isLoggedIn) StatusPresentGreen else SchoolNavyPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (session.isLoggedIn) session.fullName else "School Portal Login (লগইন)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SchoolNavyDark
                    )
                    Text(
                        text = if (session.isLoggedIn) {
                            "${session.role.titleEn} (${session.role.titleBn}) • ${session.emailOrId}"
                        } else {
                            "Sign in as Headmaster, Teacher, Student or Guardian"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            }

            if (session.isLoggedIn) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onOpenLogin,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("settings_profile_btn")
                    ) {
                        Text("Profile", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("settings_logout_btn")
                    ) {
                        Text("Logout", fontSize = 11.sp)
                    }
                }
            } else {
                Button(
                    onClick = onOpenLogin,
                    colors = ButtonDefaults.buttonColors(containerColor = SchoolNavyPrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("settings_login_btn")
                ) {
                    Text("Login", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun HelpSupportSettingCard(
    helpSettings: HelpSettings,
    onToggleBilingual: (Boolean) -> Unit,
    onToggleTarekCard: (Boolean) -> Unit,
    onToggleHotlineQuick: (Boolean) -> Unit,
    onOpenHelp: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_help_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SchoolCardBg),
        border = BorderStroke(1.5.dp, SchoolGold.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenHelp() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Image(
                        painter = painterResource(id = R.drawable.tarek_help_avatar),
                        contentDescription = "Tarek Help Desk",
                        contentScale = ContentScale.Crop,
                        alignment = BiasAlignment(0.6f, -0.15f),
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .border(2.dp, SchoolGold, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(StatusPresentGreen)
                            .border(2.dp, Color.White, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SupportAgent,
                            contentDescription = "Help",
                            tint = SchoolNavyPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Help Setting • ${stringResource(R.string.help_tarek_name)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SchoolNavyPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.help_tarek_greeting),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SchoolNavyDark
                    )
                    Text(
                        text = "Tap to open Tarek Help Desk or adjust help settings below",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Help",
                    tint = SchoolNavyPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = SchoolBorder)

            HelpSettingSwitchRow(
                title = "Show Tarek Assistant Greeting",
                subtitle = "Display Tarek help card inside Help & Support",
                checked = helpSettings.showTarekAssistantCard,
                onCheckedChange = onToggleTarekCard,
                tag = "help_setting_tarek_switch"
            )
            HelpSettingSwitchRow(
                title = "Bilingual Help Hints (বাংলা + English)",
                subtitle = "Show Bangla & English guidance across help topics",
                checked = helpSettings.showBilingualHints,
                onCheckedChange = onToggleBilingual,
                tag = "help_setting_bilingual_switch"
            )
            HelpSettingSwitchRow(
                title = "Emergency Hotline Quick Strip",
                subtitle = "Show জরুরী হটলাইন (999, 333, 1098, School) on Home",
                checked = helpSettings.showHotlineQuickAccess,
                onCheckedChange = onToggleHotlineQuick,
                tag = "help_setting_hotline_switch"
            )
        }
    }
}

@Composable
private fun HelpSettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = SchoolNavyDark
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SchoolNavyPrimary
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
