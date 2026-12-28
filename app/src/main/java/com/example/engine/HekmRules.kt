package com.example.engine

import com.example.model.PlayedCard
import com.example.model.PlayerSeat
import com.example.model.PlayingCard
import com.example.model.RoundSummary
import com.example.model.Suit
import com.example.model.TrickRecord

object HekmRules {

    fun legalCards(hand: List<PlayingCard>, currentTrick: List<PlayedCard>): List<PlayingCard> {
        if (currentTrick.isEmpty()) return hand
        val leadSuit = currentTrick.first().card.suit
        val matching = hand.filter { it.suit == leadSuit }
        return matching.ifEmpty { hand }
    }

    fun isMoveLegal(card: PlayingCard, hand: List<PlayingCard>, currentTrick: List<PlayedCard>): Boolean {
        if (card !in hand) return false
        return card in legalCards(hand, currentTrick)
    }

    fun determineTrickWinner(
        plays: List<PlayedCard>,
        trumpSuit: Suit
    ): Pair<PlayedCard, Boolean> {
        require(plays.isNotEmpty()) { "Trick cannot be empty" }
        val leadSuit = plays.first().card.suit
        val trumpsPlayed = plays.filter { it.card.suit == trumpSuit }
        if (trumpsPlayed.isNotEmpty()) {
            val winner = trumpsPlayed.maxBy { it.card.rank.value }
            return winner to true
        }
        val leadPlayed = plays.filter { it.card.suit == leadSuit }
        val winner = leadPlayed.maxBy { it.card.rank.value }
        return winner to false
    }

    fun sortHand(hand: List<PlayingCard>, trumpSuit: Suit?): List<PlayingCard> {
        return hand.sortedWith(
            compareBy<PlayingCard>(
                { if (it.suit == trumpSuit) -1 else it.suit.orderIndex },
                { -it.rank.value }
            )
        )
    }

    fun evaluateRoundEnd(
        team0Tricks: Int,
        team1Tricks: Int,
        hakem: PlayerSeat,
        trumpSuit: Suit,
        lastTrick: TrickRecord?
    ): RoundSummary? {
        if (team0Tricks < 7 && team1Tricks < 7) return null
        val winningTeam = if (team0Tricks >= 7) 0 else 1
        val losingTricks = if (winningTeam == 0) team1Tricks else team0Tricks
        val isKot = losingTricks == 0
        val hakemTeamWon = winningTeam == hakem.teamIndex
        val isHakemKot = isKot && !hakemTeamWon
        val points = when {
            isHakemKot -> 3
            isKot -> 2
            else -> 1
        }
        return RoundSummary(
            winningTeam = winningTeam,
            team0Tricks = team0Tricks,
            team1Tricks = team1Tricks,
            pointsAwarded = points,
            isKot = isKot,
            isHakemKot = isHakemKot,
            trumpSuit = trumpSuit,
            lastTrick = lastTrick
        )
    }

    fun nextHakem(currentHakem: PlayerSeat, winningTeam: Int): PlayerSeat {
        return if (currentHakem.teamIndex == winningTeam) {
            currentHakem
        } else {
            currentHakem.next
        }
    }
}
