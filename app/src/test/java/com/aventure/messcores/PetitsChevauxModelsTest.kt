package com.aventure.messcores

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Les modèles 3D du jeu des petits chevaux : les quatre .glb se lisent, à la bonne échelle, posés sur Y = 0. */
class PetitsChevauxModelsTest {

    private fun assetsDir(): File =
        listOf(File("src/main/assets/petitschevaux3d"), File("app/src/main/assets/petitschevaux3d")).first { it.isDirectory }

    private fun mesh(model: String): Mesh3D = GlbParser.parse(File(assetsDir(), "$model.glb").readBytes())

    @Test
    fun lePlateauCompletFaitTroisCentsMillimetresEtPorteSesCouleurs() {
        val m = mesh("plateau")
        assertEquals(12000, m.triangleCount)
        // 300 x 300 mm, 3 mm d'épaisseur, centré sur l'origine, motif vers +Y.
        assertEquals(-0.15f, m.minX, 1e-4f)
        assertEquals(0.15f, m.maxX, 1e-4f)
        assertEquals(-0.15f, m.minZ, 1e-4f)
        assertEquals(0.15f, m.maxZ, 1e-4f)
        assertEquals(0f, m.minY, 1e-5f)
        assertEquals(0.003f, m.maxY, 1e-5f)
        assertNotNull(m.colors)
    }

    @Test
    fun leDeFaitQuinzeMillimetresAvecSesCouleurs() {
        val m = mesh("de")
        assertEquals(1200, m.triangleCount)
        assertEquals(0f, m.minY, 1e-5f)
        assertEquals(0.015f, m.maxY, 1e-4f)
        assertEquals(-0.0075f, m.minX, 1e-4f)
        assertEquals(0.0075f, m.maxX, 1e-4f)
        assertNotNull(m.colors)
    }

    @Test
    fun lePionTientDansUneCaseEtRegardeVersPlusZ() {
        val m = mesh("pion")
        assertEquals(5000, m.triangleCount)
        assertEquals(0f, m.minY, 1e-5f)
        assertEquals(0.0216f, m.maxY, 3e-4f)
        // Une case fait 15 mm : la base du pion doit y tenir.
        assertTrue(m.maxX - m.minX < 0.015f)
        assertTrue(m.maxZ - m.minZ < 0.015f)
        // Le museau dépasse du côté +Z.
        assertTrue(m.maxZ > -m.minZ)
        // Le pion est gris : c'est la matière du joueur qui le colore.
        assertNull(m.colors)
    }

    @Test
    fun leTropheeDuGagnantEstUnePlaqueMince() {
        val m = mesh("podium")
        assertEquals(20, m.triangleCount)
        assertEquals(0f, m.minY, 1e-5f)
        assertEquals(0.0012f, m.maxY, 1e-4f)
    }

    @Test
    fun lePoidTotalResteLegerPourLeMoteurLogiciel() {
        val total = listOf("plateau", "de", "pion", "podium").sumOf { mesh(it).triangleCount }
        assertTrue("trop de triangles : $total", total <= 20000)
    }
}
