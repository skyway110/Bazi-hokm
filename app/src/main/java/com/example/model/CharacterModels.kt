package com.example.model

/**
 * Counter-clockwise Iranian Hekm seating:
 * SOUTH (0) -> EAST (1) -> NORTH (2) -> WEST (3) -> SOUTH (0)
 * Team 0 (ما): SOUTH + NORTH
 * Team 1 (حریف): EAST + WEST
 */
enum class PlayerSeat(val index: Int, val teamIndex: Int, val seatLabel: String) {
    SOUTH(0, 0, "شما"),
    EAST(1, 1, "راست"),
    NORTH(2, 0, "یار"),
    WEST(3, 1, "چپ");

    val next: PlayerSeat get() = entries[(index + 1) % 4]
    val partner: PlayerSeat get() = entries[(index + 2) % 4]
}

enum class Gender { MALE, FEMALE }

enum class Personality(
    val title: String,
    val description: String,
    val trumpAggression: Float,
    val riskTolerance: Float,
    val partnerLoyalty: Float,
    val chatRate: Float
) {
    STRATEGIC("استراتژیک", "با اعتمادبه‌نفس، دقیق و حکم‌کش", 1.25f, 0.55f, 0.85f, 0.7f),
    FRIENDLY("شوخ و صمیمی", "گرم، رفیق‌باز و حامی یار", 0.90f, 0.70f, 1.25f, 0.95f),
    ANALYTICAL("آرام و تحلیلی", "محاسبه‌گر، صبور و کم‌اشتباه", 1.05f, 0.35f, 1.0f, 0.5f),
    COMPETITIVE("رقابتی و تیزهوش", "سرسخت، زیرک و برنده‌جو", 1.35f, 0.65f, 0.95f, 0.75f),
    PLAYFUL("پرانرژی و خوش‌صحبت", "غافلگیرکننده، شاد و ریسک‌پذیر", 1.10f, 0.90f, 0.90f, 1.0f)
}

enum class OutfitStyle(
    val title: String,
    val primaryHex: Long,
    val accentHex: Long,
    val unlockLevel: Int
) {
    CLASSIC_TURQUOISE("فیروزه‌ای سنتی", 0xFF0E7490, 0xFFE6B655, 1),
    CRIMSON_VELVET("مخمل لاکی", 0xFF8B1E3F, 0xFFF2C97D, 1),
    EMERALD_GARDEN("زمرد باغ ایرانی", 0xFF14532D, 0xFFD4AF37, 2),
    ROYAL_LAPIS("لاجوردی شاهانه", 0xFF1E3A8A, 0xFFF5D08A, 3),
    SAFFRON_GOLD("زعفرانی جشن", 0xFF92400E, 0xFFFDE68A, 4),
    PEARL_SILK("ابریشم مروارید", 0xFF475569, 0xFFE2E8F0, 5)
}

enum class AvatarReaction {
    IDLE,
    THINKING,
    HAPPY,
    CELEBRATING,
    DISAPPOINTED,
    DRINKING_TEA,
    EATING_PISTACHIO,
    LOOKING_PARTNER,
    PROUD_HAKEM
}

data class CharacterProfile(
    val id: String,
    val name: String,
    val gender: Gender,
    val personality: Personality,
    val skinToneHex: Long,
    val hairColorHex: Long,
    val defaultOutfit: OutfitStyle
)

object CharacterRoster {
    val maleNames = listOf("علی", "رضا", "امیر", "آرش", "مهدی", "سروش", "نیما", "محمد")
    val femaleNames = listOf("سارا", "نازنین", "مهسا", "الهام", "نگار", "پریسا")

    val allCharacters: List<CharacterProfile> = listOf(
        CharacterProfile("ali", "علی", Gender.MALE, Personality.STRATEGIC, 0xFFE0B48C, 0xFF231811, OutfitStyle.ROYAL_LAPIS),
        CharacterProfile("reza", "رضا", Gender.MALE, Personality.FRIENDLY, 0xFFD9A679, 0xFF2B1D14, OutfitStyle.CLASSIC_TURQUOISE),
        CharacterProfile("nima", "نیما", Gender.MALE, Personality.ANALYTICAL, 0xFFE6BE98, 0xFF1F1814, OutfitStyle.EMERALD_GARDEN),
        CharacterProfile("sara", "سارا", Gender.FEMALE, Personality.COMPETITIVE, 0xFFEAC4A0, 0xFF2A1812, OutfitStyle.CRIMSON_VELVET),
        CharacterProfile("arash", "آرش", Gender.MALE, Personality.PLAYFUL, 0xFFD49E72, 0xFF1B1410, OutfitStyle.SAFFRON_GOLD),
        CharacterProfile("nazanin", "نازنین", Gender.FEMALE, Personality.FRIENDLY, 0xFFEBC8A6, 0xFF3A2016, OutfitStyle.CLASSIC_TURQUOISE),
        CharacterProfile("mahsa", "مهسا", Gender.FEMALE, Personality.ANALYTICAL, 0xFFE2B892, 0xFF211612, OutfitStyle.PEARL_SILK),
        CharacterProfile("amir", "امیر", Gender.MALE, Personality.COMPETITIVE, 0xFFD8A474, 0xFF24170F, OutfitStyle.CRIMSON_VELVET),
        CharacterProfile("mehdi", "مهدی", Gender.MALE, Personality.FRIENDLY, 0xFFD59F70, 0xFF1D1511, OutfitStyle.EMERALD_GARDEN),
        CharacterProfile("soroush", "سروش", Gender.MALE, Personality.PLAYFUL, 0xFFE5BA90, 0xFF2D1E15, OutfitStyle.ROYAL_LAPIS),
        CharacterProfile("mohammad", "محمد", Gender.MALE, Personality.STRATEGIC, 0xFFD7A376, 0xFF1C1410, OutfitStyle.CLASSIC_TURQUOISE),
        CharacterProfile("elham", "الهام", Gender.FEMALE, Personality.STRATEGIC, 0xFFE9C3A0, 0xFF2A1810, OutfitStyle.ROYAL_LAPIS),
        CharacterProfile("negar", "نگار", Gender.FEMALE, Personality.PLAYFUL, 0xFFE6BD96, 0xFF3B2218, OutfitStyle.SAFFRON_GOLD),
        CharacterProfile("parisa", "پریسا", Gender.FEMALE, Personality.COMPETITIVE, 0xFFECC9A7, 0xFF291710, OutfitStyle.CRIMSON_VELVET)
    )

    fun byId(id: String): CharacterProfile = allCharacters.find { it.id == id } ?: allCharacters.first()
}

data class SpeechBubble(
    val seat: PlayerSeat,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)
