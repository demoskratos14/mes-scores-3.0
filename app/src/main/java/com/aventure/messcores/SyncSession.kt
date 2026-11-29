package com.aventure.messcores

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Un téléphone vu par la connexion : son identifiant technique et le nom qu'il affiche. */
internal data class NearbyEndpoint(val id: String, val name: String)

/** Une connexion en cours d'établissement : le code à vérifier sur les deux téléphones. */
internal data class PendingConnection(val id: String, val name: String, val digits: String)

internal enum class SyncRole { NONE, HOST, GUEST }

/** Ce qui est partagé : la salle multijoueur sans jeu en cours ([ROOM]), la partie en cours d'un jeu de score, un Mastermind, un Morpion, un touché coulé, un jeu des allumettes, des Ronds, des dames, un Othello, un Pendu ou des échecs chacun sur son téléphone. */
internal enum class SyncKind { ROOM, SCORE, MASTERMIND, MORPION, CONNECT4, BATTLESHIP, NIM, PFC, REFLEX, EMOJI, SIMON, GOMOKU, DOTS, DRAUGHTS, OTHELLO, HANGMAN, CHESS, CIRCLES, WEREWOLF, PETITS_CHEVAUX }

/** Ce qui a mal tourné, pour l'expliquer à l'utilisateur. */
internal enum class SyncProblem {
    /** La recherche ou l'annonce n'a pas pu démarrer (Bluetooth coupé, services Google Play absents…). */
    START_FAILED,

    /** La connexion à l'autre téléphone a échoué. */
    CONNECTION_FAILED,

    /** L'organisateur a refusé la connexion. */
    REFUSED,

    /** La connexion avec l'organisateur est perdue. */
    HOST_LOST,

    /** La partie est trop volumineuse pour être envoyée. */
    TOO_BIG
}

/**
 * Le lien radio entre deux téléphones (voir [NearbyTransport]). Tout ce qui arrive est rapporté à [listener].
 * Une interface à part pour pouvoir tester le partage avec un faux lien, sans téléphones.
 */
internal interface SyncTransport {
    var listener: TransportListener?
    fun startHosting(deviceName: String)
    fun startDiscovery()
    fun requestConnection(deviceName: String, endpointId: String)
    fun acceptConnection(endpointId: String)
    fun rejectConnection(endpointId: String)
    fun send(endpointIds: Collection<String>, bytes: ByteArray)

    /** Coupe la connexion avec un seul téléphone. */
    fun disconnect(endpointId: String)

    /** Coupe toutes les connexions et arrête l'annonce et la recherche. */
    fun stopAll()
}

internal interface TransportListener {
    fun onEndpointFound(id: String, name: String)
    fun onEndpointLost(id: String)

    /** [digits] : le code à quatre chiffres affiché sur les deux téléphones pour vérifier qu'on se connecte au bon. */
    fun onConnectionInitiated(id: String, name: String, digits: String)
    fun onConnected(id: String)
    fun onConnectionFailed(id: String, rejected: Boolean)
    fun onDisconnected(id: String)
    fun onMessage(id: String, bytes: ByteArray)

    /** La recherche ou l'annonce n'a pas pu démarrer. */
    fun onStartFailed()
}

/** Ce que [ScoreViewModel] demande à la session de partage : l'invité n'agit pas lui-même, il envoie à l'organisateur. */
internal interface SyncRemote {
    /** Vrai pour un invité connecté : ses actions sont envoyées à l'organisateur au lieu d'être appliquées ici. */
    val isGuest: Boolean

    /** Annuler et Rétablir de l'organisateur, que l'invité ne peut pas deviner. */
    val hostCanUndo: Boolean
    val hostCanRedo: Boolean

    fun sendOp(op: SyncOp)
}

/**
 * Partage de la partie en cours avec d'autres téléphones, sans internet. Vit pour toute la durée de l'appli
 * (voir [SyncViewModel]) pour survivre à une rotation de l'écran.
 *
 * - Organisateur ([SyncRole.HOST]) : annonce sa partie, accepte les invités, leur envoie l'état de la partie
 *   à chaque changement ([broadcastState]) et applique ce qu'ils font.
 * - Invité ([SyncRole.GUEST]) : cherche les parties à proximité, se connecte, affiche l'état reçu et envoie
 *   ses actions à l'organisateur.
 */
internal class SyncSession(private val transport: SyncTransport) : TransportListener, SyncRemote {

    var role by mutableStateOf(SyncRole.NONE)
        private set

    /** Ce qui est partagé avec les téléphones connectés. Un invité l'apprend au premier message de l'organisateur. */
    var kind by mutableStateOf(SyncKind.SCORE)
        private set

    /** Le Mastermind chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var mastermind: MastermindOnline? = null

    /** Le Morpion chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var ticTacToe: TicTacToeOnline? = null

    /** Le Puissance 4 chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var connect4: Connect4Online? = null

    /** Le touché coulé chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var battleship: BattleshipOnline? = null

    /** Les petits chevaux chacun sur son téléphone, qui reçoivent leurs messages et les événements de connexion. */
    var petitsChevaux: PetitsChevauxOnline? = null

    /** Le jeu des allumettes chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var nim: NimOnline? = null

    /** Le Duel de réflexes chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var reflex: ReflexOnline? = null

    /** La Chasse à l'émoji chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var emoji: EmojiOnline? = null

    /** Le Simon chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var simon: SimonOnline? = null

    /** Les Ronds chacun sur son téléphone, qui reçoivent leurs messages et les événements de connexion. */
    var circles: CirclesOnline? = null

    /** Pierre-feuille-ciseaux chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var rockPaperScissors: RockPaperScissorsOnline? = null

    /** Les dames chacun sur son téléphone, qui reçoivent leurs messages et les événements de connexion. */
    var draughts: DraughtsOnline? = null

    /** L'Othello chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var othello: OthelloOnline? = null

    /** Le Pendu chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var hangman: HangmanOnline? = null

    /** Les échecs chacun sur son téléphone, qui reçoivent leurs messages et les événements de connexion. */
    var chess: ChessOnline? = null

    /** Le Président chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var president: PresidentOnline? = null

    /** Les Cœurs chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var hearts: HeartsOnline? = null

    /** Le Tarot chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var tarot: TarotOnline? = null

    /** Le Barbu chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var barbu: BarbuOnline? = null

    /** Oh Hell chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var ohHell: OhHellOnline? = null

    /** Le Uno chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var uno: UnoOnline? = null

    /** Le poker chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var poker: PokerOnline? = null

    /** Le Huit américain chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var huit: HuitOnline? = null

    /** Le Yaniv chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var yaniv: YanivOnline? = null

    /** Le Rami chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var rami: RamiOnline? = null

    /** Flip 7 chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var flip7: Flip7Online? = null

    /** Le Skyjo Action chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var skyjo: SkyjoActionOnline? = null

    /** Le Domino chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var domino: DominoOnline? = null

    /** Le Trio chacun sur son téléphone, qui reçoit ses messages et les événements de connexion. */
    var trio: TrioOnline? = null

    /** Le Loup-garou chacun sur son téléphone (narrateur + joueurs), qui reçoit ses messages et les événements de connexion. */
    var werewolf: WerewolfOnline? = null

    /** La partie de l'appli à laquelle la session est reliée (pour les jeux qui en lisent la partie en cours). */
    internal val attachedGame: ScoreViewModel? get() = game

    /** Les jeux à deux joueurs (Gomoku, Pipopipette) chacun sur son téléphone : ils reçoivent leurs messages et les événements de connexion. */
    private val duoGames = mutableListOf<DuoOnline<*>>()

    /** Le tour de dés partagé (jeux de dés) ; null tant que personne n'a lancé ni changé de joueur. */
    var diceTable by mutableStateOf<DiceTable?>(null)
        private set

    /** Le joueur dont ce téléphone lance les dés : [DICE_UNSET] tant qu'on n'a pas choisi, [DICE_ALL] pour tous. */
    var dicePlayer by mutableIntStateOf(DICE_UNSET)
        private set

    /** Recherche en cours (invité). */
    var scanning by mutableStateOf(false)
        private set

    /** Annonce en cours (organisateur). */
    var advertising by mutableStateOf(false)
        private set

    /** Parties trouvées à proximité (invité). */
    val endpoints = mutableStateListOf<NearbyEndpoint>()

    /** Téléphones connectés. */
    val connected = mutableStateListOf<NearbyEndpoint>()

    /** Connexion en attente : l'organisateur doit l'accepter ou la refuser, l'invité attend sa réponse. */
    var pending by mutableStateOf<PendingConnection?>(null)
        private set

    var problem by mutableStateOf<SyncProblem?>(null)
        private set

    /** Nombre d'états reçus de l'organisateur : sert à réagir à l'arrivée d'une partie (invité). */
    var receivedStates by mutableIntStateOf(0)
        private set

    /**
     * Vrai tant qu'une salle multijoueur est ouverte (organisateur) ou rejointe (invité). Dans une salle, la connexion reste
     * en place d'un jeu à l'autre : l'organisateur choisit le jeu, et quand il le quitte tout le monde revient dans la salle.
     */
    var roomActive by mutableStateOf(false)
        private set

    /** Organisateur d'une salle : le nom qu'il porte (celui de sa table dans les jeux). */
    var roomName by mutableStateOf("")
        private set

    /** Organisateur d'une salle : un jeu est en cours, ouvert aux téléphones de la salle. */
    var roomGameRunning by mutableStateOf(false)
        private set

    /** Invité : les joueurs de la salle, tels que l'organisateur les annonce. */
    private var guestRoomMembers by mutableStateOf<List<String>>(emptyList())

    // Invité d'une salle qui a quitté le jeu en cours : il ignore ce jeu jusqu'à ce que l'organisateur en ouvre un autre.
    private var guestWaiting = false

    /** Invité : nombre de fois où l'organisateur a ramené tout le monde dans la salle (pour y revenir à l'écran). */
    var roomBackCount by mutableIntStateOf(0)
        private set

    /** Vrai pour l'organisateur d'une salle. */
    val isRoomHost: Boolean get() = roomActive && role == SyncRole.HOST

    /** Les joueurs de la salle, l'organisateur en premier, chacun avec un nom distinct. */
    val roomMembers: List<String>
        get() = when {
            !roomActive -> emptyList()
            role == SyncRole.HOST -> PlayerNames.makeUnique(listOf(roomName) + connected.map { it.name })
            else -> guestRoomMembers
        }

    /** Organisateur : joue en version jouable (page des dés), à annoncer aux invités avec l'état de la partie. */
    var playable: Boolean = false

    /** Invité : l'organisateur joue en version jouable ; sinon il utilise la feuille de scores seule. */
    var hostPlayable by mutableStateOf(false)
        private set

    override var hostCanUndo by mutableStateOf(false)
        private set

    override var hostCanRedo by mutableStateOf(false)
        private set

    private var game: ScoreViewModel? = null
    private val names = HashMap<String, String>()

    init {
        transport.listener = this
    }

    /** Relie la session à la partie de l'appli. */
    fun attach(game: ScoreViewModel) {
        this.game = game
        game.remote = this
    }

    val isConnected: Boolean get() = connected.isNotEmpty()

    override val isGuest: Boolean get() = role == SyncRole.GUEST && connected.isNotEmpty() && kind == SyncKind.SCORE

    /** Vrai si la partie en cours peut être partagée : une partie ouverte, au tableau, au compteur ou à manches. */
    fun canShareCurrentGame(): Boolean {
        val game = game ?: return false
        return game.isGameActive && game.gameRules.scoreMode in SHAREABLE_MODES
    }

    /** Annonce la partie en cours aux téléphones proches. Renvoie faux si elle ne peut pas être partagée. */
    fun startHosting(deviceName: String): Boolean {
        if (!canShareCurrentGame()) return false
        reset()
        role = SyncRole.HOST
        advertising = true
        transport.startHosting(deviceName)
        return true
    }

    /** Cherche les parties annoncées à proximité. */
    /** Annonce un Mastermind chacun sur son téléphone : les autres joueurs le rejoignent comme une partie de score. */
    fun startHostingMastermind(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.MASTERMIND
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Annonce un Morpion chacun sur son téléphone : l'autre joueur le rejoint comme une partie de score. */
    fun startHostingTicTacToe(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.MORPION
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Annonce un Puissance 4 chacun sur son téléphone : l'autre joueur le rejoint comme une partie de score. */
    fun startHostingConnect4(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.CONNECT4
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Un jeu à deux joueurs s'abonne à la session (voir [DuoOnline]). */
    fun registerDuo(game: DuoOnline<*>) {
        duoGames.add(game)
    }

    /** Annonce un Gomoku ou une Pipopipette ([kind]) chacun sur son téléphone : l'autre joueur le rejoint comme une partie de score. */
    fun startHostingDuo(kind: SyncKind, deviceName: String) {
        reset()
        role = SyncRole.HOST
        this.kind = kind
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Annonce un touché coulé chacun sur son téléphone : l'autre joueur le rejoint comme une partie de score. */
    fun startHostingBattleship(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.BATTLESHIP
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Annonce un jeu des allumettes chacun sur son téléphone : l'autre joueur le rejoint comme une partie de score. */
    fun startHostingNim(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.NIM
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Annonce un Duel de réflexes chacun sur son téléphone : l'autre joueur le rejoint comme une partie de score. */
    fun startHostingReflex(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.REFLEX
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Annonce une Chasse à l'émoji chacun sur son téléphone : les autres joueurs la rejoignent comme une partie de score. */
    fun startHostingEmoji(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.EMOJI
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Annonce un Simon chacun sur son téléphone : les autres joueurs le rejoignent comme une partie de score. */
    fun startHostingSimon(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.SIMON
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Annonce des Ronds chacun sur son téléphone : les autres joueurs les rejoignent comme une partie de score. */
    fun startHostingCircles(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.CIRCLES
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Annonce un Pierre-feuille-ciseaux chacun sur son téléphone : l'autre joueur le rejoint comme une partie de score. */
    fun startHostingRockPaperScissors(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.PFC
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Annonce des dames chacun sur son téléphone : l'autre joueur les rejoint comme une partie de score. */
    fun startHostingDraughts(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.DRAUGHTS
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Annonce un Othello chacun sur son téléphone : l'autre joueur le rejoint comme une partie de score. */
    fun startHostingOthello(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.OTHELLO
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Annonce un Pendu chacun sur son téléphone : l'autre joueur le rejoint comme une partie de score. */
    fun startHostingHangman(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.HANGMAN
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Annonce des échecs chacun sur son téléphone : l'autre joueur les rejoint comme une partie de score. */
    fun startHostingChess(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.CHESS
        advertising = true
        transport.startHosting(deviceName)
    }

    fun startJoining() {
        reset()
        role = SyncRole.GUEST
        scanning = true
        transport.startDiscovery()
    }

    // ---------- Salle multijoueur ----------

    /** Ouvre une salle : annonce le téléphone aux autres, sans jeu pour l'instant (l'organisateur le choisit ensuite). */
    fun startHostingRoom(deviceName: String) {
        reset()
        role = SyncRole.HOST
        kind = SyncKind.ROOM
        roomActive = true
        roomName = deviceName
        advertising = true
        transport.startHosting(deviceName)
    }

    /** Cherche les salles ouvertes à proximité. */
    fun startJoiningRoom() {
        reset()
        role = SyncRole.GUEST
        kind = SyncKind.ROOM
        roomActive = true
        scanning = true
        transport.startDiscovery()
    }

    /**
     * Organisateur d'une salle : ouvre aux téléphones de la salle un jeu à table en ligne ([kind]) sans couper les connexions.
     * À appeler avant l'ouverture de la table du jeu (`openLobby`), puis [seatRoomPeers] pour y asseoir ceux qui sont déjà là.
     */
    fun startRoomGame(kind: SyncKind) {
        if (!isRoomHost) return
        resetGames()
        this.kind = kind
        roomGameRunning = true
        announceNextGame()
    }

    /** Organisateur d'une salle : la table du jeu est ouverte, les téléphones déjà connectés y prennent place. */
    fun seatRoomPeers() {
        if (!isRoomHost) return
        connected.map { it.id }.forEach { notifyPeerConnected(it) }
    }

    /**
     * Organisateur d'une salle : partage avec les téléphones de la salle la partie de l'appli (cartes, dés) qui vient d'être ouverte.
     * Renvoie faux si elle ne peut pas être partagée.
     */
    fun startRoomScoreGame(): Boolean {
        if (!isRoomHost || !canShareCurrentGame()) return false
        resetGames()
        kind = SyncKind.SCORE
        roomGameRunning = true
        announceNextGame()
        connected.map { it.id }.forEach { id ->
            sendState(listOf(id))
            notifyPeerConnected(id)
        }
        return true
    }

    /** Ferme la salle (ou la quitte) : toutes les connexions sont coupées. */
    fun closeRoom() {
        reset()
        problem = null
    }

    /** Organisateur : le jeu est fini, tout le monde revient dans la salle ; les connexions restent. */
    private fun endRoomGame() {
        if (connected.isNotEmpty()) send(connected.map { it.id }, SyncMessage.Room(RoomMessage.Back))
        resetGames()
        kind = SyncKind.ROOM
        roomGameRunning = false
    }

    /** Organisateur : un nouveau jeu s'ouvre ; ceux qui avaient quitté le précédent le suivent de nouveau. */
    private fun announceNextGame() {
        if (connected.isNotEmpty()) send(connected.map { it.id }, SyncMessage.Room(RoomMessage.Next))
    }

    /** Annonce la liste des joueurs de la salle aux invités. */
    private fun broadcastRoomMembers() {
        if (!isRoomHost || connected.isEmpty()) return
        send(connected.map { it.id }, SyncMessage.Room(RoomMessage.Members(roomMembers)))
    }

    fun connectTo(endpoint: NearbyEndpoint, deviceName: String) {
        problem = null
        transport.requestConnection(deviceName, endpoint.id)
    }

    /** L'organisateur accepte la connexion en attente. */
    fun accept() {
        val request = pending ?: return
        pending = null
        transport.acceptConnection(request.id)
    }

    /** L'organisateur refuse la connexion en attente. */
    fun refuse() {
        val request = pending ?: return
        pending = null
        transport.rejectConnection(request.id)
    }

    /**
     * Coupe tout : la partie reste sur chaque téléphone, mais n'est plus partagée.
     * Exception, dans une salle : l'organisateur qui quitte un jeu ne coupe rien, il ramène tout le monde dans la salle,
     * et un invité qui quitte un jeu reste dans la salle (pour la fermer ou la quitter vraiment, voir [closeRoom]).
     */
    fun disconnect() {
        if (isRoomHost) {
            endRoomGame()
            problem = null
            return
        }
        if (roomActive && role == SyncRole.GUEST && connected.isNotEmpty()) {
            // Invité d'une salle : quitter un jeu ne fait pas quitter la salle. L'organisateur libère notre place.
            send(connected.map { it.id }, SyncMessage.Room(RoomMessage.Left))
            resetGames()
            kind = SyncKind.ROOM
            guestWaiting = true
            problem = null
            return
        }
        reset()
        problem = null
    }

    private fun reset() {
        transport.stopAll()
        role = SyncRole.NONE
        scanning = false
        advertising = false
        endpoints.clear()
        connected.clear()
        names.clear()
        pending = null
        kind = SyncKind.SCORE
        roomActive = false
        roomName = ""
        roomGameRunning = false
        guestRoomMembers = emptyList()
        guestWaiting = false
        hostCanUndo = false
        hostCanRedo = false
        diceTable = null
        dicePlayer = DICE_UNSET
        president?.reset()
        hearts?.reset()
        tarot?.reset()
        ohHell?.reset()
        barbu?.reset()
        uno?.reset()
        poker?.reset()
        huit?.reset()
        yaniv?.reset()
        rami?.reset()
        flip7?.reset()
        skyjo?.reset()
        domino?.reset()
        trio?.reset()
    }

    /**
     * Remet à zéro l'état de chaque jeu, sans toucher aux connexions : entre deux jeux d'une salle, chaque téléphone
     * repart d'une table vide (les jeux à table en ligne se remettent à zéro eux-mêmes, comme quand on les quitte).
     */
    private fun resetGames() {
        hostCanUndo = false
        hostCanRedo = false
        hostPlayable = false
        diceTable = null
        dicePlayer = DICE_UNSET
        mastermind?.resetLocal()
        ticTacToe?.resetLocal()
        connect4?.resetLocal()
        petitsChevaux?.resetLocal()
        battleship?.resetLocal()
        nim?.resetLocal()
        reflex?.resetLocal()
        emoji?.resetLocal()
        simon?.resetLocal()
        circles?.resetLocal()
        rockPaperScissors?.resetLocal()
        draughts?.resetLocal()
        othello?.resetLocal()
        hangman?.resetLocal()
        chess?.resetLocal()
        werewolf?.resetLocal()
        duoGames.forEach { it.resetLocal() }
        president?.reset()
        hearts?.reset()
        tarot?.reset()
        ohHell?.reset()
        barbu?.reset()
        uno?.reset()
        poker?.reset()
        huit?.reset()
        yaniv?.reset()
        rami?.reset()
        flip7?.reset()
        skyjo?.reset()
        domino?.reset()
        trio?.reset()
    }

    /** Choisit le joueur dont ce téléphone lance les dés ([DICE_ALL] : tous les joueurs). */
    fun chooseDicePlayer(player: Int) {
        dicePlayer = player
    }

    /** Partage le tour de dés que ce téléphone vient de modifier : l'organisateur le reçoit et le relaie aux autres. */
    fun publishDice(table: DiceTable) {
        if (connected.isEmpty() || kind != SyncKind.SCORE) return
        diceTable = table
        send(connected.map { it.id }, SyncMessage.Dice(table))
    }

    /** À appeler à chaque changement de la partie : l'organisateur en envoie l'état complet à tous les invités. */
    fun broadcastState() {
        if (role != SyncRole.HOST || kind != SyncKind.SCORE || connected.isEmpty()) return
        sendState(connected.map { it.id })
    }

    private fun sendState(ids: Collection<String>) {
        val game = game ?: return
        // Les cartes du poker ne voyagent jamais dans l'état commun : chaque invité reçoit sa propre vue ([PokerOnline]).
        val snapshot = game.snapshot().let { saved -> saved.copy(poker = saved.poker?.let { PokerEngine.viewFor(it, -1) }) }
        send(ids, SyncMessage.State(snapshot, game.canUndo, game.canRedo, playable))
    }

    override fun sendOp(op: SyncOp) {
        if (role != SyncRole.GUEST || connected.isEmpty()) return
        send(connected.map { it.id }, SyncMessage.Operation(op))
    }

    /** Nom affiché par le téléphone [id]. */
    fun nameOf(id: String): String = names[id] ?: id

    /** Envoie [message] aux téléphones [ids]. */
    fun sendTo(ids: Collection<String>, message: SyncMessage) = send(ids, message)

    /** Envoie [message] à l'organisateur (invité). */
    fun sendToHost(message: SyncMessage) {
        if (role == SyncRole.GUEST) send(connected.map { it.id }, message)
    }

    /**
     * Coupe la connexion avec un seul téléphone. Dans une salle, on ne chasse personne : un téléphone qui n'a pas
     * de place à la table du jeu en cours reste dans la salle et rejoindra le jeu suivant.
     */
    fun disconnectEndpoint(id: String) {
        if (roomActive) return
        transport.disconnect(id)
        connected.removeAll { it.id == id }
    }

    private fun send(ids: Collection<String>, message: SyncMessage) {
        val bytes = SyncCodec.encode(message)
        if (bytes.size > SyncCodec.MAX_BYTES) {
            problem = SyncProblem.TOO_BIG
            return
        }
        transport.send(ids, bytes)
    }

    // ---------- Ce que rapporte le lien radio ----------

    override fun onEndpointFound(id: String, name: String) {
        if (role == SyncRole.GUEST && endpoints.none { it.id == id }) endpoints.add(NearbyEndpoint(id, name))
    }

    override fun onEndpointLost(id: String) {
        endpoints.removeAll { it.id == id }
    }

    override fun onConnectionInitiated(id: String, name: String, digits: String) {
        names[id] = name
        pending = PendingConnection(id, name, digits)
        // L'invité a choisi lui-même la partie à rejoindre : c'est à l'organisateur de décider.
        if (role == SyncRole.GUEST) transport.acceptConnection(id)
    }

    override fun onConnected(id: String) {
        pending = null
        connected.removeAll { it.id == id }
        connected.add(NearbyEndpoint(id, names[id] ?: id))
        if (role == SyncRole.HOST && kind == SyncKind.SCORE) {
            sendState(listOf(id))
            diceTable?.let { send(listOf(id), SyncMessage.Dice(it)) }
        }
        notifyPeerConnected(id)
        // Salle : le nouveau venu voit la liste des joueurs, et tous les autres aussi.
        broadcastRoomMembers()
    }

    /** Prévient chaque jeu qu'un téléphone est connecté : seul le jeu ouvert s'en occupe. */
    private fun notifyPeerConnected(id: String) {
        mastermind?.onPeerConnected(id)
        ticTacToe?.onPeerConnected(id)
        connect4?.onPeerConnected(id)
        petitsChevaux?.onPeerConnected(id)
        battleship?.onPeerConnected(id)
        nim?.onPeerConnected(id)
        reflex?.onPeerConnected(id)
        emoji?.onPeerConnected(id)
        simon?.onPeerConnected(id)
        circles?.onPeerConnected(id)
        rockPaperScissors?.onPeerConnected(id)
        draughts?.onPeerConnected(id)
        othello?.onPeerConnected(id)
        hangman?.onPeerConnected(id)
        chess?.onPeerConnected(id)
        werewolf?.onPeerConnected(id)
        president?.onPeerConnected(id)
        hearts?.onPeerConnected(id)
        tarot?.onPeerConnected(id)
        ohHell?.onPeerConnected(id)
        barbu?.onPeerConnected(id)
        uno?.onPeerConnected(id)
        poker?.onPeerConnected(id)
        huit?.onPeerConnected(id)
        yaniv?.onPeerConnected(id)
        rami?.onPeerConnected(id)
        flip7?.onPeerConnected(id)
        skyjo?.onPeerConnected(id)
        domino?.onPeerConnected(id)
        trio?.onPeerConnected(id)
        duoGames.forEach { it.onPeerConnected(id) }
    }

    override fun onConnectionFailed(id: String, rejected: Boolean) {
        if (pending?.id == id) pending = null
        if (role == SyncRole.GUEST) problem = if (rejected) SyncProblem.REFUSED else SyncProblem.CONNECTION_FAILED
    }

    override fun onDisconnected(id: String) {
        connected.removeAll { it.id == id }
        notifyPeerDisconnected(id)
        // Salle : les autres voient partir ce joueur.
        broadcastRoomMembers()
        if (role == SyncRole.GUEST && connected.isEmpty()) {
            // La partie reste sur ce téléphone ; les actions s'y appliquent de nouveau directement.
            reset()
            problem = SyncProblem.HOST_LOST
        }
    }

    /** Prévient chaque jeu qu'un téléphone est parti (ou a quitté le jeu) : seul le jeu ouvert s'en occupe. */
    private fun notifyPeerDisconnected(id: String) {
        mastermind?.onPeerDisconnected(id)
        ticTacToe?.onPeerDisconnected(id)
        connect4?.onPeerDisconnected(id)
        petitsChevaux?.onPeerDisconnected(id)
        battleship?.onPeerDisconnected(id)
        nim?.onPeerDisconnected(id)
        reflex?.onPeerDisconnected(id)
        emoji?.onPeerDisconnected(id)
        simon?.onPeerDisconnected(id)
        circles?.onPeerDisconnected(id)
        rockPaperScissors?.onPeerDisconnected(id)
        draughts?.onPeerDisconnected(id)
        othello?.onPeerDisconnected(id)
        hangman?.onPeerDisconnected(id)
        chess?.onPeerDisconnected(id)
        werewolf?.onPeerDisconnected(id)
        president?.onPeerDisconnected(id)
        hearts?.onPeerDisconnected(id)
        tarot?.onPeerDisconnected(id)
        ohHell?.onPeerDisconnected(id)
        barbu?.onPeerDisconnected(id)
        uno?.onPeerDisconnected(id)
        poker?.onPeerDisconnected(id)
        huit?.onPeerDisconnected(id)
        yaniv?.onPeerDisconnected(id)
        rami?.onPeerDisconnected(id)
        flip7?.onPeerDisconnected(id)
        skyjo?.onPeerDisconnected(id)
        domino?.onPeerDisconnected(id)
        trio?.onPeerDisconnected(id)
        duoGames.forEach { it.onPeerDisconnected(id) }
    }

    override fun onMessage(id: String, bytes: ByteArray) {
        val message = SyncCodec.decode(bytes) ?: return
        // Invité qui a quitté le jeu en cours : il ne suit plus rien avant que l'organisateur n'en ouvre un autre.
        if (guestWaiting && role == SyncRole.GUEST && message !is SyncMessage.Room) return
        when (message) {
            is SyncMessage.Mm -> {
                if (role == SyncRole.GUEST) kind = SyncKind.MASTERMIND
                mastermind?.onMessage(id, message.mm)
            }
            is SyncMessage.Ttt -> {
                if (role == SyncRole.GUEST) kind = SyncKind.MORPION
                ticTacToe?.onMessage(id, message.ttt)
            }
            is SyncMessage.C4 -> {
                if (role == SyncRole.GUEST) kind = SyncKind.CONNECT4
                connect4?.onMessage(id, message.c4)
            }
            is SyncMessage.Pc -> {
                if (role == SyncRole.GUEST) kind = SyncKind.PETITS_CHEVAUX
                petitsChevaux?.onMessage(id, message.pc)
            }
            is SyncMessage.Bs -> {
                if (role == SyncRole.GUEST) kind = SyncKind.BATTLESHIP
                battleship?.onMessage(id, message.bs)
            }
            is SyncMessage.Nim -> {
                if (role == SyncRole.GUEST) kind = SyncKind.NIM
                nim?.onMessage(id, message.nim)
            }
            is SyncMessage.Reflex -> {
                if (role == SyncRole.GUEST) kind = SyncKind.REFLEX
                reflex?.onMessage(id, message.reflex)
            }
            is SyncMessage.Emoji -> {
                if (role == SyncRole.GUEST) kind = SyncKind.EMOJI
                emoji?.onMessage(id, message.emoji)
            }
            is SyncMessage.SimonMsg -> {
                if (role == SyncRole.GUEST) kind = SyncKind.SIMON
                simon?.onMessage(id, message.simon)
            }
            is SyncMessage.CirclesMsg -> {
                if (role == SyncRole.GUEST) kind = SyncKind.CIRCLES
                circles?.onMessage(id, message.circles)
            }
            is SyncMessage.Rps -> {
                if (role == SyncRole.GUEST) kind = SyncKind.PFC
                rockPaperScissors?.onMessage(id, message.rps)
            }
            is SyncMessage.Dr -> {
                if (role == SyncRole.GUEST) kind = SyncKind.DRAUGHTS
                draughts?.onMessage(id, message.dr)
            }
            is SyncMessage.Oth -> {
                if (role == SyncRole.GUEST) kind = SyncKind.OTHELLO
                othello?.onMessage(id, message.oth)
            }
            is SyncMessage.Hg -> {
                if (role == SyncRole.GUEST) kind = SyncKind.HANGMAN
                hangman?.onMessage(id, message.hg)
            }
            is SyncMessage.Chess -> {
                if (role == SyncRole.GUEST) kind = SyncKind.CHESS
                chess?.onMessage(id, message.chess)
            }
            is SyncMessage.Duo -> {
                if (role == SyncRole.GUEST) kind = message.kind
                duoGames.firstOrNull { it.kind == message.kind }?.onMessage(id, message.duo)
            }
            is SyncMessage.State -> {
                val game = game ?: return
                if (role == SyncRole.GUEST) {
                    // Dans une salle, c'est l'état de la partie qui annonce à l'invité que l'organisateur a ouvert un jeu de l'appli.
                    kind = SyncKind.SCORE
                    game.loadFromSaved(message.game, keepRound = true)
                    hostCanUndo = message.canUndo
                    hostCanRedo = message.canRedo
                    hostPlayable = message.playable
                    receivedStates++
                }
            }
            is SyncMessage.Pres -> president?.onMessage(id, message.pres)
            is SyncMessage.Hearts -> hearts?.onMessage(id, message.hearts)
            is SyncMessage.Tarot -> tarot?.onMessage(id, message.tarot)
            is SyncMessage.OhHell -> ohHell?.onMessage(id, message.ohHell)
            is SyncMessage.Barbu -> barbu?.onMessage(id, message.barbu)
            is SyncMessage.UnoMsg -> uno?.onMessage(id, message.uno)
            is SyncMessage.PokerMsg -> poker?.onMessage(id, message.poker)
            is SyncMessage.HuitMsg -> huit?.onMessage(id, message.huit)
            is SyncMessage.YanivMsg -> yaniv?.onMessage(id, message.yaniv)
            is SyncMessage.RamiMsg -> rami?.onMessage(id, message.rami)
            is SyncMessage.Flip7Msg -> flip7?.onMessage(id, message.flip7)
            is SyncMessage.SkyjoMsg -> skyjo?.onMessage(id, message.skyjo)
            is SyncMessage.DominoMsg -> domino?.onMessage(id, message.domino)
            is SyncMessage.TrioMsg -> trio?.onMessage(id, message.trio)
            is SyncMessage.WerewolfMsg -> {
                if (role == SyncRole.GUEST) kind = SyncKind.WEREWOLF
                werewolf?.onMessage(id, message.werewolf)
            }
            is SyncMessage.Room -> if (roomActive) onRoomMessage(id, message.room)
            is SyncMessage.Dice -> {
                if (kind != SyncKind.SCORE || connected.isEmpty()) return
                diceTable = message.table
                // L'organisateur relaie le tour aux autres invités.
                if (role == SyncRole.HOST) {
                    val others = connected.map { it.id }.filter { it != id }
                    if (others.isNotEmpty()) send(others, message)
                }
            }
            is SyncMessage.Operation -> {
                val game = game ?: return
                if (role == SyncRole.HOST && kind == SyncKind.SCORE && game.isGameActive) message.op.applyTo(game)
            }
        }
    }

    private fun onRoomMessage(id: String, room: RoomMessage) {
        if (role == SyncRole.HOST) {
            // Un invité a quitté le jeu en cours mais reste dans la salle : sa place à la table se libère.
            if (room == RoomMessage.Left) notifyPeerDisconnected(id)
            return
        }
        when (room) {
            is RoomMessage.Members -> guestRoomMembers = room.names
            RoomMessage.Next -> guestWaiting = false
            RoomMessage.Back -> {
                // L'organisateur a quitté son jeu : on quitte le nôtre et on revient dans la salle, connexion intacte.
                val wasScore = kind == SyncKind.SCORE
                guestWaiting = false
                resetGames()
                kind = SyncKind.ROOM
                if (wasScore) game?.closeGame()
                roomBackCount++
            }
            RoomMessage.Left -> Unit
        }
    }

    override fun onStartFailed() {
        reset()
        problem = SyncProblem.START_FAILED
    }

    private companion object {
        val SHAREABLE_MODES = setOf(ScoreMode.TABLE, ScoreMode.COUNTER, ScoreMode.VARIABLE_TEAMS, ScoreMode.POKER)
    }
}

/** [SyncSession.dicePlayer] tant qu'on n'a pas choisi qui joue sur ce téléphone. */
internal const val DICE_UNSET = -1

/** [SyncSession.dicePlayer] quand ce téléphone lance les dés de tous les joueurs. */
internal const val DICE_ALL = -2
