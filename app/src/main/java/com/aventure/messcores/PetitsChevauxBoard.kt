package com.aventure.messcores

/**
 * Où poser les pions sur le plateau 3D des petits chevaux (`assets/petitschevaux3d/plateau.glb`). Les positions sont celles
 * du modèle : repère glTF (Y vers le haut, le mètre pour unité), origine au centre du plateau, +X à droite et +Z vers le bas
 * de l'écran quand on regarde le plateau de dessus. Les couleurs sont celles de [PetitsChevaux] : 0 jaune (en haut à gauche),
 * 1 vert (en haut à droite), 2 bleu (en bas à droite), 3 rouge (en bas à gauche). Les valeurs viennent de la mesure des
 * cases du modèle, elles sont vérifiées par `PetitsChevauxTest`.
 */
internal object PetitsChevauxBoard {

    /** Hauteur à laquelle un pion pose sa base (le dessus du plateau, 3 mm). */
    const val PIECE_Y = 0.003f

    /** Taille du plateau (côté, en mètres). */
    const val SIZE = 0.3f

    /** Les 56 cases du chemin, dans l'ordre du jeu (sens des aiguilles d'une montre), de la case de départ du jaune : x0, z0, x1, z1… */
    private val RING_XZ = floatArrayOf(-0.13f, -0.022f, -0.112f, -0.022f, -0.094f, -0.022f, -0.076f, -0.022f, -0.058f, -0.022f, -0.04f, -0.022f, -0.022f, -0.022f, -0.022f, -0.04f, -0.022f, -0.058f, -0.022f, -0.076f, -0.022f, -0.094f, -0.022f, -0.112f, -0.022f, -0.13f, 0f, -0.13f, 0.022f, -0.13f, 0.022f, -0.112f, 0.022f, -0.094f, 0.022f, -0.076f, 0.022f, -0.058f, 0.022f, -0.04f, 0.022f, -0.022f, 0.04f, -0.022f, 0.058f, -0.022f, 0.076f, -0.022f, 0.094f, -0.022f, 0.112f, -0.022f, 0.13f, -0.022f, 0.13f, 0f, 0.13f, 0.022f, 0.112f, 0.022f, 0.094f, 0.022f, 0.076f, 0.022f, 0.058f, 0.022f, 0.04f, 0.022f, 0.022f, 0.022f, 0.022f, 0.04f, 0.022f, 0.058f, 0.022f, 0.076f, 0.022f, 0.094f, 0.022f, 0.112f, 0.022f, 0.13f, 0f, 0.13f, -0.022f, 0.13f, -0.022f, 0.112f, -0.022f, 0.094f, -0.022f, 0.076f, -0.022f, 0.058f, -0.022f, 0.04f, -0.022f, 0.022f, -0.04f, 0.022f, -0.058f, 0.022f, -0.076f, 0.022f, -0.094f, 0.022f, -0.112f, 0.022f, -0.13f, 0.022f, -0.13f, 0f)

    /** Les 6 cases de l'escalier de chaque couleur, de la plus éloignée du centre à la plus proche : x0, z0, x1, z1… */
    private val STAIRS_XZ = arrayOf(
        floatArrayOf(-0.112f, 0f, -0.094f, 0f, -0.076f, 0f, -0.058f, 0f, -0.04f, 0f, -0.022f, 0f),
        floatArrayOf(0f, -0.112f, 0f, -0.094f, 0f, -0.076f, 0f, -0.058f, 0f, -0.04f, 0f, -0.022f),
        floatArrayOf(0.112f, 0f, 0.094f, 0f, 0.076f, 0f, 0.058f, 0f, 0.04f, 0f, 0.022f, 0f),
        floatArrayOf(0f, 0.112f, 0f, 0.094f, 0f, 0.076f, 0f, 0.058f, 0f, 0.04f, 0f, 0.022f)
    )

    /** Les 4 places de l'écurie de chaque couleur : x0, z0, x1, z1… */
    private val STABLE_XZ = arrayOf(
        floatArrayOf(-0.13f, -0.13f, -0.13f, -0.06f, -0.06f, -0.13f, -0.06f, -0.06f),
        floatArrayOf(0.13f, -0.13f, 0.06f, -0.13f, 0.13f, -0.06f, 0.06f, -0.06f),
        floatArrayOf(0.13f, 0.13f, 0.13f, 0.06f, 0.06f, 0.13f, 0.06f, 0.06f),
        floatArrayOf(-0.13f, 0.13f, -0.06f, 0.13f, -0.13f, 0.06f, -0.06f, 0.06f)
    )

    /** Écart entre deux pions arrivés au centre du plateau. */
    private const val GOAL_SPREAD = 0.004f

    /** Le centre (x, z) d'une case du chemin (0 à 55). */
    fun ringXZ(square: Int): FloatArray {
        val i = ((square % PetitsChevaux.RING) + PetitsChevaux.RING) % PetitsChevaux.RING
        return floatArrayOf(RING_XZ[i * 2], RING_XZ[i * 2 + 1])
    }

    /**
     * Où poser le pion [pawn] (0 à 3) de la couleur [color] quand il en est à la progression [progress] (voir [PetitsChevaux]) :
     * sa place à l'écurie, une case du chemin, une case de l'escalier ou le centre du plateau. Rend (x, z) en mètres.
     */
    fun position(color: Int, progress: Int, pawn: Int): FloatArray = when {
        progress == PetitsChevaux.HOME -> floatArrayOf(STABLE_XZ[color][pawn * 2], STABLE_XZ[color][pawn * 2 + 1])
        progress < PetitsChevaux.RING -> ringXZ(color * PetitsChevaux.SPACING + progress)
        progress < PetitsChevaux.GOAL -> {
            val step = progress - PetitsChevaux.RING
            floatArrayOf(STAIRS_XZ[color][step * 2], STAIRS_XZ[color][step * 2 + 1])
        }
        else -> floatArrayOf(
            if (pawn % 2 == 0) -GOAL_SPREAD else GOAL_SPREAD,
            if (pawn < 2) -GOAL_SPREAD else GOAL_SPREAD
        )
    }
}
