package com.aventure.messcores

import android.content.res.AssetManager
import java.io.IOException
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt
import kotlin.math.tan

/** Les modèles 3D des petits chevaux (`assets/petitschevaux3d`), chargés une fois et gardés en mémoire. */
internal object PetitsChevauxModels {
    private const val DIR = "petitschevaux3d"
    private val cache = HashMap<String, Mesh3D>()
    private val failed = HashSet<String>()

    /** Le maillage du modèle [model] (nom sans extension : plateau, pion, de, podium), ou null si le fichier manque ou est illisible. */
    @Synchronized
    fun mesh(assets: AssetManager, model: String): Mesh3D? {
        cache[model]?.let { return it }
        if (model in failed) return null
        val loaded = try {
            assets.open("$DIR/$model.glb").use { GlbParser.parse(it.readBytes()) }
        } catch (_: IOException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
        if (loaded == null) failed.add(model) else cache[model] = loaded
        return loaded
    }
}

/** La caméra qui regarde le plateau, et le calcul qui retrouve le pion que le doigt a touché. */
internal object PetitsChevauxCamera {
    /** Hauteur de la vue au-dessus du plateau (degrés). */
    const val PITCH = 52f

    /** Distance de la caméra au plateau (mètres) : le plateau de 30 cm tient en entier dans une vue de rapport [VIEW_RATIO] quand on le regarde de face. */
    const val DISTANCE = 0.68f

    /** Rapport largeur / hauteur de la vue du plateau. */
    const val VIEW_RATIO = 1.2f

    private const val TARGET_Y = 0.004f

    /** Limites du zoom (1 : la vue d'ensemble) : on rapproche la caméra jusqu'à [MAX_ZOOM] fois, on l'éloigne jusqu'à [MIN_ZOOM]. */
    const val MIN_ZOOM = 0.6f
    const val MAX_ZOOM = 2.5f

    /** Le lacet (degrés) qui met le bras de la couleur [color] (0 jaune à gauche, 1 vert en haut, 2 bleu à droite, 3 rouge en bas) face à la caméra. */
    fun yawFor(color: Int): Float = when (color) {
        0 -> -90f
        1 -> 180f
        2 -> 90f
        else -> 0f
    }

    /** Place la caméra autour du plateau, tournée de [yaw] degrés, plus ou moins près selon [zoom]. */
    fun place(camera: Camera3D, yaw: Float, zoom: Float = 1f) {
        camera.orbit(0f, TARGET_Y, 0f, DISTANCE / zoom.coerceIn(MIN_ZOOM, MAX_ZOOM), yaw, PITCH)
    }

    /**
     * Où le point (x, y, z) du monde tombe sur une vue de [width] sur [height] pixels (même calcul que Renderer3D), ou null
     * s'il est derrière la caméra.
     */
    fun project(camera: Camera3D, x: Float, y: Float, z: Float, width: Float, height: Float): FloatArray? {
        var fx = camera.targetX - camera.eyeX
        var fy = camera.targetY - camera.eyeY
        var fz = camera.targetZ - camera.eyeZ
        val fl = sqrt(fx * fx + fy * fy + fz * fz)
        if (fl < 1e-9f) return null
        fx /= fl
        fy /= fl
        fz /= fl
        var rx = -fz
        var rz = fx
        var rl = sqrt(rx * rx + rz * rz)
        if (rl < 1e-6f) {
            rx = 1f
            rz = 0f
            rl = 1f
        }
        rx /= rl
        rz /= rl
        // Haut = droite × avant (la droite n'a pas de composante Y).
        val ux = -rz * fy
        val uy = rz * fx - rx * fz
        val uz = rx * fy
        val wx = x - camera.eyeX
        val wy = y - camera.eyeY
        val wz = z - camera.eyeZ
        val xc = wx * rx + wz * rz
        val yc = wx * ux + wy * uy + wz * uz
        val zc = wx * fx + wy * fy + wz * fz
        if (zc <= camera.near) return null
        val focal = (height / 2f) / tan(camera.fovDegrees * (PI / 180.0).toFloat() / 2f)
        return floatArrayOf(width / 2f + xc / zc * focal, height / 2f - yc / zc * focal)
    }

    /** L'indice du point de [points] le plus près de (x, y), à moins de [radius] pixels, ou -1. */
    fun nearest(points: List<FloatArray?>, x: Float, y: Float, radius: Float): Int {
        var best = -1
        var bestDistance = radius
        points.forEachIndexed { index, p ->
            if (p != null) {
                val d = hypot(p[0] - x, p[1] - y)
                if (d <= bestDistance) {
                    bestDistance = d
                    best = index
                }
            }
        }
        return best
    }
}

/** Le plateau et les pions dans une [Scene3D] : on la met à jour à chaque changement de la partie, puis on la dessine. */
internal class PetitsChevauxScene(assets: AssetManager) {
    val scene = Scene3D()

    // Indice : couleur * PAWNS + pion.
    private val pawns = ArrayList<Instance3D?>()

    // Le dé (facultatif : sans lui, le jeu se joue quand même), avec une matière par couleur de joueur.
    private val die: Instance3D?

    private val dieMaterials = Array(COLORS) { color ->
        val rgb = DIE_RGB[color]
        Material3D(rgb[0], rgb[1], rgb[2], specular = 0.45f, shininess = 60f)
    }

    /** Faux si un des modèles manque ou est illisible : l'écran n'affiche alors que ses boutons. */
    val available: Boolean

    init {
        val board = PetitsChevauxModels.mesh(assets, "plateau")
        val pawn = PetitsChevauxModels.mesh(assets, "pion")
        // La matière du plateau est blanche : ses couleurs sont dans le modèle (par sommet).
        if (board != null) scene.instances.add(Instance3D(board, Material3D(1f, 1f, 1f, specular = 0.2f, shininess = 30f)))
        for (color in 0 until COLORS) {
            for (k in 0 until PetitsChevaux.PAWNS) {
                if (pawn == null) {
                    pawns.add(null)
                } else {
                    val instance = Instance3D(pawn, pawnMaterial(color))
                    scene.instances.add(instance)
                    pawns.add(instance)
                }
            }
        }
        val dieMesh = PetitsChevauxModels.mesh(assets, "de")
        // Les couleurs du dé (corps blanc, points noirs) sont dans le modèle : sa matière ne fait que teinter le corps.
        die = if (dieMesh == null) null else Instance3D(dieMesh, dieMaterials[0]).also { scene.instances.add(it) }
        available = board != null && pawn != null
    }

    /**
     * Place la caméra (lacet [yaw], [zoom]), les pions d'après [game] et le dé ([dice]). Les pions de [lifted] (numéros de pions
     * du joueur dont c'est le tour) sont soulevés : ce sont ceux qu'on peut jouer.
     */
    fun update(game: PetitsChevauxGame, lifted: Set<Int>, yaw: Float, zoom: Float, dice: PetitsChevauxDiceState) {
        PetitsChevauxCamera.place(scene.camera, yaw, zoom)
        die?.let {
            it.material = dieMaterials[dice.color]
            it.matrix = PetitsChevauxDice.pose(dice.color, dice.value, dice.seq, dice.progress)
            it.visible = true
        }
        val used = BooleanArray(COLORS)
        for (seat in 0 until game.seats) {
            val color = game.colors[seat]
            used[color] = true
            for (k in 0 until PetitsChevaux.PAWNS) {
                val instance = pawns[color * PetitsChevaux.PAWNS + k] ?: continue
                val xz = PetitsChevauxBoard.position(color, game.positionOf(seat, k), k)
                val lift = if (seat == game.turn && k in lifted) LIFT else 0f
                instance.visible = true
                instance.setPose(xz[0], PetitsChevauxBoard.PIECE_Y + lift, xz[1], facingCenter(xz[0], xz[1]))
            }
        }
        for (color in 0 until COLORS) {
            if (used[color]) continue
            for (k in 0 until PetitsChevaux.PAWNS) pawns[color * PetitsChevaux.PAWNS + k]?.visible = false
        }
    }

    /** Où les pions de [pawnNumbers] du joueur dont c'est le tour tombent sur une vue de [width] sur [height] pixels. */
    fun screenPoints(game: PetitsChevauxGame, pawnNumbers: List<Int>, width: Float, height: Float): List<FloatArray?> {
        val color = game.colors[game.turn]
        return pawnNumbers.map { k ->
            val xz = PetitsChevauxBoard.position(color, game.positionOf(game.turn, k), k)
            PetitsChevauxCamera.project(scene.camera, xz[0], PetitsChevauxBoard.PIECE_Y + PAWN_MIDDLE, xz[1], width, height)
        }
    }

    private fun pawnMaterial(color: Int): Material3D {
        val rgb = PAWN_RGB[color]
        return Material3D(rgb[0], rgb[1], rgb[2], specular = 0.35f, shininess = 40f)
    }

    /** Le lacet (degrés) qui tourne le museau du pion (+Z) vers le centre du plateau. */
    private fun facingCenter(x: Float, z: Float): Float = (atan2(-x, -z) * (180.0 / PI)).toFloat()

    private companion object {
        const val COLORS = 4

        /** De combien un pion jouable est soulevé (mètres). */
        const val LIFT = 0.004f

        /** Hauteur du milieu d'un pion au-dessus de sa base, pour savoir où le toucher (mètres). */
        const val PAWN_MIDDLE = 0.011f

        // Les couleurs du corps du dé, plus claires que celles des pions pour que les points noirs ressortent : jaune, vert, bleu, rouge.
        val DIE_RGB = arrayOf(
            floatArrayOf(1.00f, 0.86f, 0.28f),
            floatArrayOf(0.38f, 0.86f, 0.48f),
            floatArrayOf(0.48f, 0.64f, 1.00f),
            floatArrayOf(1.00f, 0.44f, 0.44f)
        )

        // Les couleurs foncées des écuries : jaune, vert, bleu, rouge.
        val PAWN_RGB = arrayOf(
            floatArrayOf(0.80f, 0.65f, 0.04f),
            floatArrayOf(0.12f, 0.59f, 0.24f),
            floatArrayOf(0.16f, 0.35f, 0.78f),
            floatArrayOf(0.75f, 0.16f, 0.16f)
        )
    }
}
