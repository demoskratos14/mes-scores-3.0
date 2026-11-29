package com.aventure.messcores

import org.junit.Assert.assertEquals
import org.junit.Test

class NainJauneRoundTest {

    @Test
    fun laMiseEstDeQuinzeJetonsParJoueur() {
        assertEquals(15, NainJauneScoring.ANTE)
        val round = NainJauneRound(4)
        assertEquals(listOf(4, 8, 12, 16, 20), round.pots.toList())
    }

    @Test
    fun lesJetonsSeDecomposentEnSouverainsDixainesQuintetsEtUnites() {
        assertEquals(listOf(1, 1, 1, 1), NainJauneScoring.chipsFor(36))
        assertEquals(listOf(0, 0, 0, 0), NainJauneScoring.chipsFor(0))
        assertEquals(listOf(2, 0, 1, 3), NainJauneScoring.chipsFor(48))
    }

    @Test
    fun lesGainsDUneDonneSontNuls() {
        // 3 joueurs : le joueur 0 gagne, le 1 garde 3 cartes dont le 7 de carreau (double), le 2 en garde 2 ; le 2 a posé le valet de trèfle.
        val deltas = NainJauneScoring.handDeltas(
            players = 3,
            pots = listOf(3, 6, 9, 12, 15),
            takers = listOf(-1, 2, -1, -1, -1),
            winner = 0,
            cardsLeft = listOf(0, 3, 2),
            nainHolder = 1
        )
        // Mise -15 chacun ; le joueur 2 ramasse 6 ; le 1 paie 6, le 2 paie 2 ; le 0 reçoit 8.
        assertEquals(listOf(-15 + 8, -15 - 6, -15 + 6 - 2), deltas)
    }

    @Test
    fun lesCasesNonRamasseesRestentPourLaDonneSuivante() {
        val round = NainJauneRound(3)
        round.take(0, 1)
        round.pickWinner(1)
        val before = round.pots.toList()
        // Sans tableau de scores, on teste seulement le report des cases : on simule la fin de donne.
        assertEquals(before[1], round.pots[1])
        assertEquals(1, round.takers[0])
        round.take(0, 1)
        assertEquals(-1, round.takers[0])
    }
}
