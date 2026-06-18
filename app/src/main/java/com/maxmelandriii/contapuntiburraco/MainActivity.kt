package com.maxmelandriii.contapuntiburraco

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maxmelandriii.contapuntiburraco.components.AddPointsBottomSheet
import com.maxmelandriii.contapuntiburraco.components.SettingsBottomSheet
import com.maxmelandriii.contapuntiburraco.components.VictoryDialog
import com.maxmelandriii.contapuntiburraco.ui.theme.ContaPuntiBurracoTheme
import com.maxmelandriii.contapuntiburraco.viewmodel.MainViewModel
import com.maxmelandriii.contapuntimarafone.feature.GenericVerticalLayout

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()

            ContaPuntiBurracoTheme {
                val isDark = isSystemInDarkTheme()
                val backgroundColor = if (isDark) Color.Black else Color.White

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(backgroundColor),
                    containerColor = backgroundColor,
                    floatingActionButton = {
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Tasto Impostazioni Modalità
                            SmallFloatingActionButton(
                                onClick = { viewModel.mostraMenuSheet = true },
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                shape = CircleShape
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = "Modalità")
                            }

                            // Tasto Aggiungi Punti
                            FloatingActionButton(
                                onClick = { viewModel.apriInserimentoPunti() },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.size(66.dp)
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Aggiungi Punti",
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    val currentMatch = viewModel.currentMatch

                    GenericVerticalLayout(
                        innerPadding = innerPadding,
                        players = currentMatch.players,
                        placeholders = currentMatch.placeholders,
                        onNameChanges = currentMatch.players.map { player -> { player.nomeSquad = it } },
                        onAddClick = { viewModel.apriInserimentoPunti() },
                        onUndoClick = { viewModel.onUndoClick() },
                        onMenuClick = { viewModel.mostraMenuSheet = true }
                    )

                    if (viewModel.mostraSheetPunti) {
                        AddPointsBottomSheet(
                            onDismiss = { viewModel.mostraSheetPunti = false },
                            onConfirm = { viewModel.confermaPunti() },
                            roundStates = currentMatch.roundStates,
                            playerNames = currentMatch.players.map { it.nomeSquad },
                            placeholders = currentMatch.placeholders,
                            errore = currentMatch.erroreInserimento
                        )
                    }

                    if (currentMatch.mostraPopupVittoria) {
                        val vincitore = currentMatch.players.maxBy { it.punti }
                        
                        VictoryDialog(
                            vincitore = vincitore.nomeSquad.ifEmpty { currentMatch.placeholders[currentMatch.players.indexOf(vincitore)] },
                            puntiIo = currentMatch.players[0].punti,
                            puntiTu = currentMatch.players[1].punti,
                            onReset = { viewModel.resetPartita() }
                        )
                    }

                    if (viewModel.mostraMenuSheet) {
                        SettingsBottomSheet(
                            onDismiss = { viewModel.mostraMenuSheet = false },
                            modalitaAttuale = viewModel.modalita,
                            onModalitaSelected = { viewModel.cambiaModalita(it) },
                            history = viewModel.matchHistory
                        )
                    }
                }
            }
        }
    }
}
