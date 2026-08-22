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
import com.example.data.model.ServiceToken
import com.example.data.model.TravelBooking
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.ZsUiState
import com.example.ui.viewmodel.ZsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalServicesScreen(
    uiState: ZsUiState,
    viewModel: ZsViewModel,
    initialTab: Int = 0, // 0: Tokens, 1: Rate Card, 2: ZS Travels
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(initialTab) }

    // Token Form State
    var tokenName by remember { mutableStateOf(uiState.currentCustomer?.name ?: "") }
    var tokenPhone by remember { mutableStateOf(uiState.currentCustomer?.phone ?: "") }
    var tokenReason by remember { mutableStateOf("Aadhaar PVC / Correction") }
    var generatedTokenResult by remember { mutableStateOf<ServiceToken?>(null) }
    var trackTokenQuery by remember { mutableStateOf("") }

    // Travels Form State
    var travelName by remember { mutableStateOf(uiState.currentCustomer?.name ?: "") }
    var travelPhone by remember { mutableStateOf(uiState.currentCustomer?.phone ?: "") }
    var travelRoute by remember { mutableStateOf("") }
    var generatedTravelResult by remember { mutableStateOf<TravelBooking?>(null) }

    val serviceReasons = listOf(
        "Aadhaar PVC / Correction",
        "PAN Card Application",
        "Caste / Income / Domicile Certificate",
        "UP Scholarship Form",
        "IRCTC Train Ticket Booking",
        "ZS Mart Shopping / Accessory",
        "Other Inquiry"
    )

    val matchedToken = remember(trackTokenQuery, uiState.tokens) {
        if (trackTokenQuery.isBlank()) null
        else uiState.tokens.find {
            it.tokenNo.equals(trackTokenQuery.trim(), ignoreCase = true) ||
                    it.phone.trim() == trackTokenQuery.trim()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Slate50)
    ) {
        // Module Sub-Tab Bar
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = SleekNavy,
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(1.dp, SleekBorderLight))
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Text(
                        "Queue Token",
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp,
                        color = if (selectedTab == 0) SleekNavy else SleekTextMuted
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        "Rate Card",
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp,
                        color = if (selectedTab == 1) SleekNavy else SleekTextMuted
                    )
                }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = {
                    Text(
                        "ZS Travels",
                        fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp,
                        color = if (selectedTab == 2) SleekNavy else SleekTextMuted
                    )
                }
            )
        }

        when (selectedTab) {
            0 -> {
                // TOKEN QUEUE SYSTEM
                LazyColumn(
                    modifier = Modifier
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
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SleekGold.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("CSC PRASAD KHEDA QUEUE SYSTEM", color = SleekNavyDark, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("Generate Service Token", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                                Text("Fill your details to get your digital queue token number.", fontSize = 11.sp, color = SleekTextMuted)

                                OutlinedTextField(
                                    value = tokenName,
                                    onValueChange = { tokenName = it },
                                    label = { Text("Customer Full Name") },
                                    placeholder = { Text("Enter name") },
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
                                    value = tokenPhone,
                                    onValueChange = { if (it.length <= 10) tokenPhone = it },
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

                                var reasonExpanded by remember { mutableStateOf(false) }
                                ExposedDropdownMenuBox(
                                    expanded = reasonExpanded,
                                    onExpandedChange = { reasonExpanded = it }
                                ) {
                                    OutlinedTextField(
                                        value = tokenReason,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Service / Reason Required") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = reasonExpanded) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SleekNavy,
                                            unfocusedBorderColor = SleekBorderLight,
                                            focusedLabelColor = SleekNavy
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor()
                                    )
                                    ExposedDropdownMenu(
                                        expanded = reasonExpanded,
                                        onDismissRequest = { reasonExpanded = false }
                                    ) {
                                        serviceReasons.forEach { reason ->
                                            DropdownMenuItem(
                                                text = { Text(reason, fontSize = 12.sp) },
                                                onClick = {
                                                    tokenReason = reason
                                                    reasonExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        if (tokenName.isBlank() || tokenPhone.length < 10) {
                                            viewModel.showToast("Please enter complete name & 10-digit phone")
                                        } else {
                                            viewModel.generateToken(tokenName, tokenPhone, tokenReason) { token ->
                                                generatedTokenResult = token
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Generate Token Now", fontWeight = FontWeight.Bold)
                                }

                                if (generatedTokenResult != null) {
                                    val t = generatedTokenResult!!
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = SleekGold.copy(alpha = 0.12f)),
                                        border = BorderStroke(1.5.dp, SleekGold),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text("TOKEN GENERATED SUCCESSFULLY", color = SleekNavyDark, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text("#${t.tokenNo}", fontSize = 32.sp, fontWeight = FontWeight.Black, color = SleekNavy)
                                            Text("Name: ${t.name}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                                            Text("Service: ${t.reason}", fontSize = 11.sp, color = SleekTextMuted)
                                            StatusBadge(status = t.status)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // TRACK TOKEN STATUS
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, SleekBorderLight),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Track Token Status", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = trackTokenQuery,
                                        onValueChange = { trackTokenQuery = it },
                                        placeholder = { Text("Token # or Phone", fontSize = 11.sp) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SleekNavy,
                                            unfocusedBorderColor = SleekBorderLight
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                    )
                                    Button(
                                        onClick = {
                                            if (matchedToken == null) viewModel.showToast("Token not found")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(50.dp)
                                    ) {
                                        Text("Check", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (matchedToken != null) {
                                    val t = matchedToken
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Slate100)
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Token #${t.tokenNo}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = SleekTextDark)
                                            Text("${t.name} • ${t.reason}", fontSize = 10.sp, color = SleekTextMuted)
                                        }
                                        StatusBadge(status = t.status)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // CSC SERVICE RATE CARD
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SleekBg)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    item {
                        Column {
                            Text("Official CSC Rate Card", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                            Text("Transparent official fee schedule for all CSC Prasad Kheda services", fontSize = 11.sp, color = SleekTextMuted)
                        }
                    }

                    items(uiState.rateCard) { item ->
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
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SleekTextDark)
                                    Text("Category: ${item.category}", fontSize = 10.sp, color = SleekTextMuted)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SleekNavy.copy(alpha = 0.08f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(item.fee, color = SleekNavy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // ZS TRAVELS
                LazyColumn(
                    modifier = Modifier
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
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SleekGold.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("ZS TRAVELS • CAB & AUTO SERVICE", color = SleekNavyDark, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("Book Your Ride Instantly", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SleekTextDark)
                                Text("Local rides from Prasad Kheda to Unnao, Kanpur, Lucknow & nearby routes.", fontSize = 11.sp, color = SleekTextMuted)

                                OutlinedTextField(
                                    value = travelName,
                                    onValueChange = { travelName = it },
                                    label = { Text("Passenger Name") },
                                    placeholder = { Text("Enter your name") },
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
                                    value = travelPhone,
                                    onValueChange = { if (it.length <= 10) travelPhone = it },
                                    label = { Text("Contact Phone") },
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
                                    value = travelRoute,
                                    onValueChange = { travelRoute = it },
                                    label = { Text("Pickup & Drop Route") },
                                    placeholder = { Text("e.g. Prasad Kheda to Unnao Railway Station") },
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
                                        if (travelName.isBlank() || travelPhone.length < 10 || travelRoute.isBlank()) {
                                            viewModel.showToast("Please enter complete passenger name, phone, and route")
                                        } else {
                                            viewModel.bookRide(travelName, travelPhone, travelRoute) { booking ->
                                                generatedTravelResult = booking
                                                val uri = Uri.parse("https://wa.me/916388944545?text=Hello%20ZS%20Travels!%20Booking%20ID:%20${booking.id},%20Name:%20${Uri.encode(travelName)},%20Route:%20${Uri.encode(travelRoute)}")
                                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Confirm Booking Request 🚘", fontWeight = FontWeight.Bold)
                                }

                                if (generatedTravelResult != null) {
                                    val b = generatedTravelResult!!
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Slate100),
                                        border = BorderStroke(1.dp, SleekBorderLight),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("BOOKING ID: #${b.id}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = SleekNavy)
                                            Text("Route: ${b.route}", fontSize = 11.sp, color = SleekTextDark)
                                            Text("Driver / Vehicle: ${b.driver} (${b.vehicle})", fontSize = 10.sp, color = SleekTextMuted)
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
}
