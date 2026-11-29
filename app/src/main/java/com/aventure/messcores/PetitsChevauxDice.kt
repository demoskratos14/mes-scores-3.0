package com.aventure.messcores

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.floor
import kotlin.math.pow

/**
 * Le dé 3D des petits chevaux (`assets/petitschevaux3d/de.glb`) : où il est et comment il est tourné à chaque instant d'un
 * lancer, puis au repos. Le dé part du bord du plateau, du côté du joueur, roule en rebondissant et s'arrête dans l'écurie
 * du joueur en montrant la valeur tirée. Les positions sont en mètres, dans le repère du plateau (voir [PetitsChevauxBoard]).
 */
internal object PetitsChevauxDice {
    /** Durée d'un lancer (millisecondes). */
    const val DURATION_MS = 1500L

    /** Le dé est agrandi pour qu'on le voie bien sur le plateau (le modèle fait 15 mm de côté). */
    const val SCALE = 1.5f

    // Demi-côté du modèle : son origine est au milieu de sa face du dessous.
    private const val HALF = 0.0075f
    private const val BOARD_TOP = 0.003f
    private const val TURNS = 3
    private const val BOUNCE_HEIGHT = 0.05f
    private const val START_DISTANCE = 0.2f
    private const val REST_OFFSET = 0.095f

    // Les bras (jaune à gauche, vert en haut, bleu à droite, rouge en bas) et les coins (jaune en haut à gauche, vert en haut
    // à droite, bleu en bas à droite, rouge en bas à gauche) de chaque couleur.
    private val ARM_X = floatArrayOf(-1f, 0f, 1f, 0f)
    private val ARM_Z = floatArrayOf(0f, -1f, 0f, 1f)
    private val CORNER_X = floatArrayOf(-1f, 1f, 1f, -1f)
    private val CORNER_Z = floatArrayOf(-1f, -1f, 1f, 1f)

    /** Où le dé de la couleur [color] s'arrête : le milieu de son écurie, (x, z). */
    fun restPoint(color: Int): FloatArray = floatArrayOf(CORNER_X[color] * REST_OFFSET, CORNER_Z[color] * REST_OFFSET)

    /** D'où le dé de la couleur [color] part : en dehors du plateau, face à son bras, (x, z). */
    fun startPoint(color: Int): FloatArray = floatArrayOf(ARM_X[color] * START_DISTANCE, ARM_Z[color] * START_DISTANCE)

    /** La normale, dans le modèle, de la face qui porte [value] points (1 à 6 ; deux faces opposées font 7). */
    fun faceNormal(value: Int): FloatArray = when (value) {
        1 -> floatArrayOf(-1f, 0f, 0f)
        2 -> floatArrayOf(0f, 0f, -1f)
        3 -> floatArrayOf(0f, -1f, 0f)
        5 -> floatArrayOf(0f, 0f, 1f)
        6 -> floatArrayOf(1f, 0f, 0f)
        else -> floatArrayOf(0f, 1f, 0f)
    }

    /** La rotation qui met la face de [value] points vers le haut. */
    fun faceRotation(value: Int): FloatArray = when (value) {
        1 -> Mat4.rotationZ(-90f)
        2 -> Mat4.rotationX(90f)
        3 -> Mat4.rotationX(180f)
        5 -> Mat4.rotationX(-90f)
        6 -> Mat4.rotationZ(90f)
        else -> Mat4.identity()
    }

    /**
     * La matrice du dé (du modèle vers le monde) au moment [progress] (0 : il part, 1 : il s'est arrêté) d'un lancer de la couleur
     * [color] qui donne [value]. [seq] (le numéro du lancer) varie l'orientation finale autour de la verticale. Le dé roule vers
     * son point d'arrêt en ralentissant, tourne de plus en plus doucement sur lui-même et rebondit de moins en moins haut :
     * à la fin, il est posé sur le plateau avec la valeur tirée vers le haut.
     */
    fun pose(color: Int, value: Int, seq: Int, progress: Float): FloatArray {
        val t = progress.coerceIn(0f, 1f)
        val rest = restPoint(color)
        val start = startPoint(color)
        val eased = 1f - (1f - t).pow(2.2f)
        val x = start[0] + (rest[0] - start[0]) * eased
        val z = start[1] + (rest[1] - start[1]) * eased
        val phase = 0.35f + 3f * t
        val fraction = phase - floor(phase)
        val bounce = BOUNCE_HEIGHT * (1f - t).pow(1.5f) * 4f * fraction * (1f - fraction)
        val centerY = BOARD_TOP + HALF * SCALE + bounce

        // Le dé roule comme une roue : il tourne autour de l'axe horizontal perpendiculaire à sa route.
        val dx = rest[0] - start[0]
        val dz = rest[1] - start[1]
        val phi = (atan2(-dx, dz) * (180.0 / PI)).toFloat()
        val spin = TURNS * 360f * (1f - eased)
        var rolling = Mat4.multiply(Mat4.rotationY(-phi), Mat4.rotationX(spin))
        rolling = Mat4.multiply(rolling, Mat4.rotationY(phi))

        val resting = Mat4.multiply(Mat4.rotationY(((seq * 47) % 360).toFloat()), faceRotation(value))
        val rotation = Mat4.multiply(rolling, resting)

        // On tourne le dé autour de son centre : on le ramène à l'origine, on l'agrandit, on le tourne, puis on le place.
        var m = Mat4.multiply(Mat4.translation(x, centerY, z), rotation)
        m = Mat4.multiply(m, Mat4.scaling(SCALE, SCALE, SCALE))
        return Mat4.multiply(m, Mat4.translation(0f, -HALF, 0f))
    }

    /** Hauteur du centre du dé quand il est posé sur le plateau. */
    fun restCenterY(): Float = BOARD_TOP + HALF * SCALE

    /** Le centre du modèle dans son repère (le dé est posé sur sa face du dessous). */
    fun modelCenterY(): Float = HALF
}

/** Ce que la scène montre du dé : la couleur du joueur, la valeur affichée, le numéro du lancer et l'avancement (1 : au repos). */
internal data class PetitsChevauxDiceState(val color: Int, val value: Int, val seq: Int, val progress: Float)
