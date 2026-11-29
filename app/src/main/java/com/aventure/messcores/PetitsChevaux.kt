package com.aventure.messcores

/** Identifiant du jeu des petits chevaux parmi les jeux prédéfinis (écran à part, voir PetitsChevauxScreen). */
internal const val PETITS_CHEVAUX_ID = "builtin_petits_chevaux"

/**
 * Les réglages du jeu des petits chevaux. Les autres règles sont fixes : 4 pions par joueur, 56 cases sur le chemin et un
 * escalier de 6 cases vers le centre, qu'on atteint au point juste (un dé trop grand ne fait pas jouer le pion) ; un pion qui
 * se pose sur une case occupée par un adversaire le renvoie à son écurie ; le premier arrivé gagne, les autres sont classés
 * dans l'ordre où leurs 4 pions arrivent.
 */
internal data class PetitsChevauxRules(
    /** Il faut un 6 pour sortir un pion de l'écurie (sinon n'importe quel dé le sort). */
    val sixToExit: Boolean = true,
    /** Un 6 fait rejouer. */
    val extraTurnOnSix: Boolean = true,
    /** Trois 6 de suite : le troisième ne compte pas et le tour passe. */
    val threeSixesLose: Boolean = true,
    /** Nombre de lancers permis quand tous les pions sont à l'écurie (il faut un 6 pour en sortir un). */
    val triesWhenAllHome: Int = 3
)

/** Ce qui se passe après un lancer de dé. */
internal enum class PetitsChevauxRollOutcome {
    /** Au moins un pion peut jouer : le joueur en choisit un (voir [PetitsChevauxGame.move]). */
    CHOOSE,

    /** Aucun pion ne peut jouer, mais le joueur relance (tous ses pions sont à l'écurie et il lui reste des essais). */
    RETRY,

    /** Aucun pion ne peut jouer : le tour passe au joueur suivant. */
    PASS,

    /** Troisième 6 de suite : le coup est perdu et le tour passe. */
    THREE_SIXES
}

/** Le résultat d'un lancer : la partie après le lancer, la valeur du dé, les pions qui peuvent jouer et ce qui suit. */
internal data class PetitsChevauxRoll(
    val game: PetitsChevauxGame,
    val value: Int,
    val legal: List<Int>,
    val outcome: PetitsChevauxRollOutcome
)

/**
 * Le résultat d'un coup : la partie après le coup, le pion joué, d'où il part et où il arrive (progression, voir
 * [PetitsChevaux]), les pions renvoyés à l'écurie (couples place + pion), s'il est arrivé au centre, si son joueur a fini
 * ses 4 pions et si le même joueur rejoue.
 */
internal data class PetitsChevauxMove(
    val game: PetitsChevauxGame,
    val seat: Int,
    val pawn: Int,
    val from: Int,
    val to: Int,
    val captured: List<Pair<Int, Int>>,
    val reachedGoal: Boolean,
    val finishedSeat: Boolean,
    val extraTurn: Boolean
)

/**
 * Le jeu des petits chevaux. La **progression** d'un pion dit où il en est : [HOME] à l'écurie, de 0 (la case de départ de sa
 * couleur) à 55 sur le chemin (la case 55 est celle qui précède sa case de départ : c'est de là qu'il entre dans son
 * escalier), de 56 à 61 dans l'escalier, 62 ([GOAL]) au centre du plateau. Les **couleurs** sont numérotées dans le sens du
 * jeu : 0 jaune, 1 vert, 2 bleu, 3 rouge (voir [PetitsChevauxBoard] pour leur place sur le plateau 3D).
 */
internal object PetitsChevaux {
    /** Pions par joueur. */
    const val PAWNS = 4

    /** Cases du chemin. */
    const val RING = 56

    /** Cases de l'escalier. */
    const val STAIRS = 6

    /** Progression d'un pion à l'écurie. */
    const val HOME = -1

    /** Progression d'un pion arrivé au centre. */
    const val GOAL = RING + STAIRS

    /** Écart entre les cases de départ de deux couleurs voisines. */
    const val SPACING = RING / 4

    /** Les couleurs d'une partie à [players] joueurs, dans l'ordre du tour (à deux, des couleurs opposées). */
    fun defaultColors(players: Int): List<Int> = when (players) {
        2 -> listOf(0, 2)
        3 -> listOf(0, 1, 2)
        else -> listOf(0, 1, 2, 3)
    }

    /** La case du chemin (0 à 55, numérotée depuis le départ du jaune) où se trouve un pion de [color] à la progression [progress], ou null s'il n'est pas sur le chemin. */
    fun ringSquare(color: Int, progress: Int): Int? =
        if (progress in 0 until RING) (color * SPACING + progress) % RING else null
}

/**
 * Une partie de petits chevaux : l'état, qu'on ne modifie pas (chaque lancer ou coup rend une nouvelle partie). Le hasard est
 * à l'extérieur : l'appelant donne la valeur du dé à [roll] (donc deux parties de mêmes dés et mêmes choix sont identiques).
 * Un tour : [roll], puis [move] avec un des pions permis. Les places (`seat`) sont numérotées dans l'ordre du tour ; la place
 * [turn] joue.
 */
internal data class PetitsChevauxGame(
    /** La couleur de chaque place, dans l'ordre du tour. */
    val colors: List<Int>,
    /** La progression de chaque pion : [PetitsChevaux.PAWNS] valeurs par place, dans l'ordre des places. */
    val positions: List<Int>,
    /** La place qui joue. */
    val turn: Int = 0,
    /** Le dé tiré et pas encore joué, 0 si le joueur doit lancer. */
    val dice: Int = 0,
    /** Les 6 de suite de ce tour. */
    val sixes: Int = 0,
    /** Les lancers ratés de ce tour avec tous les pions à l'écurie. */
    val tries: Int = 0,
    /** Les places arrivées, dans l'ordre (la dernière place est ajoutée toute seule quand il n'en reste plus qu'une). */
    val ranking: List<Int> = emptyList(),
    val rules: PetitsChevauxRules = PetitsChevauxRules()
) {
    val seats: Int get() = colors.size

    /** La partie est finie quand toutes les places sont classées. */
    val isOver: Boolean get() = ranking.size >= seats

    /** La place gagnante, -1 tant que personne n'a fini. */
    val winner: Int get() = ranking.firstOrNull() ?: -1

    /** Vrai quand le joueur dont c'est le tour doit lancer le dé. */
    val canRoll: Boolean get() = !isOver && dice == 0

    fun positionOf(seat: Int, pawn: Int): Int = positions[seat * PetitsChevaux.PAWNS + pawn]

    /** La case du chemin où se trouve le pion, ou null (écurie, escalier, centre). */
    fun ringSquareOf(seat: Int, pawn: Int): Int? = PetitsChevaux.ringSquare(colors[seat], positionOf(seat, pawn))

    /** Vrai quand les 4 pions de la place sont au centre. */
    fun isFinished(seat: Int): Boolean = (0 until PetitsChevaux.PAWNS).all { positionOf(seat, it) == PetitsChevaux.GOAL }

    /** Les pions (couples place + pion) posés sur une case du chemin. */
    fun pawnsOnRingSquare(square: Int): List<Pair<Int, Int>> {
        val out = ArrayList<Pair<Int, Int>>()
        for (s in 0 until seats) {
            for (p in 0 until PetitsChevaux.PAWNS) {
                if (ringSquareOf(s, p) == square) out.add(s to p)
            }
        }
        return out
    }

    /** Où irait le pion avec ce dé, ou null s'il ne peut pas jouer. */
    private fun targetOf(seat: Int, pawn: Int, value: Int): Int? {
        val p = positionOf(seat, pawn)
        return when {
            p == PetitsChevaux.GOAL -> null
            p == PetitsChevaux.HOME -> if (!rules.sixToExit || value == 6) 0 else null
            p + value <= PetitsChevaux.GOAL -> p + value
            else -> null
        }
    }

    private fun legalFor(seat: Int, value: Int): List<Int> =
        (0 until PetitsChevaux.PAWNS).filter { targetOf(seat, it, value) != null }

    /** Les pions du joueur qui peut jouer avec le dé tiré (vide s'il n'a pas encore lancé). */
    fun legalPawns(): List<Int> = if (dice == 0 || isOver) emptyList() else legalFor(turn, dice)

    private fun nextSeat(from: Int, done: List<Int>): Int {
        var s = from
        for (k in 0 until seats) {
            s = (s + 1) % seats
            if (s !in done) return s
        }
        return from
    }

    private fun passTurn(): PetitsChevauxGame =
        copy(turn = nextSeat(turn, ranking), dice = 0, sixes = 0, tries = 0)

    /**
     * Le joueur dont c'est le tour lance le dé et obtient [value] (de 1 à 6). Rend null si on ne peut pas lancer (partie
     * finie, dé déjà tiré, valeur hors de 1 à 6). Voir [PetitsChevauxRollOutcome] pour la suite.
     */
    fun roll(value: Int): PetitsChevauxRoll? {
        if (!canRoll || value !in 1..6) return null
        val six = value == 6
        val nextSixes = if (six) sixes + 1 else sixes
        if (six && rules.threeSixesLose && nextSixes >= 3) {
            return PetitsChevauxRoll(passTurn(), value, emptyList(), PetitsChevauxRollOutcome.THREE_SIXES)
        }
        val legal = legalFor(turn, value)
        if (legal.isNotEmpty()) {
            return PetitsChevauxRoll(copy(dice = value, sixes = nextSixes), value, legal, PetitsChevauxRollOutcome.CHOOSE)
        }
        val noneOnBoard = (0 until PetitsChevaux.PAWNS).none { positionOf(turn, it) in 0 until PetitsChevaux.GOAL }
        if (noneOnBoard && tries + 1 < rules.triesWhenAllHome) {
            return PetitsChevauxRoll(copy(tries = tries + 1), value, emptyList(), PetitsChevauxRollOutcome.RETRY)
        }
        return PetitsChevauxRoll(passTurn(), value, emptyList(), PetitsChevauxRollOutcome.PASS)
    }

    /**
     * Le joueur joue son pion [pawn] avec le dé tiré. Rend null si ce n'est pas permis. Un pion qui se pose sur le chemin renvoie
     * à l'écurie tous les pions adverses de la case. Le même joueur rejoue après un 6 (si le réglage le permet) ; sinon le tour
     * passe au joueur suivant qui n'a pas fini.
     */
    fun move(pawn: Int): PetitsChevauxMove? {
        if (isOver || dice == 0 || pawn !in 0 until PetitsChevaux.PAWNS) return null
        val to = targetOf(turn, pawn, dice) ?: return null
        val from = positionOf(turn, pawn)
        val newPositions = positions.toMutableList()
        newPositions[turn * PetitsChevaux.PAWNS + pawn] = to
        val captured = ArrayList<Pair<Int, Int>>()
        val square = PetitsChevaux.ringSquare(colors[turn], to)
        if (square != null) {
            for (s in 0 until seats) {
                if (s == turn) continue
                for (q in 0 until PetitsChevaux.PAWNS) {
                    val index = s * PetitsChevaux.PAWNS + q
                    if (PetitsChevaux.ringSquare(colors[s], newPositions[index]) == square) {
                        newPositions[index] = PetitsChevaux.HOME
                        captured.add(s to q)
                    }
                }
            }
        }
        val moved = copy(positions = newPositions)
        val finishedNow = moved.isFinished(turn)
        var newRanking = ranking
        if (finishedNow) {
            newRanking = newRanking + turn
            if (newRanking.size == seats - 1) {
                val last = (0 until seats).first { it !in newRanking }
                newRanking = newRanking + last
            }
        }
        val extra = dice == 6 && rules.extraTurnOnSix && !finishedNow
        val after = moved.copy(ranking = newRanking)
        val next = when {
            after.isOver -> after.copy(dice = 0, sixes = 0, tries = 0)
            extra -> after.copy(dice = 0, tries = 0)
            else -> after.copy(turn = nextSeat(turn, newRanking), dice = 0, sixes = 0, tries = 0)
        }
        return PetitsChevauxMove(
            game = next,
            seat = turn,
            pawn = pawn,
            from = from,
            to = to,
            captured = captured,
            reachedGoal = to == PetitsChevaux.GOAL,
            finishedSeat = finishedNow,
            extraTurn = extra
        )
    }

    /**
     * Le pion que jouerait un joueur raisonnable parmi ceux qui peuvent jouer (pour un joueur de l'appli) : celui qui prend un
     * adversaire, sinon celui qui arrive au centre, sinon celui qui sort ou qui entre dans l'escalier, sinon le plus avancé.
     * Null s'il n'y a aucun coup.
     */
    fun suggestedPawn(): Int? {
        val legal = legalPawns()
        if (legal.isEmpty()) return null
        var best = legal[0]
        var bestScore = Int.MIN_VALUE
        for (pawn in legal) {
            val to = targetOf(turn, pawn, dice) ?: continue
            val from = positionOf(turn, pawn)
            var score = from
            val square = PetitsChevaux.ringSquare(colors[turn], to)
            if (square != null && pawnsOnRingSquare(square).any { it.first != turn }) score += 1000
            if (to == PetitsChevaux.GOAL) score += 800
            if (from == PetitsChevaux.HOME) score += 600
            if (to >= PetitsChevaux.RING && from < PetitsChevaux.RING) score += 400
            if (score > bestScore) {
                bestScore = score
                best = pawn
            }
        }
        return best
    }

    /** L'état sous forme d'entiers, pour le garder à la rotation de l'écran (voir [restore]). */
    fun save(): List<Int> {
        val out = ArrayList<Int>()
        out.add(seats)
        out.addAll(colors)
        out.addAll(positions)
        out.add(turn)
        out.add(dice)
        out.add(sixes)
        out.add(tries)
        out.add(ranking.size)
        out.addAll(ranking)
        out.add(if (rules.sixToExit) 1 else 0)
        out.add(if (rules.extraTurnOnSix) 1 else 0)
        out.add(if (rules.threeSixesLose) 1 else 0)
        out.add(rules.triesWhenAllHome)
        return out
    }

    companion object {
        /** Une partie qui commence : tous les pions à l'écurie, la première place joue. Null si les couleurs ne vont pas (2 à 4 couleurs différentes, de 0 à 3). */
        fun start(colors: List<Int>, rules: PetitsChevauxRules = PetitsChevauxRules()): PetitsChevauxGame? {
            if (colors.size !in 2..4 || colors.any { it !in 0..3 } || colors.toSet().size != colors.size) return null
            if (rules.triesWhenAllHome !in 1..9) return null
            val positions = List(colors.size * PetitsChevaux.PAWNS) { PetitsChevaux.HOME }
            return PetitsChevauxGame(colors, positions, rules = rules)
        }

        /** La partie rendue par [save], ou null si la liste est abîmée ou incohérente. */
        fun restore(data: List<Int>): PetitsChevauxGame? {
            var i = 0
            fun take(): Int = if (i < data.size) data[i++] else Int.MIN_VALUE
            val seats = take()
            if (seats !in 2..4) return null
            val colors = ArrayList<Int>()
            repeat(seats) { colors.add(take()) }
            if (colors.any { it !in 0..3 } || colors.toSet().size != seats) return null
            val positions = ArrayList<Int>()
            repeat(seats * PetitsChevaux.PAWNS) { positions.add(take()) }
            if (positions.any { it < PetitsChevaux.HOME || it > PetitsChevaux.GOAL }) return null
            val turn = take()
            val dice = take()
            val sixes = take()
            val tries = take()
            val rankCount = take()
            if (turn !in 0 until seats || dice !in 0..6 || sixes !in 0..2 || tries !in 0..9 || rankCount !in 0..seats) return null
            val ranking = ArrayList<Int>()
            repeat(rankCount) { ranking.add(take()) }
            if (ranking.any { it !in 0 until seats } || ranking.toSet().size != rankCount) return null
            val six = take()
            val extra = take()
            val three = take()
            val rulesTries = take()
            if (six !in 0..1 || extra !in 0..1 || three !in 0..1 || rulesTries !in 1..9) return null
            if (i != data.size) return null
            val game = PetitsChevauxGame(
                colors, positions, turn, dice, sixes, tries, ranking,
                PetitsChevauxRules(six == 1, extra == 1, three == 1, rulesTries)
            )
            for ((index, s) in ranking.withIndex()) {
                if (index < seats - 1 && !game.isFinished(s)) return null
            }
            if (game.isOver && dice != 0) return null
            if (!game.isOver && turn in ranking) return null
            return game
        }
    }
}
