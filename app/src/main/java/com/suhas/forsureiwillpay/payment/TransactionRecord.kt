package com.suhas.forsureiwillpay.payment

/**
 * Local state of a payment attempt. A UPI app handoff can only create PENDING;
 * UNKNOWN is used when the app cannot determine the outcome after returning or restarting.
 * VERIFIED must only be assigned after trusted server-side provider verification.
 */
enum class TransactionStatus {
    PENDING,
    UNKNOWN,
    CANCELLED,
    FAILED,
    VERIFIED
}

/**
 * A minimal local record for a payment attempt.
 *
 * This deliberately excludes UPI PINs, OTPs, banking credentials, and raw QR payloads.
 * The amount is kept as a decimal string to avoid floating-point rounding.
 */
data class TransactionRecord(
    val id: String,
    val payeeVpa: String,
    val payeeName: String,
    val amount: String,
    val currency: String,
    val createdAtEpochMillis: Long,
    val status: TransactionStatus
) {
    companion object {
        /**
         * Records that the user asked the app to hand a validated request to a UPI app.
         * This does not mean the chooser was opened, a payment was authorized, or money moved.
         */
        fun fromHandoff(
            id: String,
            request: UpiPaymentRequest,
            createdAtEpochMillis: Long
        ): TransactionRecord {
            require(id.isNotBlank()) { "Transaction ID cannot be blank" }
            require(request.validationError() == null) { "Cannot record an invalid payment request" }
            require(createdAtEpochMillis >= 0) { "Creation time cannot be negative" }

            return TransactionRecord(
                id = id,
                payeeVpa = request.payeeVpa.trim(),
                payeeName = request.payeeName.trim(),
                amount = request.amount.trim(),
                currency = "INR",
                createdAtEpochMillis = createdAtEpochMillis,
                status = TransactionStatus.PENDING
            )
        }
    }
}
