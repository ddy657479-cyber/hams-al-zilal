package com.example.data.content

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Waves
import com.example.data.model.Book
import com.example.data.model.BookId
import com.example.ui.theme.AccentDistrust
import com.example.ui.theme.AccentFear
import com.example.ui.theme.AccentFreedom
import com.example.ui.theme.AccentMemories
import com.example.ui.theme.AccentMotivation
import com.example.ui.theme.AccentMystery
import com.example.ui.theme.AccentOtherSide
import com.example.ui.theme.AccentPsychology
import com.example.ui.theme.AccentSilence
import com.example.ui.theme.AccentTime
import com.example.ui.theme.AccentUnknown

object BookCatalog {

    val allBooks: List<Book> = listOf(
        Book(
            id = BookId.PSYCHOLOGY,
            title = "علم النفس",
            description = "خمسون وقفة هادئة في دهاليز العقل، الأقنعة، وفهم الظلال الخفية داخل النفس.",
            tagline = "مرآة الوعي الصامت",
            icon = Icons.Rounded.Psychology,
            accentColor = AccentPsychology,
            pages = psychologyPages
        ),
        Book(
            id = BookId.MYSTERY,
            title = "الغموض",
            description = "رحلة بين الأبواب المغلقة والإشارات الخافتة وما يهمس به الليل حين تهدأ المدينة.",
            tagline = "ما خلف الستار البنفسجي",
            icon = Icons.Rounded.AutoAwesome,
            accentColor = AccentMystery,
            pages = mysteryPages
        ),
        Book(
            id = BookId.MEMORIES,
            title = "الذكريات",
            description = "أوراق دافئة عن الأماكن التي غادرناها، الأصوات القديمة، وحنين الزمن العابر.",
            tagline = "صدى الأيام الدافئة",
            icon = Icons.Rounded.HistoryEdu,
            accentColor = AccentMemories,
            pages = memoriesPages
        ),
        Book(
            id = BookId.MOTIVATION,
            title = "التحفيز",
            description = "شرارات متزنة تُوقظ العزيمة الصامتة وتعيد إشعال الخطوة الأولى في منتصف الطريق.",
            tagline = "شرارة البداية",
            icon = Icons.Rounded.Bolt,
            accentColor = AccentMotivation,
            pages = motivationPages
        ),
        Book(
            id = BookId.DISTRUST,
            title = "عدم الثقة",
            description = "دروس في البصيرة الهادئة، قراءة الأنماط، وصيانة القلب بين الحذر واليقين.",
            tagline = "حدود الظل",
            icon = Icons.Rounded.Shield,
            accentColor = AccentDistrust,
            pages = distrustPages
        ),
        Book(
            id = BookId.SILENCE,
            title = "الصمت",
            description = "خمسون وقفة تأملية في سكون الليل، بلاغة الإصغاء، وحفظ طاقة الروح بعيداً عن الضجيج.",
            tagline = "مساحة السكون العميق",
            icon = Icons.Rounded.NightsStay,
            accentColor = AccentSilence,
            pages = silencePages
        ),
        Book(
            id = BookId.UNKNOWN,
            title = "المجهول",
            description = "تأملات في عتبات الغد المفتوح، شجاعة العبور في الضباب، والدهشة التي تنتظرك.",
            tagline = "خرائط لم تُرسم بعد",
            icon = Icons.Rounded.Explore,
            accentColor = AccentUnknown,
            pages = unknownPages
        ),
        Book(
            id = BookId.FEAR,
            title = "الخوف",
            description = "حوار صريح مع الحارس القديم في داخلك لتفهم رسالته وتعبر رغم التردد.",
            tagline = "الضوء خلف الظل",
            icon = Icons.Rounded.VisibilityOff,
            accentColor = AccentFear,
            pages = fearPages
        ),
        Book(
            id = BookId.FREEDOM,
            title = "الحرية",
            description = "أوراق في التحرر من القيود غير المرئية، قول لا بسلام، وقيادة نفسك بوعي.",
            tagline = "أجنحة الوعي الداخلي",
            icon = Icons.Rounded.Waves,
            accentColor = AccentFreedom,
            pages = freedomPages
        ),
        Book(
            id = BookId.TIME,
            title = "الوقت",
            description = "وقفات هادئة حول العملة التي لا تُسترد، بركة الدقائق، وفن الحضور في اللحظة.",
            tagline = "إيقاع الدقائق الهادئة",
            icon = Icons.Rounded.Schedule,
            accentColor = AccentTime,
            pages = timePages
        ),
        Book(
            id = BookId.OTHER_SIDE,
            title = "الوجه الآخر",
            description = "قراءة ما وراء المظاهر، فهم القمر المزدوج داخل النفس، وإبصار الحكمة الخفية.",
            tagline = "ما خلف المرآة",
            icon = Icons.Rounded.Compare,
            accentColor = AccentOtherSide,
            pages = otherSidePages
        )
    )

    fun getBook(id: BookId): Book = allBooks.first { it.id == id }
}
