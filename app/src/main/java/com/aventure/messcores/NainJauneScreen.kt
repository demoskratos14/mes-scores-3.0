package com.aventure.messcores

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Les cinq cases du plateau, dans l'ordre de [NainJauneScoring.POT_VALUES] : 10♦, V♣, D♠, R♥ et 7♦ (le nain jaune). */
private val POT_CARDS = listOf("10♦", "V♣", "D♠", "R♥", "7♦")

/** Les jetons découpés dans la planche du jeu, de la plus grande valeur à la plus petite (voir [NainJauneScoring.CHIP_VALUES]). */
private val CHIP_IMAGES = listOf(
    R.drawable.nainjaune_chip_souverain,
    R.drawable.nainjaune_chip_dixaine,
    R.drawable.nainjaune_chip_quintet,
    R.drawable.nainjaune_chip_unite
)

/**
 * Le Nain Jaune : le plateau et les jetons du jeu, les cases ramassées, puis le règlement de fin de donne. Les gains de chaque
 * donne sont inscrits au tableau des scores.
 */
@Composable
internal fun NainJauneScreen(viewModel: ScoreViewModel, onBack: () -> Unit) {
    if (viewModel.gameRules.id != NAIN_JAUNE_ID) {
        // Aucune partie de Nain Jaune ouverte (partie fermée entre-temps) : retour.
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val round = remember(viewModel, viewModel.players.size) { viewModel.nainJauneRound() }
    CardGameScreen(
        viewModel = viewModel,
        onBack = onBack,
        scrollKeys = listOf(round.roundNumber, round.settled)
    ) {
        NainJauneSection(viewModel = viewModel, round = round)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NainJauneSection(viewModel: ScoreViewModel, round: NainJauneRound) {
    val players = viewModel.players

    ScoresCard(viewModel = viewModel, current = -1)

    Text(
        text = stringResource(R.string.huit_round, round.roundNumber),
        style = MaterialTheme.typography.labelLarge,
        color = Color.White
    )

    // Le plateau du jeu, avec les jetons de chaque case en dessous.
    CardPanel {
        Image(
            painter = painterResource(R.drawable.nainjaune_board),
            contentDescription = stringResource(R.string.nj_board_description),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        )
        Text(stringResource(R.string.nj_pots_title), style = MaterialTheme.typography.labelLarge)
        NainJauneScoring.POT_VALUES.indices.forEach { pot ->
            val taker = round.takers[pot]
            Text(
                text = stringResource(R.string.nj_pot_line, POT_CARDS[pot], NainJauneScoring.POT_VALUES[pot]),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            ChipStack(amount = round.pots[pot])
            if (!round.settled || taker >= 0) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    players.forEachIndexed { index, name ->
                        FilterChip(
                            selected = taker == index,
                            enabled = !round.settled,
                            onClick = { round.take(pot, index) },
                            label = { Text(name) }
                        )
                    }
                }
            }
        }
    }

    if (round.settled) {
        NainJauneResult(players = players, round = round)
        return
    }

    // La fin de la donne : le gagnant, puis les cartes restées en main des autres.
    CardPanel {
        Text(stringResource(R.string.nj_winner_title), style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            players.forEachIndexed { index, name ->
                FilterChip(
                    selected = round.winner == index,
                    onClick = { round.pickWinner(index) },
                    label = { Text(name) }
                )
            }
        }
        if (round.winner >= 0) {
            Text(stringResource(R.string.nj_cards_left_title), style = MaterialTheme.typography.labelLarge)
            players.forEachIndexed { index, name ->
                if (index != round.winner) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(name, modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = { round.changeCardsLeft(index, -1) }) { Text(stringResource(R.string.nj_minus)) }
                        Text(round.cardsLeft[index].toString(), style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = { round.changeCardsLeft(index, 1) }) { Text(stringResource(R.string.nj_plus)) }
                    }
                }
            }
            Text(stringResource(R.string.nj_nain_title), style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                players.forEachIndexed { index, name ->
                    if (index != round.winner) {
                        FilterChip(
                            selected = round.nainHolder == index,
                            onClick = { round.pickNainHolder(index) },
                            label = { Text(name) }
                        )
                    }
                }
            }
        }
        Button(
            onClick = { round.settle(viewModel) },
            enabled = round.canSettle,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.nj_settle))
        }
    }
}

/** Les gains de la donne qui vient d'être inscrite, puis le bouton de la donne suivante. */
@Composable
private fun NainJauneResult(players: List<String>, round: NainJauneRound) {
    CardPanel {
        Text(stringResource(R.string.nj_result_title, round.roundNumber), style = MaterialTheme.typography.labelLarge)
        players.forEachIndexed { index, name ->
            val delta = round.lastDeltas.getOrElse(index) { 0 }
            Text(
                text = stringResource(R.string.nj_result_line, name, delta),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (index == round.winner) FontWeight.Bold else FontWeight.Normal
            )
        }
        Button(onClick = { round.nextRound() }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.nj_next_round))
        }
    }
}

/** Une somme en jetons du jeu : les souverains, dixaines, quintets et unités qu'il faut, chacun avec son nombre. */
@Composable
private fun ChipStack(amount: Int) {
    val counts = NainJauneScoring.chipsFor(amount)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "$amount" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (amount <= 0) {
            Text(stringResource(R.string.nj_pot_empty), style = MaterialTheme.typography.bodySmall)
        }
        counts.forEachIndexed { index, count ->
            if (count > 0) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Image(
                        painter = painterResource(CHIP_IMAGES[index]),
                        contentDescription = null,
                        modifier = Modifier.size(34.dp)
                    )
                    Text("×$count", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Box(modifier = Modifier.weight(1f))
        Text(stringResource(R.string.nj_pot_total, amount), style = MaterialTheme.typography.bodySmall)
    }
}
