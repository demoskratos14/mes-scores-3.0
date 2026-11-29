package com.aventure.messcores

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Le jeu des petits chevaux : règles (`PetitsChevauxGame`) et places des pions sur le plateau 3D (`PetitsChevauxBoard`). */
class PetitsChevauxTest {

    private val home = PetitsChevaux.HOME
    private val goal = PetitsChevaux.GOAL

    /** Deux joueurs : le jaune (place 0) et le bleu (place 1). */
    private fun twoPlayers(): PetitsChevauxGame = PetitsChevauxGame.start(listOf(0, 2))!!

    /** La même partie avec le pion [pawn] de la place [seat] à la progression [progress]. */
    private fun PetitsChevauxGame.placed(seat: Int, pawn: Int, progress: Int): PetitsChevauxGame {
        val list = positions.toMutableList()
        list[seat * PetitsChevaux.PAWNS + pawn] = progress
        return copy(positions = list)
    }

    // ---------- Départ ----------

    @Test
    fun unePartieCommenceAvecTousLesPionsALEcurie() {
        val g = twoPlayers()
        assertEquals(8, g.positions.size)
        assertTrue(g.positions.all { it == home })
        assertEquals(0, g.turn)
        assertTrue(g.canRoll)
        assertFalse(g.isOver)
        assertEquals(-1, g.winner)
    }

    @Test
    fun lesCouleursDeLaPartieDoiventEtreValides() {
        assertNull(PetitsChevauxGame.start(listOf(0)))
        assertNull(PetitsChevauxGame.start(listOf(0, 0)))
        assertNull(PetitsChevauxGame.start(listOf(0, 4)))
        assertNull(PetitsChevauxGame.start(listOf(0, 1, 2, 3, 0)))
        assertNull(PetitsChevauxGame.start(listOf(0, 2), PetitsChevauxRules(triesWhenAllHome = 0)))
        assertEquals(listOf(0, 2), PetitsChevaux.defaultColors(2))
        assertEquals(listOf(0, 1, 2), PetitsChevaux.defaultColors(3))
        assertEquals(listOf(0, 1, 2, 3), PetitsChevaux.defaultColors(4))
    }

    @Test
    fun chaqueCouleurDemarreSurSaCaseEtEntreDansSonEscalierApresLaCaseQuiPrecedeSonDepart() {
        assertEquals(0, PetitsChevaux.ringSquare(0, 0))
        assertEquals(14, PetitsChevaux.ringSquare(1, 0))
        assertEquals(28, PetitsChevaux.ringSquare(2, 0))
        assertEquals(42, PetitsChevaux.ringSquare(3, 0))
        assertEquals(55, PetitsChevaux.ringSquare(0, 55))
        assertEquals(41, PetitsChevaux.ringSquare(3, 55))
        assertNull(PetitsChevaux.ringSquare(2, home))
        assertNull(PetitsChevaux.ringSquare(2, PetitsChevaux.RING))
        assertNull(PetitsChevaux.ringSquare(2, goal))
    }

    // ---------- Lancers ----------

    @Test
    fun sansSixOnNeSortPasEtOnRelanceTroisFoisAvantDePasser() {
        val first = twoPlayers().roll(3)!!
        assertEquals(PetitsChevauxRollOutcome.RETRY, first.outcome)
        assertEquals(0, first.game.turn)
        assertEquals(1, first.game.tries)
        assertTrue(first.game.canRoll)
        val second = first.game.roll(4)!!
        assertEquals(PetitsChevauxRollOutcome.RETRY, second.outcome)
        assertEquals(2, second.game.tries)
        val third = second.game.roll(5)!!
        assertEquals(PetitsChevauxRollOutcome.PASS, third.outcome)
        assertEquals(1, third.game.turn)
        assertEquals(0, third.game.tries)
    }

    @Test
    fun unSixSortUnPionSurSaCaseDeDepartEtFaitRejouer() {
        val roll = twoPlayers().roll(6)!!
        assertEquals(PetitsChevauxRollOutcome.CHOOSE, roll.outcome)
        assertEquals(listOf(0, 1, 2, 3), roll.legal)
        val move = roll.game.move(0)!!
        assertEquals(home, move.from)
        assertEquals(0, move.to)
        assertTrue(move.extraTurn)
        assertEquals(0, move.game.turn)
        assertEquals(0, move.game.dice)
        assertEquals(1, move.game.sixes)
        // Le pion sorti avance avec les autres dés ; les pions de l'écurie ne bougent qu'avec un 6.
        val next = move.game.roll(4)!!
        assertEquals(listOf(0), next.legal)
        val played = next.game.move(0)!!
        assertEquals(4, played.game.positionOf(0, 0))
        assertFalse(played.extraTurn)
        assertEquals(1, played.game.turn)
    }

    @Test
    fun sansLaRegleDuSixTousLesDesSortentUnPion() {
        val g = PetitsChevauxGame.start(listOf(0, 2), PetitsChevauxRules(sixToExit = false))!!
        val roll = g.roll(2)!!
        assertEquals(PetitsChevauxRollOutcome.CHOOSE, roll.outcome)
        assertEquals(0, roll.game.move(1)!!.to)
    }

    @Test
    fun troisSixDeSuiteFontPerdreLeCoup() {
        var g = twoPlayers().placed(0, 0, 10)
        for (expected in listOf(16, 22)) {
            val roll = g.roll(6)!!
            assertEquals(PetitsChevauxRollOutcome.CHOOSE, roll.outcome)
            g = roll.game.move(0)!!.game
            assertEquals(expected, g.positionOf(0, 0))
            assertEquals(0, g.turn)
        }
        val third = g.roll(6)!!
        assertEquals(PetitsChevauxRollOutcome.THREE_SIXES, third.outcome)
        assertEquals(1, third.game.turn)
        assertEquals(22, third.game.positionOf(0, 0))
        assertEquals(0, third.game.sixes)
    }

    @Test
    fun uneValeurHorsDeUnASixOuUnDeDejaTireNeSontPasAcceptes() {
        val g = twoPlayers()
        assertNull(g.roll(0))
        assertNull(g.roll(7))
        val rolled = g.roll(6)!!.game
        assertNull(rolled.roll(3))
        assertNull(g.move(0))
    }

    // ---------- Coups ----------

    @Test
    fun unPionQuiSePoseSurUnAdversaireLeRenvoieALEcurie() {
        // Le jaune à 26 avance de 2 : il tombe sur la case 28, départ du bleu, où se trouve un pion bleu.
        val g = twoPlayers().placed(0, 0, 26).placed(1, 0, 0).copy(dice = 2)
        val move = g.move(0)!!
        assertEquals(listOf(1 to 0), move.captured)
        assertEquals(home, move.game.positionOf(1, 0))
        assertEquals(28, move.game.positionOf(0, 0))
        assertEquals(1, move.game.turn)
    }

    @Test
    fun unPionQuiSortDeLEcuriePrendCeluiQuiOccupeSaCaseDeDepart() {
        // Le pion bleu à 28 est sur la case 0, départ du jaune.
        val g = twoPlayers().placed(1, 0, 28).copy(dice = 6)
        val move = g.move(0)!!
        assertEquals(0, move.to)
        assertEquals(listOf(1 to 0), move.captured)
        assertEquals(home, move.game.positionOf(1, 0))
    }

    @Test
    fun lesPionsDUnMemeJoueurPeuventSeRejoindreSansSeCapturer() {
        val g = twoPlayers().placed(0, 0, 10).placed(0, 1, 8).copy(dice = 2)
        val move = g.move(1)!!
        assertTrue(move.captured.isEmpty())
        assertEquals(10, move.game.positionOf(0, 0))
        assertEquals(10, move.game.positionOf(0, 1))
    }

    @Test
    fun leCentreSeJoueAuPointJuste() {
        val g = twoPlayers().placed(0, 0, 60).copy(dice = 3)
        assertTrue(g.legalPawns().isEmpty())
        assertNull(g.move(0))
        val exact = g.copy(dice = 2)
        assertEquals(listOf(0), exact.legalPawns())
        val move = exact.move(0)!!
        assertEquals(goal, move.to)
        assertTrue(move.reachedGoal)
        assertFalse(move.finishedSeat)
    }

    @Test
    fun unPionNeJoueQueSiLeDeLePermet() {
        val g = twoPlayers().placed(0, 0, 10).copy(dice = 3)
        assertNull(g.move(1))
        assertNull(g.move(4))
        assertNull(g.move(-1))
        assertEquals(13, g.move(0)!!.to)
        // Sans dé tiré, aucun pion ne joue.
        assertTrue(twoPlayers().legalPawns().isEmpty())
    }

    @Test
    fun leMemeJoueurRejoueApresUnSixMaisPasApresUnAutreDe() {
        val g = twoPlayers().placed(0, 0, 10)
        val six = g.copy(dice = 6).move(0)!!
        assertTrue(six.extraTurn)
        assertEquals(0, six.game.turn)
        val five = g.copy(dice = 5).move(0)!!
        assertFalse(five.extraTurn)
        assertEquals(1, five.game.turn)
        val noExtra = PetitsChevauxGame.start(listOf(0, 2), PetitsChevauxRules(extraTurnOnSix = false))!!
            .placed(0, 0, 10).copy(dice = 6).move(0)!!
        assertEquals(1, noExtra.game.turn)
    }

    // ---------- Fin de partie ----------

    @Test
    fun quandUnJoueurAFiniLaPartieSeTermineAVecDeuxJoueurs() {
        var g = twoPlayers()
        for (p in 0 until 3) g = g.placed(0, p, goal)
        g = g.placed(0, 3, 60).copy(dice = 2)
        val move = g.move(3)!!
        assertTrue(move.finishedSeat)
        assertEquals(listOf(0, 1), move.game.ranking)
        assertTrue(move.game.isOver)
        assertEquals(0, move.game.winner)
        assertNull(move.game.roll(3))
    }

    @Test
    fun lesJoueursSontClassesDansLOrdreDArriveeEtLeDernierSeTrouveTout() {
        val colors = listOf(0, 1, 2)
        var g = PetitsChevauxGame.start(colors)!!
        for (p in 0 until 3) g = g.placed(0, p, goal)
        g = g.placed(0, 3, 60).copy(dice = 2)
        val first = g.move(3)!!
        assertEquals(listOf(0), first.game.ranking)
        assertFalse(first.game.isOver)
        assertEquals(1, first.game.turn)
        // La place 1 finit à son tour : la place 2 est classée dernière toute seule.
        var h = first.game
        for (p in 0 until 3) h = h.placed(1, p, goal)
        h = h.placed(1, 3, 61).copy(dice = 1)
        val second = h.move(3)!!
        assertEquals(listOf(0, 1, 2), second.game.ranking)
        assertTrue(second.game.isOver)
    }

    @Test
    fun unJoueurQuiAFiniEstSauteAuTourSuivant() {
        var g = PetitsChevauxGame.start(listOf(0, 1, 2))!!
        for (p in 0 until 4) g = g.placed(0, p, goal)
        g = g.copy(ranking = listOf(0), turn = 2, tries = 2)
        // Le dernier essai de la place 2 (tout à l'écurie) rate : le tour passe à la place 1, pas à la place 0 qui a fini.
        val roll = g.roll(3)!!
        assertEquals(PetitsChevauxRollOutcome.PASS, roll.outcome)
        assertEquals(1, roll.game.turn)
    }

    // ---------- Joueur de l'appli ----------

    @Test
    fun leJoueurDeLAppliPrendUnAdversaireDeSaisie() {
        val g = twoPlayers().placed(0, 0, 26).placed(0, 1, 40).placed(1, 0, 0).copy(dice = 2)
        assertEquals(0, g.suggestedPawn())
    }

    @Test
    fun leJoueurDeLAppliPrefereArriverAuCentrePuisSortirPuisAvancerLePlusLoin() {
        val finish = twoPlayers().placed(0, 0, 60).placed(0, 1, 10).copy(dice = 2)
        assertEquals(0, finish.suggestedPawn())
        val exit = twoPlayers().placed(0, 0, 10).copy(dice = 6)
        assertEquals(1, exit.suggestedPawn())
        val far = twoPlayers().placed(0, 0, 10).placed(0, 1, 30).copy(dice = 3)
        assertEquals(1, far.suggestedPawn())
        assertNull(twoPlayers().suggestedPawn())
    }

    // ---------- Sauvegarde ----------

    @Test
    fun laSauvegardeRendLaMemePartie() {
        val g = PetitsChevauxGame.start(listOf(0, 1, 3), PetitsChevauxRules(threeSixesLose = false, triesWhenAllHome = 2))!!
            .placed(0, 0, 12).placed(1, 2, 58).placed(2, 3, goal).copy(turn = 1, dice = 4, sixes = 1, tries = 1)
        val restored = PetitsChevauxGame.restore(g.save())
        assertNotNull(restored)
        assertEquals(g, restored)
    }

    @Test
    fun uneSauvegardeAbimeeEstRefusee() {
        val saved = twoPlayers().save()
        assertNull(PetitsChevauxGame.restore(emptyList()))
        assertNull(PetitsChevauxGame.restore(saved.dropLast(1)))
        assertNull(PetitsChevauxGame.restore(saved + 0))
        val badPosition = saved.toMutableList()
        badPosition[3] = goal + 1
        assertNull(PetitsChevauxGame.restore(badPosition))
        val sameColor = saved.toMutableList()
        sameColor[2] = sameColor[1]
        assertNull(PetitsChevauxGame.restore(sameColor))
        assertNotNull(PetitsChevauxGame.restore(saved))
    }

    // ---------- Parties au hasard ----------

    private fun playRandomGame(colors: List<Int>, seed: Int): PetitsChevauxGame {
        val random = Random(seed)
        var g = PetitsChevauxGame.start(colors)!!
        var steps = 0
        while (!g.isOver) {
            steps++
            assertTrue("partie trop longue", steps < 100000)
            val roll = g.roll(random.nextInt(1, 7))!!
            g = roll.game
            if (roll.outcome == PetitsChevauxRollOutcome.CHOOSE) {
                val pawn = roll.legal[random.nextInt(roll.legal.size)]
                g = g.move(pawn)!!.game
            }
            // Une case du chemin n'est jamais occupée par deux couleurs, et chaque progression reste permise.
            for (square in 0 until PetitsChevaux.RING) {
                assertTrue(g.pawnsOnRingSquare(square).map { it.first }.toSet().size <= 1)
            }
            assertTrue(g.positions.all { it in home..goal })
        }
        return g
    }

    @Test
    fun desPartiesAuHasardSeTerminentEtClassentTousLesJoueurs() {
        for (players in 2..4) {
            for (seed in 0 until 8) {
                val g = playRandomGame(PetitsChevaux.defaultColors(players), seed)
                assertEquals((0 until players).toList(), g.ranking.sorted())
                assertTrue(g.isFinished(g.winner))
            }
        }
    }

    // ---------- Plateau 3D ----------

    private fun near(expected: Float, actual: Float) = assertTrue("$expected / $actual", abs(expected - actual) < 1e-5f)

    private fun distance(a: FloatArray, b: FloatArray): Float = hypot(a[0] - b[0], a[1] - b[1])

    @Test
    fun lesCasesDeDepartSontAuBonEndroitDuPlateau() {
        val expected = listOf(
            0 to floatArrayOf(-0.13f, -0.022f),
            14 to floatArrayOf(0.022f, -0.13f),
            28 to floatArrayOf(0.13f, 0.022f),
            42 to floatArrayOf(-0.022f, 0.13f)
        )
        for ((square, xz) in expected) {
            val got = PetitsChevauxBoard.ringXZ(square)
            near(xz[0], got[0])
            near(xz[1], got[1])
        }
        // La case 55 est la case de fin du jaune, au bout de son escalier.
        val end = PetitsChevauxBoard.ringXZ(55)
        near(-0.13f, end[0])
        near(0f, end[1])
    }

    @Test
    fun deuxCasesVoisinesDuCheminSontAMoinsDeDeuxCentimetres() {
        for (i in 0 until PetitsChevaux.RING) {
            val d = distance(PetitsChevauxBoard.ringXZ(i), PetitsChevauxBoard.ringXZ(i + 1))
            assertTrue("cases $i et ${i + 1} : $d", d > 0.017f && d < 0.023f)
        }
    }

    @Test
    fun leParcoursDUnPionSuitLeCheminPuisSonEscalierJusquAuCentre() {
        for (color in 0..3) {
            for (progress in 0 until goal) {
                val a = PetitsChevauxBoard.position(color, progress, 0)
                val b = PetitsChevauxBoard.position(color, progress + 1, 0)
                val d = distance(a, b)
                // Un pas fait environ 2 cm ; le dernier, vers le centre, est un peu plus court ou plus long selon la place.
                assertTrue("couleur $color, de $progress à ${progress + 1} : $d", d > 0.003f && d < 0.03f)
            }
        }
    }

    @Test
    fun leDernierPasDuCheminEntreDansLEscalierDeLaCouleur() {
        // Le jaune finit à gauche, le vert en haut, le bleu à droite, le rouge en bas.
        val ends = listOf(
            floatArrayOf(-0.112f, 0f), floatArrayOf(0f, -0.112f), floatArrayOf(0.112f, 0f), floatArrayOf(0f, 0.112f)
        )
        for (color in 0..3) {
            val first = PetitsChevauxBoard.position(color, PetitsChevaux.RING, 0)
            near(ends[color][0], first[0])
            near(ends[color][1], first[1])
        }
    }

    @Test
    fun lEcurieDeChaqueCouleurEstDansSonCoin() {
        // Jaune en haut à gauche, vert en haut à droite, bleu en bas à droite, rouge en bas à gauche.
        val signs = listOf(-1 to -1, 1 to -1, 1 to 1, -1 to 1)
        for (color in 0..3) {
            val seen = HashSet<String>()
            for (pawn in 0 until PetitsChevaux.PAWNS) {
                val xz = PetitsChevauxBoard.position(color, home, pawn)
                assertTrue(xz[0] * signs[color].first > 0.04f)
                assertTrue(xz[1] * signs[color].second > 0.04f)
                seen.add("${xz[0]},${xz[1]}")
            }
            assertEquals(PetitsChevaux.PAWNS, seen.size)
        }
    }

    @Test
    fun lesPionsArrivesAuCentreNeSeChevauchentPas() {
        val seen = HashSet<String>()
        for (pawn in 0 until PetitsChevaux.PAWNS) {
            val xz = PetitsChevauxBoard.position(0, goal, pawn)
            assertTrue(abs(xz[0]) < 0.01f && abs(xz[1]) < 0.01f)
            seen.add("${xz[0]},${xz[1]}")
        }
        assertEquals(PetitsChevaux.PAWNS, seen.size)
    }
}
