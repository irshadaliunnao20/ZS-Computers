package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Order
import com.example.ui.components.OrderTimelineView
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.ZsProductImage
import com.example.ui.theme.*
import com.example.ui.viewmodel.ZsUiState
import com.example.ui.viewmodel.ZsViewModel
import com.example.util.InvoicePdfHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackOrderScreen(
    uiState: ZsUiState,
    initialOrderId: String = "",
    viewModel: ZsViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var queryInput by remember { mutableStateOf(initialOrderId) }
    var utrSubmissionInput by remember { mutableStateOf("") }
    var selectedOrderForInvoice by remember { mutableStateOf<Order?>(null) }
    var selectedOrderForThermal by remember { mutableStateOf<Order?>(null) }

    val matchedOrder = remember(queryInput, uiState.orders) {
        if (queryInput.isBlank()) null
        else uiState.orders.find {
            it.id.equals(queryInput.trim(), ignoreCase = true) ||
                    it.customer.phone.trim() == queryInput.trim()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SleekBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SleekNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = SleekGold, modifier = Modifier.size(22.dp))
                        }
                        Column {
                            Text("Track Your Order", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                            Text("Enter Order ID (e.g. ZS-1001) or 10-digit Phone Number", fontSize = 10.sp, color = SleekTextMuted)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = queryInput,
                            onValueChange = { queryInput = it },
                            placeholder = { Text("Enter ZS-XXXX or Phone", fontSize = 11.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = SleekNavy,
                                unfocusedBorderColor = SleekBorderLight
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        )
                        Button(
                            onClick = {
                                if (matchedOrder == null && queryInput.isNotBlank()) {
                                    viewModel.showToast("Order not found. Please verify Order ID.")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text("Track", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        if (matchedOrder != null) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SleekBorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Order Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Order #${matchedOrder.id}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                                Text("Placed on: ${matchedOrder.date}", fontSize = 10.sp, color = SleekTextMuted)
                            }
                            StatusBadge(status = matchedOrder.status)
                        }

                        HorizontalDivider(color = SleekBorderLight)

                        // Timeline
                        OrderTimelineView(currentStatus = matchedOrder.status)

                        HorizontalDivider(color = SleekBorderLight)

                        // Details Breakdown
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Customer Name:", color = SleekTextMuted, fontSize = 11.sp)
                                Text(matchedOrder.customer.name, color = SleekTextDark, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Contact Phone:", color = SleekTextMuted, fontSize = 11.sp)
                                Text(matchedOrder.customer.phone, color = SleekTextDark, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Delivery Address:", color = SleekTextMuted, fontSize = 11.sp)
                                Text(matchedOrder.customer.address, color = SleekTextDark, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.widthIn(max = 200.dp))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Assigned Delivery Rider:", color = SleekTextMuted, fontSize = 11.sp)
                                Text(matchedOrder.rider, color = SleekNavy, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Payment Status:", color = SleekTextMuted, fontSize = 11.sp)
                                PaymentStatusBadge(status = matchedOrder.paymentStatus)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Payment Mode:", color = SleekTextMuted, fontSize = 11.sp)
                                Text(matchedOrder.paymentMethod, color = SleekTextDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            if (matchedOrder.utrRef.isNotBlank()) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("UTR / Ref ID:", color = SleekTextMuted, fontSize = 11.sp)
                                    Text(matchedOrder.utrRef, color = SleekNavy, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // UTR Submission Box if payment is Prepaid and status is pending verification
                        if (matchedOrder.paymentMethod == "Prepaid UPI" && (matchedOrder.utrRef.isBlank() || matchedOrder.paymentStatus != "Paid")) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = SleekGold.copy(alpha = 0.08f)),
                                border = BorderStroke(1.dp, SleekGold.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = if (matchedOrder.utrRef.isBlank()) "Submit UPI UTR / Transaction ID" else "Update UPI UTR Reference",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SleekNavy
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = utrSubmissionInput,
                                            onValueChange = { utrSubmissionInput = it },
                                            placeholder = { Text(matchedOrder.utrRef.ifEmpty { "12-digit UTR No." }, fontSize = 10.sp) },
                                            singleLine = true,
                                            shape = RoundedCornerShape(8.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedContainerColor = Color.White,
                                                unfocusedContainerColor = Color.White,
                                                focusedBorderColor = SleekNavy,
                                                unfocusedBorderColor = SleekBorderLight
                                            ),
                                            modifier = Modifier.weight(1f).height(44.dp)
                                        )
                                        Button(
                                            onClick = {
                                                if (utrSubmissionInput.isNotBlank()) {
                                                    viewModel.submitOrderUtr(matchedOrder.id, utrSubmissionInput)
                                                    utrSubmissionInput = ""
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.height(44.dp)
                                        ) {
                                            Text("Submit", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = SleekBorderLight)

                        // Ordered Items with thumbnails
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Items in this order:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                            matchedOrder.items.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        ZsProductImage(
                                            imageUrl = item.img,
                                            contentDescription = item.name,
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                        )
                                        Text(
                                            text = "${item.name} (x${item.qty})",
                                            fontSize = 11.sp,
                                            color = SleekTextDark
                                        )
                                    }
                                    Text(
                                        text = "₹${(item.price * item.qty).toInt()}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SleekTextDark
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Amount:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                                Text("₹${matchedOrder.total.toInt()}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = SleekNavy)
                            }
                        }

                        // Invoice & Receipt Actions
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { selectedOrderForInvoice = matchedOrder },
                                colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tax Invoice", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            FilledTonalButton(
                                onClick = { selectedOrderForThermal = matchedOrder },
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = SleekGold.copy(alpha = 0.2f), contentColor = SleekNavyDark),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Thermal Slip", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // TAX INVOICE DIALOG WITH REAL PDF GENERATION & SHARING
    if (selectedOrderForInvoice != null) {
        val o = selectedOrderForInvoice!!
        Dialog(onDismissRequest = { selectedOrderForInvoice = null }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text("ZS COMPUTERS & MART", fontSize = 15.sp, fontWeight = FontWeight.Black, color = SleekNavy)
                            Text("Digital Seva & Online Store", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SleekGoldDark)
                            Text("Prasad Kheda, Unnao, UP - 209801", fontSize = 9.sp, color = SleekTextMuted)
                            Text("Phone: +91 63889 44545", fontSize = 9.sp, color = SleekTextMuted)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SleekNavy)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text("TAX INVOICE", color = SleekGold, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text("INV-${o.id}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SleekNavy)
                            Text(o.date, fontSize = 9.sp, color = SleekTextMuted)
                        }
                    }

                    HorizontalDivider(color = SleekBorderLight)

                    Text("Customer Details:", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = SleekNavy)
                    Text("${o.customer.name} | ${o.customer.phone}", fontSize = 10.sp, color = SleekTextDark)
                    Text(o.customer.address, fontSize = 9.5.sp, color = SleekTextMuted)

                    HorizontalDivider(color = SleekBorderLight)

                    Text("Items Summary:", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = SleekNavy)
                    o.items.forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${item.name} x${item.qty}", fontSize = 10.sp, color = SleekTextDark)
                            Text("₹${(item.price * item.qty).toInt()}", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = SleekNavy)
                        }
                    }

                    HorizontalDivider(color = SleekBorderLight)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Amount:", fontSize = 12.sp, fontWeight = FontWeight.Black, color = SleekNavy)
                        Text("₹${o.total.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.Black, color = SleekNavy)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Payment Status:", fontSize = 10.sp, color = SleekTextMuted)
                        Text(o.paymentStatus, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (o.paymentStatus == "Paid") Color(0xFF15803D) else SleekGoldDark)
                    }

                    Text("• Authorized Signatory: Z.S Computers Prasad Kheda, Unnao", fontSize = 8.sp, color = SleekTextMuted)

                    // Actions: Share Native PDF, Share Text, Close
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                InvoicePdfHelper.generateAndShareInvoicePdf(context, o)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { selectedOrderForInvoice = null },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(0.7f)
                        ) {
                            Text("Close", fontSize = 11.sp, color = SleekNavy)
                        }
                    }
                }
            }
        }
    }

    // THERMAL SLIP DIALOG WITH NATIVE PRINTING
    if (selectedOrderForThermal != null) {
        val o = selectedOrderForThermal!!
        Dialog(onDismissRequest = { selectedOrderForThermal = null }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("ZS COMPUTERS & MART", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black, fontSize = 13.sp)
                    Text("Prasad Kheda, Unnao | 6388944545", fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                    Text("--------------------------------", fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    Text("Bill ID: ${o.id}  Date: ${o.date}", fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                    Text("Cust: ${o.customer.name}", fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                    Text("--------------------------------", fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    o.items.forEach { item ->
                        Text("${item.name} x${item.qty} : ₹${(item.price * item.qty).toInt()}", fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                    }
                    Text("--------------------------------", fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    Text("TOTAL: ₹${o.total.toInt()}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Payment: ${o.paymentMethod} (${o.paymentStatus})", fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                    Text("--------------------------------", fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    Text("Thank You! Visit Again.", fontFamily = FontFamily.Monospace, fontSize = 9.sp)

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                InvoicePdfHelper.printThermalReceipt(context, o)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Print Thermal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { selectedOrderForThermal = null },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(0.7f)
                        ) {
                            Text("Close", fontSize = 11.sp, color = SleekNavy)
                        }
                    }
                }
            }
        }
    }
}
