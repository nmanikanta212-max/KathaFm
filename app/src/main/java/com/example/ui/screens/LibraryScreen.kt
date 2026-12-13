package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LibraryTab
import com.example.data.SeriesEntity
import com.example.data.SortOption
import com.example.data.UserProfileEntity
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.SeriesPosterArt
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LibraryScreen(
    allSeries: List<SeriesEntity>,
    profiles: List<UserProfileEntity>,
    activeProfile: UserProfileEntity?,
    selectedTab: LibraryTab,
    sortOption: SortOption,
    reminderDismissed: Boolean,
    onSelectTab: (LibraryTab) -> Unit,
    onCycleSort: () -> Unit,
    onSwitchProfile: (UserProfileEntity) -> Unit,
    onEditProfilesClick: () -> Unit,
    onDismissReminder: () -> Unit,
    onSeriesClick: (SeriesEntity) -> Unit,
    onPlaySeries: (SeriesEntity) -> Unit,
    onToggleMyList: (SeriesEntity) -> Unit,
    onToggleDownload: (SeriesEntity) -> Unit,
    onRemoveFromHistory: (SeriesEntity) -> Unit
) {
    val context = LocalContext.current
    val unjoinedProfile = remember(profiles) { profiles.firstOrNull { !it.isJoined } }
    var showProfilesHelp by remember { mutableStateOf(false) }

    val displayedSeries = remember(allSeries, selectedTab, sortOption) {
        val base = when (selectedTab) {
            LibraryTab.HISTORY -> allSeries.filter { it.inHistory }
            LibraryTab.ADDED_BY_ME -> allSeries.filter { it.inMyList }
            LibraryTab.DOWNLOADS -> allSeries.filter { it.isDownloaded }
            LibraryTab.MY_EPISODES -> allSeries.filter { it.savedEpisodesCount > 0 || it.isDownloaded }
        }
        when (sortOption) {
            SortOption.RECENT_ACTIVITY -> base.sortedByDescending { it.lastPlayedAt }
            SortOption.TITLE_AZ -> base.sortedBy { it.title }
            SortOption.MOST_PLAYED -> base.sortedByDescending { it.progressFraction }
        }
    }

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
            .widthIn(max = 880.dp)
            .testTag("library_screen")
    ) {
        // Header
        item(key = "lib_header") {
            Text(
                text = stringResource(R.string.my_library),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp)
            )
        }

        // Profiles Section Header + Avatars
        item(key = "lib_profiles") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.profiles_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                    onClick = { showProfilesHelp = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = "Profiles info",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable(onClick = onEditProfilesClick)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("library_edit_profiles")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.edit_label),
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.edit_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(profiles, key = { it.id }) { profile ->
                    ProfileAvatar(
                        profile = profile,
                        size = 58.dp,
                        isSelected = profile.id == activeProfile?.id,
                        onClick = { onSwitchProfile(profile) }
                    )
                }
            }
        }

        // Reminder Banner for unjoined profile (matches screenshot 2!)
        if (!reminderDismissed && unjoinedProfile != null) {
            item(key = "reminder_banner") {
                Surface(
                    color = CardSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("library_reminder_banner")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${unjoinedProfile.name} has not joined profile yet!",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onDismissReminder,
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("dismiss_reminder_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss reminder",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Hey ${unjoinedProfile.name}! Join my KathaFM family profile to listen to audio series together."
                                    )
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Profile Reminder"))
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CardSurfaceHigh,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("share_reminder_button")
                        ) {
                            Text(
                                text = stringResource(R.string.share_reminder),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Tabs Row: History | Added by me | Downloads | My episodes
        item(key = "lib_tabs") {
            val selectedIndex = LibraryTab.entries.indexOf(selectedTab)
            ScrollableTabRow(
                selectedTabIndex = selectedIndex,
                containerColor = ObsidianBg,
                contentColor = TextPrimary,
                edgePadding = 16.dp,
                divider = { HorizontalDivider(color = SubtleBorder) },
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        color = Color.White,
                        height = 2.5.dp,
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex])
                    )
                }
            ) {
                LibraryTab.entries.forEach { tab ->
                    Tab(
                        selected = tab == selectedTab,
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier.testTag("library_tab_${tab.name.lowercase()}"),
                        text = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (tab == selectedTab) Color.White else TextSecondary,
                                fontWeight = if (tab == selectedTab) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }
        }

        // Sort Row (Recent Activity)
        item(key = "lib_sort") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable(onClick = onCycleSort)
                        .padding(vertical = 4.dp)
                        .testTag("library_sort_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = "Sort list",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = sortOption.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${displayedSeries.size} series",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        if (displayedSeries.isEmpty()) {
            item(key = "lib_empty") {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 48.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.DownloadDone,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = when (selectedTab) {
                                LibraryTab.DOWNLOADS -> "Once you download episodes, you'll see them here"
                                LibraryTab.ADDED_BY_ME -> "Tap '+' on any series to add it to your list"
                                LibraryTab.MY_EPISODES -> "Save favorite episodes to access them quickly here"
                                LibraryTab.HISTORY -> "Start listening to build your playback history"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(displayedSeries, key = { "${selectedTab.name}_${it.id}" }) { series ->
                LibrarySeriesRow(
                    series = series,
                    tab = selectedTab,
                    onClick = { onSeriesClick(series) },
                    onPlay = { onPlaySeries(series) },
                    onToggleMyList = { onToggleMyList(series) },
                    onToggleDownload = { onToggleDownload(series) },
                    onRemoveFromHistory = { onRemoveFromHistory(series) }
                )
            }
        }
    }
    }

    if (showProfilesHelp) {
        AlertDialog(
            onDismissRequest = { showProfilesHelp = false },
            containerColor = CardSurfaceHigh,
            title = { Text("Family Profiles", color = TextPrimary) },
            text = {
                Text(
                    "Tap any profile avatar to switch active listeners. Each profile keeps its own streak count, coin wallet, and listening stats.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showProfilesHelp = false }) {
                    Text("Got it", color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun LibrarySeriesRow(
    series: SeriesEntity,
    tab: LibraryTab,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    onToggleMyList: () -> Unit,
    onToggleDownload: () -> Unit,
    onRemoveFromHistory: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("library_item_${series.id}")
    ) {
        SeriesPosterArt(
            series = series,
            showProgress = true,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = series.displayTitle,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Episode ${series.currentEpisode}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            if (tab == LibraryTab.MY_EPISODES) {
                Spacer(modifier = Modifier.height(3.dp))
                val savedCount = series.savedEpisodesCount.coerceAtLeast(1)
                Text(
                    text = "$savedCount SAVED EPISODE${if (savedCount > 1) "S" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.testTag("library_item_menu_${series.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.cd_more_options),
                    tint = TextSecondary
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = CardSurfaceHigh
            ) {
                DropdownMenuItem(
                    text = { Text("Play Episode ${series.currentEpisode}", color = TextPrimary) },
                    onClick = {
                        menuExpanded = false
                        onPlay()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (series.inMyList) "Remove from My List" else "Add to My List",
                            color = TextPrimary
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onToggleMyList()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (series.isDownloaded) "Remove Download" else "Download for Offline",
                            color = TextPrimary
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onToggleDownload()
                    }
                )
                if (tab == LibraryTab.HISTORY) {
                    DropdownMenuItem(
                        text = { Text("Remove from History", color = Color(0xFFFF6E6E)) },
                        onClick = {
                            menuExpanded = false
                            onRemoveFromHistory()
                        }
                    )
                }
            }
        }
    }
}
