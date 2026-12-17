package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.NavTab
import com.example.ui.theme.BottomNavNavy
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.LavenderBright
import com.example.ui.theme.MagentaPulse
import com.example.ui.theme.SidebarNavy
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletDeep
import com.example.ui.theme.VioletGlow

@Composable
fun VioletSidebar(
    activeTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    onAddMusic: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBrush = remember {
        Brush.horizontalGradient(colors = listOf(VioletDeep, MagentaPulse))
    }

    Surface(
        modifier = modifier
            .width(220.dp)
            .fillMaxHeight(),
        shape = RoundedCornerShape(22.dp),
        color = SidebarNavy,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = VioletGlow,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = VioletGlow, fontWeight = FontWeight.Bold)) {
                            append(stringResource(R.string.brand_violet))
                        }
                    },
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.menu_section).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )

            SidebarNavButton(
                label = stringResource(R.string.nav_home),
                icon = if (activeTab == NavTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                selected = activeTab == NavTab.HOME,
                activeBrush = activeBrush,
                testTag = "sidebar_nav_home",
                onClick = { onSelectTab(NavTab.HOME) }
            )
            SidebarNavButton(
                label = stringResource(R.string.nav_songs),
                icon = if (activeTab == NavTab.SONGS) Icons.Rounded.LibraryMusic else Icons.Outlined.LibraryMusic,
                selected = activeTab == NavTab.SONGS,
                activeBrush = activeBrush,
                testTag = "sidebar_nav_songs",
                onClick = { onSelectTab(NavTab.SONGS) }
            )
            SidebarNavButton(
                label = stringResource(R.string.nav_playlists),
                icon = Icons.AutoMirrored.Rounded.QueueMusic,
                selected = activeTab == NavTab.PLAYLISTS,
                activeBrush = activeBrush,
                testTag = "sidebar_nav_playlists",
                onClick = { onSelectTab(NavTab.PLAYLISTS) }
            )
            SidebarNavButton(
                label = stringResource(R.string.nav_favorites),
                icon = if (activeTab == NavTab.FAVORITES) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                selected = activeTab == NavTab.FAVORITES,
                activeBrush = activeBrush,
                testTag = "sidebar_nav_favorites",
                onClick = { onSelectTab(NavTab.FAVORITES) }
            )

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.music_section).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )

            SidebarNavButton(
                label = stringResource(R.string.action_add_music),
                icon = Icons.Rounded.Add,
                selected = false,
                activeBrush = activeBrush,
                testTag = "sidebar_add_music",
                onClick = onAddMusic
            )
            SidebarNavButton(
                label = stringResource(R.string.action_settings),
                icon = Icons.Rounded.Settings,
                selected = false,
                activeBrush = activeBrush,
                testTag = "sidebar_settings",
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
private fun SidebarNavButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    activeBrush: Brush,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(13.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(shape)
            .then(
                if (selected) Modifier.background(activeBrush) else Modifier.background(Color.Transparent)
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) TextPrimary else TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) TextPrimary else TextSecondary
        )
    }
}

@Composable
fun VioletMobileBottomBar(
    activeTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = BottomNavNavy,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MobileNavItem(
                label = stringResource(R.string.nav_home),
                icon = if (activeTab == NavTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                selected = activeTab == NavTab.HOME,
                testTag = "bottom_nav_home",
                onClick = { onSelectTab(NavTab.HOME) },
                modifier = Modifier.weight(1f)
            )
            MobileNavItem(
                label = stringResource(R.string.nav_library),
                icon = if (activeTab == NavTab.SONGS) Icons.Rounded.LibraryMusic else Icons.Outlined.LibraryMusic,
                selected = activeTab == NavTab.SONGS,
                testTag = "bottom_nav_songs",
                onClick = { onSelectTab(NavTab.SONGS) },
                modifier = Modifier.weight(1f)
            )
            MobileNavItem(
                label = stringResource(R.string.nav_playlists),
                icon = Icons.AutoMirrored.Rounded.QueueMusic,
                selected = activeTab == NavTab.PLAYLISTS,
                testTag = "bottom_nav_playlists",
                onClick = { onSelectTab(NavTab.PLAYLISTS) },
                modifier = Modifier.weight(1f)
            )
            MobileNavItem(
                label = stringResource(R.string.nav_favorites),
                icon = if (activeTab == NavTab.FAVORITES) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                selected = activeTab == NavTab.FAVORITES,
                testTag = "bottom_nav_favorites",
                onClick = { onSelectTab(NavTab.FAVORITES) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MobileNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (selected) LavenderBright else TextSecondary
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (selected) VioletGlow.copy(alpha = 0.22f) else Color.Transparent)
                .padding(horizontal = 14.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1
        )
    }
}
