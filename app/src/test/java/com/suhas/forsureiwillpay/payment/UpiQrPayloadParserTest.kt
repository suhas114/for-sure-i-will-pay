package com.suhas.forsureiwillpay.payment

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpiQrPayloadParserTest {
    @Test fun parsesValidUpiQrPayload() {
        val result = UpiQrPayloadParser.parse(
            "upi://pay?pa=merchant%40bank&pn=Local+Store&am=125.50&cu=INR&tn=Order+42"
        )

        assertNull(result.error)
        assertNotNull(result.request)
        assertEquals("merchant@bank", result.request?.payeeVpa)
        assertEquals("Local Store", result.request?.payeeName)
        assertEquals("125.50", result.request?.amount)
        assertEquals("Order 42", result.request?.note)
    }

    @Test fun rejectsNonUpiLink() {
        assertTrue(UpiQrPayloadParser.parse("https://example.com/pay").error!!.contains("UPI"))
    }

    @Test fun rejectsWrongUpiAuthority() {
        val result = UpiQrPayloadParser.parse(
            "upi://collect?pa=merchant%40bank&pn=Store&am=10&cu=INR"
        )

        assertEquals("QR code must contain a UPI payment link", result.error)
        assertNull(result.request)
    }

    @Test fun rejectsUserInfoInAuthority() {
        val result = UpiQrPayloadParser.parse(
            "upi://attacker@pay?pa=merchant%40bank&pn=Store&am=10&cu=INR"
        )

        assertEquals("QR code must contain a UPI payment link", result.error)
        assertNull(result.request)
    }

    @Test fun rejectsUnexpectedPortAndFragment() {
        val withPort = UpiQrPayloadParser.parse(
            "upi://pay:443?pa=merchant%40bank&pn=Store&am=10&cu=INR"
        )
        val withFragment = UpiQrPayloadParser.parse(
            "upi://pay?pa=merchant%40bank&pn=Store&am=10&cu=INR#redirect"
        )

        assertEquals("QR code must contain a UPI payment link", withPort.error)
        assertEquals("QR code must contain a UPI payment link", withFragment.error)
    }

    @Test fun rejectsMissingAmount() {
        val result = UpiQrPayloadParser.parse("upi://pay?pa=merchant%40bank&pn=Store&cu=INR")
        assertTrue(result.error!!.contains("amount"))
    }

    @Test fun rejectsUnsupportedCurrency() {
        val result = UpiQrPayloadParser.parse("upi://pay?pa=merchant%40bank&pn=Store&am=10&cu=USD")
        assertTrue(result.error!!.contains("INR"))
    }

    @Test fun rejectsEmptyParameterName() {
        val result = UpiQrPayloadParser.parse(
            "upi://pay?=unexpected&pa=merchant%40bank&pn=Store&am=10&cu=INR"
        )

        assertEquals("UPI QR code contains an invalid parameter", result.error)
        assertNull(result.request)
    }

    @Test fun rejectsDuplicatePayeeParameter() {
        val result = UpiQrPayloadParser.parse(
            "upi://pay?pa=first%40bank&pa=second%40bank&pn=Store&am=10&cu=INR"
        )
        assertTrue(result.error!!.contains("duplicate"))
    }

    @Test fun rejectsInvalidAmountUsingRequestValidation() {
        val result = UpiQrPayloadParser.parse(
            "upi://pay?pa=merchant%40bank&pn=Store&am=1e3&cu=INR"
        )
        assertTrue(result.error!!.contains("amount"))
    }

    @Test fun rejectsMalformedEncoding() {
        val result = UpiQrPayloadParser.parse(
            "upi://pay?pa=merchant%40bank&pn=%ZZ&am=10&cu=INR"
        )
        assertNotNull(result.error)
        assertNull(result.request)
    }

    @Test fun rejectsIncompletePercentEscapeAsMalformedUri() {
        val result = UpiQrPayloadParser.parse(
            "upi://pay?pa=merchant%40bank&pn=Store%2&am=10&cu=INR"
        )

        assertEquals("QR code is not a valid UPI payment link", result.error)
        assertNull(result.request)
    }

    @Test fun rejectsInvalidUtf8InsteadOfReplacingBytes() {
        val result = UpiQrPayloadParser.parse(
            "upi://pay?pa=merchant%40bank&pn=Store%C3&am=10&cu=INR"
        )

        assertEquals("UPI QR code contains invalid encoding", result.error)
        assertNull(result.request)
    }

    @Test fun rejectsOversizedPayloadBeforeParsing() {
        val payload = "upi://pay?pa=" + "a".repeat(4_100)
        val result = UpiQrPayloadParser.parse(payload)

        assertEquals("UPI QR code is too large", result.error)
        assertNull(result.request)
    }

    @Test fun rejectsExcessiveParameterCount() {
        val extraParameters = (1..14).joinToString("&") { "x$it=value" }
        val payload = "upi://pay?pa=merchant%40bank&pn=Store&am=10&cu=INR&$extraParameters"
        val result = UpiQrPayloadParser.parse(payload)

        assertEquals("UPI QR code contains too many parameters", result.error)
        assertNull(result.request)
    }

    @Test fun rejectsEmptyQueryParameter() {
        val result = UpiQrPayloadParser.parse(
            "upi://pay?pa=merchant%40bank&&pn=Store&am=10&cu=INR"
        )

        assertEquals("UPI QR code contains an invalid parameter", result.error)
        assertNull(result.request)
    }
    @Test fun rejectsDuplicateParameterWhenOneNameIsPercentEncoded() {
        val result = UpiQrPayloadParser.parse(
            "upi://pay?pa=first%40bank&%70a=second%40bank&pn=Store&am=10&cu=INR"
        )

        assertEquals("UPI QR code contains duplicate parameters", result.error)
        assertNull(result.request)
    }

    @Test fun rejectsDuplicateCurrencyParameterWhenOneNameIsPercentEncoded() {
        val result = UpiQrPayloadParser.parse(
            "upi://pay?pa=merchant%40bank&pn=Store&am=10&cu=INR&%63u=USD"
        )

        assertEquals("UPI QR code contains duplicate parameters", result.error)
        assertNull(result.request)
    }

}
