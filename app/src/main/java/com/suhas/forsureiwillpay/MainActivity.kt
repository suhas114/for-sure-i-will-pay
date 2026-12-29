package com.suhas.forsureiwillpay

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.suhas.forsureiwillpay.payment.UpiPaymentRequest
import com.suhas.forsureiwillpay.payment.UpiQrPayloadParser

private val MidnightNavy = Color(0xFF101C2C)
private val DeepTeal = Color(0xFF164E59)
private val Champagne = Color(0xFFC6A77D)
private val WarmIvory = Color(0xFFE9E1D2)
private val MutedSlate = Color(0xFF9AA9B8)
private val FieldSurface = Color(0xFF172638)

private val AppColors = darkColorScheme(
    primary = Champagne,
    onPrimary = MidnightNavy,
    secondary = DeepTeal,
    onSecondary = WarmIvory,
    background = MidnightNavy,
    onBackground = WarmIvory,
    surface = Color(0xFF142335),
    onSurface = WarmIvory,
    surfaceVariant = Color(0xFF203449),
    onSurfaceVariant = MutedSlate,
    error = Color(0xFFE59A91),
    onError = MidnightNavy
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = AppColors) {
                Surface(Modifier.fillMaxSize(), color = MidnightNavy) {
                    PaymentDashboard { request ->
                        try {
                            val paymentIntent = Intent(Intent.ACTION_VIEW, request.toUri())
                            startActivity(Intent.createChooser(paymentIntent, "Choose a UPI app"))
                            true
                        } catch (_: ActivityNotFoundException) {
                            false
                        } catch (_: SecurityException) {
                            false
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentDashboard(onPay: (UpiPaymentRequest) -> Boolean) {
    val context = LocalContext.current
    val barcodeScanner = remember(context) { GmsBarcodeScanning.getClient(context) }
    var scanInProgress by remember { mutableStateOf(false) }
    var vpa by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var qrPayload by rememberSaveable { mutableStateOf("") }
    var qrError by remember { mutableStateOf<String?>(null) }
    // Handoff status is deliberately transient: restoring "chooser opened" after process death
    // would incorrectly imply that an external UPI app is still active.
    var status by remember { mutableStateOf("No payment request started") }
    var error by remember { mutableStateOf<String?>(null) }
    val onDetailsChanged = {
        status = "Payment details changed. No payment handoff is active."
        error = null
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MidnightNavy)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                "FOR SURE I WILL PAY",
                style = MaterialTheme.typography.labelLarge,
                color = Champagne
            )
            Text(
                "Payments, with a little more peace of mind.",
                style = MaterialTheme.typography.headlineMedium,
                color = WarmIvory
            )
            Text(
                "A simple and secure way to prepare your UPI payment.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSlate
            )
        }

        Box(
            Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(listOf(DeepTeal, Color(0xFF20394A), Color(0xFF263449))),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("PAYMENT STATUS", style = MaterialTheme.typography.labelMedium, color = Champagne)
                Text(
                    status,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory
                )
                HorizontalDivider(color = WarmIvory.copy(alpha = 0.18f))
                Text(
                    "Opening a UPI app does not confirm that money was transferred.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmIvory.copy(alpha = 0.82f)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Import from UPI QR", style = MaterialTheme.typography.titleLarge, color = WarmIvory)
            Text(
                "Scan a QR code or paste its UPI payment link. Always verify the payee and amount.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlate
            )
            OutlinedButton(
                onClick = {
                    scanInProgress = true
                    qrError = null
                    barcodeScanner.startScan()
                        .addOnSuccessListener { barcode ->
                            scanInProgress = false
                            val scannedPayload = barcode.rawValue
                            if (scannedPayload.isNullOrBlank()) {
                                qrError = "The QR code did not contain readable text"
                            } else {
                                qrPayload = scannedPayload
                                val result = UpiQrPayloadParser.parse(scannedPayload)
                                val request = result.request
                                if (request == null) {
                                    qrError = result.error ?: "This QR code is not a supported UPI payment link"
                                } else {
                                    vpa = request.payeeVpa
                                    name = request.payeeName
                                    amount = request.amount
                                    note = request.note
                                    error = null
                                    status = "QR details loaded. Review the payee and amount before continuing."
                                }
                            }
                        }
                        .addOnCanceledListener {
                            scanInProgress = false
                            status = "QR scan cancelled. No payment was started."
                        }
                        .addOnFailureListener {
                            scanInProgress = false
                            qrError = "QR scanner is unavailable. You can paste the UPI link instead."
                        }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !scanInProgress,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Champagne)
            ) {
                Text(if (scanInProgress) "Opening QR scanner..." else "Scan QR code")
            }
            OutlinedTextField(
                value = qrPayload,
                onValueChange = {
                    qrPayload = it
                    qrError = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("UPI QR payment link") },
                placeholder = { Text("upi://pay?pa=...") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WarmIvory,
                    unfocusedTextColor = WarmIvory,
                    focusedContainerColor = FieldSurface,
                    unfocusedContainerColor = FieldSurface,
                    focusedBorderColor = Champagne,
                    unfocusedBorderColor = Color(0xFF3A4C5D),
                    focusedLabelColor = Champagne,
                    unfocusedLabelColor = MutedSlate,
                    cursorColor = Champagne
                )
            )
            qrError?.let {
                Text(
                    it,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            OutlinedButton(
                onClick = {
                    val result = UpiQrPayloadParser.parse(qrPayload)
                    val request = result.request
                    if (request == null) {
                        qrError = result.error ?: "Could not read this UPI payment link"
                    } else {
                        vpa = request.payeeVpa
                        name = request.payeeName
                        amount = request.amount
                        note = request.note
                        qrError = null
                        error = null
                        status = "QR details loaded. Review the payee and amount before continuing."
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Champagne),
                enabled = qrPayload.isNotBlank()
            ) {
                Text("Validate QR and fill details")
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Payment details", style = MaterialTheme.typography.titleLarge, color = WarmIvory)
            PaymentField(
                value = vpa,
                onValueChange = { vpa = it; onDetailsChanged() },
                label = "Payee UPI ID",
                placeholder = "name@bank"
            )
            PaymentField(
                value = name,
                onValueChange = { name = it; onDetailsChanged() },
                label = "Payee name",
                placeholder = "Who are you paying?"
            )
            PaymentField(
                value = amount,
                onValueChange = { amount = it; onDetailsChanged() },
                label = "Amount (INR)",
                placeholder = "100.00",
                keyboardType = KeyboardType.Decimal
            )
            PaymentField(
                value = note,
                onValueChange = { note = it; onDetailsChanged() },
                label = "Payment note",
                placeholder = "What's it for? (optional)"
            )
        }

        error?.let {
            Text(
                it,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = {
                val request = UpiPaymentRequest(vpa, name, amount, note)
                val validation = request.validationError()
                if (validation != null) {
                    error = validation
                } else if (onPay(request)) {
                    status = "UPI app chooser opened. Payment is unverified / pending."
                    error = null
                } else {
                    status = "Could not open the UPI app chooser."
                    error = "Check that a compatible UPI app is installed, then try again."
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Champagne,
                contentColor = MidnightNavy
            )
        ) {
            Text("Continue to UPI app", style = MaterialTheme.typography.titleMedium)
        }

        Text(
            "SAFETY FIRST",
            style = MaterialTheme.typography.labelMedium,
            color = Champagne
        )
        Text(
            "Never enter your UPI PIN, OTP, or banking password here. Review the payee and amount inside your UPI app before authorizing.",
            style = MaterialTheme.typography.bodySmall,
            color = MutedSlate
        )
    }
}

@Composable
private fun PaymentField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text(placeholder, color = MutedSlate.copy(alpha = 0.75f)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = WarmIvory,
            unfocusedTextColor = WarmIvory,
            focusedContainerColor = FieldSurface,
            unfocusedContainerColor = FieldSurface,
            focusedBorderColor = Champagne,
            unfocusedBorderColor = Color(0xFF3A4C5D),
            focusedLabelColor = Champagne,
            unfocusedLabelColor = MutedSlate,
            cursorColor = Champagne
        )
    )
}
