package uk.ac.tees.mad.s3533898

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import uk.ac.tees.mad.s3533898.data.remote.dto.DrugLabelDto
import uk.ac.tees.mad.s3533898.data.remote.dto.OpenFdaFieldDto
import uk.ac.tees.mad.s3533898.domain.model.Medicine
import uk.ac.tees.mad.s3533898.domain.model.toDomain
import uk.ac.tees.mad.s3533898.domain.model.toDrugInfo
import uk.ac.tees.mad.s3533898.domain.model.toEntity

class MappingTest {

    @Test
    fun `medicine maps to entity and back without losing fields`() {
        val medicine = Medicine(
            id = 7, name = "Amoxicillin", dosage = "500 mg", form = "Capsule",
            notes = "After food", genericName = "amoxicillin", rxcui = "723"
        )
        val roundTripped = medicine.toEntity().toDomain()
        assertEquals(medicine, roundTripped)
    }

    @Test
    fun `drug label prefers brand name and joins interaction text`() {
        val dto = DrugLabelDto(
            drugInteractions = listOf("May interact with warfarin.", "Avoid alcohol."),
            warnings = listOf("Do not exceed the stated dose."),
            openfda = OpenFdaFieldDto(
                brandName = listOf("Nurofen"),
                genericName = listOf("ibuprofen"),
                manufacturerName = listOf("Example Pharma")
            )
        )
        val info = dto.toDrugInfo()

        assertEquals("Nurofen", info.name)
        assertEquals("ibuprofen", info.genericName)
        assertEquals("May interact with warfarin.\n\nAvoid alcohol.", info.interactions)
    }

    @Test
    fun `drug label falls back to generic name when no brand name`() {
        val dto = DrugLabelDto(openfda = OpenFdaFieldDto(genericName = listOf("metformin")))
        val info = dto.toDrugInfo()
        assertEquals("metformin", info.name)
        assertNull(info.brandName)
    }
}
