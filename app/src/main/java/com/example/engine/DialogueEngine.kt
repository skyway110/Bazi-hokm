package com.example.engine

import com.example.model.Personality
import kotlin.random.Random

enum class DialogueContext {
    DECLARED_TRUMP,
    WON_TRICK,
    WON_IMPORTANT_TRICK,
    LOST_TRICK,
    RUFF_PLAYED,
    KOT_WON,
    ROUND_WON,
    ROUND_LOST,
    ENCOURAGE_PARTNER,
    GREETING
}

object DialogueEngine {
    private val recentLines = ArrayDeque<String>()

    private val linesByContext: Map<DialogueContext, List<String>> = mapOf(
        DialogueContext.DECLARED_TRUMP to listOf(
            "حکم با منه!",
            "بزن بریم، دست خوبیه!",
            "این دست رو ببین چه حکمی آوردم!",
            "یا علی، حکم اعلام شد!",
            "حواستون باشه، این حکم دست ماست!"
        ),
        DialogueContext.WON_TRICK to listOf(
            "این دست مال ماست!",
            "ایول!",
            "دمت گرم، چه دست قشنگی!",
            "بگیرش!",
            "نوش جونمون!"
        ),
        DialogueContext.WON_IMPORTANT_TRICK to listOf(
            "آفرین، چه بازی خوبی!",
            "ماشالله به این یار!",
            "حواست باشه!",
            "ایول، برگ برنده رو کشیدیم!",
            "عجب حرکتی بود!"
        ),
        DialogueContext.RUFF_PLAYED to listOf(
            "برش! این دست مال ما شد!",
            "با حکم بریدم!",
            "حواست به خال‌های سوخته باشه!",
            "بفرما، اینم برش!"
        ),
        DialogueContext.LOST_TRICK to listOf(
            "دست بعدی جبران می‌کنیم!",
            "عیب نداره، بازی تازه شروع شده!",
            "خوب بازی کردی رفیق!",
            "هوا رو داشته باش دست بعد!"
        ),
        DialogueContext.KOT_WON to listOf(
            "کُت شدین! چه برد شیرینی!",
            "ایول! هفت هیچ به نفع ما!",
            "چایی‌ها رو بریزید، کُت کردیم!"
        ),
        DialogueContext.ROUND_WON to listOf(
            "چه حکم خوبی آوردی!",
            "دممون گرم، این دست مال ما شد!",
            "یک دست دیگه به برد نزدیک شدیم!"
        ),
        DialogueContext.ROUND_LOST to listOf(
            "دست بعدی جبران می‌کنیم!",
            "این بار شانس با شما بود، دور بعد مال ماست!"
        ),
        DialogueContext.ENCOURAGE_PARTNER to listOf(
            "دمت گرم یار!",
            "آفرین، خوب رد دادی!",
            "دقیقاً همونی که لازم داشتم!"
        ),
        DialogueContext.GREETING to listOf(
            "بفرمایید چای تازه‌دم، بازی شروع شد!",
            "دورهمی، رفاقت، یک دست حکم!",
            "بریم یک دست حسابی بازی کنیم!"
        )
    )

    fun pickLine(context: DialogueContext, personality: Personality, force: Boolean = false): String? {
        if (!force && Random.nextFloat() > personality.chatRate) return null
        val pool = linesByContext[context].orEmpty()
        if (pool.isEmpty()) return null
        val filtered = pool.filterNot { it in recentLines }.ifEmpty { pool }
        val chosen = filtered.random()
        recentLines.addLast(chosen)
        if (recentLines.size > 6) recentLines.removeFirst()
        return chosen
    }
}
