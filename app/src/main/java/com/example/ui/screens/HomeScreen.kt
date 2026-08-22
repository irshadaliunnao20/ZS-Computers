package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.FlashSaleItem
import com.example.data.model.Product
import com.example.ui.components.StatusBadge
import com.example.ui.components.ZsProductImage
import com.example.ui.theme.*
import com.example.ui.viewmodel.ZsUiState

@Composable
fun HomeScreen(
    uiState: ZsUiState,
    onNavigateToShop: () -> Unit,
    onNavigateToFlashSale: () -> Unit,
    onNavigateToToken: () -> Unit,
    onNavigateToRateCard: () -> Unit,
    onNavigateToTravels: () -> Unit,
    onAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBg),
        contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. SLEEK FLASH SALE HERO BANNER ---
        item {
            val topDeal = uiState.flashSaleItems.firstOrNull()
            val discountPercent = if (topDeal != null && topDeal.mrp > 0) {
                (((topDeal.mrp - topDeal.salePrice) / topDeal.mrp) * 100).toInt()
            } else 40

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SleekGold),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToFlashSale() }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        // Background Watermark Icon
                        Icon(
                            imageVector = Icons.Default.LaptopMac,
                            contentDescription = null,
                            tint = SleekNavy.copy(alpha = 0.08f),
                            modifier = Modifier
                                .size(130.dp)
                                .align(Alignment.BottomEnd)
                                .offset(x = 16.dp, y = 16.dp)
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Pill Badge
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(SleekNavy)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "FLASH SALE LIVE",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }

                            Text(
                                text = "UP TO $discountPercent% OFF\nON LAPTOPS & PHONES",
                                color = SleekNavy,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 26.sp
                            )

                            if (topDeal != null) {
                                Text(
                                    text = "Featured: ${topDeal.name} at ₹${topDeal.salePrice.toInt()}",
                                    color = SleekNavy.copy(alpha = 0.85f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Button(
                                onClick = onNavigateToFlashSale,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SleekNavy,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Shop Now",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 2. DIGITAL SERVICES QUICK TILES GRID ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DIGITAL SERVICES",
                        color = SleekTextDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        text = "View All",
                        color = SleekNavy,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigateToToken() }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Tile 1: Aadhaar
                    QuickServiceTile(
                        emoji = "🆔",
                        label = "Aadhaar",
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToToken
                    )

                    // Tile 2: PAN Card
                    QuickServiceTile(
                        emoji = "💳",
                        label = "PAN Card",
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToToken
                    )

                    // Tile 3: Tokens
                    QuickServiceTile(
                        emoji = "🎟️",
                        label = "Tokens",
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToToken
                    )

                    // Tile 4: Travels
                    QuickServiceTile(
                        emoji = "🚗",
                        label = "Travels",
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToTravels
                    )
                }
            }
        }

        // --- 3. DAILY ESSENTIALS & FEATURED PRODUCTS ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DAILY ESSENTIALS",
                        color = SleekTextDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(SleekWhatsApp)
                        )
                        Text(
                            text = "IN STOCK",
                            color = SleekNavy,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(uiState.products) { prod ->
                        SleekProductCard(
                            product = prod,
                            onAddToCart = { onAddToCart(prod) }
                        )
                    }
                }
            }
        }

        // --- 4. CSC CENTRE IDENTITY & SERVICES OVERVIEW ---
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SleekNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SleekGold)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "AUTHORIZED CSC CENTER • PRASAD KHEDA",
                            color = SleekNavyDark,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Text(
                        text = "Z.S COMPUTERS &\nZS MART",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 24.sp
                    )

                    Text(
                        text = "Aadhaar Services, PAN Card, Income/Caste Certificates, IRCTC Train Booking, Online Queue Tokens, ZS Travels & Premium Electronics under one roof!",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onNavigateToToken,
                            colors = ButtonDefaults.buttonColors(containerColor = SleekGold, contentColor = SleekNavyDark),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Get Token", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onNavigateToRateCard,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PriceCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Rate Card", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- 5. DIRECT DIGITAL SERVICES ACCESS CATEGORIES ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ALL DIGITAL SERVICES (DIRECT ACCESS)",
                    color = SleekTextDark,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )

                // Category 1: Identity & Tracking
                DigitalCategoryCard(
                    title = "Identity & Tracking Services",
                    badge = "Identity",
                    badgeColor = SleekNavy,
                    borderColor = SleekNavy,
                    items = listOf(
                        "Online Token Generation & Tracking",
                        "New PAN Card Application & Correction",
                        "Ration Card New / Correction",
                        "Voter ID Registration"
                    ),
                    actionText = "Generate Token / Apply",
                    onAction = onNavigateToToken
                )

                // Category 2: Travel & Transport
                DigitalCategoryCard(
                    title = "Travel & Transport Bookings",
                    badge = "Travel",
                    badgeColor = SleekWhatsApp,
                    borderColor = SleekWhatsApp,
                    items = listOf(
                        "ZS Travels | Cab & Auto Booking",
                        "Train Ticket Booking (IRCTC)",
                        "Flight Ticket Bookings",
                        "Driving License Application"
                    ),
                    actionText = "Book Ride / Ticket",
                    onAction = onNavigateToTravels
                )

                // Category 3: Welfare & Pension
                DigitalCategoryCard(
                    title = "Welfare & Pension Forms",
                    badge = "Welfare",
                    badgeColor = Rose600,
                    borderColor = Rose600,
                    items = listOf(
                        "UP Scholarship Online Form",
                        "Old Age Pension Scheme",
                        "Caste / Income / Domicile Certificate",
                        "Electricity & Utility Bill Payment"
                    ),
                    actionText = "Inquire on WhatsApp",
                    onAction = {
                        val uri = Uri.parse("https://wa.me/916388944545?text=Hello%20ZS%20Computers,%20I%20want%20to%20apply%20for%20Welfare%20Services")
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    }
                )
            }
        }
    }
}

@Composable
fun QuickServiceTile(
    emoji: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = BorderStroke(1.dp, SleekBorderLight),
            shadowElevation = 2.dp,
            modifier = Modifier.size(60.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emoji,
                    fontSize = 24.sp
                )
            }
        }
        Text(
            text = label,
            color = SleekTextDark,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun SleekProductCard(
    product: Product,
    onAddToCart: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SleekBorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .width(160.dp)
            .height(230.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Image container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(95.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Slate100),
                contentAlignment = Alignment.Center
            ) {
                ZsProductImage(
                    imageUrl = product.img,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = product.name,
                    color = SleekTextDark,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = product.category,
                    color = SleekTextMuted,
                    fontSize = 10.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "₹${product.price.toInt()}",
                            color = SleekNavy,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                        if (product.mrp > product.price) {
                            Text(
                                text = "₹${product.mrp.toInt()}",
                                color = SleekTextMuted,
                                fontSize = 10.sp,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onAddToCart,
                enabled = product.stock > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Slate100,
                    contentColor = SleekNavy,
                    disabledContainerColor = Slate100.copy(alpha = 0.5f),
                    disabledContentColor = SleekTextMuted
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (product.stock > 0) "ADD TO CART" else "OUT OF STOCK",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DigitalCategoryCard(
    title: String,
    badge: String,
    badgeColor: Color,
    borderColor: Color,
    items: List<String>,
    actionText: String,
    onAction: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SleekBorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    color = SleekTextDark,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeColor.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge.uppercase(),
                        color = badgeColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items.forEach { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(borderColor)
                        )
                        Text(
                            text = item,
                            color = SleekTextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = SleekNavy, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = actionText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

