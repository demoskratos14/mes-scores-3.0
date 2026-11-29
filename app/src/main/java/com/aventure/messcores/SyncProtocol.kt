package com.aventure.messcores

import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/**
 * Partage d'une partie entre deux téléphones : un téléphone, l'organisateur, détient la partie. L'invité
 * ne la modifie jamais lui-même : il envoie ce qu'il fait ([SyncOp]) à l'organisateur, qui l'applique puis
 * renvoie l'état complet de la partie ([SyncMessage.State]) à tous les téléphones connectés.
 */
internal sealed interface SyncOp {
    data class SetCell(val round: Int, val player: Int, val baseValue: Int?, val isNegative: Boolean) : SyncOp
    data class SetMultiplier(val round: Int, val player: Int, val multiplierId: String) : SyncOp
    data class IncrementCounter(val player: Int, val delta: Int) : SyncOp
    data class SetPhase(val player: Int, val phase: Int) : SyncOp
    data class AddTeamRound(
        val teamALabel: String,
        val teamAPlayers: Set<Int>,
        val baseValue: Int,
        val isNegative: Boolean,
        val multiplierId: String
    ) : SyncOp
    data class AppendTeamRound(val round: TeamRound) : SyncOp
    data class ReplaceTeamRound(val index: Int, val round: TeamRound) : SyncOp
    data class RemoveTeamRound(val index: Int) : SyncOp
    data class SetPlayerColor(val player: Int, val colorArgb: Int) : SyncOp
    data object Undo : SyncOp
    data object Redo : SyncOp
}

/**
 * Le tour de dés partagé entre les téléphones d'une partie de dés : à qui c'est de jouer, les dés ([turn], voir
 * [DiceTurn.snapshot]) et, au Cochon, le total du tour et s'il est perdu.
 */
internal data class DiceTable(val player: Int, val turn: List<Int>, val pigTotal: Int, val pigBust: Boolean)

/** Un message échangé entre les téléphones. */
internal sealed interface SyncMessage {
    /**
     * L'état complet de la partie, de l'organisateur vers les invités. [canUndo] et [canRedo] : boutons Annuler et Rétablir.
     * [playable] : l'organisateur joue en version jouable (page des dés) plutôt qu'avec la feuille de scores seule.
     */
    data class State(
        val game: SavedGame,
        val canUndo: Boolean,
        val canRedo: Boolean,
        val playable: Boolean = false
    ) : SyncMessage

    /** Une action de l'invité, à faire exécuter par l'organisateur. */
    data class Operation(val op: SyncOp) : SyncMessage

    /** Un message du Mastermind chacun sur son téléphone (voir [MastermindOnline]). */
    data class Mm(val mm: MmMessage) : SyncMessage

    /** Un message du touché coulé chacun sur son téléphone (voir [BattleshipOnline]). */
    data class Bs(val bs: BsMessage) : SyncMessage

    /** Un message du Morpion chacun sur son téléphone (voir [TicTacToeOnline]). */
    data class Ttt(val ttt: TttMessage) : SyncMessage

    /** Un message du Puissance 4 chacun sur son téléphone (voir [Connect4Online]). */
    data class C4(val c4: C4Message) : SyncMessage

    /** Un message des petits chevaux chacun sur son téléphone (voir [PetitsChevauxOnline]). */
    data class Pc(val pc: PetitsChevauxMessage) : SyncMessage

    /** Un message du jeu des allumettes chacun sur son téléphone (voir [NimOnline]). */
    data class Nim(val nim: NimMessage) : SyncMessage

    /** Un message du Duel de réflexes chacun sur son téléphone (voir [ReflexOnline]). */
    data class Reflex(val reflex: ReflexMessage) : SyncMessage

    /** Un message de la Chasse à l'émoji chacun sur son téléphone (voir [EmojiOnline]). */
    data class Emoji(val emoji: EmojiMessage) : SyncMessage

    /** Un message du Simon chacun sur son téléphone (voir [SimonOnline]). */
    data class SimonMsg(val simon: SimonMessage) : SyncMessage

    /** Un message des Ronds chacun sur son téléphone (voir [CirclesOnline]). */
    data class CirclesMsg(val circles: CirclesMessage) : SyncMessage

    /** Un message de Pierre-feuille-ciseaux chacun sur son téléphone (voir [RockPaperScissorsOnline]). */
    data class Rps(val rps: RpsMessage) : SyncMessage

    /** Un message d'un jeu à deux joueurs chacun sur son téléphone ([kind] : Gomoku ou Pipopipette, voir [DuoOnline]). */
    data class Duo(val kind: SyncKind, val duo: DuoMessage) : SyncMessage

    /** Un message des dames chacun sur son téléphone (voir [DraughtsOnline]). */
    data class Dr(val dr: DrMessage) : SyncMessage

    /** Un message de l'Othello chacun sur son téléphone (voir [OthelloOnline]). */
    data class Oth(val oth: OthMessage) : SyncMessage

    /** Un message du Pendu chacun sur son téléphone (voir [HangmanOnline]). */
    data class Hg(val hg: HgMessage) : SyncMessage

    /** Un message des échecs chacun sur son téléphone (voir [ChessOnline]). */
    data class Chess(val chess: ChessMessage) : SyncMessage

    /** Un message du Président chacun sur son téléphone, sur la connexion de la feuille de scores (voir [PresidentOnline]). */
    data class Pres(val pres: PresMessage) : SyncMessage

    /** Un message de Cœurs chacun sur son téléphone, sur la connexion de la feuille de scores (voir [HeartsOnline]). */
    data class Hearts(val hearts: HeartsMsg) : SyncMessage

    /** Un message de Tarot chacun sur son téléphone, sur la connexion de la feuille de scores (voir [TarotOnline]). */
    data class Tarot(val tarot: TarotMsg) : SyncMessage

    /** Un message de Barbu chacun sur son téléphone, sur la connexion de la feuille de scores (voir [BarbuOnline]). */
    data class Barbu(val barbu: BarbuMsg) : SyncMessage

    /** Un message d'Oh Hell chacun sur son téléphone, sur la connexion de la feuille de scores (voir [OhHellOnline]). */
    data class OhHell(val ohHell: OhHellMsg) : SyncMessage

    /** Un message du Uno chacun sur son téléphone, sur la connexion de la feuille de scores (voir [UnoOnline]). */
    data class UnoMsg(val uno: UnoMessage) : SyncMessage

    /** Un message du Huit américain chacun sur son téléphone, sur la connexion de la feuille de scores (voir [HuitOnline]). */
    data class HuitMsg(val huit: HuitMessage) : SyncMessage

    /** Un message du Yaniv chacun sur son téléphone, sur la connexion de la feuille de scores (voir [YanivOnline]). */
    data class YanivMsg(val yaniv: YanivMessage) : SyncMessage

    /** Un message du Rami chacun sur son téléphone, sur la connexion de la feuille de scores (voir [RamiOnline]). */
    data class RamiMsg(val rami: RamiMessage) : SyncMessage

    /** Un message de Flip 7 chacun sur son téléphone, sur la connexion de la feuille de scores (voir [Flip7Online]). */
    data class Flip7Msg(val flip7: Flip7Message) : SyncMessage

    /** Un message du Skyjo Action chacun sur son téléphone, sur la connexion de la feuille de scores (voir [SkyjoActionOnline]). */
    data class SkyjoMsg(val skyjo: SkyjoMessage) : SyncMessage

    /** Un message du Domino chacun sur son téléphone, sur la connexion de la feuille de scores (voir [DominoOnline]). */
    data class DominoMsg(val domino: DominoMessage) : SyncMessage

    /** Un message du Trio chacun sur son téléphone, sur la connexion de la feuille de scores (voir [TrioOnline]). */
    data class TrioMsg(val trio: TrioMessage) : SyncMessage

    /** Un message du Loup-garou chacun sur son téléphone, dans la salle (voir [WerewolfOnline]). */
    data class WerewolfMsg(val werewolf: WerewolfMessage) : SyncMessage

    /** Un message du poker chacun sur son téléphone, sur la connexion de la feuille de scores (voir [PokerOnline]). */
    data class PokerMsg(val poker: PokerMessage) : SyncMessage

    /** Le tour de dés en cours, envoyé par le téléphone du joueur qui joue (l'organisateur le relaie aux autres). */
    data class Dice(val table: DiceTable) : SyncMessage

    /** Un message de la salle multijoueur, de l'organisateur vers les invités (voir [RoomMessage]). */
    data class Room(val room: RoomMessage) : SyncMessage
}

/** Ce que l'organisateur d'une salle dit à ses invités, en dehors des jeux eux-mêmes. */
internal sealed interface RoomMessage {
    /** Les joueurs présents dans la salle, l'organisateur en premier. */
    data class Members(val names: List<String>) : RoomMessage

    /** L'organisateur quitte le jeu en cours : tout le monde revient dans la salle, en attendant le jeu suivant. */
    data object Back : RoomMessage

    /** L'organisateur ouvre un nouveau jeu : les invités qui avaient quitté le précédent peuvent le suivre. */
    data object Next : RoomMessage

    /** Invité vers organisateur : je quitte le jeu en cours mais je reste dans la salle (ma place se libère). */
    data object Left : RoomMessage
}

/** Exécute sur la partie de l'organisateur l'action reçue d'un invité. */
internal fun SyncOp.applyTo(game: ScoreViewModel) {
    when (this) {
        is SyncOp.SetCell -> game.setCell(round, player, baseValue, isNegative)
        is SyncOp.SetMultiplier -> game.setMultiplier(round, player, multiplierId)
        is SyncOp.IncrementCounter -> game.incrementCounter(player, delta)
        is SyncOp.SetPhase -> game.setPhase(player, phase)
        is SyncOp.AddTeamRound -> game.addTeamRound(teamALabel, teamAPlayers, baseValue, isNegative, multiplierId)
        is SyncOp.AppendTeamRound -> game.appendTeamRound(round)
        is SyncOp.ReplaceTeamRound -> game.replaceTeamRound(index, round)
        is SyncOp.RemoveTeamRound -> game.removeTeamRound(index)
        is SyncOp.SetPlayerColor -> game.setPlayerColor(player, Color(colorArgb))
        SyncOp.Undo -> game.undo()
        SyncOp.Redo -> game.redo()
    }
}

private fun SyncOp.toJson(): JSONObject {
    val json = JSONObject()
    when (this) {
        is SyncOp.SetCell -> {
            json.put("op", "setCell").put("round", round).put("player", player).put("negative", isNegative)
            if (baseValue != null) json.put("value", baseValue)
        }
        is SyncOp.SetMultiplier ->
            json.put("op", "setMultiplier").put("round", round).put("player", player).put("multiplier", multiplierId)
        is SyncOp.IncrementCounter -> json.put("op", "increment").put("player", player).put("delta", delta)
        is SyncOp.SetPhase -> json.put("op", "setPhase").put("player", player).put("phase", phase)
        is SyncOp.AddTeamRound -> {
            json.put("op", "addTeamRound").put("label", teamALabel).put("value", baseValue)
                .put("negative", isNegative).put("multiplier", multiplierId)
            json.put("players", JSONArray(teamAPlayers.sorted()))
        }
        is SyncOp.AppendTeamRound -> json.put("op", "appendTeamRound").put("round", round.toJson())
        is SyncOp.ReplaceTeamRound -> json.put("op", "replaceTeamRound").put("index", index).put("round", round.toJson())
        is SyncOp.RemoveTeamRound -> json.put("op", "removeTeamRound").put("index", index)
        is SyncOp.SetPlayerColor -> json.put("op", "setColor").put("player", player).put("color", colorArgb)
        SyncOp.Undo -> json.put("op", "undo")
        SyncOp.Redo -> json.put("op", "redo")
    }
    return json
}

private fun syncOpFromJson(json: JSONObject): SyncOp? = when (json.getString("op")) {
    "setCell" -> SyncOp.SetCell(
        round = json.getInt("round"),
        player = json.getInt("player"),
        baseValue = if (json.has("value")) json.getInt("value") else null,
        isNegative = json.optBoolean("negative")
    )
    "setMultiplier" -> SyncOp.SetMultiplier(json.getInt("round"), json.getInt("player"), json.getString("multiplier"))
    "increment" -> SyncOp.IncrementCounter(json.getInt("player"), json.getInt("delta"))
    "setPhase" -> SyncOp.SetPhase(json.getInt("player"), json.getInt("phase"))
    "addTeamRound" -> {
        val players = json.getJSONArray("players")
        SyncOp.AddTeamRound(
            teamALabel = json.getString("label"),
            teamAPlayers = (0 until players.length()).map { players.getInt(it) }.toSet(),
            baseValue = json.getInt("value"),
            isNegative = json.optBoolean("negative"),
            multiplierId = json.getString("multiplier")
        )
    }
    "appendTeamRound" -> SyncOp.AppendTeamRound(teamRoundFromJson(json.getJSONObject("round")))
    "replaceTeamRound" -> SyncOp.ReplaceTeamRound(json.getInt("index"), teamRoundFromJson(json.getJSONObject("round")))
    "removeTeamRound" -> SyncOp.RemoveTeamRound(json.getInt("index"))
    "setColor" -> SyncOp.SetPlayerColor(json.getInt("player"), json.getInt("color"))
    "undo" -> SyncOp.Undo
    "redo" -> SyncOp.Redo
    else -> null
}

/** Met un [SyncMessage] en octets (JSON compressé) et inversement. */
internal object SyncCodec {

    /** Version du protocole : deux téléphones de versions incompatibles s'ignorent au lieu de se tromper. */
    const val VERSION = 2

    /** Taille maximale d'un message : celle qu'accepte Nearby Connections pour un envoi d'octets. */
    const val MAX_BYTES = 32 * 1024

    // Garde-fou à la lecture : un message décompressé ne dépasse jamais cette taille.
    private const val MAX_DECODED_BYTES = 2_000_000

    fun encode(message: SyncMessage): ByteArray {
        val json = JSONObject().put("v", VERSION)
        when (message) {
            is SyncMessage.State -> json.put("t", "state").put("game", message.game.toJson())
                .put("undo", message.canUndo).put("redo", message.canRedo).put("playable", message.playable)
            is SyncMessage.Operation -> json.put("t", "op").put("op", message.op.toJson())
            is SyncMessage.Mm -> json.put("t", "mm").put("mm", message.mm.toJson())
            is SyncMessage.Bs -> json.put("t", "bs").put("bs", message.bs.toJson())
            is SyncMessage.Ttt -> json.put("t", "ttt").put("ttt", message.ttt.toJson())
            is SyncMessage.C4 -> json.put("t", "c4").put("c4", message.c4.toJson())
            is SyncMessage.Pc -> json.put("t", "pc").put("pc", message.pc.toJson())
            is SyncMessage.Nim -> json.put("t", "nim").put("nim", message.nim.toJson())
            is SyncMessage.Reflex -> json.put("t", "rfx").put("rfx", message.reflex.toJson())
            is SyncMessage.Emoji -> json.put("t", "emo").put("emo", message.emoji.toJson())
            is SyncMessage.SimonMsg -> json.put("t", "simon").put("simon", message.simon.toJson())
            is SyncMessage.CirclesMsg -> json.put("t", "circles").put("circles", message.circles.toJson())
            is SyncMessage.Rps -> json.put("t", "rps").put("rps", message.rps.toJson())
            is SyncMessage.Duo -> json.put("t", "duo").put("g", message.kind.name).put("duo", message.duo.toJson())
            is SyncMessage.Dr -> json.put("t", "dr").put("dr", message.dr.toJson())
            is SyncMessage.Oth -> json.put("t", "oth").put("oth", message.oth.toJson())
            is SyncMessage.Hg -> json.put("t", "hg").put("hg", message.hg.toJson())
            is SyncMessage.Chess -> json.put("t", "chess").put("chess", message.chess.toJson())
            is SyncMessage.Pres -> json.put("t", "pres").put("pres", message.pres.toJson())
            is SyncMessage.Hearts -> json.put("t", "hearts").put("hearts", message.hearts.toJson())
            is SyncMessage.Tarot -> json.put("t", "tarot").put("tarot", message.tarot.toJson())
            is SyncMessage.OhHell -> json.put("t", "ohhell").put("ohhell", message.ohHell.toJson())
            is SyncMessage.Barbu -> json.put("t", "barbu").put("barbu", message.barbu.toJson())
            is SyncMessage.UnoMsg -> json.put("t", "uno").put("uno", message.uno.toJson())
            is SyncMessage.HuitMsg -> json.put("t", "huit").put("huit", message.huit.toJson())
            is SyncMessage.YanivMsg -> json.put("t", "yaniv").put("yaniv", message.yaniv.toJson())
            is SyncMessage.RamiMsg -> json.put("t", "rami").put("rami", message.rami.toJson())
            is SyncMessage.Flip7Msg -> json.put("t", "flip7").put("flip7", message.flip7.toJson())
            is SyncMessage.SkyjoMsg -> json.put("t", "skyjo").put("skyjo", message.skyjo.toJson())
            is SyncMessage.DominoMsg -> json.put("t", "domino").put("domino", message.domino.toJson())
            is SyncMessage.TrioMsg -> json.put("t", "trio").put("trio", message.trio.toJson())
            is SyncMessage.WerewolfMsg -> json.put("t", "ww").put("ww", message.werewolf.toJson())
            is SyncMessage.PokerMsg -> json.put("t", "poker").put("poker", message.poker.toJson())
            is SyncMessage.Room -> when (val room = message.room) {
                is RoomMessage.Members -> json.put("t", "room").put("k", "members")
                    .put("names", JSONArray().also { array -> room.names.forEach { array.put(it) } })
                RoomMessage.Back -> json.put("t", "room").put("k", "back")
                RoomMessage.Next -> json.put("t", "room").put("k", "next")
                RoomMessage.Left -> json.put("t", "room").put("k", "left")
            }
            is SyncMessage.Dice -> json.put("t", "dice").put("player", message.table.player)
                .put("turn", JSONArray().also { array -> message.table.turn.forEach { array.put(it) } })
                .put("pig", message.table.pigTotal).put("bust", message.table.pigBust)
        }
        val out = ByteArrayOutputStream()
        GZIPOutputStream(out).use { it.write(json.toString().toByteArray(Charsets.UTF_8)) }
        return out.toByteArray()
    }

    /** Le message codé dans [bytes], ou null s'il est illisible, trop gros ou d'une autre version. */
    fun decode(bytes: ByteArray): SyncMessage? {
        return try {
            val raw = inflate(bytes) ?: return null
            val json = JSONObject(String(raw, Charsets.UTF_8))
            if (json.optInt("v") != VERSION) return null
            when (json.optString("t")) {
                "state" -> SyncMessage.State(
                    game = SavedGame.fromJson(json.getJSONObject("game")),
                    canUndo = json.optBoolean("undo"),
                    canRedo = json.optBoolean("redo"),
                    playable = json.optBoolean("playable")
                )
                "op" -> syncOpFromJson(json.getJSONObject("op"))?.let { SyncMessage.Operation(it) }
                "mm" -> mmMessageFromJson(json.getJSONObject("mm"))?.let { SyncMessage.Mm(it) }
                "bs" -> bsMessageFromJson(json.getJSONObject("bs"))?.let { SyncMessage.Bs(it) }
                "ttt" -> tttMessageFromJson(json.getJSONObject("ttt"))?.let { SyncMessage.Ttt(it) }
                "c4" -> c4MessageFromJson(json.getJSONObject("c4"))?.let { SyncMessage.C4(it) }
                "pc" -> petitsChevauxMessageFromJson(json.getJSONObject("pc"))?.let { SyncMessage.Pc(it) }
                "nim" -> nimMessageFromJson(json.getJSONObject("nim"))?.let { SyncMessage.Nim(it) }
                "rfx" -> reflexMessageFromJson(json.getJSONObject("rfx"))?.let { SyncMessage.Reflex(it) }
                "emo" -> emojiMessageFromJson(json.getJSONObject("emo"))?.let { SyncMessage.Emoji(it) }
                "simon" -> simonMessageFromJson(json.getJSONObject("simon"))?.let { SyncMessage.SimonMsg(it) }
                "circles" -> circlesMessageFromJson(json.getJSONObject("circles"))?.let { SyncMessage.CirclesMsg(it) }
                "rps" -> rpsMessageFromJson(json.getJSONObject("rps"))?.let { SyncMessage.Rps(it) }
                "duo" -> {
                    val kind = SyncKind.valueOf(json.getString("g"))
                    if (kind != SyncKind.GOMOKU && kind != SyncKind.DOTS) return null
                    duoMessageFromJson(json.getJSONObject("duo"))?.let { SyncMessage.Duo(kind, it) }
                }
                "dr" -> drMessageFromJson(json.getJSONObject("dr"))?.let { SyncMessage.Dr(it) }
                "oth" -> othMessageFromJson(json.getJSONObject("oth"))?.let { SyncMessage.Oth(it) }
                "hg" -> hgMessageFromJson(json.getJSONObject("hg"))?.let { SyncMessage.Hg(it) }
                "chess" -> chessMessageFromJson(json.getJSONObject("chess"))?.let { SyncMessage.Chess(it) }
                "pres" -> presMessageFromJson(json.getJSONObject("pres"))?.let { SyncMessage.Pres(it) }
                "hearts" -> heartsMsgFromJson(json.getJSONObject("hearts"))?.let { SyncMessage.Hearts(it) }
                "tarot" -> tarotMsgFromJson(json.getJSONObject("tarot"))?.let { SyncMessage.Tarot(it) }
                "ohhell" -> ohHellMsgFromJson(json.getJSONObject("ohhell"))?.let { SyncMessage.OhHell(it) }
                "barbu" -> barbuMsgFromJson(json.getJSONObject("barbu"))?.let { SyncMessage.Barbu(it) }
                "uno" -> unoMessageFromJson(json.getJSONObject("uno"))?.let { SyncMessage.UnoMsg(it) }
                "huit" -> huitMessageFromJson(json.getJSONObject("huit"))?.let { SyncMessage.HuitMsg(it) }
                "yaniv" -> yanivMessageFromJson(json.getJSONObject("yaniv"))?.let { SyncMessage.YanivMsg(it) }
                "rami" -> ramiMessageFromJson(json.getJSONObject("rami"))?.let { SyncMessage.RamiMsg(it) }
                "flip7" -> flip7MessageFromJson(json.getJSONObject("flip7"))?.let { SyncMessage.Flip7Msg(it) }
                "skyjo" -> skyjoMessageFromJson(json.getJSONObject("skyjo"))?.let { SyncMessage.SkyjoMsg(it) }
                "domino" -> dominoMessageFromJson(json.getJSONObject("domino"))?.let { SyncMessage.DominoMsg(it) }
                "trio" -> trioMessageFromJson(json.getJSONObject("trio"))?.let { SyncMessage.TrioMsg(it) }
                "ww" -> werewolfMessageFromJson(json.getJSONObject("ww"))?.let { SyncMessage.WerewolfMsg(it) }
                "poker" -> pokerMessageFromJson(json.getJSONObject("poker"))?.let { SyncMessage.PokerMsg(it) }
                "room" -> when (json.optString("k")) {
                    "members" -> {
                        val names = json.getJSONArray("names")
                        SyncMessage.Room(RoomMessage.Members((0 until names.length()).map { names.getString(it) }))
                    }
                    "back" -> SyncMessage.Room(RoomMessage.Back)
                    "next" -> SyncMessage.Room(RoomMessage.Next)
                    "left" -> SyncMessage.Room(RoomMessage.Left)
                    else -> null
                }
                "dice" -> {
                    val turn = json.getJSONArray("turn")
                    SyncMessage.Dice(
                        DiceTable(
                            player = json.getInt("player"),
                            turn = (0 until turn.length()).map { turn.getInt(it) },
                            pigTotal = json.getInt("pig"),
                            pigBust = json.getBoolean("bust")
                        )
                    )
                }
                else -> null
            }
        } catch (e: Exception) {
            // Message corrompu ou venant d'une autre version : on l'ignore.
            null
        }
    }

    private fun inflate(bytes: ByteArray): ByteArray? {
        val out = ByteArrayOutputStream()
        GZIPInputStream(ByteArrayInputStream(bytes)).use { input ->
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                total += read
                if (total > MAX_DECODED_BYTES) return null
                out.write(buffer, 0, read)
            }
        }
        return out.toByteArray()
    }
}
