package com.example.data.content

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Shield
import com.example.data.model.Book
import com.example.data.model.BookId
import com.example.ui.theme.AccentDistrust
import com.example.ui.theme.AccentMemories
import com.example.ui.theme.AccentMotivation
import com.example.ui.theme.AccentMystery
import com.example.ui.theme.AccentPsychology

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
        )
    )

    fun getBook(id: BookId): Book = allBooks.first { it.id == id }
}
