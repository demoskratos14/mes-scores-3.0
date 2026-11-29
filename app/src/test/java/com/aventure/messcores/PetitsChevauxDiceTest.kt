package com.aventure.messcores

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Le dé 3D des petits chevaux : la bonne face vers le haut à l'arrivée, un lancer qui part du bord et s'arrête dans l'écurie. */
class PetitsChevauxDiceTest {

    /** Où la matrice [m] (colonnes par colonnes, comme Mat4) envoie le point (x, y, z). */
    private fun point(m: FloatArray, x: Float, y: Float, z: Float): FloatArray = floatArrayOf(
        m[0] * x + m[4] * y + m[8] * z + m[12],
        m[1] * x + m[5] * y + m[9] * z + m[13],
        m[2] * x + m[6] * y + m[10] * z + m[14]
    )

    /** Où elle envoie la direction (x, y, z) (sans le déplacement). */
    private fun direction(m: FloatArray, v: FloatArray): FloatArray = floatArrayOf(
        m[0] * v[0] + m[4] * v[1] + m[8] * v[2],
        m[1] * v[0] + m[5] * v[1] + m[9] * v[2],
        m[2] * v[0] + m[6] * v[1] + m[10] * v[2]
    )

    @Test
    fun deuxFacesOpposeesFontSept() {
        for ((a, b) in listOf(1 to 6, 2 to 5, 3 to 4)) {
            val na = PetitsChevauxDice.faceNormal(a)
            val nb = PetitsChevauxDice.faceNormal(b)
            for (i in 0..2) assertEquals(0f, na[i] + nb[i], 1e-6f)
        }
    }

    @Test
    fun laRotationDeFaceMetLaFaceDeLaValeurVersLeHaut() {
        for (value in 1..6) {
            val up = direction(PetitsChevauxDice.faceRotation(value), PetitsChevauxDice.faceNormal(value))
            assertEquals("valeur $value", 0f, up[0], 1e-5f)
            assertEquals("valeur $value", 1f, up[1], 1e-5f)
            assertEquals("valeur $value", 0f, up[2], 1e-5f)
        }
    }

    @Test
    fun auReposLeDeMontreLaValeurTireeVersLeHautQuelQueSoitSonOrientation() {
        for (color in 0..3) {
            for (value in 1..6) {
                for (seq in 0..8) {
                    val m = PetitsChevauxDice.pose(color, value, seq, 1f)
                    val up = direction(m, PetitsChevauxDice.faceNormal(value))
                    // Le dé est agrandi de SCALE : sa normale mesure SCALE, entièrement vers le haut.
                    assertEquals(0f, up[0], 1e-4f)
                    assertEquals(PetitsChevauxDice.SCALE, up[1], 1e-4f)
                    assertEquals(0f, up[2], 1e-4f)
                }
            }
        }
    }

    @Test
    fun auReposLeDeEstPoseDansLEcurieDuJoueur() {
        for (color in 0..3) {
            val rest = PetitsChevauxDice.restPoint(color)
            val center = point(PetitsChevauxDice.pose(color, 3, 5, 1f), 0f, PetitsChevauxDice.modelCenterY(), 0f)
            assertEquals(rest[0], center[0], 1e-5f)
            assertEquals(rest[1], center[2], 1e-5f)
            assertEquals(PetitsChevauxDice.restCenterY(), center[1], 1e-5f)
            // L'écurie est dans le coin de la couleur : jaune en haut à gauche, vert en haut à droite, bleu en bas à droite, rouge en bas à gauche.
            assertTrue(abs(rest[0]) > 0.08f && abs(rest[1]) > 0.08f)
        }
        assertTrue(PetitsChevauxDice.restPoint(0)[0] < 0f && PetitsChevauxDice.restPoint(0)[1] < 0f)
        assertTrue(PetitsChevauxDice.restPoint(1)[0] > 0f && PetitsChevauxDice.restPoint(1)[1] < 0f)
        assertTrue(PetitsChevauxDice.restPoint(2)[0] > 0f && PetitsChevauxDice.restPoint(2)[1] > 0f)
        assertTrue(PetitsChevauxDice.restPoint(3)[0] < 0f && PetitsChevauxDice.restPoint(3)[1] > 0f)
    }

    @Test
    fun auDepartLeDeEstEnDehorsDuPlateauFaceAuBrasDeSaCouleur() {
        for (color in 0..3) {
            val start = PetitsChevauxDice.startPoint(color)
            val center = point(PetitsChevauxDice.pose(color, 4, 1, 0f), 0f, PetitsChevauxDice.modelCenterY(), 0f)
            assertEquals(start[0], center[0], 1e-5f)
            assertEquals(start[1], center[2], 1e-5f)
            assertTrue("le dé part hors du plateau (15 cm de demi-côté)", abs(start[0]) + abs(start[1]) > PetitsChevauxBoard.SIZE / 2)
            // En l'air au départ.
            assertTrue(center[1] > PetitsChevauxDice.restCenterY() + 0.02f)
        }
        // Jaune à gauche, vert en haut, bleu à droite, rouge en bas.
        assertTrue(PetitsChevauxDice.startPoint(0)[0] < 0f)
        assertTrue(PetitsChevauxDice.startPoint(1)[1] < 0f)
        assertTrue(PetitsChevauxDice.startPoint(2)[0] > 0f)
        assertTrue(PetitsChevauxDice.startPoint(3)[1] > 0f)
    }

    @Test
    fun leDeNeDescendJamaisSousLePlateauEtRebondisDeMoinsEnMoinsHaut() {
        val heights = (0..100).map { i ->
            point(PetitsChevauxDice.pose(2, 5, 3, i / 100f), 0f, PetitsChevauxDice.modelCenterY(), 0f)[1]
        }
        assertTrue(heights.all { it >= PetitsChevauxDice.restCenterY() - 1e-5f })
        assertTrue(heights.take(50).max() > heights.drop(50).max())
    }

    @Test
    fun leDeTourneEnRoulantPuisSArreteDeTourner() {
        fun turn(a: Float, b: Float): Float {
            val m1 = PetitsChevauxDice.pose(1, 6, 2, a)
            val m2 = PetitsChevauxDice.pose(1, 6, 2, b)
            return (0..8).sumOf { abs(m1[it] - m2[it]).toDouble() }.toFloat()
        }
        assertTrue(turn(0.1f, 0.2f) > 0.5f)
        assertTrue(turn(0.95f, 1f) < turn(0.1f, 0.2f))
    }
}
