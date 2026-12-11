package uk.ac.tees.mad.s3533898

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.ac.tees.mad.s3533898.domain.InteractionScreener
import uk.ac.tees.mad.s3533898.domain.model.InteractionSeverity
import uk.ac.tees.mad.s3533898.domain.model.Medicine

class InteractionScreenerTest {

    private val screener = InteractionScreener()

    @Test
    fun `flags a moderate interaction when one drug is named in the other's interaction text`() {
        val warfarin = Medicine(
            name = "Warfarin", genericName = "warfarin",
            fdaInteractions = "Do not take with aspirin or ibuprofen without medical advice."
        )
        val ibuprofen = Medicine(name = "Ibuprofen", genericName = "ibuprofen")

        val flags = screener.screen(listOf(warfarin, ibuprofen))

        assertEquals(1, flags.size)
        assertEquals(InteractionSeverity.MODERATE, flags.first().severity)
    }

    @Test
    fun `returns no flags for unrelated medicines`() {
        val a = Medicine(name = "Vitamin C", genericName = "ascorbic acid", fdaInteractions = "No known interactions.")
        val b = Medicine(name = "Paracetamol", genericName = "paracetamol", fdaInteractions = "Take with water.")

        val flags = screener.screen(listOf(a, b))

        assertTrue(flags.isEmpty())
    }

    @Test
    fun `flags an info-level interaction when only the warnings text mentions the drug`() {
        val drugA = Medicine(name = "DrugA", genericName = "druga", fdaWarnings = "Use caution with metformin.")
        val metformin = Medicine(name = "Metformin", genericName = "metformin")

        val flags = screener.screen(listOf(drugA, metformin))

        assertEquals(1, flags.size)
        assertEquals(InteractionSeverity.INFO, flags.first().severity)
    }

    @Test
    fun `does not match on very short names to avoid false positives`() {
        val a = Medicine(name = "B12", genericName = "b12", fdaInteractions = "Contains some filler text b12.")
        val b = Medicine(name = "B6", genericName = "b6")
        // "b6"/"b12" are shorter than the 4-char screening threshold, so no flag.
        assertTrue(screener.screen(listOf(a, b)).isEmpty())
    }
}
