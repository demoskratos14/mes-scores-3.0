package com.aventure.messcores

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.delay

/**
 * Les petits chevaux, de 2 à 4 joueurs : sur un seul téléphone (on se passe l'appareil) ou chacun sur le sien (voir
 * [PetitsChevauxOnline]). Le plateau est en 3D (voir [PetitsChevauxScene]) : on le tourne en glissant le doigt, on lance le
 * dé avec le bouton et on touche un pion soulevé pour le jouer (des boutons « Pion n » font la même chose). Les règles sont
 * celles de [PetitsChevauxGame].
 */
@Composable
internal fun PetitsChevauxScreen(
    players: List<String>,
    online: PetitsChevauxOnline,
    onExit: () -> Unit
) {
    var showQuit by rememberSaveable { mutableStateOf(false) }
    // Hors partie à plusieurs téléphones, le retour système quitte simplement l'écran.
    BackHandler(enabled = online.active) {
        if (online.notice == PetitsChevauxNotice.HOST_LEFT) {
            online.leave()
            onExit()
        } else {
            showQuit = true
        }
    }

    if (online.active) {
        OnlinePetitsChevaux(online = online, onQuit = { showQuit = true }, onClose = {
            online.leave()
            onExit()
        })
    } else {
        LocalPetitsChevaux(players = players)
    }

    if (showQuit && online.active) {
        AlertDialog(
            onDismissRequest = { showQuit = false },
            title = { Text(stringResource(R.string.morpion_quit_title)) },
            text = { Text(stringResource(R.string.morpion_quit_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showQuit = false
                    online.leave()
                    onExit()
                }) {
                    Text(stringResource(R.string.mm_quit_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuit = false }) { Text(stringResource(R.string.quit_continue)) }
            }
        )
    }
}

// ---------- Un seul téléphone ----------

private val EventSaver = listSaver<PetitsChevauxEvent, Int>(
    save = {
        listOf(it.seat, it.value, it.outcome, it.captured, if (it.goal) 1 else 0, if (it.finished) 1 else 0, it.seq)
    },
    restore = {
        PetitsChevauxEvent(it[0], it[1], it[2], it[3], it[4] == 1, it[5] == 1, it[6])
    }
)

@Composable
private fun LocalPetitsChevaux(players: List<String>) {
    val seats = players.size.coerceIn(PetitsChevauxOnline.MIN_PLAYERS, PetitsChevauxOnline.MAX_PLAYERS)
    val colors = PetitsChevaux.defaultColors(seats)
    val colorNames = pcColorNames()
    val names = (0 until seats).map { players.getOrNull(it) ?: colorNames[colors[it]] }

    // Tout est gardé quand l'écran tourne (la partie sous forme d'entiers, voir PetitsChevauxGame.save).
    var saved by rememberSaveable { mutableStateOf(PetitsChevauxGame.start(colors)!!.save().toIntArray()) }
    var event by rememberSaveable(stateSaver = EventSaver) { mutableStateOf(PetitsChevauxEvent()) }
    val game = remember(saved) { PetitsChevauxGame.restore(saved.toList()) ?: PetitsChevauxGame.start(colors)!! }

    fun doRoll() {
        val rolled = game.roll(Random.nextInt(1, 7)) ?: return
        event = PetitsChevauxEvent(seat = game.turn, value = rolled.value, outcome = rolled.outcome.ordinal, seq = event.seq + 1)
        saved = rolled.game.save().toIntArray()
    }

    fun doMove(pawn: Int) {
        val moved = game.move(pawn) ?: return
        event = PetitsChevauxEvent(
            seat = game.turn,
            value = game.dice,
            outcome = -1,
            captured = moved.captured.size,
            goal = moved.reachedGoal,
            finished = moved.finishedSeat,
            seq = event.seq + 1
        )
        saved = moved.game.save().toIntArray()
    }

    PcTable(
        game = game,
        names = names,
        viewSeat = -1,
        myTurn = !game.isOver,
        event = event,
        onRoll = ::doRoll,
        onMove = ::doMove,
        onNewGame = {
            saved = PetitsChevauxGame.start(colors)!!.save().toIntArray()
            event = PetitsChevauxEvent()
        },
        onQuit = null
    )
}

// ---------- Chacun sur son téléphone ----------

/** La partie à plusieurs téléphones : la table qui se rassemble, puis le plateau. */
@Composable
private fun OnlinePetitsChevaux(online: PetitsChevauxOnline, onQuit: () -> Unit, onClose: () -> Unit) {
    if (online.notice == PetitsChevauxNotice.HOST_LEFT) {
        PcCard {
            PcTitle()
            Text(text = stringResource(R.string.morpion_online_host_left), style = MaterialTheme.typography.titleMedium)
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.common_close)) }
        }
        return
    }
    val game = online.game
    if (game == null || !online.ready) {
        PcCard {
            PcTitle()
            if (online.notice == PetitsChevauxNotice.PLAYER_LEFT) {
                Text(
                    text = stringResource(R.string.morpion_online_notice_left),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Text(
                text = stringResource(R.string.pc_lobby_players, online.lobby.joinToString(", ")),
                style = MaterialTheme.typography.bodyLarge
            )
            if (online.isHost) {
                Text(text = stringResource(R.string.pc_lobby_host_hint), style = MaterialTheme.typography.bodyMedium)
                Button(onClick = online::start, enabled = online.ready, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.pc_start))
                }
            } else {
                Text(
                    text = stringResource(R.string.pc_lobby_guest_wait, online.lobby.firstOrNull().orEmpty()),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            OutlinedButton(onClick = onQuit, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.morpion_online_leave))
            }
        }
        return
    }
    PcTable(
        game = game,
        names = online.lobby,
        viewSeat = online.seat,
        myTurn = online.myTurn,
        event = online.event,
        onRoll = online::roll,
        onMove = online::move,
        onNewGame = if (online.isHost) ({ online.newGame() }) else null,
        onQuit = onQuit
    )
}

// ---------- Le plateau et les commandes ----------

/**
 * Le plateau en 3D, le dé et les boutons. [viewSeat] est la place dont le bras est tourné vers la caméra au départ (-1 : un
 * seul téléphone, vue de côté) ; [myTurn] dit si ce téléphone peut lancer le dé ou jouer un pion ; [onNewGame] est null quand ce
 * téléphone ne peut pas relancer une partie. Un lancer de dé (nouveau numéro d'événement) fait rouler le dé sur le plateau ; les
 * pions ne se jouent qu'une fois le dé arrêté. Les textes sont blancs : ils sont posés sur le fond de l'appli.
 */
@Composable
private fun PcTable(
    game: PetitsChevauxGame,
    names: List<String>,
    viewSeat: Int,
    myTurn: Boolean,
    event: PetitsChevauxEvent,
    onRoll: () -> Unit,
    onMove: (Int) -> Unit,
    onNewGame: (() -> Unit)?,
    onQuit: (() -> Unit)?
) {
    val context = LocalContext.current
    val sceneHolder = remember { PetitsChevauxScene(context.assets) }
    val colorNames = pcColorNames()
    val defaultYaw = if (viewSeat in 0 until game.seats) PetitsChevauxCamera.yawFor(game.colors[viewSeat]) else 0f
    var yaw by rememberSaveable(defaultYaw) { mutableFloatStateOf(defaultYaw) }
    var zoom by rememberSaveable { mutableFloatStateOf(1f) }

    // Le dé roule à chaque nouveau lancer, mais pas quand on arrive dans une partie ou que l'écran tourne (le numéro du dernier
    // lancer montré est gardé).
    val rollEvent = event.seq > 0 && event.outcome >= 0
    var shownSeq by rememberSaveable { mutableIntStateOf(event.seq) }
    var progress by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(event.seq) {
        if (rollEvent && event.seq != shownSeq) {
            progress = 0f
            shownSeq = event.seq
            val start = withFrameNanos { it }
            while (progress < 1f) {
                val now = withFrameNanos { it }
                progress = ((now - start) / 1_000_000f / PetitsChevauxDice.DURATION_MS).coerceAtMost(1f)
            }
        } else {
            shownSeq = event.seq
        }
    }
    val pending = rollEvent && event.seq != shownSeq
    val rollProgress = if (pending) 0f else progress
    val rolling = rollProgress < 1f

    val legal = if (myTurn && !rolling) game.legalPawns() else emptyList()
    // Les pions qu'on peut jouer se soulèvent et retombent (un rafraîchissement par demi-seconde, pas de calcul en continu).
    var blink by remember { mutableStateOf(false) }
    LaunchedEffect(legal.isNotEmpty()) {
        blink = false
        while (legal.isNotEmpty()) {
            delay(450)
            blink = !blink
        }
    }

    // Le dé a la couleur du joueur qui le lance, puis celle du joueur dont c'est le tour ; au repos il montre le dernier dé.
    val restValue = when {
        game.dice != 0 -> game.dice
        rollEvent && event.seat == game.turn -> event.value
        else -> 1
    }
    val diceSeat = if (rolling) event.seat.coerceIn(0, game.seats - 1) else game.turn
    val diceState = PetitsChevauxDiceState(
        color = game.colors[diceSeat],
        value = (if (rolling) event.value else restValue).coerceIn(1, 6),
        seq = event.seq,
        progress = if (rolling) rollProgress else 1f
    )
    sceneHolder.update(game, if (blink) legal.toSet() else emptySet(), yaw, zoom, diceState)

    val status = when {
        game.isOver -> stringResource(R.string.pc_winner, names.getOrElse(game.winner) { "" })
        myTurn && viewSeat >= 0 -> stringResource(R.string.pc_your_turn)
        else -> stringResource(R.string.pc_turn, names.getOrElse(game.turn) { "" }, colorNames[game.colors[game.turn]])
    }
    val message = eventMessage(event, names)
    val face = if (rolling) "·" else restValue.toString()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PcTitle(color = Color.White)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (seat in 0 until game.seats) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).background(PcColors[game.colors[seat]], CircleShape))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = names.getOrElse(seat) { "" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        fontWeight = if (seat == game.turn && !game.isOver) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Text(text = status, style = MaterialTheme.typography.titleMedium, color = Color.White)
        if (message.isNotEmpty()) {
            Text(text = message, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
        }

        if (sceneHolder.available) {
            val boardDescription = stringResource(R.string.pc_board_description)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(PetitsChevauxCamera.VIEW_RATIO)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .semantics { contentDescription = boardDescription }
                    // Un doigt qui glisse tourne le plateau ; deux doigts qui s'écartent ou se rapprochent le zooment.
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            yaw -= pan.x * 0.35f
                            zoom = (zoom * gestureZoom).coerceIn(PetitsChevauxCamera.MIN_ZOOM, PetitsChevauxCamera.MAX_ZOOM)
                        }
                    }
                    // Toucher un pion soulevé le joue.
                    .pointerInput(game, legal) {
                        detectTapGestures { tap ->
                            if (legal.isEmpty()) return@detectTapGestures
                            val points = sceneHolder.screenPoints(game, legal, size.width.toFloat(), size.height.toFloat())
                            val hit = PetitsChevauxCamera.nearest(points, tap.x, tap.y, size.height * 0.1f)
                            if (hit >= 0) onMove(legal[hit])
                        }
                    }
            ) {
                StaticScene3DView(
                    scene = sceneHolder.scene,
                    version = listOf(game, yaw.roundToInt(), blink, (zoom * 100).roundToInt(), diceState),
                    modifier = Modifier.fillMaxSize(),
                    renderScale = if (rolling) 0.5f else 0.75f
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.pc_dice_description, face),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Button(onClick = onRoll, enabled = myTurn && game.canRoll && !rolling, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.pc_roll))
            }
        }
        if (legal.isNotEmpty()) {
            Text(text = stringResource(R.string.pc_choose), style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                legal.forEach { pawn ->
                    PcOutlinedButton(onClick = { onMove(pawn) }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.pc_pawn, pawn + 1))
                    }
                }
            }
        }
        if (game.isOver) {
            game.ranking.forEachIndexed { index, seat ->
                Text(
                    text = stringResource(R.string.pc_rank, index + 1, names.getOrElse(seat) { "" }),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )
            }
            if (onNewGame != null) {
                Button(onClick = onNewGame, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.pc_new_game)) }
            }
        }
        if (onQuit != null) {
            PcOutlinedButton(onClick = onQuit, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.morpion_online_leave))
            }
        }
    }
}

// ---------- Éléments communs ----------

/** Les couleurs des joueurs : jaune, vert, bleu, rouge (celles des pions et des écuries). */
private val PcColors = listOf(Color(0xFFCDA50A), Color(0xFF1E963C), Color(0xFF285AC8), Color(0xFFBE2828))

@Composable
private fun pcColorNames(): List<String> = listOf(
    stringResource(R.string.pc_color_yellow),
    stringResource(R.string.pc_color_green),
    stringResource(R.string.pc_color_blue),
    stringResource(R.string.pc_color_red)
)

/** La phrase qui dit le dernier lancer ou coup. */
@Composable
private fun eventMessage(event: PetitsChevauxEvent, names: List<String>): String {
    if (event.seq == 0) return ""
    val name = names.getOrNull(event.seat) ?: return ""
    val outcome = PetitsChevauxRollOutcome.entries.getOrNull(event.outcome)
    return when {
        outcome == PetitsChevauxRollOutcome.RETRY -> stringResource(R.string.pc_event_retry, name, event.value)
        outcome == PetitsChevauxRollOutcome.PASS -> stringResource(R.string.pc_event_pass, name, event.value)
        outcome == PetitsChevauxRollOutcome.THREE_SIXES -> stringResource(R.string.pc_event_three_sixes, name)
        outcome == PetitsChevauxRollOutcome.CHOOSE -> stringResource(R.string.pc_event_rolled, name, event.value)
        event.finished -> stringResource(R.string.pc_event_finished, name)
        event.captured > 0 -> stringResource(R.string.pc_event_captured, name)
        event.goal -> stringResource(R.string.pc_event_goal, name)
        else -> stringResource(R.string.pc_event_moved, name, event.value)
    }
}

/** La carte centrée de l'écran, qui défile si le téléphone est petit ou tourné. */
@Composable
private fun PcCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = cardSurface()),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                content = content
            )
        }
    }
}

@Composable
private fun PcTitle(color: Color = Color.Unspecified) {
    Text(
        text = stringResource(R.string.game_petits_chevaux),
        style = MaterialTheme.typography.headlineSmall,
        color = color,
        modifier = Modifier.semantics { heading() }
    )
}

/** Un bouton à contour et texte blancs, pour les boutons posés directement sur le fond de l'appli. */
@Composable
private fun PcOutlinedButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
        border = BorderStroke(1.dp, Color.White),
        content = content
    )
}
