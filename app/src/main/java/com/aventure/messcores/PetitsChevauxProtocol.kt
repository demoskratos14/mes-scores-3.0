package com.aventure.messcores

import org.json.JSONArray
import org.json.JSONObject

/** Ce qui s'est passé de particulier à la table des petits chevaux, à afficher aux joueurs. */
internal enum class PetitsChevauxNotice { NONE, PLAYER_LEFT, HOST_LEFT }

/**
 * Le dernier lancer ou le dernier coup de la partie, pour le dire à tous les joueurs. [outcome] est le numéro d'un
 * [PetitsChevauxRollOutcome] pour un lancer, -1 pour un coup. [seq] change à chaque lancer ou coup (0 : rien n'a encore été joué).
 */
internal data class PetitsChevauxEvent(
    val seat: Int = -1,
    val value: Int = 0,
    val outcome: Int = -1,
    val captured: Int = 0,
    val goal: Boolean = false,
    val finished: Boolean = false,
    val seq: Int = 0
)

/**
 * Messages des petits chevaux chacun sur son téléphone (voir [PetitsChevauxOnline]). L'organisateur tient la partie, tire les dés
 * et envoie son état complet à chaque invité après chaque changement ; un invité ne lui envoie que ses actions.
 */
internal sealed interface PetitsChevauxMessage {
    /**
     * Organisateur → invité : les joueurs à la table, la place [seat] du destinataire, la partie ([game], voir
     * [PetitsChevauxGame.save] ; null tant qu'elle n'est pas lancée), le dernier événement et ce qui s'est passé à la table.
     */
    data class Table(
        val names: List<String>,
        val seat: Int,
        val game: List<Int>?,
        val event: PetitsChevauxEvent,
        val notice: PetitsChevauxNotice
    ) : PetitsChevauxMessage

    /** Invité → organisateur : je lance le dé (c'est l'organisateur qui le tire). */
    data object Roll : PetitsChevauxMessage

    /** Invité → organisateur : je joue mon pion [pawn] (0 à 3). */
    data class Move(val pawn: Int) : PetitsChevauxMessage
}

internal fun PetitsChevauxMessage.toJson(): JSONObject {
    val json = JSONObject()
    when (this) {
        is PetitsChevauxMessage.Table -> {
            json.put("k", "table")
                .put("names", JSONArray().also { array -> names.forEach { array.put(it) } })
                .put("seat", seat)
                .put("notice", notice.name)
                .put(
                    "ev",
                    JSONArray().also { array ->
                        array.put(event.seat).put(event.value).put(event.outcome).put(event.captured)
                            .put(if (event.goal) 1 else 0).put(if (event.finished) 1 else 0).put(event.seq)
                    }
                )
            if (game != null) json.put("game", JSONArray().also { array -> game.forEach { array.put(it) } })
        }
        PetitsChevauxMessage.Roll -> json.put("k", "roll")
        is PetitsChevauxMessage.Move -> json.put("k", "move").put("p", pawn)
    }
    return json
}

internal fun petitsChevauxMessageFromJson(json: JSONObject): PetitsChevauxMessage? = when (json.getString("k")) {
    "table" -> {
        val names = json.getJSONArray("names")
        val game = json.optJSONArray("game")
        val ev = json.getJSONArray("ev")
        PetitsChevauxMessage.Table(
            names = (0 until names.length()).map { names.getString(it) },
            seat = json.getInt("seat"),
            // Une partie illisible est refusée plus loin par PetitsChevauxGame.restore : la table reste alors à rassembler.
            game = game?.let { array -> (0 until array.length()).map { array.getInt(it) } },
            event = if (ev.length() >= 7) {
                PetitsChevauxEvent(
                    seat = ev.getInt(0),
                    value = ev.getInt(1),
                    outcome = ev.getInt(2),
                    captured = ev.getInt(3).coerceAtLeast(0),
                    goal = ev.getInt(4) == 1,
                    finished = ev.getInt(5) == 1,
                    seq = ev.getInt(6).coerceAtLeast(0)
                )
            } else {
                PetitsChevauxEvent()
            },
            notice = PetitsChevauxNotice.valueOf(json.getString("notice"))
        )
    }
    "roll" -> PetitsChevauxMessage.Roll
    "move" -> PetitsChevauxMessage.Move(json.getInt("p"))
    else -> null
}
