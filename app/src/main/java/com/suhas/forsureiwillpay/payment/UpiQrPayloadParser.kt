package com.suhas.forsureiwillpay.payment

import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

/** Parses an untrusted UPI QR payload into a request for user review. */
object UpiQrPayloadParser {
    data class Result(
        val request: UpiPaymentRequest? = null,
        val error: String? = null
    )

    fun parse(payload: String): Result {
        if (payload.length > MAX_PAYLOAD_LENGTH) {
            return Result(error = "UPI QR code is too large")
        }

        val uri = try {
            URI(payload.trim())
        } catch (_: Exception) {
            return Result(error = "QR code is not a valid UPI payment link")
        }

        if (!uri.scheme.equals("upi", ignoreCase = true) ||
            !uri.host.equals("pay", ignoreCase = true) ||
            uri.userInfo != null || uri.port != -1 ||
            uri.path.isNotEmpty() || uri.fragment != null
        ) {
            return Result(error = "QR code must contain a UPI payment link")
        }

        val parameters = linkedMapOf<String, String>()
        val query = uri.rawQuery ?: return Result(error = "UPI QR code has no payment details")
        val parts = query.split("&")
        if (parts.size > MAX_PARAMETER_COUNT) {
            return Result(error = "UPI QR code contains too many parameters")
        }
        for (part in parts) {
            if (part.isEmpty()) return Result(error = "UPI QR code contains an invalid parameter")
            val separator = part.indexOf('=')
            if (separator <= 0) return Result(error = "UPI QR code contains an invalid parameter")
            val key = decode(part.substring(0, separator)) ?: return Result(error = "UPI QR code contains invalid encoding")
            val value = decode(part.substring(separator + 1)) ?: return Result(error = "UPI QR code contains invalid encoding")
            if (parameters.putIfAbsent(key, value) != null) {
                return Result(error = "UPI QR code contains duplicate parameters")
            }
        }

        val currency = parameters["cu"] ?: return Result(error = "UPI QR code is missing the currency")
        if (currency != "INR") return Result(error = "Only INR payment QR codes are supported")

        val payee = parameters["pa"] ?: return Result(error = "UPI QR code is missing the payee ID")
        val name = parameters["pn"] ?: return Result(error = "UPI QR code is missing the payee name")
        val amount = parameters["am"] ?: return Result(error = "UPI QR code is missing the amount")
        val note = parameters["tn"].orEmpty()
        val request = UpiPaymentRequest(payee, name, amount, note)
        val validationError = request.validationError()
        return if (validationError == null) Result(request = request) else Result(error = validationError)
    }

    private fun decode(value: String): String? = try {
        URLDecoder.decode(value, StandardCharsets.UTF_8.name())
    } catch (_: IllegalArgumentException) {
        null
    }

    private const val MAX_PAYLOAD_LENGTH = 4_096
    private const val MAX_PARAMETER_COUNT = 16
}
