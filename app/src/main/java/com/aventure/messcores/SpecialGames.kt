package com.aventure.messcores

import android.content.Context

/**
 * Règles prédéfinies : Jeux à paquet, plateau ou matériel spécial (rubrique « Spéciaux »).
 * Pour ajouter un jeu de cette rubrique, ajouter un bloc GameRules ici,
 * puis son identifiant dans GameCategory.kt (sauf pour « Autres »).
 */
internal fun specialGames(context: Context): List<GameRules> = listOf(
    GameRules(
        id = "builtin_skyjo",
        name = context.getString(R.string.game_skyjo),
        minPlayers = 2,
        maxPlayers = 8,
        lowestWins = true,
        allowNegativeScores = true,
        scoreMode = ScoreMode.TABLE,
        endCondition = EndCondition(type = EndConditionType.SCORE_THRESHOLD, scoreThreshold = 100, stopImmediately = false)
    ),
    GameRules(
        id = SKYJO_ACTION_ID,
        name = context.getString(R.string.game_skyjo_action),
        minPlayers = 2,
        maxPlayers = 8,
        lowestWins = true,
        allowNegativeScores = true,
        scoreMode = ScoreMode.TABLE,
        endCondition = EndCondition(type = EndConditionType.SCORE_THRESHOLD, scoreThreshold = 100, stopImmediately = false)
    ),
    GameRules(
        id = "builtin_uno",
        name = context.getString(R.string.game_uno),
        minPlayers = 2,
        maxPlayers = 10,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE,
        endCondition = EndCondition(type = EndConditionType.SCORE_THRESHOLD, scoreThreshold = 500, stopImmediately = false)
    ),
    GameRules(
        id = "builtin_milleb",
        name = context.getString(R.string.game_milleb),
        minPlayers = 2,
        maxPlayers = 6,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE,
        endCondition = EndCondition(type = EndConditionType.SCORE_THRESHOLD, scoreThreshold = 5000, stopImmediately = false)
    ),
    GameRules(
        id = "builtin_sixqp",
        name = context.getString(R.string.game_sixqp),
        minPlayers = 2,
        maxPlayers = 10,
        lowestWins = true,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE,
        endCondition = EndCondition(type = EndConditionType.SCORE_THRESHOLD, scoreThreshold = 66, stopImmediately = false)
    ),
    GameRules(
        id = "builtin_papayoo",
        name = context.getString(R.string.game_papayoo),
        minPlayers = 3,
        maxPlayers = 8,
        lowestWins = true,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE
    ),
    GameRules(
        id = "builtin_cabo",
        name = context.getString(R.string.game_cabo),
        minPlayers = 2,
        maxPlayers = 4,
        lowestWins = true,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE,
        endCondition = EndCondition(type = EndConditionType.SCORE_THRESHOLD, scoreThreshold = 101, stopImmediately = false)
    ),
    GameRules(
        id = "builtin_rummikub",
        name = context.getString(R.string.game_rummikub),
        minPlayers = 2,
        maxPlayers = 4,
        lowestWins = false,
        allowNegativeScores = true,
        scoreMode = ScoreMode.TABLE
    ),
    GameRules(
        id = "builtin_dominos",
        name = context.getString(R.string.game_dominos),
        minPlayers = 2,
        maxPlayers = 4,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE,
        endCondition = EndCondition(type = EndConditionType.SCORE_THRESHOLD, scoreThreshold = 100, stopImmediately = false)
    ),
    GameRules(
        id = TRIO_ID,
        name = context.getString(R.string.game_trio),
        minPlayers = 3,
        maxPlayers = 6,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE,
        endCondition = EndCondition(type = EndConditionType.SCORE_THRESHOLD, scoreThreshold = 3, stopImmediately = false)
    ),
    GameRules(
        id = "builtin_wizard",
        name = context.getString(R.string.game_wizard),
        minPlayers = 3,
        maxPlayers = 6,
        lowestWins = false,
        allowNegativeScores = true,
        scoreMode = ScoreMode.TABLE,
        bidScoring = BidScoring.WIZARD
    ),
    GameRules(
        id = "builtin_phase10",
        name = context.getString(R.string.game_phase10),
        minPlayers = 2,
        maxPlayers = 6,
        lowestWins = true,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE,
        phases = 10
    ),
    GameRules(
        id = "builtin_splendor",
        name = context.getString(R.string.game_splendor),
        minPlayers = 2,
        maxPlayers = 4,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE,
        endCondition = EndCondition(type = EndConditionType.SCORE_THRESHOLD, scoreThreshold = 15, stopImmediately = false)
    ),
    GameRules(
        id = "builtin_dixit",
        name = context.getString(R.string.game_dixit),
        minPlayers = 3,
        maxPlayers = 8,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE,
        endCondition = EndCondition(type = EndConditionType.SCORE_THRESHOLD, scoreThreshold = 30, stopImmediately = false)
    ),
    GameRules(
        id = "builtin_ttr",
        name = context.getString(R.string.game_ttr),
        minPlayers = 2,
        maxPlayers = 5,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE
    ),
    GameRules(
        id = "builtin_azul",
        name = context.getString(R.string.game_azul),
        minPlayers = 2,
        maxPlayers = 4,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE
    ),
    GameRules(
        id = "builtin_carcassonne",
        name = context.getString(R.string.game_carcassonne),
        minPlayers = 2,
        maxPlayers = 5,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE
    ),
    GameRules(
        id = "builtin_catane",
        name = context.getString(R.string.game_catane),
        minPlayers = 3,
        maxPlayers = 6,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER,
        endCondition = EndCondition(type = EndConditionType.SCORE_THRESHOLD, scoreThreshold = 10, stopImmediately = true)
    ),
    GameRules(
        id = "builtin_sevenwonders",
        name = context.getString(R.string.game_sevenwonders),
        minPlayers = 3,
        maxPlayers = 7,
        lowestWins = false,
        // Le militaire peut être négatif (jetons de défaite).
        allowNegativeScores = true,
        scoreMode = ScoreMode.TABLE,
        sheet = ScoreSheets.CUSTOM,
        sheetRows = listOf(
            R.string.sheet_sevenwonders_military, R.string.sheet_sevenwonders_coins,
            R.string.sheet_sevenwonders_wonders, R.string.sheet_sevenwonders_civil,
            R.string.sheet_sevenwonders_commerce, R.string.sheet_sevenwonders_guilds,
            R.string.sheet_sevenwonders_science
        ).map { CustomSheetRow(context.getString(it)) }
    ),
    GameRules(
        id = "builtin_wingspan",
        name = context.getString(R.string.game_wingspan),
        minPlayers = 1,
        maxPlayers = 5,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE,
        sheet = ScoreSheets.CUSTOM,
        sheetRows = listOf(
            R.string.sheet_wingspan_birds to R.string.sheet_wingspan_birds_hint,
            R.string.sheet_wingspan_bonus to R.string.sheet_wingspan_bonus_hint,
            R.string.sheet_wingspan_goals to R.string.sheet_wingspan_goals_hint,
            R.string.sheet_wingspan_eggs to R.string.sheet_wingspan_eggs_hint,
            R.string.sheet_wingspan_food to R.string.sheet_wingspan_food_hint,
            R.string.sheet_wingspan_tucked to R.string.sheet_wingspan_tucked_hint,
            // Extension Océanie : à laisser vide sans elle.
            R.string.sheet_wingspan_nectar to R.string.sheet_wingspan_nectar_hint
        ).map { (label, hint) -> CustomSheetRow(context.getString(label), hint = hint) }
    ),
    // Jeu coopératif : une seule colonne (l'équipe), une ligne par couleur avec la plus haute carte posée.
    GameRules(
        id = "builtin_hanabi",
        name = context.getString(R.string.game_hanabi),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE,
        sheet = ScoreSheets.CUSTOM,
        sheetRows = listOf(
            R.string.sheet_hanabi_white, R.string.sheet_hanabi_red, R.string.sheet_hanabi_blue,
            R.string.sheet_hanabi_yellow, R.string.sheet_hanabi_green
        ).map { CustomSheetRow(context.getString(it), listOf(0, 1, 2, 3, 4, 5), R.string.sheet_hanabi_hint) } +
            // Variante multicolore : à laisser à 0 sans elle.
            CustomSheetRow(context.getString(R.string.sheet_hanabi_rainbow), listOf(0, 1, 2, 3, 4, 5), R.string.sheet_hanabi_rainbow_hint)
    ),
    GameRules(
        id = "builtin_scrabble",
        name = context.getString(R.string.game_scrabble),
        minPlayers = 2,
        maxPlayers = 4,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE
    ),
    GameRules(
        id = "builtin_trivial",
        name = context.getString(R.string.game_trivial),
        minPlayers = 2,
        maxPlayers = 6,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER,
        endCondition = EndCondition(type = EndConditionType.SCORE_THRESHOLD, scoreThreshold = 6, stopImmediately = true)
    ),
    // Flip 7 : 200 points à atteindre ; la partie s'arrête à la fin de la manche où quelqu'un y arrive,
    // et une égalité en tête se joue en manche supplémentaire. La règle officielle va jusqu'à 18 joueurs,
    // l'appli s'arrête à 12 (la palette de couleurs et le tableau ne vont pas plus loin).
    GameRules(
        id = "builtin_flip7",
        name = context.getString(R.string.game_flip7),
        minPlayers = 3,
        maxPlayers = 12,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.TABLE,
        endCondition = EndCondition(type = EndConditionType.SCORE_THRESHOLD, scoreThreshold = 200, stopImmediately = false, tieBreakOnEqualLeaders = true)
    ),
    // Mastermind : écran à part (voir MastermindScreen), le mode de score ci-dessous n'est pas utilisé.
    GameRules(
        id = MASTERMIND_ID,
        name = context.getString(R.string.game_mastermind),
        minPlayers = 2,
        maxPlayers = 8,
        lowestWins = true,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Morpion : écran à part (voir TicTacToeScreen), à deux joueurs sur un téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = MORPION_ID,
        name = context.getString(R.string.game_morpion),
        minPlayers = 2,
        maxPlayers = 2,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Touché coulé : écran à part (voir BattleshipScreen), à deux joueurs ; le mode de score n'est pas utilisé.
    GameRules(
        id = BATTLESHIP_ID,
        name = context.getString(R.string.game_battleship),
        minPlayers = 2,
        maxPlayers = 2,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Puissance 4 : écran à part (voir Connect4Screen), à deux joueurs sur un téléphone ou chacun sur le sien ; le mode de score n'est pas utilisé.
    GameRules(
        id = CONNECT4_ID,
        name = context.getString(R.string.game_connect4),
        minPlayers = 2,
        maxPlayers = 2,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Petits chevaux : écran à part (voir PetitsChevauxScreen), de 2 à 4 joueurs sur un téléphone ou chacun sur le sien ; le mode de score n'est pas utilisé.
    GameRules(
        id = PETITS_CHEVAUX_ID,
        name = context.getString(R.string.game_petits_chevaux),
        minPlayers = 2,
        maxPlayers = 4,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Jeu des allumettes : écran à part (voir NimScreen), à deux joueurs sur un téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = NIM_ID,
        name = context.getString(R.string.game_nim),
        minPlayers = 2,
        maxPlayers = 2,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Pierre-feuille-ciseaux : écran à part (voir RockPaperScissorsScreen), à deux joueurs sur un téléphone ou chacun sur le sien ; le mode de score n'est pas utilisé.
    GameRules(
        id = PFC_ID,
        name = context.getString(R.string.game_pfc),
        minPlayers = 2,
        maxPlayers = 2,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Duel de réflexes : écran à part (voir ReflexScreen), à deux joueurs sur un téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = REFLEX_ID,
        name = context.getString(R.string.game_reflex),
        minPlayers = 2,
        maxPlayers = 2,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Chasse à l'émoji : écran à part (voir EmojiScreen), seul, à deux sur le même téléphone (duel face à face) ou chacun sur le sien (de 2 à 8) ; le mode de score n'est pas utilisé.
    GameRules(
        id = EMOJI_ID,
        name = context.getString(R.string.game_emoji),
        minPlayers = 1,
        maxPlayers = 2,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Loup-garou de Thiercelieux : écran à part (voir WerewolfScreen), uniquement chacun sur son téléphone dans la salle multijoueur :
    // le téléphone de l'organisateur est le narrateur (il ne joue pas), les autres sont les joueurs (de 4 à 18, voir WerewolfOnline) ; le mode de score n'est pas utilisé.
    GameRules(
        id = WEREWOLF_ID,
        name = context.getString(R.string.game_werewolf),
        minPlayers = WEREWOLF_MIN_PLAYERS,
        maxPlayers = WEREWOLF_MAX_PLAYERS,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Ronds : écran à part (voir CirclesScreen), seul ou jusqu'à huit joueurs sur un téléphone qu'on se passe, ou chacun sur son téléphone (voir CirclesOnline) ; le mode de score n'est pas utilisé.
    GameRules(
        id = CIRCLES_ID,
        name = context.getString(R.string.game_circles),
        minPlayers = Circles.MIN_PLAYERS,
        maxPlayers = Circles.MAX_PLAYERS,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Simon : écran à part (voir SimonScreen), seul ou jusqu'à huit joueurs sur un téléphone qu'on se passe ; le mode de score n'est pas utilisé.
    GameRules(
        id = SIMON_ID,
        name = context.getString(R.string.game_simon),
        minPlayers = Simon.MIN_PLAYERS,
        maxPlayers = Simon.MAX_PLAYERS,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Jeu de rythme : écran à part (voir RhythmScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = RHYTHM_ID,
        name = context.getString(R.string.game_rhythm),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Tetris : écran à part (voir TetrisScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = TETRIS_ID,
        name = context.getString(R.string.game_tetris),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Astéroïdes : écran à part (voir AsteroidsScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = ASTEROIDS_ID,
        name = context.getString(R.string.game_asteroids),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Envahisseurs : écran à part (voir InvadersScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = INVADERS_ID,
        name = context.getString(R.string.game_invaders),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Poursuite aux poissons : écran à part (voir FishChaseScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = FISHCHASE_ID,
        name = context.getString(R.string.game_fishchase),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Snake : écran à part (voir SnakeScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = SNAKE_ID,
        name = context.getString(R.string.game_snake),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Pancake : écran à part (voir PancakeScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = PANCAKE_ID,
        name = context.getString(R.string.game_pancake),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Drive inter Longpont : écran à part (voir DriveScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = DRIVE_ID,
        name = context.getString(R.string.game_drive),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // La descente : écran à part (voir DrinkScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = DRINK_ID,
        name = context.getString(R.string.game_drink),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Poissonnerie : écran à part (voir FishScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = FISH_ID,
        name = context.getString(R.string.game_fish),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Comptabilité : écran à part (voir AccountingScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = ACCOUNTING_ID,
        name = context.getString(R.string.game_accounting),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Caisse : écran à part (voir CashierScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = CASHIER_ID,
        name = context.getString(R.string.game_cashier),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Rayon frais : écran à part (voir FreshScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = FRESH_ID,
        name = context.getString(R.string.game_fresh),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Mise en rayon : écran à part (voir ShelfScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = SHELF_ID,
        name = context.getString(R.string.game_shelf),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Boucherie : écran à part (voir ButcherScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = BUTCHER_ID,
        name = context.getString(R.string.game_butcher),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Boulangerie : écran à part (voir BakeryScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = BAKERY_ID,
        name = context.getString(R.string.game_bakery),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Bubble Shooter : écran à part (voir BubbleShooterScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = BUBBLE_ID,
        name = context.getString(R.string.game_bubble),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Course (style Temple Run) : écran à part (voir RunnerScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = RUNNER_ID,
        name = context.getString(R.string.game_runner),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Marble Shooter : écran à part (voir MarbleShooterScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = MARBLE_ID,
        name = context.getString(R.string.game_marble),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Mahjong solitaire : écran à part (voir MahjongScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = MAHJONG_ID,
        name = context.getString(R.string.game_mahjong),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Démineur : écran à part (voir MinesweeperScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = MINESWEEPER_ID,
        name = context.getString(R.string.game_minesweeper),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Sudoku : écran à part (voir SudokuScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = SUDOKU_ID,
        name = context.getString(R.string.game_sudoku),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Casse-briques : écran à part (voir BreakoutScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = BREAKOUT_ID,
        name = context.getString(R.string.game_breakout),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Xonix : écran à part (voir XonixScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = XONIX_ID,
        name = context.getString(R.string.game_xonix),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Défense de tours : écran à part (voir TowerDefenseScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = TOWER_DEFENSE_ID,
        name = context.getString(R.string.game_towerdefense),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Shoot'em up : écran à part (voir ShmupScreen), seul sur son téléphone ; le mode de score n'est pas utilisé.
    GameRules(
        id = SHMUP_ID,
        name = context.getString(R.string.game_shmup),
        minPlayers = 1,
        maxPlayers = 1,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Gomoku : écran à part (voir DuoGameScreen), à deux joueurs ; le mode de score n'est pas utilisé.
    GameRules(
        id = GOMOKU_ID,
        name = context.getString(R.string.game_gomoku),
        minPlayers = 2,
        maxPlayers = 2,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Pipopipette : écran à part (voir DuoGameScreen), à deux joueurs ; le mode de score n'est pas utilisé.
    GameRules(
        id = DOTS_ID,
        name = context.getString(R.string.game_dots),
        minPlayers = 2,
        maxPlayers = 2,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Dames : écran à part (voir DraughtsScreen), à deux joueurs sur un téléphone ou chacun sur le sien ; le mode de score n'est pas utilisé.
    GameRules(
        id = DRAUGHTS_ID,
        name = context.getString(R.string.game_draughts),
        minPlayers = 2,
        maxPlayers = 2,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Othello : écran à part (voir OthelloScreen), à deux joueurs sur un ou deux téléphones ; le mode de score n'est pas utilisé.
    GameRules(
        id = OTHELLO_ID,
        name = context.getString(R.string.game_othello),
        minPlayers = 2,
        maxPlayers = 2,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Pendu : écran à part (voir HangmanScreen), à deux joueurs ; le mode de score n'est pas utilisé.
    GameRules(
        id = HANGMAN_ID,
        name = context.getString(R.string.game_hangman),
        minPlayers = 2,
        maxPlayers = 2,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    ),
    // Échecs : écran à part (voir ChessScreen), à deux joueurs sur un téléphone ou chacun sur le sien ; le mode de score n'est pas utilisé.
    GameRules(
        id = CHESS_ID,
        name = context.getString(R.string.game_chess),
        minPlayers = 2,
        maxPlayers = 2,
        lowestWins = false,
        allowNegativeScores = false,
        scoreMode = ScoreMode.COUNTER
    )
)
