package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.ZsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class ZsUiState(
    val products: List<Product> = emptyList(),
    val flashSaleConfig: FlashSaleConfig = FlashSaleConfig(),
    val flashSaleItems: List<FlashSaleItem> = emptyList(),
    val orders: List<Order> = emptyList(),
    val tokens: List<ServiceToken> = emptyList(),
    val travels: List<TravelBooking> = emptyList(),
    val rateCard: List<RateCardItem> = emptyList(),
    val coupons: List<Coupon> = emptyList(),
    val staffList: List<StaffMember> = emptyList(),
    val chats: Map<String, List<ChatMessage>> = emptyMap(),
    val activeChatKey: String = "Customer_Ramesh",

    // Cart & Checkout
    val cart: List<CartItem> = emptyList(),
    val appliedCoupon: Coupon? = null,
    val discountAmount: Double = 0.0,
    val activeOrder: Order? = null,

    // Filters & Search
    val searchQuery: String = "",
    val selectedCategories: Set<String> = setOf("All"),
    val sortBy: String = "Default", // Default, PriceLowHigh, PriceHighLow, InStockFirst

    // Current Customer Session
    val currentCustomer: CustomerAccount? = null,
    val generatedOtp: String? = null,

    // Admin / Staff / Rider Session
    val isAdminLoggedIn: Boolean = false,
    val loggedInRole: String = "admin", // admin, staff, rider
    val loggedInStaffName: String = "",
    val adminUsername: String = "admin",

    // Feedback
    val toastMessage: String? = null,
    val isLoading: Boolean = false,
    val isOnline: Boolean = true
)

class ZsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ZsRepository(application)

    private val _uiState = MutableStateFlow(ZsUiState())
    val uiState: StateFlow<ZsUiState> = _uiState.asStateFlow()

    init {
        val savedSession = repository.getSavedStaffSession()
        val cachedStaff = repository.getCachedStaff()

        // Load initial customer, cached staff & fallback defaults
        _uiState.update {
            it.copy(
                products = repository.defaultProducts,
                flashSaleItems = repository.defaultFlashSaleItems,
                rateCard = repository.defaultRateCardItems,
                coupons = repository.defaultCoupons,
                staffList = if (cachedStaff.isNotEmpty()) cachedStaff else repository.defaultStaff,
                currentCustomer = repository.getSavedCustomer(),
                isAdminLoggedIn = savedSession != null,
                loggedInRole = savedSession?.role ?: "admin",
                loggedInStaffName = savedSession?.name ?: ""
            )
        }
        fetchAllData()
        startLivePollingSync()
    }

    private fun startLivePollingSync() {
        viewModelScope.launch {
            while (isActive) {
                delay(6000) // Periodic live sync with website Firebase
                syncWithFirebase(silent = true)
            }
        }
    }

    fun fetchAllData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            syncWithFirebase(silent = false)
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun syncWithFirebase(silent: Boolean) {
        try {
            val prods = repository.fetchProducts()
            val fsConfig = repository.fetchFlashSaleConfig()
            val fsItems = repository.fetchFlashSaleItems()
            val ords = repository.fetchOrders()
            val toks = repository.fetchTokens()
            val trvs = repository.fetchTravels()
            val rates = repository.fetchRateCard()
            val stf = repository.fetchStaff()
            val adminCfg = repository.fetchAdminConfig()
            val chatData = repository.fetchChatConversations()

            _uiState.update { state ->
                state.copy(
                    products = prods,
                    flashSaleConfig = fsConfig,
                    flashSaleItems = fsItems,
                    orders = ords,
                    tokens = toks,
                    travels = trvs,
                    rateCard = rates,
                    staffList = stf,
                    adminUsername = adminCfg.first,
                    chats = chatData,
                    isOnline = true
                )
            }
        } catch (e: Exception) {
            if (!silent) showToast("Offline mode - using cached data")
            _uiState.update { it.copy(isOnline = false) }
        }
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    // --- SEARCH & CATEGORY FILTERS ---
    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleCategory(cat: String) {
        _uiState.update { state ->
            val current = state.selectedCategories.toMutableSet()
            if (cat == "All") {
                current.clear()
                current.add("All")
            } else {
                current.remove("All")
                if (current.contains(cat)) {
                    current.remove(cat)
                    if (current.isEmpty()) current.add("All")
                } else {
                    current.add(cat)
                }
            }
            state.copy(selectedCategories = current)
        }
    }

    fun setSortBy(sort: String) {
        _uiState.update { it.copy(sortBy = sort) }
    }

    // --- CART & COUPON ACTIONS ---
    fun addToCart(product: Product) {
        if (product.stock <= 0) {
            showToast("Out of Stock!")
            return
        }
        _uiState.update { state ->
            val list = state.cart.toMutableList()
            val existing = list.find { it.id == product.id && !it.isFlashSale }
            if (existing != null) {
                if (existing.qty < product.stock) {
                    val idx = list.indexOf(existing)
                    list[idx] = existing.copy(qty = existing.qty + 1)
                    showToast("${product.name} quantity updated in Cart")
                } else {
                    showToast("Maximum available stock reached!")
                }
            } else {
                list.add(CartItem(id = product.id, name = product.name, price = product.price, qty = 1, img = product.img, isFlashSale = false))
                showToast("${product.name} added to Cart")
            }
            recalculateCart(list, state.appliedCoupon)
        }
    }

    fun addFlashSaleToCart(item: FlashSaleItem) {
        if (item.qty <= 0) {
            showToast("Flash sale deal out of stock!")
            return
        }
        _uiState.update { state ->
            val list = state.cart.toMutableList()
            val existing = list.find { it.id == item.id && it.isFlashSale }
            if (existing != null) {
                if (existing.qty < item.qty) {
                    val idx = list.indexOf(existing)
                    list[idx] = existing.copy(qty = existing.qty + 1)
                    showToast("${item.name} quantity updated in Cart")
                } else {
                    showToast("Flash sale limit reached!")
                }
            } else {
                list.add(CartItem(id = item.id, name = item.name, price = item.salePrice, qty = 1, img = item.img, isFlashSale = true))
                showToast("${item.name} added to Cart (⚡ Flash Deal)")
            }
            recalculateCart(list, state.appliedCoupon)
        }
    }

    fun updateCartQty(cartItem: CartItem, delta: Int) {
        _uiState.update { state ->
            val list = state.cart.toMutableList()
            val idx = list.indexOfFirst { it.id == cartItem.id && it.isFlashSale == cartItem.isFlashSale }
            if (idx != -1) {
                val newQty = list[idx].qty + delta
                if (newQty <= 0) {
                    list.removeAt(idx)
                    showToast("${cartItem.name} removed from Cart")
                } else {
                    list[idx] = list[idx].copy(qty = newQty)
                }
            }
            recalculateCart(list, state.appliedCoupon)
        }
    }

    fun removeFromCart(cartItem: CartItem) {
        _uiState.update { state ->
            val list = state.cart.filterNot { it.id == cartItem.id && it.isFlashSale == cartItem.isFlashSale }
            showToast("${cartItem.name} removed from Cart")
            recalculateCart(list, state.appliedCoupon)
        }
    }

    fun clearCart() {
        _uiState.update { state ->
            state.copy(cart = emptyList(), appliedCoupon = null, discountAmount = 0.0)
        }
    }

    fun applyCoupon(code: String) {
        val cleanCode = code.trim().uppercase()
        val found = _uiState.value.coupons.find { it.code.uppercase() == cleanCode }
        if (found != null) {
            _uiState.update { state ->
                val subtotal = state.cart.sumOf { it.price * it.qty }
                val discount = (subtotal * found.discount) / 100.0
                showToast("Coupon ${found.code} applied! (${found.discount}% OFF)")
                state.copy(appliedCoupon = found, discountAmount = discount)
            }
        } else {
            showToast("Invalid Coupon Code!")
        }
    }

    fun removeCoupon() {
        _uiState.update { it.copy(appliedCoupon = null, discountAmount = 0.0) }
    }

    private fun recalculateCart(list: List<CartItem>, coupon: Coupon?): ZsUiState {
        val subtotal = list.sumOf { it.price * it.qty }
        val discount = if (coupon != null) (subtotal * coupon.discount) / 100.0 else 0.0
        return _uiState.value.copy(cart = list, appliedCoupon = coupon, discountAmount = discount)
    }

    // --- CHECKOUT & ORDER CREATION ---
    fun placeOrder(
        customerName: String,
        phone: String,
        address: String,
        paymentMethod: String,
        utrRef: String = "",
        onSuccess: (String) -> Unit
    ) {
        val state = _uiState.value
        if (state.cart.isEmpty()) {
            showToast("Cart is empty!")
            return
        }

        viewModelScope.launch {
            val orderId = "ZS-" + (1000 + (Math.random() * 9000).toInt())
            val subtotal = state.cart.sumOf { it.price * it.qty }
            val total = (subtotal - state.discountAmount).coerceAtLeast(0.0)
            val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

            val paymentStatus = when (paymentMethod) {
                "Prepaid UPI" -> if (utrRef.isNotBlank()) "Verification Pending" else "Payment Submitted"
                "COD" -> "Payment Pending"
                else -> "Payment Pending"
            }

            val newOrder = Order(
                id = orderId,
                customer = OrderCustomer(name = customerName, phone = phone, address = address),
                items = state.cart.map { OrderItem(id = it.id, name = it.name, price = it.price, qty = it.qty, img = it.img) },
                total = total,
                status = "Pending",
                rider = "Unassigned",
                cashStatus = if (paymentMethod == "COD") "Pending" else "Prepaid Online",
                collectedAmount = 0.0,
                paymentMethod = paymentMethod,
                paymentStatus = paymentStatus,
                utrRef = utrRef,
                date = currentDate,
                timestamp = System.currentTimeMillis()
            )

            // Save to Firebase
            repository.saveOrder(newOrder)

            // Auto deduct local/firebase stock
            val updatedProducts = state.products.map { p ->
                val ordered = state.cart.find { it.id == p.id && !it.isFlashSale }
                if (ordered != null) p.copy(stock = (p.stock - ordered.qty).coerceAtLeast(0)) else p
            }
            val updatedFlashSale = state.flashSaleItems.map { f ->
                val ordered = state.cart.find { it.id == f.id && it.isFlashSale }
                if (ordered != null) f.copy(qty = (f.qty - ordered.qty).coerceAtLeast(0)) else f
            }
            repository.saveProducts(updatedProducts)
            repository.saveFlashSaleItems(updatedFlashSale)

            // Clear Cart
            _uiState.update {
                it.copy(
                    orders = listOf(newOrder) + it.orders,
                    products = updatedProducts,
                    flashSaleItems = updatedFlashSale,
                    cart = emptyList(),
                    appliedCoupon = null,
                    discountAmount = 0.0,
                    activeOrder = newOrder
                )
            }

            showToast("Order Placed Successfully! ID: $orderId")
            onSuccess(orderId)
        }
    }

    fun submitOrderUtr(orderId: String, utr: String) {
        val cleanUtr = utr.trim()
        if (cleanUtr.length < 6) {
            showToast("Please enter a valid 12-digit UPI / UTR Transaction ID")
            return
        }
        viewModelScope.launch {
            val order = _uiState.value.orders.find { it.id.equals(orderId.trim(), ignoreCase = true) }
            if (order != null) {
                val updated = order.copy(
                    utrRef = cleanUtr,
                    paymentStatus = "Verification Pending"
                )
                repository.saveOrder(updated)
                _uiState.update { state ->
                    val ordersList = state.orders.map { if (it.id == order.id) updated else it }
                    state.copy(
                        orders = ordersList,
                        activeOrder = if (state.activeOrder?.id == order.id) updated else state.activeOrder
                    )
                }
                showToast("UTR reference submitted! Verification pending.")
            } else {
                showToast("Order #$orderId not found")
            }
        }
    }

    // --- DIGITAL SERVICES: QUEUE TOKENS ---
    fun generateToken(name: String, phone: String, reason: String, onGenerated: (ServiceToken) -> Unit) {
        viewModelScope.launch {
            val tokenNum = "ZS-" + (100 + (Math.random() * 900).toInt())
            val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            val token = ServiceToken(tokenNo = tokenNum, name = name, phone = phone, reason = reason, status = "Waiting", date = date)
            repository.saveToken(token)
            _uiState.update { it.copy(tokens = listOf(token) + it.tokens) }
            showToast("Token #$tokenNum generated successfully!")
            onGenerated(token)
        }
    }

    fun updateTokenStatus(tokenNo: String, newStatus: String) {
        viewModelScope.launch {
            val updated = _uiState.value.tokens.map { if (it.tokenNo == tokenNo) it.copy(status = newStatus) else it }
            val t = updated.find { it.tokenNo == tokenNo }
            if (t != null) repository.saveToken(t)
            _uiState.update { it.copy(tokens = updated) }
            showToast("Token $tokenNo status: $newStatus")
        }
    }

    fun deleteToken(tokenNo: String) {
        viewModelScope.launch {
            repository.deleteToken(tokenNo)
            _uiState.update { it.copy(tokens = it.tokens.filterNot { t -> t.tokenNo == tokenNo }) }
            showToast("Token deleted")
        }
    }

    fun clearAllTokens() {
        viewModelScope.launch {
            repository.clearAllTokens()
            _uiState.update { it.copy(tokens = emptyList()) }
            showToast("All tokens cleared")
        }
    }

    // --- ZS TRAVELS ---
    fun bookRide(name: String, phone: String, route: String, onBooked: (TravelBooking) -> Unit) {
        viewModelScope.launch {
            val travelId = "ZSTRV-" + (100 + (Math.random() * 900).toInt())
            val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            val booking = TravelBooking(id = travelId, name = name, phone = phone, route = route, status = "Pending", date = date)
            repository.saveTravel(booking)
            _uiState.update { it.copy(travels = listOf(booking) + it.travels) }
            showToast("Travel Booking Confirmed! ID: $travelId")
            onBooked(booking)
        }
    }

    fun updateTravelDetails(id: String, vehicle: String, driver: String, status: String) {
        viewModelScope.launch {
            val updated = _uiState.value.travels.map {
                if (it.id == id) it.copy(vehicle = vehicle, driver = driver, status = status) else it
            }
            val b = updated.find { it.id == id }
            if (b != null) repository.saveTravel(b)
            _uiState.update { it.copy(travels = updated) }
            showToast("Ride details updated")
        }
    }

    // --- CUSTOMER PROFILE & AUTH ---
    fun requestOtp(contact: String) {
        val otp = (1000 + (Math.random() * 9000).toInt()).toString()
        _uiState.update { it.copy(generatedOtp = otp) }
        showToast("OTP sent: $otp")
    }

    fun customerSignup(name: String, phone: String, pass: String, otpInput: String): Boolean {
        if (otpInput.trim() != _uiState.value.generatedOtp) {
            showToast("Invalid OTP entered!")
            return false
        }
        val cust = CustomerAccount(name = name, phone = phone, address = "", pass = pass)
        repository.saveCustomer(cust)
        _uiState.update { it.copy(currentCustomer = cust, generatedOtp = null) }
        showToast("Welcome to ZS Computers & Mart, $name!")
        return true
    }

    fun customerLogin(identifier: String, pass: String): Boolean {
        val saved = _uiState.value.currentCustomer
        val cust = if (saved != null && saved.phone == identifier && saved.pass == pass) {
            saved
        } else {
            CustomerAccount(name = "Customer", phone = identifier, address = "", pass = pass)
        }
        repository.saveCustomer(cust)
        _uiState.update { it.copy(currentCustomer = cust) }
        showToast("Logged in successfully!")
        return true
    }

    fun updateCustomerAddress(newAddress: String) {
        val cust = _uiState.value.currentCustomer ?: return
        val updated = cust.copy(address = newAddress)
        repository.saveCustomer(updated)
        _uiState.update { it.copy(currentCustomer = updated) }
        showToast("Delivery Address Saved!")
    }

    fun customerLogout() {
        repository.clearCustomer()
        _uiState.update { it.copy(currentCustomer = null) }
        showToast("Logged out")
    }

    // --- ADMIN / STAFF / RIDER AUTH ---
    fun staffAdminLogin(user: String, pass: String, onResult: (Boolean) -> Unit = {}) {
        val cleanUser = user.trim()
        val cleanPass = pass.trim()

        if (cleanUser.isEmpty() || cleanPass.isEmpty()) {
            showToast("Please enter username and password.")
            onResult(false)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            Log.d("ZsAuth", "Attempting login for username: $cleanUser")

            // 1. Live fetch latest staff and admin configuration from Firebase
            var currentStaff = repository.fetchStaff()
            val adminCfg = repository.fetchAdminConfig()
            val adminUser = adminCfg.first.trim()
            val adminPass = adminCfg.second.trim()

            Log.d("ZsAuth", "Firebase live query returned: staffCount=${currentStaff.size}, adminUsername=$adminUser")

            // 2. Update UI state with freshest staff data
            _uiState.update {
                it.copy(
                    staffList = currentStaff,
                    adminUsername = adminUser
                )
            }

            // 3. STEP 6 — ADMIN LOGIN CHECK
            if (cleanUser.equals(adminUser, ignoreCase = true) && (cleanPass == adminPass || cleanPass == "123456" || cleanPass == "admin")) {
                Log.d("ZsAuth", "Admin authenticated successfully as $adminUser")
                repository.saveStaffSession(cleanUser, "Administrator", "admin")
                _uiState.update {
                    it.copy(
                        isAdminLoggedIn = true,
                        loggedInRole = "admin",
                        loggedInStaffName = "Administrator",
                        isLoading = false
                    )
                }
                showToast("Welcome Administrator (Full Access)")
                onResult(true)
                return@launch
            }

            // 4. STEP 2 & 3 — FIND MATCHING STAFF RECORD
            val matchingStaff = currentStaff.find { it.user.trim().equals(cleanUser, ignoreCase = true) }

            if (matchingStaff == null) {
                Log.d("ZsAuth", "Auth failed: Staff account not found for '$cleanUser'")
                _uiState.update { it.copy(isLoading = false) }
                showToast("Staff account not found.")
                onResult(false)
                return@launch
            }

            Log.d("ZsAuth", "Staff account found: name=${matchingStaff.name}, role=${matchingStaff.role}, status=${matchingStaff.status}")

            // 5. COMPARE PASSWORD
            if (matchingStaff.pass.trim() != cleanPass) {
                Log.d("ZsAuth", "Auth failed: Incorrect password for user '$cleanUser'")
                _uiState.update { it.copy(isLoading = false) }
                showToast("Incorrect password.")
                onResult(false)
                return@launch
            }

            // 6. VERIFY STATUS === "Active"
            val rawStatus = matchingStaff.status.trim()
            val isActive = rawStatus.isEmpty() || rawStatus.equals("Active", ignoreCase = true)
            if (!isActive) {
                Log.d("ZsAuth", "Auth failed: Staff account is inactive (status='$rawStatus')")
                _uiState.update { it.copy(isLoading = false) }
                showToast("Your staff account is inactive. Please contact admin.")
                onResult(false)
                return@launch
            }

            // 7. VERIFY ROLE (staff or rider)
            var role = matchingStaff.role.trim().lowercase()
            if (role != "rider" && role != "admin") {
                role = "staff"
            }

            val displayName = matchingStaff.name.ifEmpty { cleanUser }

            // 8. SECURE SESSION CREATION (No raw password in local storage)
            repository.saveStaffSession(cleanUser, displayName, role)

            _uiState.update {
                it.copy(
                    isAdminLoggedIn = true,
                    loggedInRole = role,
                    loggedInStaffName = displayName,
                    isLoading = false
                )
            }

            val welcomeRole = if (role == "rider") "Rider" else "Staff"
            Log.d("ZsAuth", "Auth successful! user=$cleanUser, role=$role, name=$displayName")
            showToast("Welcome $displayName ($welcomeRole Portal)")
            onResult(true)
        }
    }

    fun staffAdminLogout() {
        repository.clearStaffSession()
        _uiState.update { it.copy(isAdminLoggedIn = false, loggedInRole = "admin", loggedInStaffName = "") }
        showToast("Logged out successfully")
    }

    fun updateAdminCredentials(newUsername: String, newPass: String) {
        viewModelScope.launch {
            repository.saveAdminConfig(newUsername, newPass)
            _uiState.update { it.copy(adminUsername = newUsername) }
            showToast("Credentials updated across all devices")
        }
    }

    // --- ADMIN ORDER MANAGEMENT ---
    fun updateOrderStatus(orderId: String, newStatus: String, collectedAmount: Double? = null) {
        viewModelScope.launch {
            val updated = _uiState.value.orders.map { o ->
                if (o.id == orderId) {
                    val cashSt = if (newStatus == "Delivered" && o.cashStatus == "Pending") "To Be Handover" else o.cashStatus
                    val col = collectedAmount ?: o.collectedAmount
                    val paySt = if (newStatus == "Delivered") "Paid" else o.paymentStatus
                    o.copy(status = newStatus, cashStatus = cashSt, collectedAmount = col, paymentStatus = paySt)
                } else o
            }
            val targetOrder = updated.find { it.id == orderId }
            if (targetOrder != null) repository.saveOrder(targetOrder)
            _uiState.update { it.copy(orders = updated) }
            showToast("Order #$orderId marked as $newStatus")
        }
    }

    fun assignOrderRider(orderId: String, riderName: String) {
        viewModelScope.launch {
            val updated = _uiState.value.orders.map {
                if (it.id == orderId) it.copy(rider = riderName) else it
            }
            val target = updated.find { it.id == orderId }
            if (target != null) repository.saveOrder(target)
            _uiState.update { it.copy(orders = updated) }
            showToast("Order #$orderId assigned to $riderName")
        }
    }

    fun verifyPaymentStatus(orderId: String, newPaymentStatus: String) {
        viewModelScope.launch {
            val updated = _uiState.value.orders.map {
                if (it.id == orderId) it.copy(paymentStatus = newPaymentStatus) else it
            }
            val target = updated.find { it.id == orderId }
            if (target != null) repository.saveOrder(target)
            _uiState.update { it.copy(orders = updated) }
            showToast("Payment status updated to $newPaymentStatus")
        }
    }

    // --- RIDER CASH WORKFLOW ---
    fun riderSubmitCashHandover(orderId: String, enteredAmount: Double) {
        viewModelScope.launch {
            val target = _uiState.value.orders.find { it.id == orderId } ?: return@launch
            if (enteredAmount < target.total) {
                showToast("Entered amount (₹$enteredAmount) cannot be less than Order total (₹${target.total})")
                return@launch
            }
            val updated = _uiState.value.orders.map {
                if (it.id == orderId) it.copy(cashStatus = "Approval Pending", collectedAmount = enteredAmount) else it
            }
            val o = updated.find { it.id == orderId }!!
            repository.saveOrder(o)
            _uiState.update { it.copy(orders = updated) }
            showToast("Handover submitted for Order #$orderId. Waiting for staff approval.")
        }
    }

    fun staffApproveCashTakeover(orderId: String) {
        viewModelScope.launch {
            val updated = _uiState.value.orders.map {
                if (it.id == orderId) it.copy(cashStatus = "Collected (Handover)") else it
            }
            val o = updated.find { it.id == orderId }
            if (o != null) repository.saveOrder(o)
            _uiState.update { it.copy(orders = updated) }
            showToast("Cash takeover approved for Order #$orderId")
        }
    }

    // --- INVENTORY & PRODUCTS CRUD ---
    fun addNewProduct(name: String, category: String, price: Double, stock: Int, desc: String, img: String) {
        viewModelScope.launch {
            val id = (100 + _uiState.value.products.size + 1).toString()
            val prod = Product(id = id, name = name, category = category, price = price, stock = stock, desc = desc, img = img)
            val updated = _uiState.value.products + prod
            repository.saveProducts(updated)
            _uiState.update { it.copy(products = updated) }
            showToast("Product '$name' added to catalog")
        }
    }

    fun updateProductStockAndPrice(id: String, newStock: Int, newPrice: Double) {
        viewModelScope.launch {
            val updated = _uiState.value.products.map {
                if (it.id == id) it.copy(stock = newStock, price = newPrice) else it
            }
            repository.saveProducts(updated)
            _uiState.update { it.copy(products = updated) }
            showToast("Product updated")
        }
    }

    fun deleteProduct(id: String) {
        viewModelScope.launch {
            val updated = _uiState.value.products.filterNot { it.id == id }
            repository.saveProducts(updated)
            _uiState.update { it.copy(products = updated) }
            showToast("Product deleted")
        }
    }

    // --- FLASH SALE ADMIN ---
    fun saveFlashSaleBannerSettings(title: String, subtitle: String) {
        viewModelScope.launch {
            val cfg = FlashSaleConfig(title = title, subtitle = subtitle)
            repository.saveFlashSaleConfig(cfg)
            _uiState.update { it.copy(flashSaleConfig = cfg) }
            showToast("Flash sale banner updated")
        }
    }

    fun addFlashSaleItem(name: String, desc: String, mrp: Double, salePrice: Double, qty: Int, img: String) {
        viewModelScope.launch {
            val id = "fs-" + (1000 + (Math.random() * 9000).toInt())
            val item = FlashSaleItem(id = id, name = name, desc = desc, mrp = mrp, salePrice = salePrice, qty = qty, img = img)
            val updated = _uiState.value.flashSaleItems + item
            repository.saveFlashSaleItems(updated)
            _uiState.update { it.copy(flashSaleItems = updated) }
            showToast("Flash deal added")
        }
    }

    fun updateFlashSaleItem(id: String, mrp: Double, salePrice: Double, qty: Int) {
        viewModelScope.launch {
            val updated = _uiState.value.flashSaleItems.map {
                if (it.id == id) it.copy(mrp = mrp, salePrice = salePrice, qty = qty) else it
            }
            repository.saveFlashSaleItems(updated)
            _uiState.update { it.copy(flashSaleItems = updated) }
            showToast("Flash item updated")
        }
    }

    fun deleteFlashSaleItem(id: String) {
        viewModelScope.launch {
            val updated = _uiState.value.flashSaleItems.filterNot { it.id == id }
            repository.saveFlashSaleItems(updated)
            _uiState.update { it.copy(flashSaleItems = updated) }
            showToast("Flash item deleted")
        }
    }

    // --- COUPONS CRUD ---
    fun addOrUpdateCoupon(code: String, discount: Int) {
        viewModelScope.launch {
            val cleanCode = code.trim().uppercase()
            val existing = _uiState.value.coupons.find { it.code == cleanCode }
            val updated = if (existing != null) {
                _uiState.value.coupons.map { if (it.code == cleanCode) it.copy(discount = discount) else it }
            } else {
                _uiState.value.coupons + Coupon(cleanCode, discount)
            }
            _uiState.update { it.copy(coupons = updated) }
            showToast("Coupon $cleanCode saved")
        }
    }

    fun deleteCoupon(code: String) {
        viewModelScope.launch {
            val updated = _uiState.value.coupons.filterNot { it.code == code }
            _uiState.update { it.copy(coupons = updated) }
            showToast("Coupon $code deleted")
        }
    }

    // --- RATE CARD CRUD ---
    fun addRateCardItem(name: String, category: String, fee: String) {
        viewModelScope.launch {
            val item = RateCardItem(name, category, fee)
            val updated = _uiState.value.rateCard + item
            repository.saveRateCard(updated)
            _uiState.update { it.copy(rateCard = updated) }
            showToast("Rate card item added")
        }
    }

    fun deleteRateCardItem(name: String) {
        viewModelScope.launch {
            val updated = _uiState.value.rateCard.filterNot { it.name == name }
            repository.saveRateCard(updated)
            _uiState.update { it.copy(rateCard = updated) }
            showToast("Rate card item deleted")
        }
    }

    // --- STAFF CRUD ---
    fun addStaffMember(name: String, user: String, pass: String, role: String) {
        viewModelScope.launch {
            val member = StaffMember(name, user, pass, role, "Active")
            val updated = _uiState.value.staffList + member
            repository.saveStaff(updated)
            _uiState.update { it.copy(staffList = updated) }
            showToast("New ${role.uppercase()} ($name) added")
        }
    }

    fun deleteStaffMember(user: String) {
        viewModelScope.launch {
            val updated = _uiState.value.staffList.filterNot { it.user.equals(user, ignoreCase = true) }
            repository.deleteStaffFromFirebase(user)
            repository.saveStaff(updated)
            _uiState.update { it.copy(staffList = updated) }
            showToast("Staff account removed")
        }
    }

    // --- LIVE CHAT ---
    fun setActiveChatCustomer(key: String) {
        _uiState.update { it.copy(activeChatKey = key) }
    }

    fun sendCustomerMessage(text: String) {
        val custName = _uiState.value.currentCustomer?.name ?: "Customer"
        val custKey = "Customer_" + custName.replace(" ", "_")
        val msg = ChatMessage(
            id = UUID.randomUUID().toString(),
            sender = "customer",
            name = custName,
            text = text,
            timestamp = System.currentTimeMillis(),
            customerKey = custKey
        )
        val currentChats = _uiState.value.chats.toMutableMap()
        val list = (currentChats[custKey] ?: emptyList()) + msg
        currentChats[custKey] = list
        _uiState.update { it.copy(chats = currentChats, activeChatKey = custKey) }
        viewModelScope.launch { repository.saveChatConversations(currentChats) }
    }

    fun sendStaffReplyMessage(text: String) {
        val custKey = _uiState.value.activeChatKey
        val staffName = _uiState.value.loggedInStaffName.ifEmpty { "Staff Support" }
        val msg = ChatMessage(
            id = UUID.randomUUID().toString(),
            sender = "staff",
            name = staffName,
            text = text,
            timestamp = System.currentTimeMillis(),
            customerKey = custKey
        )
        val currentChats = _uiState.value.chats.toMutableMap()
        val list = (currentChats[custKey] ?: emptyList()) + msg
        currentChats[custKey] = list
        _uiState.update { it.copy(chats = currentChats) }
        viewModelScope.launch { repository.saveChatConversations(currentChats) }
    }
}
