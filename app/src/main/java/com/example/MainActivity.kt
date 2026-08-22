package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ZsBrandHeader
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ZsViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: ZsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val uiState by viewModel.uiState.collectAsState()
                val context = LocalContext.current

                // Toast Handler
                LaunchedEffect(uiState.toastMessage) {
                    uiState.toastMessage?.let { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        viewModel.clearToast()
                    }
                }

                var currentTab by remember { mutableStateOf("home") } // "home", "shop", "services", "track", "cart", "profile", "admin"
                var trackInitialId by remember { mutableStateOf("") }
                var servicesInitialTab by remember { mutableStateOf(0) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        if (currentTab != "admin") {
                            ZsBrandHeader(
                                cartCount = uiState.cart.sumOf { it.qty },
                                isOnline = uiState.isOnline,
                                onCartClick = { currentTab = "cart" },
                                onAdminClick = { currentTab = "admin" },
                                onChatClick = { currentTab = "profile" }
                            )
                        }
                    },
                    bottomBar = {
                        if (currentTab != "admin") {
                            Surface(
                                color = Color.White,
                                shadowElevation = 12.dp,
                                border = BorderStroke(1.dp, Slate100),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                NavigationBar(
                                    containerColor = Color.White,
                                    contentColor = SleekNavy,
                                    tonalElevation = 0.dp
                                ) {
                                    NavigationBarItem(
                                        selected = currentTab == "home",
                                        onClick = { currentTab = "home" },
                                        icon = { Icon(if (currentTab == "home") Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Home") },
                                        label = { Text("HOME", fontSize = 9.sp, fontWeight = if (currentTab == "home") FontWeight.Black else FontWeight.Bold, letterSpacing = 0.5.sp) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = SleekNavy,
                                            selectedTextColor = SleekNavy,
                                            indicatorColor = SleekGold.copy(alpha = 0.35f),
                                            unselectedIconColor = Gray400,
                                            unselectedTextColor = Gray400
                                        )
                                    )

                                    NavigationBarItem(
                                        selected = currentTab == "shop",
                                        onClick = { currentTab = "shop" },
                                        icon = { Icon(if (currentTab == "shop") Icons.Filled.Storefront else Icons.Outlined.Storefront, contentDescription = "Shop") },
                                        label = { Text("SHOP", fontSize = 9.sp, fontWeight = if (currentTab == "shop") FontWeight.Black else FontWeight.Bold, letterSpacing = 0.5.sp) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = SleekNavy,
                                            selectedTextColor = SleekNavy,
                                            indicatorColor = SleekGold.copy(alpha = 0.35f),
                                            unselectedIconColor = Gray400,
                                            unselectedTextColor = Gray400
                                        )
                                    )

                                    NavigationBarItem(
                                        selected = currentTab == "services",
                                        onClick = { currentTab = "services" },
                                        icon = { Icon(if (currentTab == "services") Icons.Filled.MiscellaneousServices else Icons.Outlined.MiscellaneousServices, contentDescription = "Services") },
                                        label = { Text("SERVICES", fontSize = 9.sp, fontWeight = if (currentTab == "services") FontWeight.Black else FontWeight.Bold, letterSpacing = 0.5.sp) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = SleekNavy,
                                            selectedTextColor = SleekNavy,
                                            indicatorColor = SleekGold.copy(alpha = 0.35f),
                                            unselectedIconColor = Gray400,
                                            unselectedTextColor = Gray400
                                        )
                                    )

                                    NavigationBarItem(
                                        selected = currentTab == "track",
                                        onClick = { currentTab = "track" },
                                        icon = { Icon(if (currentTab == "track") Icons.Filled.LocalShipping else Icons.Outlined.LocalShipping, contentDescription = "Orders") },
                                        label = { Text("ORDERS", fontSize = 9.sp, fontWeight = if (currentTab == "track") FontWeight.Black else FontWeight.Bold, letterSpacing = 0.5.sp) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = SleekNavy,
                                            selectedTextColor = SleekNavy,
                                            indicatorColor = SleekGold.copy(alpha = 0.35f),
                                            unselectedIconColor = Gray400,
                                            unselectedTextColor = Gray400
                                        )
                                    )

                                    NavigationBarItem(
                                        selected = currentTab == "profile",
                                        onClick = { currentTab = "profile" },
                                        icon = { Icon(if (currentTab == "profile") Icons.Filled.Person else Icons.Outlined.Person, contentDescription = "Profile") },
                                        label = { Text("PROFILE", fontSize = 9.sp, fontWeight = if (currentTab == "profile") FontWeight.Black else FontWeight.Bold, letterSpacing = 0.5.sp) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = SleekNavy,
                                            selectedTextColor = SleekNavy,
                                            indicatorColor = SleekGold.copy(alpha = 0.35f),
                                            unselectedIconColor = Gray400,
                                            unselectedTextColor = Gray400
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentTab) {
                            "home" -> HomeScreen(
                                uiState = uiState,
                                onNavigateToShop = { currentTab = "shop" },
                                onNavigateToFlashSale = { currentTab = "shop" },
                                onNavigateToToken = {
                                    servicesInitialTab = 0
                                    currentTab = "services"
                                },
                                onNavigateToRateCard = {
                                    servicesInitialTab = 1
                                    currentTab = "services"
                                },
                                onNavigateToTravels = {
                                    servicesInitialTab = 2
                                    currentTab = "services"
                                },
                                onAddToCart = { prod -> viewModel.addToCart(prod) }
                            )

                            "shop" -> ShopScreen(
                                uiState = uiState,
                                viewModel = viewModel
                            )

                            "services" -> DigitalServicesScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                initialTab = servicesInitialTab
                            )

                            "track" -> TrackOrderScreen(
                                uiState = uiState,
                                initialOrderId = trackInitialId,
                                viewModel = viewModel
                            )

                            "cart" -> CartCheckoutScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onNavigateToShop = { currentTab = "shop" },
                                onOrderPlaced = { orderId ->
                                    trackInitialId = orderId
                                    currentTab = "track"
                                }
                            )

                            "profile" -> ProfileScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onNavigateToTrackOrder = { orderId ->
                                    trackInitialId = orderId
                                    currentTab = "track"
                                },
                                onNavigateToStaffLogin = {
                                    currentTab = "admin"
                                }
                            )

                            "admin" -> AdminPortalScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onNavigateBack = { currentTab = "home" }
                            )
                        }

                        // Sleek Interface Floating Action Buttons (Call & WhatsApp)
                        if (currentTab != "admin") {
                            Column(
                                modifier = Modifier
                                    .align(androidx.compose.ui.Alignment.BottomEnd)
                                    .padding(end = 16.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                            ) {
                                // Phone Call Floating Button
                                Surface(
                                    shape = androidx.compose.foundation.shape.CircleShape,
                                    color = Color.White,
                                    shadowElevation = 6.dp,
                                    border = BorderStroke(1.dp, Slate200),
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                                                data = android.net.Uri.parse("tel:6388944545")
                                            }
                                            context.startActivity(intent)
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Phone,
                                            contentDescription = "Call Helpline",
                                            tint = SleekNavy,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                // WhatsApp Quick Chat Floating Button
                                Surface(
                                    shape = androidx.compose.foundation.shape.CircleShape,
                                    color = SleekWhatsApp,
                                    shadowElevation = 8.dp,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            val uri = android.net.Uri.parse("https://wa.me/916388944545?text=Hello%20ZS%20Computers,%20I%20need%20assistance")
                                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                                            context.startActivity(intent)
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChatBubble,
                                            contentDescription = "WhatsApp Chat",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Floating Cart Quick Bar (Shown ONLY on shopping/product screens: home & shop when cart has items)
                        AnimatedVisibility(
                            visible = (currentTab == "home" || currentTab == "shop") && uiState.cart.isNotEmpty(),
                            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                            modifier = Modifier
                                .align(androidx.compose.ui.Alignment.BottomStart)
                                .padding(start = 16.dp, bottom = 16.dp)
                        ) {
                            val totalQty = uiState.cart.sumOf { it.qty }
                            val totalPrice = uiState.cart.fold(0.0) { acc, item -> acc + (item.price * item.qty) }

                            Surface(
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                                color = SleekNavy,
                                shadowElevation = 10.dp,
                                border = BorderStroke(1.5.dp, SleekGold),
                                modifier = Modifier
                                    .clickable { currentTab = "cart" }
                            ) {
                                Row(
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(androidx.compose.foundation.shape.CircleShape)
                                            .background(SleekGold),
                                        contentAlignment = androidx.compose.ui.Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ShoppingCart,
                                            contentDescription = "View Cart",
                                            tint = SleekNavy,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Column {
                                        Row(
                                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "$totalQty ${if (totalQty == 1) "item" else "items"}",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                            Text(
                                                text = "•",
                                                color = SleekGold,
                                                fontSize = 12.sp
                                            )
                                            Text(
                                                text = "₹${totalPrice.toInt()}",
                                                color = SleekGold,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 13.sp
                                            )
                                        }
                                        Text(
                                            text = "View Cart →",
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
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
