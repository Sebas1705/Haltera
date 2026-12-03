package es.sebas1705.haltera.feature.routines

import es.sebas1705.haltera.data.models.Level
import es.sebas1705.haltera.data.models.LocalizedText
import es.sebas1705.haltera.data.models.Routine
import es.sebas1705.haltera.data.models.RoutineTemplate
import es.sebas1705.haltera.feature.routines.model.suggestTemplates
import kotlin.test.Test
import kotlin.test.assertEquals

class CatalogueSuggestionsTest {
    private fun template(id: String, en: String, level: Level, es: String = en) = RoutineTemplate(
        id = id,
        version = 1,
        name = LocalizedText(en = en, es = es),
        description = LocalizedText("", ""),
        credit = "Haltera",
        level = level,
        days = emptyList(),
    )

    private val catalogue = listOf(
        template("ppl", "Push / Pull / Legs", Level.INTERMEDIATE),
        template("pro", "Bulgarian", Level.EXPERT),
        template("fb", "Full body", Level.BEGINNER, es = "Cuerpo completo"),
        template("ul", "Upper / Lower", Level.INTERMEDIATE),
        template("ss", "Starting strength", Level.BEGINNER),
    )

    @Test
    fun `suggests three routines, the gentlest levels first, in catalogue order`() {
        val ids = suggestTemplates(catalogue, emptyList(), "en").map { it.id }
        assertEquals(listOf("fb", "ss", "ppl"), ids)
    }

    @Test
    fun `skips routines the user already has, ignoring case, spaces and the language`() {
        val mine = listOf(Routine(id = "1", name = "  cuerpo COMPLETO "), Routine(id = "2", name = "Starting strength"))
        assertEquals(listOf("ppl", "ul", "pro"), suggestTemplates(catalogue, mine, "es").map { it.id })
        assertEquals(listOf("fb", "ppl", "ul"), suggestTemplates(catalogue, mine, "en").map { it.id })
    }

    @Test
    fun `an empty or exhausted catalogue suggests nothing`() {
        assertEquals(emptyList(), suggestTemplates(emptyList(), emptyList(), "en"))
        val all = catalogue.map { Routine(id = it.id, name = it.name.en) }
        assertEquals(emptyList(), suggestTemplates(catalogue, all, "en"))
    }
}
