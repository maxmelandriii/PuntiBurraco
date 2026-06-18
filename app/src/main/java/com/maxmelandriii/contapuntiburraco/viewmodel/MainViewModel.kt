package com.maxmelandriii.contapuntiburraco.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.maxmelandriii.contapuntimarafone.domain.Player
import com.maxmelandriii.contapuntimarafone.domain.RoundDetail

class RoundTeamState {
    var terra by mutableStateOf("")
    var mano by mutableStateOf("")
    var burracoPulito by mutableIntStateOf(0)
    var burracoSemi by mutableIntStateOf(0)
    var burracoSporco by mutableIntStateOf(0)
    var presoMazzetto by mutableStateOf(true)
    var haChiuso by mutableStateOf(false)

    fun reset() {
        terra = ""
        mano = ""
        burracoPulito = 0
        burracoSemi = 0
        burracoSporco = 0
        presoMazzetto = true
        haChiuso = false
    }
}

data class PlayerPastResult(
    val name: String,
    val finalScore: Int,
    val rounds: List<RoundDetail>
)

data class PastMatch(
    val id: Long = System.currentTimeMillis(),
    val mode: Int,
    val results: List<PlayerPastResult>
)

class BurracoMatch(val mode: Int, val placeholders: List<String>) {
    val players = List(if (mode == 4) 2 else mode) { Player("") }
    val roundStates = List(if (mode == 4) 2 else mode) { RoundTeamState() }
    
    var mostraPopupVittoria by mutableStateOf(false)
    var erroreInserimento by mutableStateOf<String?>(null)

    fun resetMatch() {
        players.forEach { it.azzeraPartita() }
        mostraPopupVittoria = false
    }
}

class MainViewModel : ViewModel() {
    
    val match2 = BurracoMatch(2, listOf("Io", "Tu"))
    val match3 = BurracoMatch(3, listOf("G1", "G2", "G3"))
    val match4 = BurracoMatch(4, listOf("Noi", "Voi"))

    var modalita by mutableIntStateOf(2)
    var mostraSheetPunti by mutableStateOf(false)
    var mostraMenuSheet by mutableStateOf(false)
    
    val matchHistory = mutableStateListOf<PastMatch>()

    val currentMatch: BurracoMatch
        get() = when (modalita) {
            2 -> match2
            3 -> match3
            4 -> match4
            else -> match2
        }

    fun apriInserimentoPunti() {
        currentMatch.roundStates.forEach { it.reset() }
        currentMatch.erroreInserimento = null
        mostraSheetPunti = true
    }

    fun confermaPunti() {
        val match = currentMatch
        match.erroreInserimento = null

        // Validazione chiusura specifica per modalità
        for (i in match.roundStates.indices) {
            val state = match.roundStates[i]
            val name = match.players[i].nomeSquad.ifEmpty { match.placeholders[i] }
            val check = validaChiusura(state, name, modalita)
            if (check != null) {
                match.erroreInserimento = check
                return
            }
        }

        // Aggiunta punti
        for (i in match.roundStates.indices) {
            val state = match.roundStates[i]
            match.players[i].aggiungiPunti(
                puntiTerra = state.terra.toIntOrNull() ?: 0,
                puntiMano = state.mano.toIntOrNull() ?: 0,
                numBurracoSporco = state.burracoSporco,
                numBurracoPulito = state.burracoPulito,
                numBurracoSemi = state.burracoSemi,
                isNotMazzettoPreso = !state.presoMazzetto,
                isChiusura = state.haChiuso
            )
        }

        mostraSheetPunti = false

        // Verifica vittoria
        if (match.players.any { it.punti >= 2005 }) {
            salvaPartitaInCronologia()
            match.mostraPopupVittoria = true
        }
    }

    private fun salvaPartitaInCronologia() {
        val match = currentMatch
        val results = match.players.mapIndexed { index, player ->
            PlayerPastResult(
                name = player.nomeSquad.ifEmpty { match.placeholders[index] },
                finalScore = player.punti,
                rounds = player.cronologiaDettagliata.toList()
            )
        }
        matchHistory.add(0, PastMatch(mode = modalita, results = results))
    }

    private fun validaChiusura(state: RoundTeamState, teamName: String, mode: Int): String? {
        if (state.haChiuso) {
            if (!state.presoMazzetto) return "$teamName: Non puoi chiudere senza aver preso il mazzetto!"
            val numBurrachi = state.burracoPulito + state.burracoSemi + state.burracoSporco
            if (numBurrachi < 1) return "$teamName: Serve almeno un burraco per chiudere!"
            
            if (mode == 2) {
                val puntiMano = state.mano.toIntOrNull() ?: 0
                if (puntiMano != 0) return "$teamName: Per chiudere i punti in mano devono essere 0!"
            }
        }
        return null
    }

    fun onUndoClick() {
        currentMatch.players.forEach { it.annullaErrore() }
    }

    fun resetPartita() {
        currentMatch.resetMatch()
        mostraSheetPunti = false
    }

    fun cambiaModalita(nuovaModalita: Int) {
        modalita = nuovaModalita
        mostraMenuSheet = false
    }
}
