package com.aventure.messcores

import androidx.compose.ui.res.stringResource
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Une section d'une fiche de règles (ex : "But du jeu"). */
private data class RulesSection(@StringRes val title: Int, @StringRes val body: Int)

/** Règles rédigées pour les jeux prédéfinis, indexées par l'id du jeu (voir GameRepository). */
private val BUILT_IN_RULES: Map<String, List<RulesSection>> = mapOf(
    "builtin_generic" to listOf(
        RulesSection(R.string.rules_generic_1_title, R.string.rules_generic_1_body),
        RulesSection(R.string.rules_generic_2_title, R.string.rules_generic_2_body),
        RulesSection(R.string.rules_generic_3_title, R.string.rules_generic_3_body)
    ),
    "builtin_skyjo" to listOf(
        RulesSection(R.string.rules_skyjo_1_title, R.string.rules_skyjo_1_body),
        RulesSection(R.string.rules_skyjo_2_title, R.string.rules_skyjo_2_body),
        RulesSection(R.string.rules_skyjo_3_title, R.string.rules_skyjo_3_body),
        RulesSection(R.string.rules_skyjo_4_title, R.string.rules_skyjo_4_body),
        RulesSection(R.string.rules_skyjo_5_title, R.string.rules_skyjo_5_body)
    ),
    "builtin_tarot" to listOf(
        RulesSection(R.string.rules_tarot_1_title, R.string.rules_tarot_1_body),
        RulesSection(R.string.rules_tarot_2_title, R.string.rules_tarot_2_body),
        RulesSection(R.string.rules_tarot_3_title, R.string.rules_tarot_3_body),
        RulesSection(R.string.rules_tarot_4_title, R.string.rules_tarot_4_body),
        RulesSection(R.string.rules_tarot_5_title, R.string.rules_tarot_5_body),
        RulesSection(R.string.rules_tarot_6_title, R.string.rules_tarot_6_body)
    ),
    "builtin_belote" to listOf(
        RulesSection(R.string.rules_belote_1_title, R.string.rules_belote_1_body),
        RulesSection(R.string.rules_belote_2_title, R.string.rules_belote_2_body),
        RulesSection(R.string.rules_belote_3_title, R.string.rules_belote_3_body),
        RulesSection(R.string.rules_belote_4_title, R.string.rules_belote_4_body),
        RulesSection(R.string.rules_belote_5_title, R.string.rules_belote_5_body)
    ),
    "builtin_poker" to listOf(
        RulesSection(R.string.rules_poker_1_title, R.string.rules_poker_1_body),
        RulesSection(R.string.rules_poker_2_title, R.string.rules_poker_2_body),
        RulesSection(R.string.rules_poker_3_title, R.string.rules_poker_3_body),
        RulesSection(R.string.rules_poker_4_title, R.string.rules_poker_4_body)
    ),
    "builtin_rami" to listOf(
        RulesSection(R.string.rules_rami_1_title, R.string.rules_rami_1_body),
        RulesSection(R.string.rules_rami_2_title, R.string.rules_rami_2_body),
        RulesSection(R.string.rules_rami_3_title, R.string.rules_rami_3_body),
        RulesSection(R.string.rules_rami_4_title, R.string.rules_rami_4_body)
    ),
    "builtin_nainjaune" to listOf(
        RulesSection(R.string.rules_nainjaune_1_title, R.string.rules_nainjaune_1_body),
        RulesSection(R.string.rules_nainjaune_2_title, R.string.rules_nainjaune_2_body),
        RulesSection(R.string.rules_nainjaune_3_title, R.string.rules_nainjaune_3_body),
        RulesSection(R.string.rules_nainjaune_4_title, R.string.rules_nainjaune_4_body)
    ),
    "builtin_uno" to listOf(
        RulesSection(R.string.rules_uno_1_title, R.string.rules_uno_1_body),
        RulesSection(R.string.rules_uno_2_title, R.string.rules_uno_2_body),
        RulesSection(R.string.rules_uno_3_title, R.string.rules_uno_3_body),
        RulesSection(R.string.rules_uno_4_title, R.string.rules_uno_4_body)
    ),
    "builtin_yams" to listOf(
        RulesSection(R.string.rules_yams_1_title, R.string.rules_yams_1_body),
        RulesSection(R.string.rules_yams_2_title, R.string.rules_yams_2_body),
        RulesSection(R.string.rules_yams_3_title, R.string.rules_yams_3_body),
        RulesSection(R.string.rules_yams_4_title, R.string.rules_yams_4_body),
        RulesSection(R.string.rules_yams_5_title, R.string.rules_yams_5_body)
    ),
    "builtin_421" to listOf(
        RulesSection(R.string.rules_421_1_title, R.string.rules_421_1_body),
        RulesSection(R.string.rules_421_2_title, R.string.rules_421_2_body),
        RulesSection(R.string.rules_421_3_title, R.string.rules_421_3_body),
        RulesSection(R.string.rules_421_4_title, R.string.rules_421_4_body),
        RulesSection(R.string.rules_421_5_title, R.string.rules_421_5_body)
    ),
    "builtin_cdc" to listOf(
        RulesSection(R.string.rules_cdc_1_title, R.string.rules_cdc_1_body),
        RulesSection(R.string.rules_cdc_2_title, R.string.rules_cdc_2_body),
        RulesSection(R.string.rules_cdc_3_title, R.string.rules_cdc_3_body),
        RulesSection(R.string.rules_cdc_4_title, R.string.rules_cdc_4_body),
        RulesSection(R.string.rules_cdc_5_title, R.string.rules_cdc_5_body)
    ),
    "builtin_dixmille" to listOf(
        RulesSection(R.string.rules_dixmille_1_title, R.string.rules_dixmille_1_body),
        RulesSection(R.string.rules_dixmille_2_title, R.string.rules_dixmille_2_body),
        RulesSection(R.string.rules_dixmille_3_title, R.string.rules_dixmille_3_body),
        RulesSection(R.string.rules_dixmille_4_title, R.string.rules_dixmille_4_body)
    ),
    "builtin_cochon" to listOf(
        RulesSection(R.string.rules_cochon_1_title, R.string.rules_cochon_1_body),
        RulesSection(R.string.rules_cochon_2_title, R.string.rules_cochon_2_body),
        RulesSection(R.string.rules_cochon_3_title, R.string.rules_cochon_3_body)
    ),
    "builtin_zombie" to listOf(
        RulesSection(R.string.rules_zombie_1_title, R.string.rules_zombie_1_body),
        RulesSection(R.string.rules_zombie_2_title, R.string.rules_zombie_2_body),
        RulesSection(R.string.rules_zombie_3_title, R.string.rules_zombie_3_body),
        RulesSection(R.string.rules_zombie_4_title, R.string.rules_zombie_4_body)
    ),
    "builtin_shutbox" to listOf(
        RulesSection(R.string.rules_shutbox_1_title, R.string.rules_shutbox_1_body),
        RulesSection(R.string.rules_shutbox_2_title, R.string.rules_shutbox_2_body),
        RulesSection(R.string.rules_shutbox_3_title, R.string.rules_shutbox_3_body),
        RulesSection(R.string.rules_shutbox_4_title, R.string.rules_shutbox_4_body)
    ),
    "builtin_bunco" to listOf(
        RulesSection(R.string.rules_bunco_1_title, R.string.rules_bunco_1_body),
        RulesSection(R.string.rules_bunco_2_title, R.string.rules_bunco_2_body),
        RulesSection(R.string.rules_bunco_3_title, R.string.rules_bunco_3_body)
    ),
    "builtin_kot" to listOf(
        RulesSection(R.string.rules_kot_1_title, R.string.rules_kot_1_body),
        RulesSection(R.string.rules_kot_2_title, R.string.rules_kot_2_body),
        RulesSection(R.string.rules_kot_3_title, R.string.rules_kot_3_body),
        RulesSection(R.string.rules_kot_4_title, R.string.rules_kot_4_body)
    ),
    "builtin_mexicain" to listOf(
        RulesSection(R.string.rules_mexicain_1_title, R.string.rules_mexicain_1_body),
        RulesSection(R.string.rules_mexicain_2_title, R.string.rules_mexicain_2_body),
        RulesSection(R.string.rules_mexicain_3_title, R.string.rules_mexicain_3_body),
        RulesSection(R.string.rules_mexicain_4_title, R.string.rules_mexicain_4_body)
    ),
    "builtin_qwixx" to listOf(
        RulesSection(R.string.rules_qwixx_1_title, R.string.rules_qwixx_1_body),
        RulesSection(R.string.rules_qwixx_2_title, R.string.rules_qwixx_2_body),
        RulesSection(R.string.rules_qwixx_3_title, R.string.rules_qwixx_3_body),
        RulesSection(R.string.rules_qwixx_4_title, R.string.rules_qwixx_4_body),
        RulesSection(R.string.rules_qwixx_5_title, R.string.rules_qwixx_5_body)
    ),
    "builtin_coinche" to listOf(
        RulesSection(R.string.rules_coinche_1_title, R.string.rules_coinche_1_body),
        RulesSection(R.string.rules_coinche_2_title, R.string.rules_coinche_2_body),
        RulesSection(R.string.rules_coinche_3_title, R.string.rules_coinche_3_body),
        RulesSection(R.string.rules_coinche_4_title, R.string.rules_coinche_4_body)
    ),
    "builtin_president" to listOf(
        RulesSection(R.string.rules_president_1_title, R.string.rules_president_1_body),
        RulesSection(R.string.rules_president_2_title, R.string.rules_president_2_body),
        RulesSection(R.string.rules_president_3_title, R.string.rules_president_3_body),
        RulesSection(R.string.rules_president_4_title, R.string.rules_president_4_body),
        RulesSection(R.string.rules_president_5_title, R.string.rules_president_5_body)
    ),
    "builtin_coeurs" to listOf(
        RulesSection(R.string.rules_coeurs_1_title, R.string.rules_coeurs_1_body),
        RulesSection(R.string.rules_coeurs_2_title, R.string.rules_coeurs_2_body),
        RulesSection(R.string.rules_coeurs_3_title, R.string.rules_coeurs_3_body),
        RulesSection(R.string.rules_coeurs_4_title, R.string.rules_coeurs_4_body)
    ),
    "builtin_pique" to listOf(
        RulesSection(R.string.rules_pique_1_title, R.string.rules_pique_1_body),
        RulesSection(R.string.rules_pique_2_title, R.string.rules_pique_2_body),
        RulesSection(R.string.rules_pique_3_title, R.string.rules_pique_3_body),
        RulesSection(R.string.rules_pique_4_title, R.string.rules_pique_4_body)
    ),
    "builtin_gin" to listOf(
        RulesSection(R.string.rules_gin_1_title, R.string.rules_gin_1_body),
        RulesSection(R.string.rules_gin_2_title, R.string.rules_gin_2_body),
        RulesSection(R.string.rules_gin_3_title, R.string.rules_gin_3_body),
        RulesSection(R.string.rules_gin_4_title, R.string.rules_gin_4_body)
    ),
    "builtin_huit" to listOf(
        RulesSection(R.string.rules_huit_1_title, R.string.rules_huit_1_body),
        RulesSection(R.string.rules_huit_2_title, R.string.rules_huit_2_body),
        RulesSection(R.string.rules_huit_3_title, R.string.rules_huit_3_body),
        RulesSection(R.string.rules_huit_4_title, R.string.rules_huit_4_body)
    ),
    "builtin_cribbage" to listOf(
        RulesSection(R.string.rules_cribbage_1_title, R.string.rules_cribbage_1_body),
        RulesSection(R.string.rules_cribbage_2_title, R.string.rules_cribbage_2_body),
        RulesSection(R.string.rules_cribbage_3_title, R.string.rules_cribbage_3_body),
        RulesSection(R.string.rules_cribbage_4_title, R.string.rules_cribbage_4_body)
    ),
    "builtin_milleb" to listOf(
        RulesSection(R.string.rules_milleb_1_title, R.string.rules_milleb_1_body),
        RulesSection(R.string.rules_milleb_2_title, R.string.rules_milleb_2_body),
        RulesSection(R.string.rules_milleb_3_title, R.string.rules_milleb_3_body),
        RulesSection(R.string.rules_milleb_4_title, R.string.rules_milleb_4_body)
    ),
    "builtin_sixqp" to listOf(
        RulesSection(R.string.rules_sixqp_1_title, R.string.rules_sixqp_1_body),
        RulesSection(R.string.rules_sixqp_2_title, R.string.rules_sixqp_2_body),
        RulesSection(R.string.rules_sixqp_3_title, R.string.rules_sixqp_3_body),
        RulesSection(R.string.rules_sixqp_4_title, R.string.rules_sixqp_4_body)
    ),
    "builtin_papayoo" to listOf(
        RulesSection(R.string.rules_papayoo_1_title, R.string.rules_papayoo_1_body),
        RulesSection(R.string.rules_papayoo_2_title, R.string.rules_papayoo_2_body),
        RulesSection(R.string.rules_papayoo_3_title, R.string.rules_papayoo_3_body)
    ),
    "builtin_cabo" to listOf(
        RulesSection(R.string.rules_cabo_1_title, R.string.rules_cabo_1_body),
        RulesSection(R.string.rules_cabo_2_title, R.string.rules_cabo_2_body),
        RulesSection(R.string.rules_cabo_3_title, R.string.rules_cabo_3_body),
        RulesSection(R.string.rules_cabo_4_title, R.string.rules_cabo_4_body)
    ),
    "builtin_manille" to listOf(
        RulesSection(R.string.rules_manille_1_title, R.string.rules_manille_1_body),
        RulesSection(R.string.rules_manille_2_title, R.string.rules_manille_2_body),
        RulesSection(R.string.rules_manille_3_title, R.string.rules_manille_3_body),
        RulesSection(R.string.rules_manille_4_title, R.string.rules_manille_4_body),
        RulesSection(R.string.rules_manille_5_title, R.string.rules_manille_5_body)
    ),
    "builtin_scopa" to listOf(
        RulesSection(R.string.rules_scopa_1_title, R.string.rules_scopa_1_body),
        RulesSection(R.string.rules_scopa_2_title, R.string.rules_scopa_2_body),
        RulesSection(R.string.rules_scopa_3_title, R.string.rules_scopa_3_body),
        RulesSection(R.string.rules_scopa_4_title, R.string.rules_scopa_4_body)
    ),
    "builtin_yaniv" to listOf(
        RulesSection(R.string.rules_yaniv_1_title, R.string.rules_yaniv_1_body),
        RulesSection(R.string.rules_yaniv_2_title, R.string.rules_yaniv_2_body),
        RulesSection(R.string.rules_yaniv_3_title, R.string.rules_yaniv_3_body),
        RulesSection(R.string.rules_yaniv_4_title, R.string.rules_yaniv_4_body)
    ),
    "builtin_skyjo_action" to listOf(
        RulesSection(R.string.rules_skyjoa_1_title, R.string.rules_skyjoa_1_body),
        RulesSection(R.string.rules_skyjoa_2_title, R.string.rules_skyjoa_2_body),
        RulesSection(R.string.rules_skyjoa_3_title, R.string.rules_skyjoa_3_body),
        RulesSection(R.string.rules_skyjoa_4_title, R.string.rules_skyjoa_4_body),
        RulesSection(R.string.rules_skyjoa_5_title, R.string.rules_skyjoa_5_body)
    ),
    "builtin_barbu" to listOf(
        RulesSection(R.string.rules_barbu_1_title, R.string.rules_barbu_1_body),
        RulesSection(R.string.rules_barbu_2_title, R.string.rules_barbu_2_body),
        RulesSection(R.string.rules_barbu_3_title, R.string.rules_barbu_3_body)
    ),
    "builtin_ohhell" to listOf(
        RulesSection(R.string.rules_ohhell_1_title, R.string.rules_ohhell_1_body),
        RulesSection(R.string.rules_ohhell_2_title, R.string.rules_ohhell_2_body),
        RulesSection(R.string.rules_ohhell_3_title, R.string.rules_ohhell_3_body),
        RulesSection(R.string.rules_ohhell_4_title, R.string.rules_ohhell_4_body)
    ),
    "builtin_rummikub" to listOf(
        RulesSection(R.string.rules_rummikub_1_title, R.string.rules_rummikub_1_body),
        RulesSection(R.string.rules_rummikub_2_title, R.string.rules_rummikub_2_body),
        RulesSection(R.string.rules_rummikub_3_title, R.string.rules_rummikub_3_body),
        RulesSection(R.string.rules_rummikub_4_title, R.string.rules_rummikub_4_body)
    ),
    "builtin_dominos" to listOf(
        RulesSection(R.string.rules_dominos_1_title, R.string.rules_dominos_1_body),
        RulesSection(R.string.rules_dominos_2_title, R.string.rules_dominos_2_body),
        RulesSection(R.string.rules_dominos_3_title, R.string.rules_dominos_3_body),
        RulesSection(R.string.rules_dominos_4_title, R.string.rules_dominos_4_body)
    ),
    "builtin_werewolf" to listOf(
        RulesSection(R.string.rules_werewolf_1_title, R.string.rules_werewolf_1_body),
        RulesSection(R.string.rules_werewolf_2_title, R.string.rules_werewolf_2_body),
        RulesSection(R.string.rules_werewolf_3_title, R.string.rules_werewolf_3_body),
        RulesSection(R.string.rules_werewolf_4_title, R.string.rules_werewolf_4_body)
    ),
    "builtin_trio" to listOf(
        RulesSection(R.string.rules_trio_1_title, R.string.rules_trio_1_body),
        RulesSection(R.string.rules_trio_2_title, R.string.rules_trio_2_body),
        RulesSection(R.string.rules_trio_3_title, R.string.rules_trio_3_body),
        RulesSection(R.string.rules_trio_4_title, R.string.rules_trio_4_body)
    ),
    "builtin_wizard" to listOf(
        RulesSection(R.string.rules_wizard_1_title, R.string.rules_wizard_1_body),
        RulesSection(R.string.rules_wizard_2_title, R.string.rules_wizard_2_body),
        RulesSection(R.string.rules_wizard_3_title, R.string.rules_wizard_3_body),
        RulesSection(R.string.rules_wizard_4_title, R.string.rules_wizard_4_body)
    ),
    "builtin_phase10" to listOf(
        RulesSection(R.string.rules_phase10_1_title, R.string.rules_phase10_1_body),
        RulesSection(R.string.rules_phase10_2_title, R.string.rules_phase10_2_body),
        RulesSection(R.string.rules_phase10_3_title, R.string.rules_phase10_3_body),
        RulesSection(R.string.rules_phase10_4_title, R.string.rules_phase10_4_body)
    ),
    "builtin_splendor" to listOf(
        RulesSection(R.string.rules_splendor_1_title, R.string.rules_splendor_1_body),
        RulesSection(R.string.rules_splendor_2_title, R.string.rules_splendor_2_body),
        RulesSection(R.string.rules_splendor_3_title, R.string.rules_splendor_3_body)
    ),
    "builtin_dixit" to listOf(
        RulesSection(R.string.rules_dixit_1_title, R.string.rules_dixit_1_body),
        RulesSection(R.string.rules_dixit_2_title, R.string.rules_dixit_2_body),
        RulesSection(R.string.rules_dixit_3_title, R.string.rules_dixit_3_body),
        RulesSection(R.string.rules_dixit_4_title, R.string.rules_dixit_4_body)
    ),
    "builtin_ttr" to listOf(
        RulesSection(R.string.rules_ttr_1_title, R.string.rules_ttr_1_body),
        RulesSection(R.string.rules_ttr_2_title, R.string.rules_ttr_2_body),
        RulesSection(R.string.rules_ttr_3_title, R.string.rules_ttr_3_body)
    ),
    "builtin_azul" to listOf(
        RulesSection(R.string.rules_azul_1_title, R.string.rules_azul_1_body),
        RulesSection(R.string.rules_azul_2_title, R.string.rules_azul_2_body),
        RulesSection(R.string.rules_azul_3_title, R.string.rules_azul_3_body)
    ),
    "builtin_carcassonne" to listOf(
        RulesSection(R.string.rules_carcassonne_1_title, R.string.rules_carcassonne_1_body),
        RulesSection(R.string.rules_carcassonne_2_title, R.string.rules_carcassonne_2_body),
        RulesSection(R.string.rules_carcassonne_3_title, R.string.rules_carcassonne_3_body)
    ),
    "builtin_catane" to listOf(
        RulesSection(R.string.rules_catane_1_title, R.string.rules_catane_1_body),
        RulesSection(R.string.rules_catane_2_title, R.string.rules_catane_2_body),
        RulesSection(R.string.rules_catane_3_title, R.string.rules_catane_3_body)
    ),
    "builtin_sevenwonders" to listOf(
        RulesSection(R.string.rules_sevenwonders_1_title, R.string.rules_sevenwonders_1_body),
        RulesSection(R.string.rules_sevenwonders_2_title, R.string.rules_sevenwonders_2_body),
        RulesSection(R.string.rules_sevenwonders_3_title, R.string.rules_sevenwonders_3_body)
    ),
    "builtin_morpion" to listOf(
        RulesSection(R.string.rules_morpion_1_title, R.string.rules_morpion_1_body),
        RulesSection(R.string.rules_morpion_2_title, R.string.rules_morpion_2_body),
        RulesSection(R.string.rules_morpion_3_title, R.string.rules_morpion_3_body)
    ),
    "builtin_gomoku" to listOf(
        RulesSection(R.string.rules_gomoku_1_title, R.string.rules_gomoku_1_body),
        RulesSection(R.string.rules_gomoku_2_title, R.string.rules_gomoku_2_body),
        RulesSection(R.string.rules_gomoku_3_title, R.string.rules_gomoku_3_body)
    ),
    "builtin_dots" to listOf(
        RulesSection(R.string.rules_dots_1_title, R.string.rules_dots_1_body),
        RulesSection(R.string.rules_dots_2_title, R.string.rules_dots_2_body),
        RulesSection(R.string.rules_dots_3_title, R.string.rules_dots_3_body)
    ),
    "builtin_battleship" to listOf(
        RulesSection(R.string.rules_battleship_1_title, R.string.rules_battleship_1_body),
        RulesSection(R.string.rules_battleship_2_title, R.string.rules_battleship_2_body),
        RulesSection(R.string.rules_battleship_3_title, R.string.rules_battleship_3_body),
        RulesSection(R.string.rules_battleship_4_title, R.string.rules_battleship_4_body)
    ),
    "builtin_connect4" to listOf(
        RulesSection(R.string.rules_connect4_1_title, R.string.rules_connect4_1_body),
        RulesSection(R.string.rules_connect4_2_title, R.string.rules_connect4_2_body),
        RulesSection(R.string.rules_connect4_3_title, R.string.rules_connect4_3_body)
    ),
    "builtin_petits_chevaux" to listOf(
        RulesSection(R.string.rules_petits_chevaux_1_title, R.string.rules_petits_chevaux_1_body),
        RulesSection(R.string.rules_petits_chevaux_2_title, R.string.rules_petits_chevaux_2_body),
        RulesSection(R.string.rules_petits_chevaux_3_title, R.string.rules_petits_chevaux_3_body),
        RulesSection(R.string.rules_petits_chevaux_4_title, R.string.rules_petits_chevaux_4_body)
    ),
    "builtin_nim" to listOf(
        RulesSection(R.string.rules_nim_1_title, R.string.rules_nim_1_body),
        RulesSection(R.string.rules_nim_2_title, R.string.rules_nim_2_body),
        RulesSection(R.string.rules_nim_3_title, R.string.rules_nim_3_body)
    ),
    "builtin_draughts" to listOf(
        RulesSection(R.string.rules_draughts_1_title, R.string.rules_draughts_1_body),
        RulesSection(R.string.rules_draughts_2_title, R.string.rules_draughts_2_body),
        RulesSection(R.string.rules_draughts_3_title, R.string.rules_draughts_3_body),
        RulesSection(R.string.rules_draughts_4_title, R.string.rules_draughts_4_body)
    ),
    "builtin_hangman" to listOf(
        RulesSection(R.string.rules_hangman_1_title, R.string.rules_hangman_1_body),
        RulesSection(R.string.rules_hangman_2_title, R.string.rules_hangman_2_body),
        RulesSection(R.string.rules_hangman_3_title, R.string.rules_hangman_3_body),
        RulesSection(R.string.rules_hangman_4_title, R.string.rules_hangman_4_body)
    ),
    "builtin_chess" to listOf(
        RulesSection(R.string.rules_chess_1_title, R.string.rules_chess_1_body),
        RulesSection(R.string.rules_chess_2_title, R.string.rules_chess_2_body),
        RulesSection(R.string.rules_chess_3_title, R.string.rules_chess_3_body),
        RulesSection(R.string.rules_chess_4_title, R.string.rules_chess_4_body)
    ),
    "builtin_othello" to listOf(
        RulesSection(R.string.rules_othello_1_title, R.string.rules_othello_1_body),
        RulesSection(R.string.rules_othello_2_title, R.string.rules_othello_2_body),
        RulesSection(R.string.rules_othello_3_title, R.string.rules_othello_3_body),
        RulesSection(R.string.rules_othello_4_title, R.string.rules_othello_4_body)
    ),
    "builtin_reflex" to listOf(
        RulesSection(R.string.rules_reflex_1_title, R.string.rules_reflex_1_body),
        RulesSection(R.string.rules_reflex_2_title, R.string.rules_reflex_2_body),
        RulesSection(R.string.rules_reflex_3_title, R.string.rules_reflex_3_body)
    ),
    "builtin_emoji" to listOf(
        RulesSection(R.string.rules_emoji_1_title, R.string.rules_emoji_1_body),
        RulesSection(R.string.rules_emoji_2_title, R.string.rules_emoji_2_body),
        RulesSection(R.string.rules_emoji_3_title, R.string.rules_emoji_3_body),
        RulesSection(R.string.rules_emoji_4_title, R.string.rules_emoji_4_body),
        RulesSection(R.string.rules_emoji_5_title, R.string.rules_emoji_5_body)
    ),
    "builtin_circles" to listOf(
        RulesSection(R.string.rules_circles_1_title, R.string.rules_circles_1_body),
        RulesSection(R.string.rules_circles_2_title, R.string.rules_circles_2_body),
        RulesSection(R.string.rules_circles_hard_title, R.string.rules_circles_hard_body),
        RulesSection(R.string.rules_circles_3_title, R.string.rules_circles_3_body)
    ),
    "builtin_simon" to listOf(
        RulesSection(R.string.rules_simon_1_title, R.string.rules_simon_1_body),
        RulesSection(R.string.rules_simon_2_title, R.string.rules_simon_2_body),
        RulesSection(R.string.rules_simon_3_title, R.string.rules_simon_3_body),
        RulesSection(R.string.rules_simon_4_title, R.string.rules_simon_4_body)
    ),
    "builtin_tetris" to listOf(
        RulesSection(R.string.rules_tetris_1_title, R.string.rules_tetris_1_body),
        RulesSection(R.string.rules_tetris_2_title, R.string.rules_tetris_2_body),
        RulesSection(R.string.rules_tetris_3_title, R.string.rules_tetris_3_body),
        RulesSection(R.string.rules_tetris_4_title, R.string.rules_tetris_4_body)
    ),
    "builtin_breakout" to listOf(
        RulesSection(R.string.rules_breakout_1_title, R.string.rules_breakout_1_body),
        RulesSection(R.string.rules_breakout_2_title, R.string.rules_breakout_2_body),
        RulesSection(R.string.rules_breakout_3_title, R.string.rules_breakout_3_body),
        RulesSection(R.string.rules_breakout_4_title, R.string.rules_breakout_4_body),
        RulesSection(R.string.rules_breakout_5_title, R.string.rules_breakout_5_body),
        RulesSection(R.string.rules_breakout_6_title, R.string.rules_breakout_6_body)
    ),
    "builtin_asteroids" to listOf(
        RulesSection(R.string.rules_asteroids_1_title, R.string.rules_asteroids_1_body),
        RulesSection(R.string.rules_asteroids_2_title, R.string.rules_asteroids_2_body),
        RulesSection(R.string.rules_asteroids_3_title, R.string.rules_asteroids_3_body),
        RulesSection(R.string.rules_asteroids_4_title, R.string.rules_asteroids_4_body),
        RulesSection(R.string.rules_asteroids_5_title, R.string.rules_asteroids_5_body)
    ),
    "builtin_invaders" to listOf(
        RulesSection(R.string.rules_invaders_1_title, R.string.rules_invaders_1_body),
        RulesSection(R.string.rules_invaders_2_title, R.string.rules_invaders_2_body),
        RulesSection(R.string.rules_invaders_3_title, R.string.rules_invaders_3_body),
        RulesSection(R.string.rules_invaders_4_title, R.string.rules_invaders_4_body),
        RulesSection(R.string.rules_invaders_5_title, R.string.rules_invaders_5_body)
    ),
    "builtin_fishchase" to listOf(
        RulesSection(R.string.rules_fishchase_1_title, R.string.rules_fishchase_1_body),
        RulesSection(R.string.rules_fishchase_2_title, R.string.rules_fishchase_2_body),
        RulesSection(R.string.rules_fishchase_3_title, R.string.rules_fishchase_3_body),
        RulesSection(R.string.rules_fishchase_4_title, R.string.rules_fishchase_4_body),
        RulesSection(R.string.rules_fishchase_5_title, R.string.rules_fishchase_5_body)
    ),
    "builtin_xonix" to listOf(
        RulesSection(R.string.rules_xonix_1_title, R.string.rules_xonix_1_body),
        RulesSection(R.string.rules_xonix_2_title, R.string.rules_xonix_2_body),
        RulesSection(R.string.rules_xonix_3_title, R.string.rules_xonix_3_body),
        RulesSection(R.string.rules_xonix_4_title, R.string.rules_xonix_4_body)
    ),
    "builtin_towerdefense" to listOf(
        RulesSection(R.string.rules_towerdefense_1_title, R.string.rules_towerdefense_1_body),
        RulesSection(R.string.rules_towerdefense_2_title, R.string.rules_towerdefense_2_body),
        RulesSection(R.string.rules_towerdefense_3_title, R.string.rules_towerdefense_3_body),
        RulesSection(R.string.rules_towerdefense_4_title, R.string.rules_towerdefense_4_body)
    ),
    "builtin_drive" to listOf(
        RulesSection(R.string.rules_drive_1_title, R.string.rules_drive_1_body),
        RulesSection(R.string.rules_drive_2_title, R.string.rules_drive_2_body),
        RulesSection(R.string.rules_drive_3_title, R.string.rules_drive_3_body),
        RulesSection(R.string.rules_drive_4_title, R.string.rules_drive_4_body),
        RulesSection(R.string.rules_drive_5_title, R.string.rules_drive_5_body)
    ),
    "builtin_drink" to listOf(
        RulesSection(R.string.rules_drink_1_title, R.string.rules_drink_1_body),
        RulesSection(R.string.rules_drink_2_title, R.string.rules_drink_2_body),
        RulesSection(R.string.rules_drink_3_title, R.string.rules_drink_3_body)
    ),
    "builtin_pancake" to listOf(
        RulesSection(R.string.rules_pancake_1_title, R.string.rules_pancake_1_body),
        RulesSection(R.string.rules_pancake_2_title, R.string.rules_pancake_2_body),
        RulesSection(R.string.rules_pancake_3_title, R.string.rules_pancake_3_body),
        RulesSection(R.string.rules_pancake_4_title, R.string.rules_pancake_4_body)
    ),
    "builtin_snake" to listOf(
        RulesSection(R.string.rules_snake_1_title, R.string.rules_snake_1_body),
        RulesSection(R.string.rules_snake_2_title, R.string.rules_snake_2_body),
        RulesSection(R.string.rules_snake_3_title, R.string.rules_snake_3_body),
        RulesSection(R.string.rules_snake_4_title, R.string.rules_snake_4_body)
    ),
    "builtin_mahjong" to listOf(
        RulesSection(R.string.rules_mahjong_1_title, R.string.rules_mahjong_1_body),
        RulesSection(R.string.rules_mahjong_2_title, R.string.rules_mahjong_2_body),
        RulesSection(R.string.rules_mahjong_3_title, R.string.rules_mahjong_3_body),
        RulesSection(R.string.rules_mahjong_4_title, R.string.rules_mahjong_4_body)
    ),
    "builtin_minesweeper" to listOf(
        RulesSection(R.string.rules_minesweeper_1_title, R.string.rules_minesweeper_1_body),
        RulesSection(R.string.rules_minesweeper_2_title, R.string.rules_minesweeper_2_body),
        RulesSection(R.string.rules_minesweeper_3_title, R.string.rules_minesweeper_3_body),
        RulesSection(R.string.rules_minesweeper_4_title, R.string.rules_minesweeper_4_body)
    ),
    "builtin_fish" to listOf(
        RulesSection(R.string.rules_fish_1_title, R.string.rules_fish_1_body),
        RulesSection(R.string.rules_fish_2_title, R.string.rules_fish_2_body),
        RulesSection(R.string.rules_fish_3_title, R.string.rules_fish_3_body),
        RulesSection(R.string.rules_fish_4_title, R.string.rules_fish_4_body)
    ),
    "builtin_accounting" to listOf(
        RulesSection(R.string.rules_accounting_1_title, R.string.rules_accounting_1_body),
        RulesSection(R.string.rules_accounting_2_title, R.string.rules_accounting_2_body),
        RulesSection(R.string.rules_accounting_3_title, R.string.rules_accounting_3_body),
        RulesSection(R.string.rules_accounting_4_title, R.string.rules_accounting_4_body),
        RulesSection(R.string.rules_accounting_5_title, R.string.rules_accounting_5_body)
    ),
    "builtin_cashier" to listOf(
        RulesSection(R.string.rules_cashier_1_title, R.string.rules_cashier_1_body),
        RulesSection(R.string.rules_cashier_2_title, R.string.rules_cashier_2_body),
        RulesSection(R.string.rules_cashier_3_title, R.string.rules_cashier_3_body),
        RulesSection(R.string.rules_cashier_4_title, R.string.rules_cashier_4_body)
    ),
    "builtin_fresh" to listOf(
        RulesSection(R.string.rules_fresh_1_title, R.string.rules_fresh_1_body),
        RulesSection(R.string.rules_fresh_2_title, R.string.rules_fresh_2_body),
        RulesSection(R.string.rules_fresh_3_title, R.string.rules_fresh_3_body),
        RulesSection(R.string.rules_fresh_4_title, R.string.rules_fresh_4_body),
        RulesSection(R.string.rules_fresh_5_title, R.string.rules_fresh_5_body)
    ),
    "builtin_shelf" to listOf(
        RulesSection(R.string.rules_shelf_1_title, R.string.rules_shelf_1_body),
        RulesSection(R.string.rules_shelf_2_title, R.string.rules_shelf_2_body),
        RulesSection(R.string.rules_shelf_3_title, R.string.rules_shelf_3_body),
        RulesSection(R.string.rules_shelf_4_title, R.string.rules_shelf_4_body)
    ),
    "builtin_butcher" to listOf(
        RulesSection(R.string.rules_butcher_1_title, R.string.rules_butcher_1_body),
        RulesSection(R.string.rules_butcher_2_title, R.string.rules_butcher_2_body),
        RulesSection(R.string.rules_butcher_3_title, R.string.rules_butcher_3_body),
        RulesSection(R.string.rules_butcher_4_title, R.string.rules_butcher_4_body),
        RulesSection(R.string.rules_butcher_5_title, R.string.rules_butcher_5_body),
        RulesSection(R.string.rules_butcher_6_title, R.string.rules_butcher_6_body)
    ),
    "builtin_bakery" to listOf(
        RulesSection(R.string.rules_bakery_1_title, R.string.rules_bakery_1_body),
        RulesSection(R.string.rules_bakery_2_title, R.string.rules_bakery_2_body),
        RulesSection(R.string.rules_bakery_3_title, R.string.rules_bakery_3_body),
        RulesSection(R.string.rules_bakery_4_title, R.string.rules_bakery_4_body)
    ),
    "builtin_runner" to listOf(
        RulesSection(R.string.rules_runner_1_title, R.string.rules_runner_1_body),
        RulesSection(R.string.rules_runner_2_title, R.string.rules_runner_2_body),
        RulesSection(R.string.rules_runner_3_title, R.string.rules_runner_3_body),
        RulesSection(R.string.rules_runner_4_title, R.string.rules_runner_4_body)
    ),
    "builtin_sudoku" to listOf(
        RulesSection(R.string.rules_sudoku_1_title, R.string.rules_sudoku_1_body),
        RulesSection(R.string.rules_sudoku_2_title, R.string.rules_sudoku_2_body),
        RulesSection(R.string.rules_sudoku_3_title, R.string.rules_sudoku_3_body),
        RulesSection(R.string.rules_sudoku_4_title, R.string.rules_sudoku_4_body)
    ),
    "builtin_bubble" to listOf(
        RulesSection(R.string.rules_bubble_1_title, R.string.rules_bubble_1_body),
        RulesSection(R.string.rules_bubble_2_title, R.string.rules_bubble_2_body),
        RulesSection(R.string.rules_bubble_3_title, R.string.rules_bubble_3_body),
        RulesSection(R.string.rules_bubble_4_title, R.string.rules_bubble_4_body),
        RulesSection(R.string.rules_bubble_5_title, R.string.rules_bubble_5_body)
    ),
    "builtin_marble" to listOf(
        RulesSection(R.string.rules_marble_1_title, R.string.rules_marble_1_body),
        RulesSection(R.string.rules_marble_2_title, R.string.rules_marble_2_body),
        RulesSection(R.string.rules_marble_3_title, R.string.rules_marble_3_body),
        RulesSection(R.string.rules_marble_4_title, R.string.rules_marble_4_body),
        RulesSection(R.string.rules_marble_5_title, R.string.rules_marble_5_body)
    ),
    "builtin_shmup" to listOf(
        RulesSection(R.string.rules_shmup_1_title, R.string.rules_shmup_1_body),
        RulesSection(R.string.rules_shmup_2_title, R.string.rules_shmup_2_body),
        RulesSection(R.string.rules_shmup_3_title, R.string.rules_shmup_3_body),
        RulesSection(R.string.rules_shmup_4_title, R.string.rules_shmup_4_body)
    ),
    "builtin_rhythm" to listOf(
        RulesSection(R.string.rules_rhythm_1_title, R.string.rules_rhythm_1_body),
        RulesSection(R.string.rules_rhythm_2_title, R.string.rules_rhythm_2_body),
        RulesSection(R.string.rules_rhythm_3_title, R.string.rules_rhythm_3_body),
        RulesSection(R.string.rules_rhythm_4_title, R.string.rules_rhythm_4_body)
    ),
    "builtin_pfc" to listOf(
        RulesSection(R.string.rules_pfc_1_title, R.string.rules_pfc_1_body),
        RulesSection(R.string.rules_pfc_2_title, R.string.rules_pfc_2_body),
        RulesSection(R.string.rules_pfc_3_title, R.string.rules_pfc_3_body),
        RulesSection(R.string.rules_pfc_4_title, R.string.rules_pfc_4_body)
    ),
    "builtin_mastermind" to listOf(
        RulesSection(R.string.rules_mastermind_1_title, R.string.rules_mastermind_1_body),
        RulesSection(R.string.rules_mastermind_2_title, R.string.rules_mastermind_2_body),
        RulesSection(R.string.rules_mastermind_3_title, R.string.rules_mastermind_3_body),
        RulesSection(R.string.rules_mastermind_4_title, R.string.rules_mastermind_4_body)
    ),
    "builtin_flip7" to listOf(
        RulesSection(R.string.rules_flip7_1_title, R.string.rules_flip7_1_body),
        RulesSection(R.string.rules_flip7_2_title, R.string.rules_flip7_2_body),
        RulesSection(R.string.rules_flip7_3_title, R.string.rules_flip7_3_body),
        RulesSection(R.string.rules_flip7_4_title, R.string.rules_flip7_4_body)
    ),
    "builtin_wingspan" to listOf(
        RulesSection(R.string.rules_wingspan_1_title, R.string.rules_wingspan_1_body),
        RulesSection(R.string.rules_wingspan_2_title, R.string.rules_wingspan_2_body),
        RulesSection(R.string.rules_wingspan_3_title, R.string.rules_wingspan_3_body)
    ),
    "builtin_hanabi" to listOf(
        RulesSection(R.string.rules_hanabi_1_title, R.string.rules_hanabi_1_body),
        RulesSection(R.string.rules_hanabi_2_title, R.string.rules_hanabi_2_body),
        RulesSection(R.string.rules_hanabi_3_title, R.string.rules_hanabi_3_body)
    ),
    "builtin_scrabble" to listOf(
        RulesSection(R.string.rules_scrabble_1_title, R.string.rules_scrabble_1_body),
        RulesSection(R.string.rules_scrabble_2_title, R.string.rules_scrabble_2_body),
        RulesSection(R.string.rules_scrabble_3_title, R.string.rules_scrabble_3_body)
    ),
    "builtin_trivial" to listOf(
        RulesSection(R.string.rules_trivial_1_title, R.string.rules_trivial_1_body),
        RulesSection(R.string.rules_trivial_2_title, R.string.rules_trivial_2_body),
        RulesSection(R.string.rules_trivial_3_title, R.string.rules_trivial_3_body)
    ),
    "builtin_petanque" to listOf(
        RulesSection(R.string.rules_petanque_1_title, R.string.rules_petanque_1_body),
        RulesSection(R.string.rules_petanque_2_title, R.string.rules_petanque_2_body),
        RulesSection(R.string.rules_petanque_3_title, R.string.rules_petanque_3_body)
    ),
    "builtin_molkky" to listOf(
        RulesSection(R.string.rules_molkky_1_title, R.string.rules_molkky_1_body),
        RulesSection(R.string.rules_molkky_2_title, R.string.rules_molkky_2_body),
        RulesSection(R.string.rules_molkky_3_title, R.string.rules_molkky_3_body),
        RulesSection(R.string.rules_molkky_4_title, R.string.rules_molkky_4_body)
    ),
    "builtin_darts301" to listOf(
        RulesSection(R.string.rules_darts301_1_title, R.string.rules_darts301_1_body),
        RulesSection(R.string.rules_darts301_2_title, R.string.rules_darts301_2_body),
        RulesSection(R.string.rules_darts301_3_title, R.string.rules_darts301_3_body)
    ),
    "builtin_darts501" to listOf(
        RulesSection(R.string.rules_darts501_1_title, R.string.rules_darts501_1_body),
        RulesSection(R.string.rules_darts501_2_title, R.string.rules_darts501_2_body),
        RulesSection(R.string.rules_darts501_3_title, R.string.rules_darts501_3_body)
    ),
    "builtin_bowling" to listOf(
        RulesSection(R.string.rules_bowling_1_title, R.string.rules_bowling_1_body),
        RulesSection(R.string.rules_bowling_2_title, R.string.rules_bowling_2_body),
        RulesSection(R.string.rules_bowling_3_title, R.string.rules_bowling_3_body),
        RulesSection(R.string.rules_bowling_4_title, R.string.rules_bowling_4_body)
    ),
    "builtin_golf" to listOf(
        RulesSection(R.string.rules_golf_1_title, R.string.rules_golf_1_body),
        RulesSection(R.string.rules_golf_2_title, R.string.rules_golf_2_body),
        RulesSection(R.string.rules_golf_3_title, R.string.rules_golf_3_body)
    ),
    "builtin_pingpong" to listOf(
        RulesSection(R.string.rules_pingpong_1_title, R.string.rules_pingpong_1_body),
        RulesSection(R.string.rules_pingpong_2_title, R.string.rules_pingpong_2_body)
    ),
    "builtin_badminton" to listOf(
        RulesSection(R.string.rules_badminton_1_title, R.string.rules_badminton_1_body),
        RulesSection(R.string.rules_badminton_2_title, R.string.rules_badminton_2_body)
    ),
    "builtin_tennis" to listOf(
        RulesSection(R.string.rules_tennis_1_title, R.string.rules_tennis_1_body),
        RulesSection(R.string.rules_tennis_2_title, R.string.rules_tennis_2_body),
        RulesSection(R.string.rules_tennis_3_title, R.string.rules_tennis_3_body)
    ),
    "builtin_padel" to listOf(
        RulesSection(R.string.rules_padel_1_title, R.string.rules_padel_1_body),
        RulesSection(R.string.rules_padel_2_title, R.string.rules_padel_2_body),
        RulesSection(R.string.rules_padel_3_title, R.string.rules_padel_3_body)
    ),
    "builtin_volley" to listOf(
        RulesSection(R.string.rules_volley_1_title, R.string.rules_volley_1_body),
        RulesSection(R.string.rules_volley_2_title, R.string.rules_volley_2_body)
    ),
    "builtin_babyfoot" to listOf(
        RulesSection(R.string.rules_babyfoot_1_title, R.string.rules_babyfoot_1_body),
        RulesSection(R.string.rules_babyfoot_2_title, R.string.rules_babyfoot_2_body)
    ),
    "builtin_bridge" to listOf(
        RulesSection(R.string.rules_bridge_1_title, R.string.rules_bridge_1_body),
        RulesSection(R.string.rules_bridge_2_title, R.string.rules_bridge_2_body),
        RulesSection(R.string.rules_bridge_3_title, R.string.rules_bridge_3_body)
    ),
    "builtin_skat" to listOf(
        RulesSection(R.string.rules_skat_1_title, R.string.rules_skat_1_body),
        RulesSection(R.string.rules_skat_2_title, R.string.rules_skat_2_body),
        RulesSection(R.string.rules_skat_3_title, R.string.rules_skat_3_body)
    ),
    "builtin_sueca" to listOf(
        RulesSection(R.string.rules_sueca_1_title, R.string.rules_sueca_1_body),
        RulesSection(R.string.rules_sueca_2_title, R.string.rules_sueca_2_body),
        RulesSection(R.string.rules_sueca_3_title, R.string.rules_sueca_3_body),
        RulesSection(R.string.rules_sueca_4_title, R.string.rules_sueca_4_body),
        RulesSection(R.string.rules_sueca_5_title, R.string.rules_sueca_5_body)
    )
)

/**
 * Bouton « Règles » à afficher à la suite du nom du jeu. N'affiche rien pour les jeux
 * personnalisés, qui n'ont pas de règles rédigées.
 */
@Composable
fun RulesButton(rules: GameRules, modifier: Modifier = Modifier) = RulesButton(rules.id, rules.name, modifier)

/**
 * Comme ci-dessus pour un jeu qui n'a pas de [GameRules] (le Morpion) : son identifiant et son nom suffisent.
 * [contentColor] : blanc sur l'en-tête coloré d'une partie ; une autre couleur sur une carte claire.
 */
@Composable
internal fun RulesButton(gameId: String, gameName: String, modifier: Modifier = Modifier, contentColor: Color = Color.White) {
    val sections = BUILT_IN_RULES[gameId] ?: return
    var showDialog by rememberSaveable { mutableStateOf(false) }

    OutlinedButton(
        onClick = { showDialog = true },
        modifier = modifier.height(32.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.9f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor)
    ) {
        Text(stringResource(R.string.rules_button), style = MaterialTheme.typography.labelLarge)
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(stringResource(R.string.rules_dialog_title, gameName)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    sections.forEachIndexed { index, section ->
                        if (index > 0) Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(section.title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(section.body),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) { Text(stringResource(R.string.common_close)) }
            }
        )
    }
}
