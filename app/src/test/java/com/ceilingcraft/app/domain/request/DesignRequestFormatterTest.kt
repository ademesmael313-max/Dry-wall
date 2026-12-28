package com.ceilingcraft.app.domain.request

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignRequestFormatterTest {

    @Test
    fun `omits all empty optional lines`() {
        val message = DesignRequestFormatter.buildMessage(
            title = "Warm Amber LED Cove Tray",
            code = "CC-101"
        )
        assertEquals(
            "Hello, I am interested in this ceiling design: Warm Amber LED Cove Tray (Code: CC-101).",
            message
        )
    }

    @Test
    fun `includes only filled optional fields`() {
        val message = DesignRequestFormatter.buildMessage(
            title = "Architectural Coffered Grid",
            code = "CC-102",
            customerName = "Abebe",
            roomLengthM = "5",
            roomWidthM = "4",
            location = "",
            note = "Call after 5pm"
        )
        assertTrue(message.contains("\nName: Abebe"))
        assertTrue(message.contains("\nRoom size: 5 m x 4 m"))
        assertFalse(message.contains("Location:"))
        assertTrue(message.contains("\nNote: Call after 5pm"))
    }

    @Test
    fun `sanitizes whatsapp digits and telegram username`() {
        assertEquals("251911223344", DesignRequestFormatter.sanitizeWhatsAppDigits("+251 911-223-344"))
        assertEquals("ceilingcraft", DesignRequestFormatter.sanitizeTelegramUsername("@ceilingcraft"))
    }

    @Test
    fun `builds properly url encoded links`() {
        val wa = DesignRequestFormatter.buildWhatsAppUrl("+251 911 223 344", "Hello world")
        assertEquals("https://wa.me/251911223344?text=Hello%20world", wa)

        val tg = DesignRequestFormatter.buildTelegramUrl("@ceilingcraft", "Hello world")
        assertEquals("https://t.me/ceilingcraft?text=Hello%20world", tg)
    }
}
