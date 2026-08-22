package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.FlashSaleItem
import com.example.data.model.Product
import com.example.ui.components.ZsProductImage
import com.example.ui.theme.*
import com.example.ui.viewmodel.ZsUiState
import com.example.ui.viewmodel.ZsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    uiState: ZsUiState,
    viewModel: ZsViewModel,
    modifier: Modifier = Modifier
) {
    var isFlashSaleSelected by remember { mutableStateOf(false) }
    var isSortMenuExpanded by remember { mutableStateOf(false) }

    val categories = remember(uiState.products) {
        listOf("All") + uiState.products.map { it.category }.distinct()
    }

    val filteredProducts = remember(uiState.products, uiState.searchQuery, uiState.selectedCategories, uiState.sortBy) {
        var list = uiState.products.filter { p ->
            val matchesQuery = uiState.searchQuery.isBlank() ||
                    p.name.contains(uiState.searchQuery, ignoreCase = true) ||
                    p.category.contains(uiState.searchQuery, ignoreCase = true) ||
                    p.desc.contains(uiState.searchQuery, ignoreCase = true)

            val matchesCategory = uiState.selectedCategories.contains("All") ||
                    uiState.selectedCategories.contains(p.category)

            matchesQuery && matchesCategory
        }

        when (uiState.sortBy) {
            "PriceLowHigh" -> list.sortedBy { it.price }
            "PriceHighLow" -> list.sortedByDescending { it.price }
            "InStockFirst" -> list.sortedByDescending { it.stock }
            else -> list
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBg)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Catalog Header & Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ZS MART CATALOG",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekTextDark,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Same-Day Express Delivery in Prasad Kheda",
                    fontSize = 10.sp,
                    color = SleekTextMuted
                )
            }

            // Tab Switch: Regular Catalog vs Flash Sale
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .border(BorderStroke(1.dp, SleekBorderLight), RoundedCornerShape(10.dp))
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!isFlashSaleSelected) SleekNavy else Color.Transparent)
                        .clickable { isFlashSaleSelected = false }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Store",
                        color = if (!isFlashSaleSelected) Color.White else SleekTextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isFlashSaleSelected) SleekGold else Color.Transparent)
                        .clickable { isFlashSaleSelected = true }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "⚡ Flash",
                        color = if (isFlashSaleSelected) SleekNavyDark else SleekTextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (!isFlashSaleSelected) {
            // Search Bar & Sort
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search products...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Gray500, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Gray500, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Amber500,
                        unfocusedBorderColor = Slate200
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )

                // Sort Dropdown Button
                Box {
                    OutlinedButton(
                        onClick = { isSortMenuExpanded = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Slate200),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Default.Sort, contentDescription = "Sort", tint = Navy900, modifier = Modifier.size(18.dp))
                    }

                    DropdownMenu(
                        expanded = isSortMenuExpanded,
                        onDismissRequest = { isSortMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Default Sorting") },
                            onClick = { viewModel.setSortBy("Default"); isSortMenuExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Price: Low to High") },
                            onClick = { viewModel.setSortBy("PriceLowHigh"); isSortMenuExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Price: High to Low") },
                            onClick = { viewModel.setSortBy("PriceHighLow"); isSortMenuExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("In-Stock First") },
                            onClick = { viewModel.setSortBy("InStockFirst"); isSortMenuExpanded = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Multi-select Category Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = uiState.selectedCategories.contains(cat)
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.toggleCategory(cat) },
                        label = { Text(cat, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Amber500,
                            selectedLabelColor = Navy950,
                            containerColor = Color.White,
                            labelColor = Navy900
                        ),
                        border = BorderStroke(1.dp, if (isSelected) Amber500 else Slate200),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Products Grid
            if (filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, contentDescription = null, tint = Gray400, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No products found matching criteria", color = Gray500, fontSize = 12.sp)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 90.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredProducts) { product ->
                        ProductCatalogCard(
                            product = product,
                            onAddToCart = { viewModel.addToCart(product) }
                        )
                    }
                }
            }
        } else {
            // Flash Sale View
            Column(modifier = Modifier.fillMaxSize()) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Rose100),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Rose600)
                        Column {
                            Text("Exclusive Flash Deals", color = Rose600, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Limited quantities available at special wholesale rates!", color = Navy900, fontSize = 10.sp)
                        }
                    }
                }

                if (uiState.flashSaleItems.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No active flash sale items right now.", color = Gray500, fontSize = 12.sp)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 90.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.flashSaleItems) { item ->
                            FlashSaleProductCard(
                                item = item,
                                onAddToCart = { viewModel.addFlashSaleToCart(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCatalogCard(
    product: Product,
    onAddToCart: () -> Unit
) {
    val isLowStock = product.stock in 1..2

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (isLowStock) SleekGold else SleekBorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Slate100),
                contentAlignment = Alignment.Center
            ) {
                ZsProductImage(
                    imageUrl = product.img,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize().padding(4.dp)
                )

                if (isLowStock) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Rose600)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Only ${product.stock} left", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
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
                    text = product.desc.ifEmpty { product.category },
                    color = SleekTextMuted,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "₹${product.price.toInt()}",
                        color = SleekNavy,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = if (product.stock > 0) "${product.stock} in stock" else "Out of Stock",
                        color = if (product.stock > 0) SleekWhatsApp else Rose600,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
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
                contentPadding = PaddingValues(vertical = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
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
fun FlashSaleProductCard(
    item: FlashSaleItem,
    onAddToCart: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SleekGold.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SleekGold.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                ZsProductImage(
                    imageUrl = item.img,
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize().padding(4.dp)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(SleekNavy)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("FLASH SALE", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.name,
                    color = SleekTextDark,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.desc,
                    color = SleekTextMuted,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "₹${item.mrp.toInt()}",
                        color = Gray400,
                        fontSize = 10.sp,
                        textDecoration = TextDecoration.LineThrough
                    )
                    Text(
                        text = "₹${item.salePrice.toInt()}",
                        color = SleekNavy,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Text(
                    text = if (item.qty > 0) "Deal Stock: ${item.qty}" else "Sold Out",
                    color = if (item.qty > 0) SleekWhatsApp else Rose600,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onAddToCart,
                enabled = item.qty > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SleekGold,
                    contentColor = SleekNavyDark,
                    disabledContainerColor = Slate100,
                    disabledContentColor = SleekTextMuted
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (item.qty > 0) "CLAIM DEAL" else "SOLD OUT",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
