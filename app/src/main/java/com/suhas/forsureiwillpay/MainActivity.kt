package com.suhas.forsureiwillpay

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.suhas.forsureiwillpay.payment.UpiPaymentRequest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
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
    var vpa by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("No payment request started") }
    val onDetailsChanged = {
        status = "Payment details changed. No payment handoff is active."
        error = null
    }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("For Sure I Will Pay", style = MaterialTheme.typography.headlineMedium)
        Text("Prepare a payment request and review it in your UPI app.")
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
            Column(Modifier.padding(16.dp)) {
                Text("Payment status", style = MaterialTheme.typography.titleMedium)
                Text(status)
                Text("A UPI app handoff is not proof of payment. Transfers cannot be verified yet.", style = MaterialTheme.typography.bodySmall)
            }
        }
        OutlinedTextField(vpa, { vpa = it; onDetailsChanged() }, Modifier.fillMaxWidth(), label = { Text("Payee UPI ID") }, placeholder = { Text("name@bank") }, singleLine = true)
        OutlinedTextField(name, { name = it; onDetailsChanged() }, Modifier.fillMaxWidth(), label = { Text("Payee name") }, singleLine = true)
        OutlinedTextField(amount, { amount = it; onDetailsChanged() }, Modifier.fillMaxWidth(), label = { Text("Amount (INR)") }, placeholder = { Text("100.00") }, singleLine = true)
        OutlinedTextField(note, { note = it; onDetailsChanged() }, Modifier.fillMaxWidth(), label = { Text("Payment note (optional)") }, singleLine = true)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = {
                val request = UpiPaymentRequest(vpa, name, amount, note)
                val validation = request.validationError()
                if (validation != null) error = validation
                else if (onPay(request)) {
                    status = "UPI app opened. Payment is unverified / pending."
                    error = null
                } else {
                    status = "No UPI app could handle this request."
                    error = "Install or enable a trusted UPI app and try again."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Continue to UPI app") }
        Text(
            "Safety: Never enter your UPI PIN, OTP, or banking password here. Review the payee and amount inside your UPI app before authorizing.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
