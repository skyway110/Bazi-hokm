package com.example.model

enum class Suit(
    val persianName: String,
    val symbol: String,
    val isRed: Boolean,
    val colorBlindTag: String,
    val orderIndex: Int
) {
    SPADES("پیک", "♠", false, "پ", 0),
    HEARTS("دل", "♥", true, "د", 1),
    CLUBS("گشنیز", "♣", false, "گ", 2),
    DIAMONDS("خشت", "♦", true, "خ", 3)
}

enum class Rank(val value: Int, val label: String, val persianName: String) {
    TWO(2, "۲", "دولو"),
    THREE(3, "۳", "سه‌لو"),
    FOUR(4, "۴", "چهارلو"),
    FIVE(5, "۵", "پنج‌لو"),
    SIX(6, "۶", "شش‌لو"),
    SEVEN(7, "۷", "هفت‌لو"),
    EIGHT(8, "۸", "هشت‌لو"),
    NINE(9, "۹", "نه‌لو"),
    TEN(10, "۱۰", "ده‌لو"),
    JACK(11, "س", "سرباز"),
    QUEEN(12, "ب", "بی‌بی"),
    KING(13, "ش", "شاه"),
    ACE(14, "ت", "تک");

    val latinShort: String
        get() = when (this) {
            JACK -> "J"
            QUEEN -> "Q"
            KING -> "K"
            ACE -> "A"
            else -> value.toString()
        }
}

data class PlayingCard(
    val suit: Suit,
    val rank: Rank
) {
    val id: String get() = "${suit.name}_${rank.value}"
    val displayTitle: String get() = "${rank.persianName} ${suit.persianName}"
}

data class PlayedCard(
    val seat: PlayerSeat,
    val card: PlayingCard
)

data class TrickRecord(
    val number: Int,
    val leadSeat: PlayerSeat,
    val plays: List<PlayedCard>,
    val winner: PlayerSeat,
    val wasTrumpWin: Boolean
)

object DeckFactory {
    fun createShuffledDeck(seed: Long? = null): List<PlayingCard> {
        val cards = Suit.entries.flatMap { suit ->
            Rank.entries.map { rank ->
                PlayingCard(suit, rank)
            }
        }
        return if (seed != null) {
            cards.shuffled(kotlin.random.Random(seed))
        } else {
            cards.shuffled()
        }
    }
}
