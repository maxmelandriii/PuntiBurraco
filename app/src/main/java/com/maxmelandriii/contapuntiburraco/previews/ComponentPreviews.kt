package com.maxmelandriii.contapuntiburraco.previews

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.maxmelandriii.contapuntiburraco.components.PlayerCard
import com.maxmelandriii.contapuntiburraco.ui.theme.ContaPuntiBurracoTheme

@Preview(showBackground = true, name = "PlayerCard Preview")
@Composable
fun PlayerCardPreview() {
    var nome by remember { mutableStateOf("Squadra 1") }
    ContaPuntiBurracoTheme {
        Surface {
            Box(modifier = Modifier.padding(16.dp).width(200.dp)) {
                PlayerCard(
                    nome = nome,
                    onNomeChange = { nome = it },
                    placeholderName = "Giocatore 1",
                    punti = 1250,
                    vittoria = true,
                    profileImageBitmap = null,
                    profileImageUri = null,
                    onImageCaptured = {},
                    onImageSelected = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "PlayerCard Sconfitta Preview")
@Composable
fun PlayerCardLossPreview() {
    ContaPuntiBurracoTheme {
        Surface {
            Box(modifier = Modifier.padding(16.dp).width(200.dp)) {
                PlayerCard(
                    nome = "Squadra 2",
                    onNomeChange = {},
                    placeholderName = "Giocatore 2",
                    punti = 850,
                    vittoria = false,
                    profileImageBitmap = null,
                    profileImageUri = null,
                    onImageCaptured = {},
                    onImageSelected = {}
                )
            }
        }
    }
}
