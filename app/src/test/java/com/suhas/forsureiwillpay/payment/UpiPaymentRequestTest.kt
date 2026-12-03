package com.suhas.forsureiwillpay.payment

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpiPaymentRequestTest {
    @Test fun validRequestPassesValidation() {
        assertNull(UpiPaymentRequest("merchant@bank", "Local Store", "125.50", "Order 42").validationError())
    }
    @Test fun invalidVpaIsRejected() {
        assertTrue(UpiPaymentRequest("not-a-vpa", "Store", "10", "").validationError()!!.contains("UPI ID"))
    }
    @Test fun zeroAmountIsRejected() {
        assertEquals("Amount must be greater than zero", UpiPaymentRequest("merchant@bank", "Store", "0", "").validationError())
    }
    @Test fun excessivePrecisionIsRejected() {
        assertEquals("Amount can have at most two decimal places", UpiPaymentRequest("merchant@bank", "Store", "1.234", "").validationError())
    }
}
