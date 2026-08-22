package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.ZsProductImage
import com.example.ui.theme.*
import com.example.ui.viewmodel.ZsUiState
import com.example.ui.viewmodel.ZsViewModel
import com.example.util.InvoicePdfHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPortalScreen(
    uiState: ZsUiState,
    viewModel: ZsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    if (!uiState.isAdminLoggedIn) {
        // LOGIN SCREEN
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(SleekNavy)
                .statusBarsPadding()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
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
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = "Staff Portal Icon", tint = SleekGold, modifier = Modifier.size(34.dp))
                    }

                    Text("ZS Staff & Admin Portal", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                    Text("Secure live authentication for Admin, Staff & Rider roles synchronized with Firebase Realtime Database", fontSize = 11.sp, color = SleekTextMuted, textAlign = TextAlign.Center)

                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { usernameInput = it },
                        label = { Text("Username") },
                        placeholder = { Text("Enter staff/admin username") },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = SleekNavy)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SleekNavy,
                            unfocusedBorderColor = SleekBorderLight,
                            focusedLabelColor = SleekNavy
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("staff_username_input")
                    )

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Password") },
                        placeholder = { Text("Enter password") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = SleekNavy)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                    tint = SleekTextMuted
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SleekNavy,
                            unfocusedBorderColor = SleekBorderLight,
                            focusedLabelColor = SleekNavy
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("staff_password_input")
                    )

                    Button(
                        onClick = {
                            viewModel.staffAdminLogin(usernameInput, passwordInput)
                        },
                        enabled = !uiState.isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("staff_login_button")
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(color = SleekGold, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Verifying Credentials...", fontWeight = FontWeight.Bold)
                        } else {
                            Text("Sign In to Portal", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }

                    // Helpful info card for staff and admin
                    Surface(
                        color = SleekGoldLight.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = SleekGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Live credentials from /staff database. Only Active accounts with staff/rider role can access.",
                                fontSize = 10.sp,
                                color = SleekTextDark,
                                lineHeight = 14.sp
                            )
                        }
                    }

                    TextButton(onClick = onNavigateBack) {
                        Text("← Back to Customer Store", color = SleekNavy, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    } else {
        // MANAGEMENT CONSOLE
        var selectedAdminTab by remember { mutableStateOf(0) }
        val role = uiState.loggedInRole

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(SleekBg)
        ) {
            // Header
            Surface(color = SleekNavy, shadowElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconButton(onClick = onNavigateBack, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("ZS PORTAL", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 1.sp)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SleekGold)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(role.uppercase(), color = SleekNavy, fontSize = 8.sp, fontWeight = FontWeight.Black)
                                }
                            }
                            Text(
                                text = "Logged in: ${uiState.loggedInStaffName.ifEmpty { "Administrator" }}",
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 10.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.staffAdminLogout() },
                        modifier = Modifier
                            .size(34.dp)
                            .background(Rose600.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Rose600, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Tab Bar
            val tabs = when (role) {
                "rider" -> listOf("🛵 My Deliveries", "💰 Cash Handover")
                "staff" -> listOf("📦 Orders", "🎫 Queue Tokens", "💬 Chat Support")
                else -> listOf("📦 Orders", "🏬 Products", "⚡ Flash Sale", "📊 Reports", "🎫 Tokens", "👥 Staff", "💬 Chat")
            }

            ScrollableTabRow(
                selectedTabIndex = selectedAdminTab,
                containerColor = SleekNavy,
                contentColor = SleekGold,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { index, tabTitle ->
                    Tab(
                        selected = selectedAdminTab == index,
                        onClick = { selectedAdminTab = index },
                        text = {
                            Text(
                                tabTitle,
                                fontWeight = if (selectedAdminTab == index) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                color = if (selectedAdminTab == index) SleekGold else Color.White.copy(alpha = 0.7f)
                            )
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                when (role) {
                    "rider" -> {
                        when (selectedAdminTab) {
                            0 -> RiderDeliveriesView(uiState = uiState, viewModel = viewModel)
                            1 -> RiderCashHandoverView(uiState = uiState, viewModel = viewModel)
                        }
                    }
                    "staff" -> {
                        when (selectedAdminTab) {
                            0 -> AdminOrdersHub(uiState = uiState, viewModel = viewModel)
                            1 -> AdminTokensHub(uiState = uiState, viewModel = viewModel)
                            2 -> AdminChatHub(uiState = uiState, viewModel = viewModel)
                        }
                    }
                    else -> {
                        when (selectedAdminTab) {
                            0 -> AdminOrdersHub(uiState = uiState, viewModel = viewModel)
                            1 -> AdminProductsHub(uiState = uiState, viewModel = viewModel)
                            2 -> AdminFlashSaleHub(uiState = uiState, viewModel = viewModel)
                            3 -> AdminReportsHub(uiState = uiState)
                            4 -> AdminTokensHub(uiState = uiState, viewModel = viewModel)
                            5 -> AdminStaffHub(uiState = uiState, viewModel = viewModel)
                            6 -> AdminChatHub(uiState = uiState, viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

// ---------------- SUB-VIEWS ---------------- //

@Composable
fun AdminOrdersHub(uiState: ZsUiState, viewModel: ZsViewModel) {
    val context = LocalContext.current
    var statusFilter by remember { mutableStateOf("All") }
    val riders = remember(uiState.staffList) {
        listOf("Unassigned") + uiState.staffList.filter { it.role == "rider" }.map { it.name }
    }

    val filteredOrders = remember(uiState.orders, statusFilter) {
        if (statusFilter == "All") uiState.orders
        else uiState.orders.filter { it.status == statusFilter }
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Pending", "Packed", "Shipped", "Delivered").forEach { st ->
                    FilterChip(
                        selected = statusFilter == st,
                        onClick = { statusFilter = st },
                        label = { Text(st, fontSize = 11.sp, fontWeight = if (statusFilter == st) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SleekNavy,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    Text("No orders matching '$statusFilter'", color = SleekTextMuted, fontSize = 13.sp)
                }
            }
        } else {
            items(filteredOrders) { o ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SleekBorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Order #${o.id}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SleekTextDark)
                            StatusBadge(status = o.status)
                        }

                        Text("Customer: ${o.customer.name} • ${o.customer.phone}", fontSize = 12.sp, color = SleekTextMuted)
                        Text("Address: ${o.customer.address}", fontSize = 11.sp, color = SleekTextMuted)
                        Text("Total: ₹${o.total.toInt()} (${o.paymentMethod})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SleekNavy)

                        if (o.utrRef.isNotBlank()) {
                            Text("UTR Ref: ${o.utrRef}", fontSize = 11.sp, color = Blue700, fontWeight = FontWeight.Bold)
                        }

                        Divider(color = SleekBorderLight)

                        // Rider Assignment Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Rider: ${o.rider}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SleekNavy)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                riders.forEach { r ->
                                    if (r != o.rider && r != "Unassigned") {
                                        FilledTonalButton(
                                            onClick = { viewModel.assignOrderRider(o.id, r) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            shape = RoundedCornerShape(6.dp),
                                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = SleekNavy.copy(alpha = 0.08f), contentColor = SleekNavy)
                                        ) {
                                            Text("Assign $r", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        // Order Status Advancement Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (o.status == "Pending") {
                                Button(
                                    onClick = { viewModel.updateOrderStatus(o.id, "Packed") },
                                    colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Mark Packed", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (o.status == "Packed") {
                                Button(
                                    onClick = { viewModel.updateOrderStatus(o.id, "Shipped") },
                                    colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Mark Shipped", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (o.status == "Shipped") {
                                Button(
                                    onClick = { viewModel.updateOrderStatus(o.id, "Delivered", o.total) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600, contentColor = Color.White),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Mark Delivered", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (o.paymentStatus != "Paid") {
                                OutlinedButton(
                                    onClick = { viewModel.verifyPaymentStatus(o.id, "Paid") },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, Emerald600)
                                ) {
                                    Text("Verify Paid", fontSize = 11.sp, color = Emerald600, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Invoice & Thermal Printing Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    InvoicePdfHelper.generateAndShareInvoicePdf(context, o)
                                },
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = SleekNavy.copy(alpha = 0.1f), contentColor = SleekNavy),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tax Invoice", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            FilledTonalButton(
                                onClick = {
                                    InvoicePdfHelper.printThermalReceipt(context, o)
                                },
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = SleekGold.copy(alpha = 0.25f), contentColor = SleekNavyDark),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Thermal Print", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Cash Handover approval (if rider submitted)
                        if (o.cashStatus == "Approval Pending") {
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = SleekGold.copy(alpha = 0.15f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Rider handed over ₹${o.collectedAmount.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SleekNavy)
                                    Button(
                                        onClick = { viewModel.staffApproveCashTakeover(o.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600, contentColor = Color.White),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text("Approve Takeover", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminProductsHub(uiState: ZsUiState, viewModel: ZsViewModel) {
    var showAddDialog by remember { mutableStateOf(false) }
    var prodName by remember { mutableStateOf("") }
    var prodCat by remember { mutableStateOf("Accessories") }
    var prodPrice by remember { mutableStateOf("") }
    var prodStock by remember { mutableStateOf("") }
    var prodDesc by remember { mutableStateOf("") }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add New Product to Catalog", fontWeight = FontWeight.Bold)
            }
        }

        items(uiState.products) { p ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SleekBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SleekTextDark)
                        Text("Category: ${p.category} | ₹${p.price.toInt()}", fontSize = 11.sp, color = SleekTextMuted)
                        Text("Stock Available: ${p.stock}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (p.stock < 3) Rose600 else Emerald600)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.updateProductStockAndPrice(p.id, (p.stock - 1).coerceAtLeast(0), p.price) },
                            modifier = Modifier.size(30.dp).background(SleekBg, RoundedCornerShape(6.dp))
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(14.dp))
                        }
                        Text(p.stock.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                        IconButton(
                            onClick = { viewModel.updateProductStockAndPrice(p.id, p.stock + 1, p.price) },
                            modifier = Modifier.size(30.dp).background(SleekBg, RoundedCornerShape(6.dp))
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(14.dp))
                        }
                        IconButton(onClick = { viewModel.deleteProduct(p.id) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Rose600, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Catalog Product", fontWeight = FontWeight.Bold, color = SleekTextDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = prodName,
                        onValueChange = { prodName = it },
                        label = { Text("Product Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = prodCat,
                        onValueChange = { prodCat = it },
                        label = { Text("Category") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = prodPrice,
                        onValueChange = { prodPrice = it },
                        label = { Text("Price (₹)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = prodStock,
                        onValueChange = { prodStock = it },
                        label = { Text("Initial Stock") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = prodDesc,
                        onValueChange = { prodDesc = it },
                        label = { Text("Description") },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = prodPrice.toDoubleOrNull() ?: 0.0
                        val stock = prodStock.toIntOrNull() ?: 0
                        if (prodName.isNotBlank() && price > 0) {
                            viewModel.addNewProduct(prodName, prodCat, price, stock, prodDesc, "")
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Save Product", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = SleekTextMuted) }
            }
        )
    }
}

@Composable
fun AdminFlashSaleHub(uiState: ZsUiState, viewModel: ZsViewModel) {
    var bannerTitle by remember { mutableStateOf(uiState.flashSaleConfig.title) }
    var bannerSubtitle by remember { mutableStateOf(uiState.flashSaleConfig.subtitle) }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SleekBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Flash Sale Banner Settings", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SleekTextDark)
                    OutlinedTextField(
                        value = bannerTitle,
                        onValueChange = { bannerTitle = it },
                        label = { Text("Banner Title") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bannerSubtitle,
                        onValueChange = { bannerSubtitle = it },
                        label = { Text("Banner Subtitle") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { viewModel.saveFlashSaleBannerSettings(bannerTitle, bannerSubtitle) },
                        colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Banner Settings", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Active Flash Sale Deals (${uiState.flashSaleItems.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SleekTextDark)
        }

        items(uiState.flashSaleItems) { item ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SleekBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SleekTextDark)
                        Text("MRP: ₹${item.mrp.toInt()} | Deal: ₹${item.salePrice.toInt()} | Deal Qty: ${item.qty}", fontSize = 11.sp, color = SleekTextMuted)
                    }
                    IconButton(onClick = { viewModel.deleteFlashSaleItem(item.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Rose600)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminReportsHub(uiState: ZsUiState) {
    val context = LocalContext.current
    val totalRevenue = remember(uiState.orders) { uiState.orders.filter { it.paymentStatus == "Paid" || it.status == "Delivered" }.sumOf { it.total } }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Text("Business Performance Analytics", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SleekTextDark)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SleekBorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.weight(1f).height(100.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Text("TOTAL REVENUE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SleekTextMuted, letterSpacing = 1.sp)
                        Text("₹${totalRevenue.toInt()}", fontSize = 22.sp, fontWeight = FontWeight.Black, color = SleekNavy)
                    }
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SleekBorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.weight(1f).height(100.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Text("TOTAL ORDERS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SleekTextMuted, letterSpacing = 1.sp)
                        Text("${uiState.orders.size}", fontSize = 22.sp, fontWeight = FontWeight.Black, color = SleekNavy)
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    var csv = "Order ID,Customer Name,Phone,Total,Payment Mode,Status,Date\n"
                    uiState.orders.forEach { o ->
                        csv += "${o.id},\"${o.customer.name}\",${o.customer.phone},${o.total},${o.paymentMethod},${o.status},${o.date}\n"
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, csv)
                    }
                    context.startActivity(Intent.createChooser(intent, "Export Orders CSV"))
                },
                colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.FileDownload, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export Business Orders (CSV)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AdminTokensHub(uiState: ZsUiState, viewModel: ZsViewModel) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Queue Tokens (${uiState.tokens.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SleekTextDark)
                TextButton(onClick = { viewModel.clearAllTokens() }) {
                    Text("Clear All", color = Rose600, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(uiState.tokens) { t ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SleekBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Token #${t.tokenNo}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SleekTextDark)
                        StatusBadge(status = t.status)
                    }
                    Text("${t.name} • ${t.phone}", fontSize = 12.sp, color = SleekTextMuted)
                    Text("Reason: ${t.reason}", fontSize = 11.sp, color = SleekTextMuted)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.updateTokenStatus(t.tokenNo, "Serving") },
                            colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Serving Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { viewModel.updateTokenStatus(t.tokenNo, "Completed") },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Complete", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminStaffHub(uiState: ZsUiState, viewModel: ZsViewModel) {
    var newStaffName by remember { mutableStateOf("") }
    var newStaffUser by remember { mutableStateOf("") }
    var newStaffPass by remember { mutableStateOf("") }
    var newStaffRole by remember { mutableStateOf("staff") }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SleekBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add Staff / Rider Account", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SleekTextDark)
                    OutlinedTextField(
                        value = newStaffName,
                        onValueChange = { newStaffName = it },
                        label = { Text("Full Name") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newStaffUser,
                        onValueChange = { newStaffUser = it },
                        label = { Text("Username") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newStaffPass,
                        onValueChange = { newStaffPass = it },
                        label = { Text("Password") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = newStaffRole == "staff",
                            onClick = { newStaffRole = "staff" },
                            label = { Text("Staff Role") },
                            shape = RoundedCornerShape(8.dp),
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SleekNavy, selectedLabelColor = Color.White)
                        )
                        FilterChip(
                            selected = newStaffRole == "rider",
                            onClick = { newStaffRole = "rider" },
                            label = { Text("Rider Role") },
                            shape = RoundedCornerShape(8.dp),
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SleekNavy, selectedLabelColor = Color.White)
                        )
                    }
                    Button(
                        onClick = {
                            if (newStaffName.isNotBlank() && newStaffUser.isNotBlank()) {
                                viewModel.addStaffMember(newStaffName, newStaffUser, newStaffPass, newStaffRole)
                                newStaffName = ""; newStaffUser = ""; newStaffPass = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Create Account", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(uiState.staffList) { s ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SleekBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(s.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SleekTextDark)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (s.role == "rider") SleekGold.copy(alpha = 0.2f) else SleekNavy.copy(alpha = 0.1f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    s.role.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (s.role == "rider") Amber500 else SleekNavy
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (s.status.equals("Active", ignoreCase = true)) Emerald600.copy(alpha = 0.1f) else Rose600.copy(alpha = 0.1f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    s.status,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (s.status.equals("Active", ignoreCase = true)) Emerald600 else Rose600
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text("Username: ${s.user} • Pass: ${s.pass}", fontSize = 11.sp, color = SleekTextMuted)
                    }
                    IconButton(onClick = { viewModel.deleteStaffMember(s.user) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Staff", tint = Rose600)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminChatHub(uiState: ZsUiState, viewModel: ZsViewModel) {
    var replyText by remember { mutableStateOf("") }
    val conversations = uiState.chats

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Customer Live Chats", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SleekTextDark)

        // Switch active conversation
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            conversations.keys.forEach { key ->
                val isSelected = uiState.activeChatKey == key
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setActiveChatCustomer(key) },
                    label = { Text(key.replace("Customer_", ""), fontSize = 11.sp) },
                    shape = RoundedCornerShape(8.dp),
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SleekNavy, selectedLabelColor = Color.White)
                )
            }
        }

        val activeMsgs = conversations[uiState.activeChatKey] ?: emptyList()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .border(BorderStroke(1.dp, SleekBorderLight), RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(activeMsgs) { m ->
                    val isStaff = m.sender == "staff"
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (isStaff) Arrangement.End else Arrangement.Start) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isStaff) SleekNavy else SleekBg)
                                .border(BorderStroke(1.dp, if (isStaff) Color.Transparent else SleekBorderLight), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("${m.name}: ${m.text}", color = if (isStaff) Color.White else SleekTextDark, fontSize = 11.sp, fontWeight = FontWeight.Medium)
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
                value = replyText,
                onValueChange = { replyText = it },
                placeholder = { Text("Staff reply...", fontSize = 12.sp) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SleekNavy,
                    unfocusedBorderColor = SleekBorderLight
                ),
                modifier = Modifier.weight(1f).height(48.dp)
            )
            Button(
                onClick = {
                    if (replyText.isNotBlank()) {
                        viewModel.sendStaffReplyMessage(replyText)
                        replyText = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Reply", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RiderDeliveriesView(uiState: ZsUiState, viewModel: ZsViewModel) {
    val myName = uiState.loggedInStaffName
    val myOrders = uiState.orders.filter { it.rider == myName || it.rider == "Unassigned" }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Text("Deliveries Assigned to $myName (${myOrders.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SleekTextDark)
        }

        items(myOrders) { o ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SleekBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Order #${o.id}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SleekTextDark)
                        StatusBadge(status = o.status)
                    }
                    Text("Customer: ${o.customer.name} (${o.customer.phone})", fontSize = 12.sp, color = SleekTextMuted)
                    Text("Address: ${o.customer.address}", fontSize = 11.sp, color = SleekTextMuted)
                    Text("Cash to Collect: ₹${o.total.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SleekNavy)

                    if (o.status != "Delivered") {
                        Button(
                            onClick = { viewModel.updateOrderStatus(o.id, "Delivered", o.total) },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Mark Delivered & Collect ₹${o.total.toInt()}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RiderCashHandoverView(uiState: ZsUiState, viewModel: ZsViewModel) {
    val myName = uiState.loggedInStaffName
    val deliveredCodOrders = uiState.orders.filter {
        it.rider == myName && it.status == "Delivered" && (it.cashStatus == "To Be Handover" || it.cashStatus == "Approval Pending" || it.cashStatus == "Pending")
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SleekBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cash Handover to Admin / Staff", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SleekTextDark)
                    Text("Enter exact collected cash from completed deliveries and submit for staff takeover verification.", fontSize = 11.sp, color = SleekTextMuted)
                }
            }
        }

        items(deliveredCodOrders) { o ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SleekBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Order #${o.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SleekTextDark)
                        Text("Cash: ₹${o.total.toInt()}", fontWeight = FontWeight.Bold, color = SleekNavy, fontSize = 13.sp)
                    }
                    Text("Status: ${o.cashStatus}", fontSize = 11.sp, color = SleekTextMuted)

                    if (o.cashStatus != "Approval Pending") {
                        Button(
                            onClick = { viewModel.riderSubmitCashHandover(o.id, o.total) },
                            colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Submit Handover (₹${o.total.toInt()})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SleekGold.copy(alpha = 0.15f))
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⏳ Waiting for Admin/Staff Approval", color = SleekNavy, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
