package com.aventure.messcores

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Identifiant du Nain Jaune parmi les jeux prédéfinis (rubrique « Cartes »). */
internal const val NAIN_JAUNE_ID = "builtin_nainjaune"

/**
 * Règles des jetons du Nain Jaune : voir la fiche de règles du jeu.
 *
 * Le plateau a cinq cases : le 10 de carreau (1 jeton), le valet de trèfle (2), la dame de pique (3), le roi de cœur (4) et le
 * 7 de carreau, le « nain jaune » (5). À chaque donne, chaque joueur mise sur chacune la valeur de la case.
 */
internal object NainJauneScoring {

    /** Valeur de chaque case du plateau, dans l'ordre : 10♦, V♣, D♠, R♥, 7♦ (le nain jaune). */
    val POT_VALUES = listOf(1, 2, 3, 4, 5)

    /** Position du nain jaune (le 7 de carreau) dans [POT_VALUES]. */
    const val NAIN_POT = 4

    /** Jetons que chaque joueur mise à chaque donne : 1 + 2 + 3 + 4 + 5. */
    val ANTE: Int = POT_VALUES.sum()

    /** Coefficient d'une carte restée en main quand c'est le 7 de carreau. */
    const val NAIN_FACTOR = 2

    /** Valeurs des jetons, de la plus grande à la plus petite : souverain (20), dixaine, quintet, unité. */
    val CHIP_VALUES = listOf(20, 10, 5, 1)

    /** Décompose [amount] en jetons : le nombre de chaque valeur de [CHIP_VALUES], le moins de jetons possible. */
    fun chipsFor(amount: Int): List<Int> {
        var left = amount.coerceAtLeast(0)
        return CHIP_VALUES.map { value -> (left / value).also { left -= it * value } }
    }

    /**
     * Gain net de chacun pour une donne : la mise (négative), les cases ramassées ([takers] : pour chaque case, le joueur qui
     * a posé sa carte, ou -1), puis le règlement de fin de donne (chaque perdant paie une carte [cardsLeft] un jeton, le double
     * pour celui qui garde le 7 de carreau, [nainHolder] ; le gagnant [winner] reçoit le tout).
     */
    fun handDeltas(players: Int, pots: List<Int>, takers: List<Int>, winner: Int, cardsLeft: List<Int>, nainHolder: Int): List<Int> {
        val deltas = MutableList(players) { -ANTE }
        takers.forEachIndexed { pot, player -> if (player in 0 until players) deltas[player] += pots.getOrElse(pot) { 0 } }
        if (winner in 0 until players) {
            for (player in 0 until players) {
                if (player == winner) continue
                val cost = cardsLeft.getOrElse(player) { 0 }.coerceAtLeast(0) * if (player == nainHolder) NAIN_FACTOR else 1
                deltas[player] -= cost
                deltas[winner] += cost
            }
        }
        return deltas
    }
}

/**
 * Une partie de Nain Jaune suivie sur le téléphone : le plateau (les jetons de chaque case, qui restent d'une donne à l'autre
 * tant que personne n'a posé la carte), la case ramassée par chacun, puis la fin de donne. Les gains de chaque donne sont
 * inscrits au tableau des scores (un tableau de jetons gagnés ou perdus).
 */
internal class NainJauneRound(val playerCount: Int, startRound: Int = 1) {

    /** Numéro de la donne en cours. */
    var roundNumber by mutableIntStateOf(startRound)
        private set

    /** Jetons posés sur chaque case du plateau (voir [NainJauneScoring.POT_VALUES]). */
    val pots = mutableStateListOf<Int>()

    /** Pour chaque case, le joueur qui a posé sa carte et la ramasse, ou -1. */
    val takers = mutableStateListOf<Int>()

    /** Cartes restées en main de chaque joueur à la fin de la donne. */
    val cardsLeft = mutableStateListOf<Int>()

    /** Le joueur qui s'est débarrassé de toutes ses cartes le premier, ou -1. */
    var winner by mutableIntStateOf(-1)

    /** Le joueur qui est resté avec le 7 de carreau, ou -1. */
    var nainHolder by mutableIntStateOf(-1)

    /** Vrai une fois la donne inscrite au tableau des scores. */
    var settled by mutableStateOf(false)
        private set

    /** Gain net de chacun pour la donne qui vient d'être inscrite. */
    val lastDeltas = mutableStateListOf<Int>()

    init {
        NainJauneScoring.POT_VALUES.forEach { pots.add(0); takers.add(-1) }
        repeat(playerCount) { cardsLeft.add(0) }
        ante()
    }

    /** Chacun mise sa part de chaque case. */
    private fun ante() {
        NainJauneScoring.POT_VALUES.forEachIndexed { pot, value -> pots[pot] = pots[pot] + value * playerCount }
    }

    /** Vrai tant qu'il y a quelque chose à perdre en quittant : une carte posée ou un gagnant choisi, donne non inscrite. */
    val inProgress: Boolean get() = !settled && (winner >= 0 || takers.any { it >= 0 })

    /** Vrai quand on peut inscrire la donne : il faut un gagnant. */
    val canSettle: Boolean get() = !settled && winner in 0 until playerCount

    /** Le joueur [player] pose la carte de la case [pot] (on touche encore le même joueur pour annuler). */
    fun take(pot: Int, player: Int) {
        if (settled || pot !in takers.indices) return
        takers[pot] = if (takers[pot] == player) -1 else player
    }

    /** Choisit le gagnant de la donne (on touche encore le même joueur pour annuler). */
    fun pickWinner(player: Int) {
        if (settled) return
        winner = if (winner == player) -1 else player
        if (winner >= 0) cardsLeft[winner] = 0
    }

    /** Modifie de [by] le nombre de cartes restées en main de [player] ; le gagnant n'en a plus aucune. */
    fun changeCardsLeft(player: Int, by: Int) {
        if (settled || player !in cardsLeft.indices || player == winner) return
        cardsLeft[player] = (cardsLeft[player] + by).coerceIn(0, MAX_CARDS_LEFT)
    }

    /** Le joueur [player] est resté avec le 7 de carreau (on touche encore le même joueur pour annuler). */
    fun pickNainHolder(player: Int) {
        if (settled || player == winner) return
        nainHolder = if (nainHolder == player) -1 else player
        if (nainHolder >= 0 && cardsLeft[nainHolder] == 0) cardsLeft[nainHolder] = 1
    }

    /** Gain net de chacun si la donne se terminait maintenant. */
    fun deltas(): List<Int> = NainJauneScoring.handDeltas(playerCount, pots, takers, winner, cardsLeft, nainHolder)

    /**
     * Inscrit la donne au tableau des scores et vide les cases ramassées ; les autres gardent leurs jetons pour la donne suivante.
     * Renvoie vrai si les points viennent d'être inscrits.
     */
    fun settle(viewModel: ScoreViewModel): Boolean {
        if (!canSettle) return false
        val result = deltas()
        if (!writeRoundPoints(viewModel, result)) return false
        lastDeltas.clear()
        lastDeltas.addAll(result)
        takers.forEachIndexed { pot, player -> if (player >= 0) pots[pot] = 0 }
        settled = true
        return true
    }

    /** Passe à la donne suivante : chacun remise, les cartes posées et le gagnant sont oubliés ; faux tant que la donne n'est pas inscrite. */
    fun nextRound(): Boolean {
        if (!settled) return false
        roundNumber++
        for (pot in takers.indices) takers[pot] = -1
        for (player in cardsLeft.indices) cardsLeft[player] = 0
        winner = -1
        nainHolder = -1
        settled = false
        ante()
        return true
    }

    companion object {
        /** Cartes qu'un joueur peut garder au plus : le jeu de 52 cartes se partage entre 3 joueurs au moins. */
        const val MAX_CARDS_LEFT = 17
    }
}
