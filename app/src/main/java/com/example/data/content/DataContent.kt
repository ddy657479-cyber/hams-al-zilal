// مصدر البيانات الثابتة الموحّد (خارج الـ Composable لتفادي إعادة التخصيص واللاق) — همس الظلال
package com.example.data.content

import com.example.data.model.Book
import com.example.data.model.FavoriteType
import com.example.data.model.PoemItem
import com.example.data.model.QuoteItem
import com.example.data.model.ShadowCard

/**
 * اقتباس مع تصنيفه الأصلي لاستخدامه في زر "اقتباس عشوائي" الموحّد.
 */
data class CategorizedQuote(
    val quote: QuoteItem,
    val type: FavoriteType,
    val sectionLabel: String
)

// 1. الكتب: 11 كتاباً × 50 صفحة = 550 صفحة (مدمجة بالكامل بدون إنترنت)
val books: List<Book> = BookCatalog.allBooks

// 2. العبارات: 100 + 200 + 295 = 595 عبارة
val phrases: List<QuoteItem> = arabicQuotes + arabicQuotesExpansion + arabicQuotesPhase3

// 3. اقتباسات الشخصيات الحقيقية: 60 + 40 + 300 = 400 اقتباس
val realQuotes: List<QuoteItem> =
    realFiguresQuotes + realFiguresQuotesExpansion + realFiguresQuotesPhase3

// 4. اقتباسات الأنمي: 200 + 200 + 300 = 700 اقتباس
val animeQuotes: List<QuoteItem> =
    animeQuotesPart1 + animeQuotesPart2 + animeQuotesPart3 + animeQuotesPart4 + animeQuotesPhase3

// 5. الشعر: 10 تصنيفات × 35 قصيدة = 350 قصيدة
val poems: List<PoemItem> =
    poetryReflectionAndMystery +
        poetrySadnessAndHope +
        poetryLoveAndSilence +
        poetryFreedomAndHomeland +
        poetryPhilosophyAndProse

// 6. بطاقات الظل اليومية: 30 + 300 = 330 بطاقة
val shadowCards: List<ShadowCard> = allShadowCards

// 7. رموز مفسر الأحلام: 42 + 58 + 300 + 500 = 900 رمز (مدمجة بالكامل بدون إنترنت)
val dreamSymbols: List<DreamSymbol> =
    DreamSymbolsDictionary.symbols +
        dreamSymbolsExpansion +
        dreamSymbolsPhase3 +
        dreamSymbols500Part1 +
        dreamSymbols500Part2 +
        dreamSymbols500Part3

// 8. النصائح اليومية للإشعارات: 30 + 170 + 296 = 496 نصيحة
val dailyTips: List<String> = dailyAdviceList + dailyAdviceExpansion + dailyAdvicePhase3

// 9. تجميع كل الاقتباسات لزر "اقتباس عشوائي" في الشاشة الرئيسية (1695 اقتباساً)
val allCombinedQuotes: List<CategorizedQuote> = buildList(
    capacity = phrases.size + realQuotes.size + animeQuotes.size
) {
    phrases.forEach { add(CategorizedQuote(it, FavoriteType.QUOTE, "عبارات")) }
    realQuotes.forEach { add(CategorizedQuote(it, FavoriteType.REAL_FIGURE, "شخصيات حقيقية")) }
    animeQuotes.forEach { add(CategorizedQuote(it, FavoriteType.ANIME, "اقتباسات أنمي")) }
}
