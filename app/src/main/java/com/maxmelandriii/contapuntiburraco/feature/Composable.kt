package com.maxmelandriii.contapuntiburraco.feature

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maxmelandriii.contapuntiburraco.components.PlayerCard
import com.maxmelandriii.contapuntimarafone.domain.Player

@Composable
fun TopScoreBoardRow(
    players: List<Player>,
    placeholders: List<String>,
    onNameChanges: List<(String) -> Unit>
) {
    val maxPunti = players.maxOfOrNull { it.punti } ?: 0
    val isTied = players.count { it.punti == maxPunti } > 1

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        players.forEachIndexed { index, player ->
            val isWinning = player.punti == maxPunti && !isTied && player.punti > 0
            
            PlayerCard(
                nome = player.nomeSquad,
                onNomeChange = onNameChanges[index],
                placeholderName = placeholders[index],
                punti = player.punti,
                vittoria = isWinning,
                profileImageBitmap = player.profileImageBitmap,
                profileImageUri = player.profileImageUri,
                onImageCaptured = { player.profileImageBitmap = it; player.profileImageUri = null },
                onImageSelected = { player.profileImageUri = it; player.profileImageBitmap = null },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
