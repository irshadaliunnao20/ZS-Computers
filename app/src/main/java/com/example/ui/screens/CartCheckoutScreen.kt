package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CartItem
import com.example.ui.components.UpiQrCanvas
import com.example.ui.components.ZsProductImage
import com.example.ui.theme.*
import com.example.ui.viewmodel.ZsUiState
import com.example.ui.viewmodel.ZsViewModel
import com.example.util.InvoicePdfHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutScreen(
    uiState: ZsUiState,
    viewModel: ZsViewModel,
    onNavigateToShop: () -> Unit,
    onOrderPlaced: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentStep by remember { mutableStateOf(1) } // 1: Cart, 2: Address & Details, 3: Payment & UPI, 4: Confirmed

    var nameInput by remember { mutableStateOf(uiState.currentCustomer?.name ?: "") }
    var phoneInput by remember { mutableStateOf(uiState.currentCustomer?.phone ?: "") }
    var addressInput by remember { mutableStateOf(uiState.currentCustomer?.address ?: "") }
    var couponInput by remember { mutableStateOf("") }
    var selectedPaymentMethod by remember { mutableStateOf("Prepaid UPI") } // "Prepaid UPI", "COD", "WhatsApp"
    var utrRefInput by remember { mutableStateOf("") }
    var isPlacingOrder by remember { mutableStateOf(false) }
    var confirmedOrderId by remember { mutableStateOf("") }

    val subtotal = remember(uiState.cart) { uiState.cart.sumOf { it.price * it.qty } }
    val finalTotal = remember(subtotal, uiState.discountAmount) { (subtotal - uiState.discountAmount).coerceAtLeast(0.0) }

    LaunchedEffect(uiState.currentCustomer) {
        if (uiState.currentCustomer != null) {
            if (nameInput.isBlank()) nameInput = uiState.currentCustomer.name
            if (phoneInput.isBlank()) phoneInput = uiState.currentCustomer.phone
            if (addressInput.isBlank()) addressInput = uiState.currentCustomer.address
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBg)
    ) {
        // Step Indicator Header
        Surface(
            color = Color.White,
            shadowElevation = 1.dp,
            modifier = Modifier.border(BorderStroke(1.dp, SleekBorderLight))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepBadge(stepNumber = 1, title = "Cart", isActive = currentStep == 1, isDone = currentStep > 1)
                HorizontalDivider(modifier = Modifier.width(28.dp), color = if (currentStep > 1) SleekNavy else SleekBorderLight)
                StepBadge(stepNumber = 2, title = "Address", isActive = currentStep == 2, isDone = currentStep > 2)
                HorizontalDivider(modifier = Modifier.width(28.dp), color = if (currentStep > 2) SleekNavy else SleekBorderLight)
                StepBadge(stepNumber = 3, title = "Payment", isActive = currentStep == 3, isDone = currentStep > 3)
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (currentStep) {
                1 -> {
                    // STEP 1: CART
                    if (uiState.cart.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Default.RemoveShoppingCart, contentDescription = null, tint = SleekTextMuted, modifier = Modifier.size(64.dp))
                                Text("Your Cart is Empty", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                                Text("Explore electronics and accessories in ZS Mart", fontSize = 11.sp, color = SleekTextMuted)
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = onNavigateToShop,
                                    colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Visit ZS Mart", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 90.dp)
                        ) {
                            item {
                                Text("Cart Items (${uiState.cart.sumOf { it.qty }})", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                            }

                            items(uiState.cart) { item ->
                                CartItemCard(
                                    item = item,
                                    onQtyChange = { delta -> viewModel.updateCartQty(item, delta) },
                                    onRemove = { viewModel.removeFromCart(item) }
                                )
                            }

                            item {
                                // Coupon Box
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, SleekBorderLight),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Apply Coupon Code", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = couponInput,
                                                onValueChange = { couponInput = it.uppercase() },
                                                placeholder = { Text("e.g. ZS10, ZS20", fontSize = 11.sp) },
                                                singleLine = true,
                                                shape = RoundedCornerShape(10.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedContainerColor = Color.White,
                                                    unfocusedContainerColor = Color.White,
                                                    focusedBorderColor = SleekNavy,
                                                    unfocusedBorderColor = SleekBorderLight
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                            )
                                            Button(
                                                onClick = {
                                                    if (couponInput.isNotBlank()) viewModel.applyCoupon(couponInput)
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text("Apply", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        if (uiState.appliedCoupon != null) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "✓ Coupon '${uiState.appliedCoupon.code}' Applied (${uiState.appliedCoupon.discount}% Off)",
                                                    color = SleekNavy,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Remove",
                                                    color = Rose600,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.clickable { viewModel.removeCoupon() }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                // Price Breakdown
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, SleekBorderLight),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Bill Summary", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Subtotal", color = SleekTextMuted, fontSize = 12.sp)
                                            Text("₹${subtotal.toInt()}", color = SleekTextDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        if (uiState.discountAmount > 0) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Coupon Discount", color = SleekGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("-₹${uiState.discountAmount.toInt()}", color = SleekGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Delivery (Prasad Kheda)", color = SleekTextMuted, fontSize = 12.sp)
                                            Text("FREE", color = SleekNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        HorizontalDivider(color = SleekBorderLight)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Final Payable", color = SleekTextDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            Text("₹${finalTotal.toInt()}", color = SleekNavy, fontSize = 18.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // STEP 2: ADDRESS & DETAILS
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 90.dp)
                    ) {
                        item {
                            Text("Customer & Delivery Address", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                            Text("Delivery available in Prasad Kheda & nearby areas in Unnao", fontSize = 11.sp, color = SleekTextMuted)
                        }

                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, SleekBorderLight),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = nameInput,
                                        onValueChange = { nameInput = it },
                                        label = { Text("Full Name") },
                                        placeholder = { Text("Enter your full name") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SleekNavy,
                                            unfocusedBorderColor = SleekBorderLight,
                                            focusedLabelColor = SleekNavy
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = phoneInput,
                                        onValueChange = { if (it.length <= 10) phoneInput = it },
                                        label = { Text("Mobile Number") },
                                        placeholder = { Text("10-digit mobile number") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SleekNavy,
                                            unfocusedBorderColor = SleekBorderLight,
                                            focusedLabelColor = SleekNavy
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = addressInput,
                                        onValueChange = { addressInput = it },
                                        label = { Text("Full Delivery Address") },
                                        placeholder = { Text("House / Shop #, Landmark, Prasad Kheda, Unnao") },
                                        minLines = 3,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SleekNavy,
                                            unfocusedBorderColor = SleekBorderLight,
                                            focusedLabelColor = SleekNavy
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // STEP 3: PAYMENT & REAL UPI VERIFICATION
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 100.dp)
                    ) {
                        item {
                            Text("Select Payment Method", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                            Text("Payable Amount: ₹${finalTotal.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SleekNavy)
                        }

                        // Method 1: Prepaid UPI
                        item {
                            PaymentOptionCard(
                                title = "Prepaid UPI (Fast & Verified)",
                                subtitle = "Pay directly via GPay / PhonePe / Paytm to 6388944545-3@axl",
                                icon = Icons.Default.QrCodeScanner,
                                isSelected = selectedPaymentMethod == "Prepaid UPI",
                                onClick = { selectedPaymentMethod = "Prepaid UPI" }
                            )
                        }

                        // UPI QR & Intent Box (When Prepaid UPI is selected)
                        if (selectedPaymentMethod == "Prepaid UPI") {
                            item {
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.5.dp, SleekNavy),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "Scan & Pay with Any UPI App",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SleekTextDark
                                        )

                                        UpiQrCanvas(
                                            upiId = "6388944545-3@axl",
                                            amount = finalTotal,
                                            orderId = "ZS-" + (1000 + (Math.random() * 9000).toInt())
                                        )

                                        // 1-Tap UPI Intent Button with exact parameters
                                        Button(
                                            onClick = {
                                                val uriString = "upi://pay?pa=6388944545-3@axl&pn=ZS%20COMPUTERS%20%26%20ZS%20MART&am=${finalTotal.toInt()}&cu=INR&tn=Order%20Payment%20ZS"
                                                val upiUri = Uri.parse(uriString)
                                                val upiIntent = Intent(Intent.ACTION_VIEW, upiUri)
                                                try {
                                                    context.startActivity(Intent.createChooser(upiIntent, "Pay with UPI"))
                                                } catch (e: Exception) {
                                                    viewModel.showToast("No UPI apps found. Please copy UPI ID below.")
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Pay via Installed UPI App (GPay / PhonePe / Paytm)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }

                                        // Copy UPI details row
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Slate100)
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("Payee UPI ID:", fontSize = 9.sp, color = SleekTextMuted)
                                                Text("6388944545-3@axl", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                                            }
                                            FilledTonalButton(
                                                onClick = {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    val clip = ClipData.newPlainText("UPI ID", "6388944545-3@axl")
                                                    clipboard.setPrimaryClip(clip)
                                                    viewModel.showToast("UPI ID copied: 6388944545-3@axl")
                                                },
                                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = SleekNavy.copy(alpha = 0.1f), contentColor = SleekNavy),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text("Copy ID", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        // UTR Reference Input
                                        OutlinedTextField(
                                            value = utrRefInput,
                                            onValueChange = { utrRefInput = it },
                                            label = { Text("12-digit UTR / UPI Ref ID (Optional / After Payment)") },
                                            placeholder = { Text("Enter 12-digit reference number") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = SleekNavy,
                                                unfocusedBorderColor = SleekBorderLight,
                                                focusedLabelColor = SleekNavy
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Text(
                                            text = "Note: Online payments are recorded with status 'Verification Pending' until reviewed by store staff.",
                                            fontSize = 10.sp,
                                            color = SleekTextMuted,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        // Method 2: COD
                        item {
                            PaymentOptionCard(
                                title = "Cash on Delivery (COD)",
                                subtitle = "Pay cash directly to our delivery rider when order arrives at Prasad Kheda",
                                icon = Icons.Default.LocalShipping,
                                isSelected = selectedPaymentMethod == "COD",
                                onClick = { selectedPaymentMethod = "COD" }
                            )
                        }

                        // Method 3: WhatsApp
                        item {
                            PaymentOptionCard(
                                title = "Order via WhatsApp",
                                subtitle = "Send order summary directly to WhatsApp +91 63889 44545",
                                icon = Icons.Default.Chat,
                                isSelected = selectedPaymentMethod == "WhatsApp",
                                onClick = { selectedPaymentMethod = "WhatsApp" }
                            )
                        }
                    }
                }

                4 -> {
                    // STEP 4: ORDER CONFIRMED
                    val createdOrder = remember(confirmedOrderId, uiState.orders) {
                        uiState.orders.find { it.id == confirmedOrderId }
                    }

                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, SleekBorderLight),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(SleekNavy),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SleekGold, modifier = Modifier.size(38.dp))
                                }

                                Text("Order Placed Successfully!", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                                Text("Order ID: #$confirmedOrderId", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SleekNavy)
                                Text(
                                    text = if (selectedPaymentMethod == "Prepaid UPI") {
                                        "Payment submitted. Your order is registered in Firebase and will be verified by store staff."
                                    } else {
                                        "Our team will pack and deliver your order shortly at Prasad Kheda, Unnao."
                                    },
                                    fontSize = 11.sp,
                                    color = SleekTextMuted,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Button(
                                    onClick = { onOrderPlaced(confirmedOrderId) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Track Live Order Progress", fontWeight = FontWeight.Bold)
                                }

                                if (createdOrder != null) {
                                    FilledTonalButton(
                                        onClick = {
                                            InvoicePdfHelper.generateAndShareInvoicePdf(context, createdOrder)
                                        },
                                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = SleekGold.copy(alpha = 0.2f), contentColor = SleekNavyDark),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Share / Save Tax Invoice (PDF)", fontWeight = FontWeight.Bold)
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        currentStep = 1
                                        onNavigateToShop()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, SleekBorderLight),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Continue Shopping", color = SleekTextDark)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Sticky Action Button (for Steps 1, 2, 3)
        if (currentStep in 1..3 && uiState.cart.isNotEmpty()) {
            Surface(
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, SleekBorderLight))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Amount", fontSize = 10.sp, color = SleekTextMuted)
                        Text("₹${finalTotal.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = SleekNavy)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (currentStep > 1) {
                            OutlinedButton(
                                onClick = { currentStep -= 1 },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SleekBorderLight),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text("Back", color = SleekTextDark)
                            }
                        }

                        Button(
                            onClick = {
                                when (currentStep) {
                                    1 -> currentStep = 2
                                    2 -> {
                                        if (nameInput.isBlank() || phoneInput.length < 10 || addressInput.isBlank()) {
                                            viewModel.showToast("Please enter complete name, 10-digit phone, and delivery address")
                                        } else {
                                            viewModel.updateCustomerAddress(addressInput)
                                            currentStep = 3
                                        }
                                    }
                                    3 -> {
                                        if (selectedPaymentMethod == "WhatsApp") {
                                            // WhatsApp Intent
                                            var msg = "Hello ZS Mart! New Order:%0A"
                                            uiState.cart.forEachIndexed { i, c -> msg += "${i+1}. ${c.name} (x${c.qty}) - ₹${c.price * c.qty}%0A" }
                                            msg += "Total: ₹$finalTotal%0AName: $nameInput%0APhone: $phoneInput%0AAddress: $addressInput"
                                            val uri = Uri.parse("https://wa.me/916388944545?text=$msg")
                                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                        }

                                        if (!isPlacingOrder) {
                                            isPlacingOrder = true
                                            viewModel.placeOrder(
                                                customerName = nameInput,
                                                phone = phoneInput,
                                                address = addressInput,
                                                paymentMethod = selectedPaymentMethod,
                                                utrRef = utrRefInput
                                            ) { orderId ->
                                                isPlacingOrder = false
                                                confirmedOrderId = orderId
                                                currentStep = 4
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = !isPlacingOrder,
                            colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = when (currentStep) {
                                    1 -> "Proceed to Checkout →"
                                    2 -> "Continue to Payment →"
                                    3 -> if (isPlacingOrder) "Processing..." else "Confirm & Place Order"
                                    else -> "Done"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StepBadge(stepNumber: Int, title: String, isActive: Boolean, isDone: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (isDone || isActive) SleekNavy else SleekBorderLight),
            contentAlignment = Alignment.Center
        ) {
            if (isDone) {
                Icon(Icons.Default.Check, contentDescription = null, tint = SleekGold, modifier = Modifier.size(14.dp))
            } else {
                Text(
                    stepNumber.toString(),
                    color = if (isActive) SleekGold else SleekTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            color = if (isActive) SleekNavy else SleekTextMuted
        )
    }
}

@Composable
fun CartItemCard(
    item: CartItem,
    onQtyChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SleekBorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SleekBg),
                contentAlignment = Alignment.Center
            ) {
                ZsProductImage(
                    imageUrl = item.img,
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize().padding(2.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, color = SleekTextDark, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("₹${item.price.toInt()} each", color = SleekTextMuted, fontSize = 10.sp)
                Text("Total: ₹${(item.price * item.qty).toInt()}", color = SleekNavy, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = { onQtyChange(-1) },
                    modifier = Modifier
                        .size(28.dp)
                        .background(SleekBg, RoundedCornerShape(6.dp))
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = SleekTextDark, modifier = Modifier.size(14.dp))
                }
                Text(item.qty.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                IconButton(
                    onClick = { onQtyChange(1) },
                    modifier = Modifier
                        .size(28.dp)
                        .background(SleekBg, RoundedCornerShape(6.dp))
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase", tint = SleekTextDark, modifier = Modifier.size(14.dp))
                }
                IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Rose600, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun PaymentOptionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) SleekNavy.copy(alpha = 0.05f) else Color.White),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) SleekNavy else SleekBorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 2.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) SleekNavy else Slate100),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) SleekGold else SleekNavy,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                Text(subtitle, fontSize = 10.sp, color = SleekTextMuted, lineHeight = 13.sp)
            }

            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = SleekNavy)
            )
        }
    }
}
