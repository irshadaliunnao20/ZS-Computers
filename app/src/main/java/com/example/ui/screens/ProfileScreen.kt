package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.ZsUiState
import com.example.ui.viewmodel.ZsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: ZsUiState,
    viewModel: ZsViewModel,
    onNavigateToTrackOrder: (String) -> Unit,
    onNavigateToStaffLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customer = uiState.currentCustomer

    var isLoginMode by remember { mutableStateOf(true) }
    var phoneInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var passInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var isOtpRequested by remember { mutableStateOf(false) }

    var chatMessageInput by remember { mutableStateOf("") }
    var isChatOpen by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        if (customer == null) {
            // CUSTOMER LOGIN / SIGNUP CARD
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SleekBorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isLoginMode) "Customer Login" else "Create Customer Account",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = SleekTextDark
                            )
                            TextButton(onClick = {
                                isLoginMode = !isLoginMode
                                isOtpRequested = false
                            }) {
                                Text(if (isLoginMode) "Sign Up →" else "Login →", color = SleekNavy, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (!isLoginMode) {
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                label = { Text("Your Full Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SleekNavy,
                                    unfocusedBorderColor = SleekBorderLight,
                                    focusedLabelColor = SleekNavy
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { if (it.length <= 10) phoneInput = it },
                            label = { Text("Mobile Number (10 digits)") },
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
                            value = passInput,
                            onValueChange = { passInput = it },
                            label = { Text("Password / PIN") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SleekNavy,
                                unfocusedBorderColor = SleekBorderLight,
                                focusedLabelColor = SleekNavy
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (!isLoginMode) {
                            if (!isOtpRequested) {
                                Button(
                                    onClick = {
                                        if (phoneInput.length == 10) {
                                            viewModel.requestOtp(phoneInput)
                                            isOtpRequested = true
                                        } else {
                                            viewModel.showToast("Please enter 10-digit mobile number")
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Send Verification OTP", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = { otpInput = it },
                                    label = { Text("Enter OTP (Check popup)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SleekNavy,
                                        unfocusedBorderColor = SleekBorderLight,
                                        focusedLabelColor = SleekNavy
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        viewModel.customerSignup(nameInput, phoneInput, passInput, otpInput)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Verify & Create Account", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (phoneInput.isNotBlank() && passInput.isNotBlank()) {
                                        viewModel.customerLogin(phoneInput, passInput)
                                    } else {
                                        viewModel.showToast("Please enter phone and password")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Login to Account", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            // LOGGED IN CUSTOMER PROFILE
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SleekBorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(SleekNavy),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = customer.name.firstOrNull()?.toString() ?: "U",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = SleekGold
                                )
                            }
                            Column {
                                Text(customer.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                                Text("+91 ${customer.phone}", fontSize = 12.sp, color = SleekTextMuted)
                                if (customer.address.isNotBlank()) {
                                    Text(customer.address, fontSize = 11.sp, color = SleekTextMuted, maxLines = 1)
                                }
                            }
                        }

                        IconButton(
                            onClick = { viewModel.customerLogout() },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Rose600.copy(alpha = 0.1f))
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Rose600, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // PAST ORDERS
            val myOrders = uiState.orders.filter { it.customer.phone == customer.phone }
            if (myOrders.isNotEmpty()) {
                item {
                    Text("My Orders (${myOrders.size})", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                }

                items(myOrders) { o ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SleekBorderLight),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToTrackOrder(o.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Order #${o.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SleekTextDark)
                                Text("${o.items.size} items • ₹${o.total.toInt()} • ${o.date}", fontSize = 11.sp, color = SleekTextMuted)
                            }
                            StatusBadge(status = o.status)
                        }
                    }
                }
            }
        }

        // LIVE IN-APP CHAT & SUPPORT
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SleekBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SleekNavy.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.SupportAgent, contentDescription = null, tint = SleekNavy, modifier = Modifier.size(20.dp))
                            }
                            Text("Customer Support & Live Chat", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                        }
                        TextButton(onClick = { isChatOpen = !isChatOpen }) {
                            Text(if (isChatOpen) "Hide" else "Open Chat", color = SleekNavy, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (isChatOpen) {
                        val custKey = "Customer_" + (uiState.currentCustomer?.name?.replace(" ", "_") ?: "Guest")
                        val msgs = uiState.chats[custKey] ?: emptyList()

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SleekBg)
                                .padding(10.dp)
                        ) {
                            if (msgs.isEmpty()) {
                                Text("Start a conversation with ZS Staff...", color = SleekTextMuted, fontSize = 11.sp, modifier = Modifier.align(Alignment.Center))
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(msgs) { m ->
                                        val isMe = m.sender == "customer"
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (isMe) SleekNavy else Color.White)
                                                    .border(BorderStroke(1.dp, if (isMe) Color.Transparent else SleekBorderLight), RoundedCornerShape(12.dp))
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = "${m.name}: ${m.text}",
                                                    color = if (isMe) Color.White else SleekTextDark,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = chatMessageInput,
                                onValueChange = { chatMessageInput = it },
                                placeholder = { Text("Type message...", fontSize = 11.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SleekNavy,
                                    unfocusedBorderColor = SleekBorderLight
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            )
                            Button(
                                onClick = {
                                    if (chatMessageInput.isNotBlank()) {
                                        viewModel.sendCustomerMessage(chatMessageInput)
                                        chatMessageInput = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Send", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // QUICK HELPLINE & STAFF PORTAL LINK
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SleekNavy),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Z.S COMPUTERS & MART HELPLINE", color = SleekGold, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text("Location: Prasad Kheda, Unnao, Uttar Pradesh\nPhone / WhatsApp: +91 63889 44545\nWorking Hours: 08:00 AM - 09:00 PM (Daily)", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, lineHeight = 16.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:6388944545"))
                                context.startActivity(dialIntent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SleekGold, contentColor = SleekNavy),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call Support", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        FilledTonalButton(
                            onClick = onNavigateToStaffLogin,
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color.White.copy(alpha = 0.15f), contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = SleekGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Staff Portal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
