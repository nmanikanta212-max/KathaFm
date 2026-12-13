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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserPreferences
import com.example.data.UserProfileEntity
import com.example.ui.components.ProfileAvatar
import com.example.ui.theme.BonusGreen
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    profiles: List<UserProfileEntity>,
    activeProfile: UserProfileEntity?,
    preferences: UserPreferences,
    userDisplayName: String?,
    userEmail: String?,
    onSwitchProfile: (UserProfileEntity) -> Unit,
    onSaveProfile: (UserProfileEntity?, String, Long) -> Unit,
    onDeleteProfile: (UserProfileEntity) -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onOpenDownloads: () -> Unit,
    onSetAutoPlayNext: (Boolean) -> Unit,
    onSetDownloadWifiOnly: (Boolean) -> Unit,
    onSetAudioQuality: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showEditProfilesDialog by remember { mutableStateOf(false) }
    var showActivityDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }
    var showProfilesHelpDialog by remember { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
    ) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 860.dp)
            .testTag("profile_screen")
    ) {
        // Top Header + Settings Gear
        item(key = "profile_top_bar") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = stringResource(R.string.nav_profile),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                IconButton(
                    onClick = { showSettingsDialog = true },
                    modifier = Modifier.testTag("profile_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = TextPrimary
                    )
                }
            }
        }

        // All Profiles Header + Edit Profile pill
        item(key = "all_profiles_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = stringResource(R.string.all_profiles),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { showProfilesHelpDialog = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = "All profiles help",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                OutlinedButton(
                    onClick = { showEditProfilesDialog = true },
                    border = BorderStroke(1.dp, SubtleBorder),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("profile_edit_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.edit_profile),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(profiles, key = { it.id }) { profile ->
                    ProfileAvatar(
                        profile = profile,
                        size = 64.dp,
                        isSelected = profile.id == activeProfile?.id,
                        onClick = { onSwitchProfile(profile) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }

        // Google Cloud Sync Account Banner
        item(key = "cloud_account_card") {
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BonusGreen.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = "Cloud Synced",
                            tint = BonusGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userDisplayName?.takeIf { it.isNotBlank() } ?: "Google Listener",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = userEmail?.takeIf { it.isNotBlank() } ?: "Firebase Cloud Sync Active",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("profile_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out",
                            tint = CrimsonPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Sign Out", color = CrimsonPrimary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Menu Items
        item(key = "menu_language") {
            ProfileMenuItem(
                icon = Icons.Default.Language,
                title = stringResource(R.string.language_preference),
                trailingBadge = preferences.selectedLanguage,
                onClick = onOpenLanguagePicker,
                testTag = "profile_menu_language"
            )
        }
        item(key = "menu_downloads") {
            ProfileMenuItem(
                icon = Icons.Default.Download,
                title = stringResource(R.string.my_downloads),
                onClick = onOpenDownloads,
                testTag = "profile_menu_downloads"
            )
        }
        item(key = "menu_activity") {
            ProfileMenuItem(
                icon = Icons.Default.MonitorHeart,
                title = stringResource(R.string.app_activity),
                onClick = { showActivityDialog = true },
                testTag = "profile_menu_activity"
            )
        }
        item(key = "menu_licenses") {
            ProfileMenuItem(
                icon = Icons.Default.Gavel,
                title = "Content Licenses & Legal",
                trailingBadge = "CC0 / Public Domain",
                onClick = { showLicensesDialog = true },
                testTag = "profile_menu_licenses"
            )
        }
        item(key = "menu_support") {
            ProfileMenuItem(
                icon = Icons.Default.HeadsetMic,
                title = stringResource(R.string.support_label),
                onClick = { showSupportDialog = true },
                testTag = "profile_menu_support"
            )
        }
        item(key = "menu_about") {
            ProfileMenuItem(
                icon = Icons.Default.Info,
                title = stringResource(R.string.about_us),
                onClick = { showAboutDialog = true },
                testTag = "profile_menu_about"
            )
        }

        // Version Footer
        item(key = "version_footer") {
            Text(
                text = stringResource(R.string.app_version),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp, bottom = 12.dp)
            )
        }
    }
    }

    if (showEditProfilesDialog) {
        EditProfilesDialog(
            profiles = profiles,
            onSave = onSaveProfile,
            onDelete = onDeleteProfile,
            onDismiss = { showEditProfilesDialog = false }
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = CardSurfaceHigh,
            title = { Text("Playback & App Settings", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Auto-play next episode", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = preferences.autoPlayNext,
                            onCheckedChange = onSetAutoPlayNext,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = CrimsonPrimary)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Download on Wi-Fi only", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = preferences.downloadWifiOnly,
                            onCheckedChange = onSetDownloadWifiOnly,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = CrimsonPrimary)
                        )
                    }
                    Text("Audio Quality", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                    val qualities = listOf("Standard (128 kbps)", "High (320 kbps)", "Studio Spatial")
                    qualities.forEach { q ->
                        Surface(
                            color = if (preferences.audioQuality == q) CrimsonPrimary.copy(alpha = 0.25f) else CardSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (preferences.audioQuality == q) CrimsonPrimary else SubtleBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSetAudioQuality(q) }
                        ) {
                            Text(
                                text = q,
                                color = TextPrimary,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Done", color = CoinGold)
                }
            }
        )
    }

    if (showActivityDialog) {
        val prof = activeProfile
        AlertDialog(
            onDismissRequest = { showActivityDialog = false },
            containerColor = CardSurfaceHigh,
            title = { Text("App Activity — ${prof?.name ?: "Listener"}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActivityStatRow("Total Listening Time", "${prof?.totalMinutesListened ?: 0} mins")
                    ActivityStatRow("Active Flame Streak", "${prof?.streakDays ?: 0} days")
                    ActivityStatRow("Coin Balance", "${prof?.coinBalance ?: 0} coins")
                    ActivityStatRow("Premium Minutes Left", "${prof?.premiumMinutesLeft ?: 0} mins")
                    ActivityStatRow("Selected Language", preferences.selectedLanguage)
                }
            },
            confirmButton = {
                TextButton(onClick = { showActivityDialog = false }) {
                    Text("Close", color = CoinGold)
                }
            }
        )
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            containerColor = CardSurfaceHigh,
            title = { Text("Listener Support", color = TextPrimary) },
            text = {
                Text(
                    "Need help with downloads, episode unlocks, or audio playback? Visit Store FAQs, check your Listening Streak guide, or adjust Audio Quality in Settings.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) {
                    Text("OK", color = CoinGold)
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = CardSurfaceHigh,
            title = { Text("About KathaFM", color = TextPrimary) },
            text = {
                Text(
                    "KathaFM is a 100% free, cloud-synced multilingual audio drama platform featuring copyright-free Public Domain adaptations and Original CC0 1.0 audio series across Phone, Tablet, Laptop, and Car Drive Mode.\n\nVersion 9.16.3",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = CoinGold)
                }
            }
        )
    }

    if (showLicensesDialog) {
        AlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            containerColor = CardSurfaceHigh,
            title = { Text("Content Licenses & Legal Compliance", color = BonusGreen) },
            text = {
                Text(
                    "• 100% Copyright-Free Audio Catalog: All series are either Public Domain adaptations (pre-1928 works such as The Count of Monte Cristo, Baital Pachisi, Arthashastra, Panchatantra, Sherlock Holmes, Pride & Prejudice, Dracula, Chandrakanta, Premchand, Jules Verne, H. G. Wells, and Mary Shelley) or Original CC0 1.0 Public Domain Audio Dramas.\n\n" +
                        "• Zero Real-Money Charges: All coins and episode unlocks are earned 100% free inside the app; no UPI, card, or third-party billing credentials are collected.\n\n" +
                        "• Private Cloud Sync: Your library, streaks, and profiles are protected by Google Sign-In and per-user Firebase Firestore security rules.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicensesDialog = false }) {
                    Text("Close", color = CoinGold)
                }
            }
        )
    }

    if (showProfilesHelpDialog) {
        AlertDialog(
            onDismissRequest = { showProfilesHelpDialog = false },
            containerColor = CardSurfaceHigh,
            title = { Text("About Family Profiles", color = TextPrimary) },
            text = {
                Text(
                    "Create up to 5 listener profiles on one device. Tap any avatar to switch immediately, or tap Edit Profile to rename, customize colors, or add new family members.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showProfilesHelpDialog = false }) {
                    Text("Got it", color = CoinGold)
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    trailingBadge: String? = null,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextPrimary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        if (trailingBadge != null) {
            Text(
                text = trailingBadge,
                style = MaterialTheme.typography.labelMedium,
                color = CoinGold,
                modifier = Modifier.padding(end = 8.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun ActivityStatRow(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = CoinGold, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EditProfilesDialog(
    profiles: List<UserProfileEntity>,
    onSave: (UserProfileEntity?, String, Long) -> Unit,
    onDelete: (UserProfileEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var editingTarget by remember { mutableStateOf<UserProfileEntity?>(null) }
    var nameInput by remember { mutableStateOf("") }
    var selectedColor by remember { mutableLongStateOf(0xFFD81B60) }
    val palette = listOf(0xFF3A2D4F, 0xFF0E3D3A, 0xFFD81B60, 0xFF558B2F, 0xFF1565C0, 0xFFE65100)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurfaceHigh,
        title = { Text("Manage Profiles", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                profiles.forEach { prof ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(prof.avatarColorHex))
                        ) {
                            Text(prof.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = prof.name + if (prof.isPrimary) " (Primary)" else "",
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                editingTarget = prof
                                nameInput = prof.name
                                selectedColor = prof.avatarColorHex
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                        if (!prof.isPrimary) {
                            IconButton(
                                onClick = { onDelete(prof) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (editingTarget == null) "Add New Profile" else "Rename '${editingTarget?.name}'",
                    color = CoinGold,
                    style = MaterialTheme.typography.labelLarge
                )
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    placeholder = { Text("Profile name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    palette.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .clickable { selectedColor = hex }
                                .padding(2.dp)
                        ) {
                            if (selectedColor == hex) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.35f))
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            onSave(editingTarget, nameInput, selectedColor)
                            editingTarget = null
                            nameInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (editingTarget == null) "Create Profile" else "Save Changes")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = TextPrimary)
            }
        }
    )
}
