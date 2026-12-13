package uk.ac.tees.mad.s3533898

import org.junit.Assert.assertTrue
import org.junit.Test
import uk.ac.tees.mad.s3533898.data.repository.barcodeSearchTerms

class BarcodeSearchTest {

    @Test
    fun `12-digit UPC-A also matches the 13-digit form openFDA stores`() {
        val terms = barcodeSearchTerms("305730150200")
        assertTrue("0305730150200" in terms)
    }

    @Test
    fun `UPC-A is also searched as a hyphenated NDC`() {
        val terms = barcodeSearchTerms("305730150200")
        assertTrue("0573-0150-20" in terms)
    }

    @Test
    fun `GS1 element string is reduced to its product number`() {
        val terms = barcodeSearchTerms("010030573015020017261231")
        assertTrue("0305730150200" in terms)
    }

    @Test
    fun `an NDC typed with hyphens is kept as it is`() {
        assertTrue("0573-0150-20" in barcodeSearchTerms("0573-0150-20"))
    }
}
