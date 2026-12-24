package com.iturrizaga.fairplay.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.ui.components.FloatingGlassTabBar
import com.iturrizaga.fairplay.ui.components.GlassTab
import com.iturrizaga.fairplay.ui.components.GlassTopBar
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing

enum class HomeTab(@param:StringRes val labelRes: Int, val icon: ImageVector) {
    MATCHES(R.string.ds_tab_matches, Icons.Outlined.SportsSoccer),
    PLAYERS(R.string.tab_players, Icons.Outlined.Groups),
    PROFILE(R.string.tab_profile, Icons.Outlined.Person)
}

@Composable
fun HomeScreen(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit,
    onRefreshPlayers: () -> Unit,
    onEditProfile: (() -> Unit)?,
    matches: @Composable (PaddingValues) -> Unit,
    players: @Composable (PaddingValues) -> Unit,
    profile: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            if (selected != HomeTab.MATCHES) GlassTopBar {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(selected.labelRes),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f)
                    )
                    when (selected) {
                        HomeTab.MATCHES -> Unit
                        HomeTab.PLAYERS -> IconButton(onClick = onRefreshPlayers) {
                            Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.common_refresh))
                        }
                        HomeTab.PROFILE -> IconButton(onClick = { onEditProfile?.invoke() }, enabled = onEditProfile != null) {
                            Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.profile_edit))
                        }
                    }
                }
            }
        },
        bottomBar = {
            FloatingGlassTabBar(
                tabs = HomeTab.entries.map { GlassTab(stringResource(it.labelRes), it.icon) },
                selectedIndex = selected.ordinal,
                onTabSelected = { onSelect(HomeTab.entries[it]) },
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(
                        start = ConvocadosSpacing.XLarge,
                        end = ConvocadosSpacing.XLarge,
                        bottom = ConvocadosSpacing.XSmall
                    )
            )
        }
    ) { padding ->
        when (selected) {
            HomeTab.MATCHES -> matches(padding)
            HomeTab.PLAYERS -> players(padding)
            HomeTab.PROFILE -> profile(padding)
        }
    }
}
