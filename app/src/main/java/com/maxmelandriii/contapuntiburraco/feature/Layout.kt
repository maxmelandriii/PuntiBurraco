package com.maxmelandriii.contapuntimarafone.feature

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxmelandriii.contapuntiburraco.components.MatchHistory
import com.maxmelandriii.contapuntiburraco.feature.TopScoreBoardRow
import com.maxmelandriii.contapuntimarafone.domain.Player

@Composable
fun GenericVerticalLayout(
    innerPadding: PaddingValues,
    players: List<Player>,
    placeholders: List<String>,
    onNameChanges: List<(String) -> Unit>,
    onAddClick: () -> Unit,
    onUndoClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .padding(
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 8.dp
            )
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        TopScoreBoardRow(
            players = players,
            placeholders = placeholders,
            onNameChanges = onNameChanges
        )

        Spacer(modifier = Modifier.height(16.dp))

        MatchHistory(players = players)
    }
}
