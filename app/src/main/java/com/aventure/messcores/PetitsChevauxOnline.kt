package com.aventure.messcores

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.random.Random

/**
 * Petits chevaux chacun sur son téléphone, sur la connexion de [SyncSession].
 *
 * - De [MIN_PLAYERS] à [MAX_PLAYERS] joueurs. L'organisateur ([isHost]) est la première place (0), les invités prennent les
 *   places suivantes dans l'ordre d'arrivée. Les joueurs arrivent tant que la partie n'est pas lancée ([acceptsPlayers]) ;
 *   dès qu'ils sont deux, l'organisateur lance la partie ([start]). Ensuite la table est fermée : un téléphone qui arrive
 *   plus tard est refusé. Les couleurs viennent du nombre de joueurs (voir [PetitsChevaux.defaultColors]).
 * - L'organisateur tient la partie ([game]), tire les dés ([roller]) et envoie l'état complet à chaque invité après chaque
 *   changement. Un invité ne modifie rien lui-même : il demande un lancer ou envoie le pion qu'il joue, l'organisateur
 *   vérifie que c'est bien son tour puis renvoie l'état.
 * - Un invité qui part en cours de partie annule la partie : la table se reforme avec les joueurs restants. Si l'organisateur
 *   se retrouve seul, il attend d'autres joueurs.
 */
internal class PetitsChevauxOnline(
    private val session: SyncSession,
    private val roller: () -> Int = { Random.nextInt(1, 7) }
) {

    /** Vrai tant qu'une partie chacun sur son téléphone est ouverte, de l'attente des autres joueurs à la fin de la séance. */
    var active by mutableStateOf(false)
        private set

    var isHost by mutableStateOf(false)
        private set

    /** Ma place à la table (0 : organisateur, puis les invités dans l'ordre d'arrivée), ou -1 hors partie. */
    var seat by mutableIntStateOf(-1)
        private set

    /** Les joueurs à la table, dans l'ordre des places. */
    var lobby by mutableStateOf<List<String>>(emptyList())
        private set

    /** La partie lancée, ou null tant que les joueurs se rassemblent. */
    var game by mutableStateOf<PetitsChevauxGame?>(null)
        private set

    /** Le dernier lancer ou coup. */
    var event by mutableStateOf(PetitsChevauxEvent())
        private set

    var notice by mutableStateOf(PetitsChevauxNotice.NONE)
        private set

    /** Nombre de fois qu'un invité est entré dans une partie : sert à ouvrir l'écran du jeu à son arrivée. */
    var joined by mutableIntStateOf(0)
        private set

    /** Vrai quand assez de joueurs sont là pour que la partie puisse se jouer. */
    val ready: Boolean get() = active && lobby.size >= MIN_PLAYERS

    /** Vrai tant que la partie n'est pas lancée : les joueurs se rassemblent. */
    val gathering: Boolean get() = active && game == null

    /** Vrai (organisateur) quand un téléphone de plus peut encore s'asseoir à la table. */
    val acceptsPlayers: Boolean get() = active && isHost && game == null && lobby.size < MAX_PLAYERS

    /** Vrai quand c'est à moi de jouer (lancer le dé ou choisir un pion). */
    val myTurn: Boolean
        get() {
            val g = game ?: return false
            return ready && !g.isOver && g.turn == seat
        }

    /** Vrai quand c'est à moi de lancer le dé. */
    val canRoll: Boolean get() = myTurn && game?.canRoll == true

    // Organisateur : les identifiants de connexion des invités (le premier invité a la place 1, etc.).
    private val guestIds = mutableListOf<String>()

    init {
        session.petitsChevaux = this
    }

    // ---------- Organisateur ----------

    /** Ouvre la table : la connexion doit déjà être annoncée (voir [SyncSession.startRoomGame]). */
    fun openLobby(hostName: String) {
        resetLocal()
        active = true
        isHost = true
        seat = 0
        lobby = listOf(hostName)
    }

    /** Organisateur : lance la partie, une fois tout le monde à la table. */
    fun start() {
        if (!isHost || !ready || game != null) return
        game = PetitsChevauxGame.start(PetitsChevaux.defaultColors(lobby.size)) ?: return
        event = PetitsChevauxEvent()
        notice = PetitsChevauxNotice.NONE
        broadcast()
    }

    /** Organisateur : une nouvelle partie avec les mêmes joueurs, une fois la partie finie ; il la relance ensuite avec [start]. */
    fun newGame() {
        if (!isHost || !ready) return
        val g = game ?: return
        if (!g.isOver) return
        game = null
        event = PetitsChevauxEvent()
        notice = PetitsChevauxNotice.NONE
        broadcast()
    }

    // ---------- Tous les joueurs ----------

    /** Je lance le dé : l'organisateur le tire pour tout le monde. */
    fun roll() {
        if (!canRoll) return
        if (isHost) {
            doRoll(0)
        } else {
            session.sendToHost(SyncMessage.Pc(PetitsChevauxMessage.Roll))
        }
    }

    /** Je joue mon pion [pawn] (0 à 3). */
    fun move(pawn: Int) {
        if (!myTurn) return
        if (isHost) {
            doMove(0, pawn)
        } else {
            session.sendToHost(SyncMessage.Pc(PetitsChevauxMessage.Move(pawn)))
        }
    }

    /** Quitte la partie et coupe la connexion. */
    fun leave() {
        resetLocal()
        session.disconnect()
    }

    internal fun resetLocal() {
        active = false
        isHost = false
        seat = -1
        lobby = emptyList()
        game = null
        event = PetitsChevauxEvent()
        notice = PetitsChevauxNotice.NONE
        guestIds.clear()
    }

    // ---------- Coups, côté organisateur ----------

    private fun doRoll(bySeat: Int) {
        val g = game ?: return
        if (g.isOver || g.turn != bySeat || !g.canRoll) return
        val rolled = g.roll(roller()) ?: return
        game = rolled.game
        event = PetitsChevauxEvent(seat = bySeat, value = rolled.value, outcome = rolled.outcome.ordinal, seq = event.seq + 1)
        broadcast()
    }

    private fun doMove(bySeat: Int, pawn: Int) {
        val g = game ?: return
        if (g.isOver || g.turn != bySeat) return
        val moved = g.move(pawn) ?: return
        game = moved.game
        event = PetitsChevauxEvent(
            seat = bySeat,
            value = g.dice,
            outcome = -1,
            captured = moved.captured.size,
            goal = moved.reachedGoal,
            finished = moved.finishedSeat,
            seq = event.seq + 1
        )
        broadcast()
    }

    // ---------- Connexions (rapportées par la session) ----------

    fun onPeerConnected(id: String) {
        if (!active || !isHost || id in guestIds) return
        // La table est fermée une fois la partie lancée, ou pleine : personne d'autre n'y entre.
        if (!acceptsPlayers) {
            session.disconnectEndpoint(id)
            return
        }
        guestIds.add(id)
        lobby = PlayerNames.makeUnique(lobby + session.nameOf(id))
        notice = PetitsChevauxNotice.NONE
        broadcast()
    }

    fun onPeerDisconnected(id: String) {
        if (!active) return
        if (isHost) {
            val index = guestIds.indexOf(id)
            if (index < 0) return
            guestIds.removeAt(index)
            lobby = lobby.filterIndexed { i, _ -> i != index + 1 }
            // Les places changent : la partie en cours est annulée et la table se reforme.
            game = null
            event = PetitsChevauxEvent()
            notice = PetitsChevauxNotice.PLAYER_LEFT
            broadcast()
        } else {
            notice = PetitsChevauxNotice.HOST_LEFT
        }
    }

    // ---------- Messages reçus ----------

    fun onMessage(fromId: String, message: PetitsChevauxMessage) {
        if (isHost) onHostMessage(fromId, message) else onGuestMessage(message)
    }

    private fun onGuestMessage(message: PetitsChevauxMessage) {
        if (message !is PetitsChevauxMessage.Table) return
        val firstTime = !active
        active = true
        isHost = false
        seat = message.seat
        lobby = message.names
        game = message.game?.let { PetitsChevauxGame.restore(it) }
        event = message.event
        notice = message.notice
        if (firstTime) joined++
    }

    private fun onHostMessage(fromId: String, message: PetitsChevauxMessage) {
        if (!active) return
        val guestSeat = guestIds.indexOf(fromId) + 1
        if (guestSeat == 0) return
        when (message) {
            PetitsChevauxMessage.Roll -> doRoll(guestSeat)
            is PetitsChevauxMessage.Move -> doMove(guestSeat, message.pawn)
            else -> return
        }
    }

    /** Envoie à chaque invité l'état de la table, avec sa propre place. */
    private fun broadcast() {
        val saved = game?.save()
        guestIds.forEachIndexed { index, id ->
            session.sendTo(
                listOf(id),
                SyncMessage.Pc(PetitsChevauxMessage.Table(lobby, index + 1, saved, event, notice))
            )
        }
    }

    companion object {
        /** Un seul téléphone ne fait pas une partie en ligne : il en faut au moins deux. */
        const val MIN_PLAYERS = 2
        const val MAX_PLAYERS = 4
    }
}
