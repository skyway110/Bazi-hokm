package com.example

import com.example.engine.HekmAi
import com.example.engine.HekmRules
import com.example.model.DeckFactory
import com.example.model.Difficulty
import com.example.model.Personality
import com.example.model.PlayedCard
import com.example.model.PlayerSeat
import com.example.model.PlayingCard
import com.example.model.Rank
import com.example.model.Suit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HekmRulesTest {

    @Test
    fun deckContains52UniqueCards() {
        val deck = DeckFactory.createShuffledDeck(seed = 42L)
        assertEquals(52, deck.size)
        assertEquals(52, deck.toSet().size)
    }

    @Test
    fun followSuitRuleEnforcesMatchingSuit() {
        val hand = listOf(
            PlayingCard(Suit.HEARTS, Rank.ACE),
            PlayingCard(Suit.SPADES, Rank.TWO),
            PlayingCard(Suit.CLUBS, Rank.KING)
        )
        val trick = listOf(PlayedCard(PlayerSeat.EAST, PlayingCard(Suit.SPADES, Rank.TEN)))
        val legal = HekmRules.legalCards(hand, trick)
        assertEquals(listOf(PlayingCard(Suit.SPADES, Rank.TWO)), legal)
        assertFalse(HekmRules.isMoveLegal(PlayingCard(Suit.HEARTS, Rank.ACE), hand, trick))
        assertTrue(HekmRules.isMoveLegal(PlayingCard(Suit.SPADES, Rank.TWO), hand, trick))
    }

    @Test
    fun voidInLeadSuitAllowsAnyCard() {
        val hand = listOf(
            PlayingCard(Suit.HEARTS, Rank.FIVE),
            PlayingCard(Suit.CLUBS, Rank.KING)
        )
        val trick = listOf(PlayedCard(PlayerSeat.NORTH, PlayingCard(Suit.DIAMONDS, Rank.ACE)))
        assertEquals(hand, HekmRules.legalCards(hand, trick))
    }

    @Test
    fun trumpBeatsLeadAceAndHighestTrumpWins() {
        val plays = listOf(
            PlayedCard(PlayerSeat.SOUTH, PlayingCard(Suit.HEARTS, Rank.ACE)),
            PlayedCard(PlayerSeat.EAST, PlayingCard(Suit.SPADES, Rank.TWO)),
            PlayedCard(PlayerSeat.NORTH, PlayingCard(Suit.SPADES, Rank.SEVEN)),
            PlayedCard(PlayerSeat.WEST, PlayingCard(Suit.HEARTS, Rank.KING))
        )
        val (winner, wasTrump) = HekmRules.determineTrickWinner(plays, trumpSuit = Suit.SPADES)
        assertTrue(wasTrump)
        assertEquals(PlayerSeat.NORTH, winner.seat)
    }

    @Test
    fun kotAndHakemKotScoringAreAccurate() {
        assertNull(HekmRules.evaluateRoundEnd(6, 5, PlayerSeat.SOUTH, Suit.HEARTS, null))

        val normal = HekmRules.evaluateRoundEnd(7, 3, PlayerSeat.SOUTH, Suit.HEARTS, null)
        assertNotNull(normal)
        assertEquals(1, normal!!.pointsAwarded)
        assertFalse(normal.isKot)

        val kotByHakem = HekmRules.evaluateRoundEnd(7, 0, PlayerSeat.SOUTH, Suit.HEARTS, null)!!
        assertTrue(kotByHakem.isKot)
        assertFalse(kotByHakem.isHakemKot)
        assertEquals(2, kotByHakem.pointsAwarded)

        val hakemKot = HekmRules.evaluateRoundEnd(0, 7, PlayerSeat.SOUTH, Suit.HEARTS, null)!!
        assertTrue(hakemKot.isKot)
        assertTrue(hakemKot.isHakemKot)
        assertEquals(3, hakemKot.pointsAwarded)
    }

    @Test
    fun hakemRotationFollowsClassicRule() {
        assertEquals(PlayerSeat.SOUTH, HekmRules.nextHakem(PlayerSeat.SOUTH, winningTeam = 0))
        assertEquals(PlayerSeat.EAST, HekmRules.nextHakem(PlayerSeat.SOUTH, winningTeam = 1))
        assertEquals(PlayerSeat.NORTH, HekmRules.nextHakem(PlayerSeat.EAST, winningTeam = 0))
    }

    @Test
    fun aiAlwaysReturnsLegalMoveAndChoosesStrongTrump() {
        val five = listOf(
            PlayingCard(Suit.HEARTS, Rank.ACE),
            PlayingCard(Suit.HEARTS, Rank.KING),
            PlayingCard(Suit.HEARTS, Rank.NINE),
            PlayingCard(Suit.CLUBS, Rank.THREE),
            PlayingCard(Suit.DIAMONDS, Rank.FOUR)
        )
        assertEquals(Suit.HEARTS, HekmAi.chooseTrump(five, Personality.STRATEGIC, Difficulty.EXPERT))

        val trick = listOf(PlayedCard(PlayerSeat.EAST, PlayingCard(Suit.CLUBS, Rank.TEN)))
        val chosen = HekmAi.chooseCard(
            seat = PlayerSeat.SOUTH,
            hand = five,
            currentTrick = trick,
            completedTricks = emptyList(),
            trumpSuit = Suit.HEARTS,
            difficulty = Difficulty.EXPERT,
            personality = Personality.ANALYTICAL
        )
        assertEquals(PlayingCard(Suit.CLUBS, Rank.THREE), chosen)
    }
}
