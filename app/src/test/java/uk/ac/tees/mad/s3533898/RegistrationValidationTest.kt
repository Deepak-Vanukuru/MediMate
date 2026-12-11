package uk.ac.tees.mad.s3533898

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import uk.ac.tees.mad.s3533898.feature.auth.validateRegistration

class RegistrationValidationTest {

    @Test
    fun `accepts a name with a matching 4 to 8 digit PIN`() {
        assertNull(validateRegistration("Deepak", "1234", "1234"))
        assertNull(validateRegistration("Deepak", "12345678", "12345678"))
    }

    @Test
    fun `rejects a blank display name`() {
        assertEquals("Please enter a display name", validateRegistration("  ", "1234", "1234"))
    }

    @Test
    fun `rejects a PIN that is too short, too long or not all digits`() {
        val message = "PIN must be 4–8 digits"
        assertEquals(message, validateRegistration("Deepak", "123", "123"))
        assertEquals(message, validateRegistration("Deepak", "123456789", "123456789"))
        assertEquals(message, validateRegistration("Deepak", "12a4", "12a4"))
    }

    @Test
    fun `rejects a confirmation that does not match`() {
        assertEquals("PINs do not match", validateRegistration("Deepak", "1234", "4321"))
    }
}
