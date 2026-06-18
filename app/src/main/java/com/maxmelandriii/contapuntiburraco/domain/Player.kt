package com.maxmelandriii.contapuntimarafone.domain

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class Player(override val nome: String) : Squadra {
    override var punti by mutableIntStateOf(0)
        private set

    override var prevPunti by mutableIntStateOf(0)
        private set

    override val cronologiaPunti: MutableList<Int> = mutableStateListOf()
    override val cronologiaDettagliata: MutableList<RoundDetail> = mutableStateListOf()

    var nomeSquad by mutableStateOf(nome)

    var profileImageBitmap by mutableStateOf<Bitmap?>(null)
    var profileImageUri by mutableStateOf<Uri?>(null)

    override fun aggiungiPunti(
        puntiTerra: Int,
        puntiMano: Int,
        numBurracoSporco: Int,
        numBurracoPulito: Int,
        numBurracoSemi: Int,
        isNotMazzettoPreso: Boolean,
        isChiusura: Boolean
    ) {
        prevPunti = punti
        cronologiaPunti.add(punti)

        val bonus = (100 * numBurracoSporco + 200 * numBurracoPulito + 150 * numBurracoSemi) +
                (if (isChiusura) 100 else 0) - (if (isNotMazzettoPreso) 100 else 0)
        val carte = puntiTerra - puntiMano
        val totaleMano = bonus + carte

        cronologiaDettagliata.add(RoundDetail(bonus, carte, totaleMano))
        punti += totaleMano
    }

    override fun annullaErrore() {
        punti = prevPunti
    }

    override fun azzeraPartita() {
        punti = 0
        cronologiaPunti.clear()
    }

    override fun setPoint(newPoint: Int) {
        punti = newPoint
    }
}