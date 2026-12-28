package com.ceilingcraft.app.domain.request

import java.net.URLEncoder

/**
 * Pure Kotlin helper for building "Request this design" messages and safe contact links.
 * Customer details are never uploaded or stored; they only populate the outgoing message.
 */
object DesignRequestFormatter {

    fun buildMessage(
        title: String,
        code: String,
        customerName: String = "",
        roomLengthM: String = "",
        roomWidthM: String = "",
        location: String = "",
        note: String = ""
    ): String = buildString {
        append("Hello, I am interested in this ceiling design: $title (Code: $code).")

        val name = customerName.trim()
        if (name.isNotEmpty()) {
            append("\nName: $name")
        }

        val length = roomLengthM.trim()
        val width = roomWidthM.trim()
        if (length.isNotEmpty() && width.isNotEmpty()) {
            append("\nRoom size: $length m x $width m")
        }

        val loc = location.trim()
        if (loc.isNotEmpty()) {
            append("\nLocation: $loc")
        }

        val trimmedNote = note.trim()
        if (trimmedNote.isNotEmpty()) {
            append("\nNote: $trimmedNote")
        }
    }

    fun sanitizeWhatsAppDigits(raw: String): String = raw.filter { it.isDigit() }

    fun sanitizeTelegramUsername(raw: String): String = raw.trim().removePrefix("@").trim()

    fun urlEncode(text: String): String =
        URLEncoder.encode(text, Charsets.UTF_8.name()).replace("+", "%20")

    fun buildWhatsAppUrl(number: String, message: String): String {
        val digits = sanitizeWhatsAppDigits(number)
        return "https://wa.me/$digits?text=${urlEncode(message)}"
    }

    fun buildTelegramUrl(username: String, message: String): String {
        val clean = sanitizeTelegramUsername(username)
        return "https://t.me/$clean?text=${urlEncode(message)}"
    }

    fun buildTelUri(phoneNumber: String): String = "tel:${phoneNumber.trim()}"
}
