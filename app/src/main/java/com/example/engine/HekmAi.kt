package com.example.engine

import com.example.model.Difficulty
import com.example.model.HintSuggestion
import com.example.model.Personality
import com.example.model.PlayedCard
import com.example.model.PlayerSeat
import com.example.model.PlayingCard
import com.example.model.Rank
import com.example.model.Suit
import com.example.model.TrickRecord
import kotlin.random.Random

/**
 * Fair, memory-aware AI opponent engine.
 * Uses only publicly visible information (own hand + completed tricks + current trick).
 * Never inspects hidden opponent or partner hands.
 */
object HekmAi {

    private data class PublicMemory(
        val playedCards: Set<PlayingCard>,
        val voidSuits: Map<PlayerSeat, Set<Suit>>
    )

    private fun buildMemory(completedTricks: List<TrickRecord>, currentTrick: List<PlayedCard>): PublicMemory {
        val played = mutableSetOf<PlayingCard>()
        val voids = mutableMapOf<PlayerSeat, MutableSet<Suit>>()
        PlayerSeat.entries.forEach { voids[it] = mutableSetOf() }

        for (trick in completedTricks) {
            val leadSuit = trick.plays.firstOrNull()?.card?.suit ?: continue
            trick.plays.forEach { play ->
                played.add(play.card)
                if (play.card.suit != leadSuit) {
                    voids[play.seat]?.add(leadSuit)
                }
            }
        }
        val currLead = currentTrick.firstOrNull()?.card?.suit
        currentTrick.forEach { play ->
            played.add(play.card)
            if (currLead != null && play.card.suit != currLead) {
                voids[play.seat]?.add(currLead)
            }
        }
        return PublicMemory(played, voids)
    }

    fun chooseTrump(
        initialFive: List<PlayingCard>,
        personality: Personality,
        difficulty: Difficulty
    ): Suit {
        if (difficulty == Difficulty.EASY && Random.nextFloat() < 0.25f) {
            return initialFive.groupBy { it.suit }.maxByOrNull { it.value.size }?.key ?: Suit.SPADES
        }
        val scored = Suit.entries.associateWith { suit ->
            val cards = initialFive.filter { it.suit == suit }
            var score = cards.size * 12.0
            for (c in cards) {
                score += when (c.rank) {
                    Rank.ACE -> 14.0
                    Rank.KING -> 9.0
                    Rank.QUEEN -> 5.5
                    Rank.JACK -> 3.0
                    else -> c.rank.value * 0.25
                }
            }
            if (cards.any { it.rank == Rank.ACE } && cards.any { it.rank == Rank.KING }) {
                score += 6.0
            }
            // Slight personality tilt
            if (suit == Suit.SPADES && personality == Personality.COMPETITIVE) score += 1.5
            if (suit == Suit.HEARTS && personality == Personality.FRIENDLY) score += 1.5
            score
        }
        return scored.maxBy { it.value }.key
    }

    fun chooseCard(
        seat: PlayerSeat,
        hand: List<PlayingCard>,
        currentTrick: List<PlayedCard>,
        completedTricks: List<TrickRecord>,
        trumpSuit: Suit,
        difficulty: Difficulty,
        personality: Personality
    ): PlayingCard {
        val legal = HekmRules.legalCards(hand, currentTrick)
        if (legal.size == 1) return legal.first()

        return when (difficulty) {
            Difficulty.EASY -> {
                if (Random.nextFloat() < 0.45f) legal.random()
                else scoreAndPick(seat, hand, legal, currentTrick, completedTricks, trumpSuit, personality, expertMode = false)
            }
            Difficulty.NORMAL -> {
                scoreAndPick(seat, hand, legal, currentTrick, completedTricks, trumpSuit, personality, expertMode = false)
            }
            Difficulty.EXPERT -> {
                scoreAndPick(seat, hand, legal, currentTrick, completedTricks, trumpSuit, personality, expertMode = true)
            }
        }
    }

    fun suggestHint(
        seat: PlayerSeat,
        hand: List<PlayingCard>,
        currentTrick: List<PlayedCard>,
        completedTricks: List<TrickRecord>,
        trumpSuit: Suit
    ): HintSuggestion {
        val legal = HekmRules.legalCards(hand, currentTrick)
        val best = scoreAndPick(
            seat = seat,
            hand = hand,
            legal = legal,
            currentTrick = currentTrick,
            completedTricks = completedTricks,
            trumpSuit = trumpSuit,
            personality = Personality.ANALYTICAL,
            expertMode = true
        )
        val reason = explainMove(best, seat, hand, currentTrick, completedTricks, trumpSuit)
        return HintSuggestion(best, reason)
    }

    private fun explainMove(
        card: PlayingCard,
        seat: PlayerSeat,
        hand: List<PlayingCard>,
        currentTrick: List<PlayedCard>,
        completedTricks: List<TrickRecord>,
        trumpSuit: Suit
    ): String {
        val memory = buildMemory(completedTricks, currentTrick)
        if (currentTrick.isEmpty()) {
            return when {
                card.suit != trumpSuit && isHighestUnplayed(card, memory.playedCards) ->
                    "«${card.displayTitle}» بالاترین ورق این خال است و دست را تضمین می‌کند."
                card.suit == trumpSuit && isHighestUnplayed(card, memory.playedCards) ->
                    "شروع با «${card.displayTitle}» حکم حریف‌ها را می‌کشد."
                card.suit == trumpSuit ->
                    "شروع با حکم برای در دست گرفتن کنترل بازی پیشنهاد می‌شود."
                else ->
                    "«${card.displayTitle}» ورق مناسبی برای شروع بدون هدر دادن کارت‌های قوی است."
            }
        }
        val (currentWin, _) = HekmRules.determineTrickWinner(currentTrick, trumpSuit)
        val partnerWinning = currentWin.seat == seat.partner
        val leadSuit = currentTrick.first().card.suit
        val simulated = HekmRules.determineTrickWinner(currentTrick + PlayedCard(seat, card), trumpSuit).first
        val weWinWithCard = simulated.seat == seat

        return when {
            partnerWinning && card.suit != trumpSuit ->
                "یار شما فعلاً برنده است؛ «${card.displayTitle}» کم‌ارزش است و کارت‌های قوی حفظ می‌شوند."
            partnerWinning && card.suit == trumpSuit ->
                "مجبور به بازی حکم هستید؛ کوچک‌ترین حکم را می‌گذاریم."
            weWinWithCard && card.suit == trumpSuit && leadSuit != trumpSuit ->
                "خال زمینه ندارید؛ با «${card.displayTitle}» برش بزنید و دست را بگیرید!"
            weWinWithCard ->
                "با کوچک‌ترین کارت برنده («${card.displayTitle}») دست را به نفع تیم خود می‌گیرید."
            hand.count { it.suit == card.suit } == 1 && card.suit != trumpSuit ->
                "با رد کردن «${card.displayTitle}» در این خال تک‌خال می‌شوید تا دست‌های بعدی برش بزنید."
            else ->
                "امکان برد این دست کم است؛ بهتر است «${card.displayTitle}» را رد کنید."
        }
    }

    private fun isHighestUnplayed(card: PlayingCard, played: Set<PlayingCard>): Boolean {
        for (r in (card.rank.value + 1)..14) {
            val higher = PlayingCard(card.suit, Rank.entries.first { it.value == r })
            if (higher !in played) return false
        }
        return true
    }

    private fun countRemainingInSuit(suit: Suit, hand: List<PlayingCard>, played: Set<PlayingCard>): Int {
        return 13 - played.count { it.suit == suit } - hand.count { it.suit == suit }
    }

    private fun scoreAndPick(
        seat: PlayerSeat,
        hand: List<PlayingCard>,
        legal: List<PlayingCard>,
        currentTrick: List<PlayedCard>,
        completedTricks: List<TrickRecord>,
        trumpSuit: Suit,
        personality: Personality,
        expertMode: Boolean
    ): PlayingCard {
        val memory = buildMemory(completedTricks, currentTrick)

        // LEADING
        if (currentTrick.isEmpty()) {
            return legal.maxBy { card ->
                var score = 0.0
                val isTrump = card.suit == trumpSuit
                val isBoss = isHighestUnplayed(card, memory.playedCards)
                val suitCountInHand = hand.count { it.suit == card.suit }
                val remainingOthers = countRemainingInSuit(card.suit, hand, memory.playedCards)
                val oppsVoid = memory.voidSuits[seat.next]?.contains(card.suit) == true ||
                    memory.voidSuits[seat.next.next.next]?.contains(card.suit) == true

                if (isBoss && !isTrump) {
                    score += 48.0
                    if (expertMode && oppsVoid && remainingOthers > 0) score -= 22.0
                }
                if (isTrump) {
                    val myTrumps = hand.count { it.suit == trumpSuit }
                    if (isBoss && myTrumps >= 3) {
                        score += 36.0 * personality.trumpAggression
                    } else if (expertMode && myTrumps >= 5 && remainingOthers > 0) {
                        score += 24.0 * personality.trumpAggression
                    } else {
                        score -= 18.0
                    }
                } else {
                    // Prefer leading from suits with safe low cards when not boss
                    if (!isBoss) {
                        score += (15 - card.rank.value) * 1.1
                        if (card.rank == Rank.KING && suitCountInHand == 2 && !isHighestUnplayed(card, memory.playedCards)) {
                            score -= 14.0 // Don't hang bare king
                        }
                        if (expertMode && suitCountInHand == 1 && hand.any { it.suit == trumpSuit }) {
                            score += 11.0 // Create void to ruff later
                        }
                    }
                }
                if (expertMode) {
                    // Small preference toward suits where opponents are NOT void
                    if (oppsVoid && !isTrump) score -= 8.0
                    if (memory.voidSuits[seat.partner]?.contains(card.suit) == true &&
                        memory.voidSuits[seat.partner]?.contains(trumpSuit) == false && !isTrump
                    ) {
                        score += 18.0 * personality.partnerLoyalty
                    }
                }
                score
            }
        }

        // FOLLOWING
        val leadSuit = currentTrick.first().card.suit
        val (currentWinner, _) = HekmRules.determineTrickWinner(currentTrick, trumpSuit)
        val partnerWinning = currentWinner.seat == seat.partner
        val isLastPlayer = currentTrick.size == 3

        val winningOptions = legal.filter { candidate ->
            HekmRules.determineTrickWinner(currentTrick + PlayedCard(seat, candidate), trumpSuit).first.seat == seat
        }

        if (partnerWinning) {
            val partnerStrong = isLastPlayer ||
                currentWinner.card.rank.value >= 13 ||
                (currentWinner.card.suit == trumpSuit && currentWinner.card.rank.value >= 10)
            if (partnerStrong || !expertMode) {
                // Dump lowest safe card (avoid throwing trump or singleton boss)
                return legal.minBy { card ->
                    var cost = card.rank.value.toDouble()
                    if (card.suit == trumpSuit) cost += 25.0
                    if (isHighestUnplayed(card, memory.playedCards)) cost += 30.0
                    cost
                }
            }
            // Expert: if partner won weakly and 4th player might beat it, consider taking if we hold boss
            val bossFollow = winningOptions.filter { it.suit == leadSuit && isHighestUnplayed(it, memory.playedCards) }
            if (bossFollow.isNotEmpty()) return bossFollow.minBy { it.rank.value }
            return legal.minBy { card ->
                var cost = card.rank.value.toDouble()
                if (card.suit == trumpSuit) cost += 25.0
                cost
            }
        }

        // Opponent is currently winning
        if (winningOptions.isNotEmpty()) {
            // If last to play, win as cheaply as possible!
            if (isLastPlayer) {
                return winningOptions.minBy { card ->
                    (if (card.suit == trumpSuit && leadSuit != trumpSuit) 10 else 0) + card.rank.value
                }
            }
            val nonTrumpWins = winningOptions.filter { it.suit == leadSuit }
            if (nonTrumpWins.isNotEmpty()) {
                val boss = nonTrumpWins.firstOrNull { isHighestUnplayed(it, memory.playedCards) }
                if (boss != null && (expertMode || personality.riskTolerance < 0.7f)) return boss
                return nonTrumpWins.minBy { it.rank.value }
            }
            // Ruff with lowest trump
            return winningOptions.minBy { it.rank.value }
        }

        // Cannot win — discard smartly (create void in non-trump short suit, avoid dropping high cards)
        return legal.minBy { card ->
            var cost = card.rank.value.toDouble()
            if (card.suit == trumpSuit) cost += 40.0
            if (isHighestUnplayed(card, memory.playedCards)) cost += 35.0
            if (expertMode && card.suit != trumpSuit && hand.count { it.suit == card.suit } == 1) {
                cost -= 4.5 // Encourage voiding a weak suit
            }
            cost
        }
    }
}
