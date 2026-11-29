package com.aventure.messcores

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** La caméra du plateau 3D des petits chevaux : où tombent les points du plateau à l'écran, et quel pion un doigt touche. */
class PetitsChevauxViewTest {

    private val width = 1200f
    private val height = width / PetitsChevauxCamera.VIEW_RATIO

    private fun camera(yaw: Float): Camera3D = Camera3D().also { PetitsChevauxCamera.place(it, yaw) }

    @Test
    fun leCentreDuPlateauEstAuCentreDeLaVue() {
        val p = PetitsChevauxCamera.project(camera(0f), 0f, 0.004f, 0f, width, height)!!
        assertEquals(width / 2, p[0], 0.5f)
        assertEquals(height / 2, p[1], 0.5f)
    }

    @Test
    fun legerementDeFaceLaDroiteDuPlateauEstADroiteEtLeProcheEstEnBas() {
        val cam = camera(0f)
        val right = PetitsChevauxCamera.project(cam, 0.1f, 0.003f, 0f, width, height)!!
        val near = PetitsChevauxCamera.project(cam, 0f, 0.003f, 0.1f, width, height)!!
        val far = PetitsChevauxCamera.project(cam, 0f, 0.003f, -0.1f, width, height)!!
        assertTrue(right[0] > width / 2)
        assertTrue(near[1] > far[1])
        assertEquals(width / 2, near[0], 0.5f)
    }

    @Test
    fun lePlateauTientEnEntierQuandOnLeRegardeDeFace() {
        for (yaw in listOf(0f, 90f, 180f, -90f)) {
            val cam = camera(yaw)
            for (x in listOf(-0.15f, 0.15f)) {
                for (z in listOf(-0.15f, 0.15f)) {
                    val p = PetitsChevauxCamera.project(cam, x, 0.003f, z, width, height)!!
                    assertTrue("coin ($x, $z) à $yaw degrés : ${p[0]}, ${p[1]}", p[0] in 0f..width && p[1] in 0f..height)
                }
            }
        }
    }

    @Test
    fun chaqueCouleurVoitLaCaseDeFinDeSonBrasAuMilieuEnBas() {
        // yawFor tourne le plateau pour que le bras de la couleur soit face à la caméra : la case qui précède son départ,
        // au bout du bras, est alors la plus proche, au milieu de la largeur.
        for (color in 0..3) {
            val end = PetitsChevauxBoard.ringXZ(color * PetitsChevaux.SPACING - 1)
            val p = PetitsChevauxCamera.project(camera(PetitsChevauxCamera.yawFor(color)), end[0], 0.003f, end[1], width, height)!!
            assertEquals("couleur $color", width / 2, p[0], 1f)
            assertTrue("couleur $color : ${p[1]}", p[1] > height / 2)
        }
    }

    @Test
    fun unPointDerriereLaCameraNEstPasProjete() {
        assertNull(PetitsChevauxCamera.project(camera(0f), 0f, 0.3f, 2f, width, height))
        assertNotNull(PetitsChevauxCamera.project(camera(0f), 0f, 0f, 0f, width, height))
    }

    @Test
    fun leDoigtToucheLePionLePlusProcheDansLaLimiteDuRayon() {
        val points = listOf(floatArrayOf(100f, 100f), null, floatArrayOf(300f, 100f))
        assertEquals(0, PetitsChevauxCamera.nearest(points, 110f, 95f, 50f))
        assertEquals(2, PetitsChevauxCamera.nearest(points, 280f, 120f, 50f))
        assertEquals(-1, PetitsChevauxCamera.nearest(points, 200f, 300f, 50f))
        assertEquals(-1, PetitsChevauxCamera.nearest(emptyList(), 0f, 0f, 50f))
    }

    @Test
    fun leZoomRapprocheOuEloigneLaCameraDansSesLimites() {
        val normal = camera(0f)
        val zoomed = Camera3D().also { PetitsChevauxCamera.place(it, 0f, 2f) }
        val a = PetitsChevauxCamera.project(normal, 0.1f, 0.003f, 0f, width, height)!!
        val b = PetitsChevauxCamera.project(zoomed, 0.1f, 0.003f, 0f, width, height)!!
        assertTrue(abs(b[0] - width / 2) > abs(a[0] - width / 2) * 1.5f)
        // Au-delà des limites, la caméra ne bouge plus.
        val tooFar = Camera3D().also { PetitsChevauxCamera.place(it, 0f, 0.01f) }
        val farLimit = Camera3D().also { PetitsChevauxCamera.place(it, 0f, PetitsChevauxCamera.MIN_ZOOM) }
        assertEquals(farLimit.eyeY, tooFar.eyeY, 1e-5f)
        val tooClose = Camera3D().also { PetitsChevauxCamera.place(it, 0f, 100f) }
        val closeLimit = Camera3D().also { PetitsChevauxCamera.place(it, 0f, PetitsChevauxCamera.MAX_ZOOM) }
        assertEquals(closeLimit.eyeY, tooClose.eyeY, 1e-5f)
    }

    @Test
    fun lesCouleursOntChacuneUnLacetDifferent() {
        assertEquals(4, (0..3).map { PetitsChevauxCamera.yawFor(it) }.toSet().size)
    }
}
