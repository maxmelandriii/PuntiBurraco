package com.maxmelandriii.contapuntimarafone.domain

import androidx.compose.runtime.mutableStateListOf

data class RoundDetail(
    val bonus: Int,
    val carte: Int,
    val totaleMano: Int
)

interface Squadra {
    val nome: String
    val punti: Int

    val prevPunti: Int

    val cronologiaPunti: MutableList<Int>
    val cronologiaDettagliata: MutableList<RoundDetail>
    fun aggiungiPunti(
        puntiTerra: Int,
        puntiMano: Int,
        numBurracoSporco: Int,
        numBurracoPulito: Int,
        numBurracoSemi: Int,
        isNotMazzettoPreso: Boolean,
        isChiusura: Boolean
    )
    fun annullaErrore()
    fun azzeraPartita()

    fun setPoint(newPoint: Int){
    }
}
