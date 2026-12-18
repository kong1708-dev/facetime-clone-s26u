package com.clone.facetime.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.clone.facetime.model.CallFilter
import com.clone.facetime.model.CallRecord
import com.clone.facetime.ui.components.ContactPosterCard
import com.clone.facetime.ui.components.GlassActionPill
import com.clone.facetime.ui.components.GlassCircleButton
import com.clone.facetime.ui.theme.FaceTimeColors
import com.clone.facetime.ui.theme.iosSpringClickable
import com.clone.facetime.ui.theme.liquidGlass

@Composable
fun HomeScreen(
    records: List<CallRecord>,
    activeFilter: CallFilter,
    searchQuery: String,
    onFilterSelected: (CallFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onRecordClick: (CallRecord) -> Unit,
    onNewCallClick: () -> Unit,
    onCreateLinkClick: () -> String,
    onOpenSettingsClick: () -> Unit,
    onSimulateIncomingClick: () -> Unit,
    onJoinLinkClick: (String) -> Unit
) {
    val context = LocalContext.current
    var showFilterMenu by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FaceTimeColors.TrueBlack)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 126.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            item(span = { GridItemSpan(2) }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header row: iOS 26 FaceTime title + Liquid Glass Filter / Search / Settings controls
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Column {
                            Text(
                                text = "FaceTime",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White
                            )
                            if (activeFilter != CallFilter.ALL) {
                                Text(
                                    text = "Filter: ${activeFilter.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FaceTimeColors.EmeraldBright
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassCircleButton(
                                icon = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = "Search",
                                size = 42.dp,
                                iconSize = 20.dp,
                                onClick = {
                                    showSearch = !showSearch
                                    if (!showSearch) onSearchChange("")
                                }
                            )
                            Box {
                                GlassCircleButton(
                                    icon = Icons.Rounded.FilterList,
                                    contentDescription = "Filter calls",
                                    size = 42.dp,
                                    iconSize = 20.dp,
                                    onClick = { showFilterMenu = true }
                                )
                                DropdownMenu(
                                    expanded = showFilterMenu,
                                    onDismissRequest = { showFilterMenu = false },
                                    containerColor = Color(0xEE1C1C1E)
                                ) {
                                    CallFilter.entries.forEach { f ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    f.label,
                                                    color = if (f == activeFilter) FaceTimeColors.EmeraldBright else Color.White,
                                                    fontWeight = if (f == activeFilter) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            onClick = {
                                                onFilterSelected(f)
                                                showFilterMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            GlassCircleButton(
                                icon = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                size = 42.dp,
                                iconSize = 20.dp,
                                onClick = onOpenSettingsClick
                            )
                        }
                    }

                    AnimatedVisibility(visible = showSearch) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text("Search contacts or numbers", color = FaceTimeColors.LabelTertiary) },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = FaceTimeColors.CardDark,
                                unfocusedContainerColor = FaceTimeColors.CardDark,
                                focusedBorderColor = FaceTimeColors.Emerald,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        )
                    }

                    // Action pills row matching FaceTime Create Link + Quick Test Ring
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 14.dp)
                    ) {
                        QuickTopTile(
                            title = "Create Link",
                            subtitle = "Share invite",
                            icon = Icons.Rounded.Link,
                            accent = FaceTimeColors.Emerald,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val link = onCreateLinkClick()
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "Join my FaceTime Clone call: $link")
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share FaceTime Link"))
                            }
                        )
                        QuickTopTile(
                            title = "Test Ring",
                            subtitle = "Incoming UI",
                            icon = Icons.Rounded.NotificationsActive,
                            accent = FaceTimeColors.CallBlue,
                            modifier = Modifier.weight(1f),
                            onClick = onSimulateIncomingClick
                        )
                    }

                    // Helper pill for real Apple-hosted FaceTime web links
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .iosSpringClickable(scalePressed = 0.98f) {
                                onJoinLinkClick("https://facetime.apple.com")
                            }
                            .liquidGlass(RoundedCornerShape(18.dp), tint = Color(0x44222226))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Videocam,
                                contentDescription = null,
                                tint = FaceTimeColors.EmeraldBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Have an Apple FaceTime Link?",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "Join official Apple calls in Chrome / browser",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FaceTimeColors.LabelSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = "Recent Contact Posters",
                        style = MaterialTheme.typography.titleMedium,
                        color = FaceTimeColors.LabelSecondary,
                        modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
                    )
                }
            }

            if (records.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 56.dp)
                    ) {
                        Text(
                            text = "No calls match this filter",
                            style = MaterialTheme.typography.bodyLarge,
                            color = FaceTimeColors.LabelTertiary
                        )
                    }
                }
            } else {
                items(records, key = { it.id }) { record ->
                    ContactPosterCard(
                        record = record,
                        onCallClick = { onRecordClick(record) }
                    )
                }
            }
        }

        // Bottom edge fade + floating iOS 26 green "New Call" pill
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f), Color.Black)
                    )
                )
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 18.dp, top = 28.dp)
        ) {
            GlassActionPill(
                text = "New Call",
                icon = Icons.Rounded.Videocam,
                backgroundColor = FaceTimeColors.Emerald,
                onClick = onNewCallClick,
                modifier = Modifier.height(56.dp)
            )
        }
    }
}

@Composable
private fun QuickTopTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .iosSpringClickable(scalePressed = 0.96f, onClick = onClick)
            .liquidGlass(RoundedCornerShape(22.dp), tint = Color(0x5A202024))
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .background(accent.copy(alpha = 0.22f), CircleShape)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = FaceTimeColors.LabelSecondary)
        }
    }
}
