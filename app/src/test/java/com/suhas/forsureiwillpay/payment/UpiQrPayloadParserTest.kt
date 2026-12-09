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

    @Test fun rejectsMissingAmount() {
        val result = UpiQrPayloadParser.parse("upi://pay?pa=merchant%40bank&pn=Store&cu=INR")
        assertTrue(result.error!!.contains("amount"))
    }

    @Test fun rejectsUnsupportedCurrency() {
        val result = UpiQrPayloadParser.parse("upi://pay?pa=merchant%40bank&pn=Store&am=10&cu=USD")
        assertTrue(result.error!!.contains("INR"))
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
}
