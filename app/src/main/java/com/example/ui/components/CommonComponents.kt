package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.model.Order
import com.example.ui.theme.*

@Composable
fun ZsBrandHeader(
    cartCount: Int,
    isOnline: Boolean,
    onCartClick: () -> Unit,
    onAdminClick: () -> Unit,
    onChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Surface(
        color = SleekNavy,
        modifier = modifier.fillMaxWidth(),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Brand Monogram & Titles (Weighted so it never squeezes the action buttons)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Sleek Brand Square
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(SleekGold, SleekGoldDark)
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ZS",
                            color = SleekNavy,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Column(modifier = Modifier.padding(end = 4.dp)) {
                        Text(
                            text = "ZS COMPUTERS",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            letterSpacing = 0.2.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Mart & CSC • Unnao",
                            color = SleekGold,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Right Action Buttons (Staff & Prominent Cart Button)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Staff / Admin Portal Quick Access
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                        modifier = Modifier
                            .height(44.dp)
                            .clickable { onAdminClick() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Staff Portal",
                                tint = SleekGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Staff",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // PROMINENT TOP-RIGHT CART BUTTON (>= 48x48dp clickable, high-contrast, live badge)
                    val cartScale by animateFloatAsState(
                        targetValue = if (cartCount > 0) 1.04f else 1.0f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "cartScale"
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SleekGold,
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .size(48.dp)
                            .scale(cartScale)
                            .clickable { onCartClick() }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = if (cartCount > 0) Rose600 else SleekNavy.copy(alpha = 0.85f),
                                        contentColor = Color.White,
                                        modifier = Modifier.offset(x = 6.dp, y = (-6).dp)
                                    ) {
                                        Text(
                                            text = cartCount.toString(),
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Shopping Cart with $cartCount items",
                                    tint = SleekNavy,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Connectivity Ribbon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isOnline) SleekWhatsApp else SleekGold)
                    )
                    Text(
                        text = if (isOnline) "Live Connected • Website Synced" else "Offline Cache Mode",
                        color = if (isOnline) Color(0xFF86EFAC) else SleekGold,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = "Helpline: 6388944545",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ZsProductImage(
    imageUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    placeholderIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Default.Devices
) {
    if (imageUrl.isNotBlank()) {
        SubcomposeAsyncImage(
            model = imageUrl,
            contentDescription = contentDescription,
            loading = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = SleekNavy,
                        strokeWidth = 2.dp
                    )
                }
            },
            error = {
                Box(
                    modifier = Modifier.fillMaxSize().background(SleekBg),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = placeholderIcon,
                            contentDescription = null,
                            tint = SleekNavy.copy(alpha = 0.6f),
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "ZS MART",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekTextMuted
                        )
                    }
                }
            },
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(SleekBg),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = placeholderIcon,
                    contentDescription = null,
                    tint = SleekNavy,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "ZS MART",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekTextMuted
                )
            }
        }
    }
}

@Composable
fun FloatingCartBar(
    itemCount: Int,
    totalAmount: Double,
    onViewCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = itemCount > 0,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = SleekNavy,
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, SleekGold.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clickable { onViewCart() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SleekGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = itemCount.toString(),
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = SleekNavy
                        )
                    }
                    Column {
                        Text(
                            text = "$itemCount Items in Cart",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Total: ₹${totalAmount.toInt()}",
                            color = SleekGoldLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "View Cart",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = SleekGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bgColor, textColor) = when (status) {
        "Delivered" -> Pair(Color(0xFFDCFCE7), Color(0xFF15803D))
        "Shipped" -> Pair(Color(0xFFE0E7FF), Color(0xFF4338CA))
        "Packed" -> Pair(Color(0xFFFEF3C7), Color(0xFFB45309))
        "Pending" -> Pair(Color(0xFFFEF9C3), Color(0xFF854D0E))
        "Cancelled" -> Pair(Color(0xFFFFE4E6), Color(0xFFBE123C))
        "Serving" -> Pair(Color(0xFFE0E7FF), Color(0xFF4338CA))
        "Waiting" -> Pair(Color(0xFFFEF3C7), Color(0xFFB45309))
        "Completed" -> Pair(Color(0xFFDCFCE7), Color(0xFF15803D))
        else -> Pair(SleekBg, SleekTextMuted)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = status,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp
        )
    }
}

@Composable
fun PaymentStatusBadge(status: String) {
    val (bgColor, textColor) = when (status) {
        "Paid" -> Pair(Color(0xFFDCFCE7), Color(0xFF15803D))
        "Verification Pending", "Payment Submitted", "Payment Initiated" -> Pair(Color(0xFFFEF3C7), Color(0xFFB45309))
        "Payment Rejected", "Payment Failed" -> Pair(Color(0xFFFFE4E6), Color(0xFFBE123C))
        else -> Pair(SleekBg, SleekTextMuted)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = status,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun UpiQrCanvas(
    upiId: String = "6388944545-3@axl",
    amount: Double,
    orderId: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(2.dp, SleekNavy),
        modifier = modifier.size(200.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cellSize = size.width / 15f
                val darkColor = Color(0xFF0D1B2A)
                val primaryColor = Color(0xFF1B263B)

                // Top-Left Corner Box
                drawRect(primaryColor, Offset(0f, 0f), Size(cellSize * 4, cellSize * 4))
                drawRect(Color.White, Offset(cellSize, cellSize), Size(cellSize * 2, cellSize * 2))
                drawRect(darkColor, Offset(cellSize * 1.5f, cellSize * 1.5f), Size(cellSize, cellSize))

                // Top-Right Corner Box
                drawRect(primaryColor, Offset(size.width - cellSize * 4, 0f), Size(cellSize * 4, cellSize * 4))
                drawRect(Color.White, Offset(size.width - cellSize * 3, cellSize), Size(cellSize * 2, cellSize * 2))
                drawRect(darkColor, Offset(size.width - cellSize * 2.5f, cellSize * 1.5f), Size(cellSize, cellSize))

                // Bottom-Left Corner Box
                drawRect(primaryColor, Offset(0f, size.height - cellSize * 4), Size(cellSize * 4, cellSize * 4))
                drawRect(Color.White, Offset(cellSize, size.height - cellSize * 3), Size(cellSize * 2, cellSize * 2))
                drawRect(darkColor, Offset(cellSize * 1.5f, size.height - cellSize * 2.5f), Size(cellSize, cellSize))

                // Deterministic Matrix Data based on orderId hash
                val hash = (orderId + upiId + amount.toInt()).hashCode()
                for (r in 0..14) {
                    for (c in 0..14) {
                        if ((r < 4 && c < 4) || (r < 4 && c > 10) || (r > 10 && c < 4)) continue
                        val bit = ((hash xor (r * 31 + c * 17)) and 1) == 1
                        if (bit) {
                            drawRect(
                                color = if ((r + c) % 3 == 0) Color(0xFFC59B27) else darkColor,
                                topLeft = Offset(c * cellSize, r * cellSize),
                                size = Size(cellSize * 0.9f, cellSize * 0.9f)
                            )
                        }
                    }
                }
            }

            // Center UPI Badge
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.5.dp, SleekGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "UPI",
                    color = SleekNavy,
                    fontWeight = FontWeight.Black,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
fun OrderTimelineView(currentStatus: String, modifier: Modifier = Modifier) {
    val steps = listOf("Order Placed", "Packed", "Shipped", "Delivered")
    val currentIndex = when (currentStatus) {
        "Pending" -> 0
        "Packed" -> 1
        "Shipped" -> 2
        "Delivered" -> 3
        else -> 0
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Live Order Progress Timeline",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = SleekTextDark,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { index, title ->
                val isCompleted = index <= currentIndex
                val isCurrent = index == currentIndex

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCompleted) SleekNavy else SleekBg
                            )
                            .border(
                                width = if (isCurrent) 2.dp else 1.dp,
                                color = if (isCurrent) SleekGold else if (isCompleted) SleekNavy else SleekBorderLight,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = if (isCurrent) SleekGold else Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Text(
                                text = "${index + 1}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SleekTextMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = title,
                        fontSize = 9.sp,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                        color = if (isCurrent) SleekNavy else SleekTextMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
