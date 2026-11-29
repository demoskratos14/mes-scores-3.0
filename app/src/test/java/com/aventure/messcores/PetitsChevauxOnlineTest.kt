package com.aventure.messcores

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Les petits chevaux chacun sur son téléphone, testés sans téléphones : des sessions reliées par un faux lien radio en étoile
 * (voir [FakeStar]), dans une salle multijoueur. L'organisateur est « Anna » (place 0) ; les invités prennent les places
 * suivantes dans l'ordre d'arrivée. Les dés sont donnés par l'organisateur, ici une suite choisie à l'avance.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "fr")
class PetitsChevauxOnlineTest {

    private class Phone(star: FakeStar, selfId: String, rolls: Iterator<Int>) {
        val transport = star.end(selfId)
        val session = SyncSession(transport)
        val online = PetitsChevauxOnline(session, roller = { rolls.next() })
    }

    private class Table(val star: FakeStar, val host: Phone) {
        val guests = mutableListOf<Phone>()
        val phones: List<Phone> get() = listOf(host) + guests

        fun join(name: String) {
            val guest = Phone(star, "guest-${guests.size}-$name", emptyList<Int>().iterator())
            guest.session.startJoiningRoom()
            guest.session.connectTo(guest.session.endpoints.single(), name)
            host.session.accept()
            guests.add(guest)
        }
    }

    /** Une salle où les invités [guestNames] sont déjà connectés, puis l'organisateur ouvre la table des petits chevaux. */
    private fun table(rolls: List<Int>, vararg guestNames: String): Table {
        val star = FakeStar()
        val host = Phone(star, "host", rolls.iterator())
        host.session.startHostingRoom("Anna")
        val table = Table(star, host)
        guestNames.forEach { table.join(it) }
        host.session.startRoomGame(SyncKind.PETITS_CHEVAUX)
        host.online.openLobby("Anna")
        host.session.seatRoomPeers()
        return table
    }

    @Test
    fun lesInvitesRejoignentLaTableEtLOrganisateurLanceLaPartie() {
        val t = table(emptyList(), "Ben", "Cléo")
        val (host, ben, cleo) = t.phones

        assertEquals(listOf("Anna", "Ben", "Cléo"), host.online.lobby)
        assertEquals(host.online.lobby, ben.online.lobby)
        assertEquals(host.online.lobby, cleo.online.lobby)
        assertEquals(0, host.online.seat)
        assertEquals(1, ben.online.seat)
        assertEquals(2, cleo.online.seat)
        assertTrue(host.online.isHost)
        assertFalse(ben.online.isHost)
        assertEquals(1, ben.online.joined)
        assertEquals(SyncKind.PETITS_CHEVAUX, ben.session.kind)
        assertNull(host.online.game)
        assertTrue(host.online.acceptsPlayers)

        host.online.start()
        for (phone in t.phones) {
            assertEquals(listOf(0, 1, 2), phone.online.game!!.colors)
        }
        assertFalse(host.online.acceptsPlayers)
    }

    @Test
    fun chacunJoueSonTourEtLesDeuxTelephonesVoientLaMemePartie() {
        val t = table(listOf(6, 3, 6), "Ben")
        val (host, ben) = t.phones
        host.online.start()
        assertTrue(host.online.canRoll)
        assertFalse(ben.online.myTurn)

        host.online.roll() // 6 : un pion sort et l'organisateur rejoue.
        assertEquals(6, ben.online.game!!.dice)
        host.online.move(0)
        assertEquals(0, ben.online.game!!.positionOf(0, 0))
        assertTrue(host.online.canRoll)

        host.online.roll() // 3
        host.online.move(0)
        assertEquals(3, ben.online.game!!.positionOf(0, 0))
        assertTrue(ben.online.myTurn)
        assertFalse(host.online.myTurn)

        ben.online.roll() // Ben demande, l'organisateur tire : 6.
        assertEquals(6, host.online.game!!.dice)
        ben.online.move(2)
        assertEquals(0, host.online.game!!.positionOf(1, 2))
        assertEquals(host.online.game, ben.online.game)
        assertEquals(6, ben.online.event.seq)
    }

    @Test
    fun unInviteNeJoueQueDansSonTour() {
        val t = table(listOf(6, 6), "Ben")
        val (host, ben) = t.phones
        host.online.start()

        ben.online.roll()
        ben.online.move(0)
        assertEquals(0, host.online.event.seq)
        assertEquals(0, host.online.game!!.dice)
        assertTrue(host.online.canRoll)
    }

    @Test
    fun unInviteQuiPartAnnuleLaPartieEtLaTableSeReforme() {
        val t = table(emptyList(), "Ben", "Cléo")
        val (host, ben, cleo) = t.phones
        host.online.start()

        ben.session.disconnect()

        assertNull(host.online.game)
        assertEquals(listOf("Anna", "Cléo"), host.online.lobby)
        assertEquals(PetitsChevauxNotice.PLAYER_LEFT, host.online.notice)
        assertEquals(listOf("Anna", "Cléo"), cleo.online.lobby)
        assertEquals(1, cleo.online.seat)
        assertNull(cleo.online.game)
    }

    @Test
    fun lesMessagesDesPetitsChevauxFontLAllerRetour() {
        val game = PetitsChevauxGame.start(listOf(0, 2))!!.save()
        val messages = listOf(
            PetitsChevauxMessage.Table(
                listOf("Anna", "Ben"), 1, game, PetitsChevauxEvent(0, 4, 0, 1, true, false, 7), PetitsChevauxNotice.NONE
            ),
            PetitsChevauxMessage.Table(listOf("Anna"), 0, null, PetitsChevauxEvent(), PetitsChevauxNotice.PLAYER_LEFT),
            PetitsChevauxMessage.Roll,
            PetitsChevauxMessage.Move(3)
        )
        for (message in messages) {
            assertEquals(SyncMessage.Pc(message), SyncCodec.decode(SyncCodec.encode(SyncMessage.Pc(message))))
        }
    }
}
