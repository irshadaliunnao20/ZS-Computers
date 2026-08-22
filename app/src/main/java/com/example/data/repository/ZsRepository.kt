package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class ZsRepository(private val context: Context) {

    private val baseUrl = "https://zs-computers-93eae-default-rtdb.firebaseio.com"
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val prefs: SharedPreferences = context.getSharedPreferences("zs_computers_prefs", Context.MODE_PRIVATE)

    // Initial Defaults matching website HTML
    val defaultProducts = listOf(
        Product(id = "101", name = "Smart Phone X1", category = "Phones", price = 15000.0, stock = 5, img = "https://cdn-icons-png.flaticon.com/128/644/644458.png", desc = "Full HD Display, 6GB RAM, 128GB Storage."),
        Product(id = "102", name = "Pro Earbuds", category = "Earbuds", price = 2500.0, stock = 1, img = "https://cdn-icons-png.flaticon.com/128/27/27705.png", desc = "Noise Cancellation, 30H Playtime TWS."),
        Product(id = "103", name = "Fast Charger 33W", category = "Chargers", price = 499.0, stock = 15, img = "", desc = "Superfast Adapter with Type-C Cable."),
        Product(id = "104", name = "Smartwatch Full HD", category = "Accessories", price = 1499.0, stock = 0, img = "", desc = "Heart Rate Tracking, Bluetooth Calling.")
    )

    val defaultFlashSaleItems = listOf(
        FlashSaleItem(id = "fs-101", name = "Pro Wireless Smartwatch & Earbuds Mega Combo", desc = "Heart Rate Tracking, Bluetooth Calling & TWS ANC", mrp = 4999.0, salePrice = 999.0, qty = 15, img = "https://cdn-icons-png.flaticon.com/128/27/27705.png"),
        FlashSaleItem(id = "fs-102", name = "Fast Charger 65W GaN Adapter", desc = "Superfast Multi-Port Type-C Charger", mrp = 1999.0, salePrice = 399.0, qty = 25, img = "")
    )

    val defaultRateCardItems = listOf(
        RateCardItem(name = "PAN Card (New/Correction)", category = "Identity", fee = "₹150"),
        RateCardItem(name = "Caste / Income / Domicile Certificate", category = "Revenue", fee = "₹60"),
        RateCardItem(name = "UP Scholarship Form Fill-up", category = "Education", fee = "₹100"),
        RateCardItem(name = "Aadhaar PVC Print & Reprint", category = "Aadhaar", fee = "₹50"),
        RateCardItem(name = "IRCTC Train Ticket Booking", category = "Travel", fee = "₹50 + Ticket"),
        RateCardItem(name = "Ration Card New Application", category = "Welfare", fee = "₹80")
    )

    val defaultCoupons = listOf(
        Coupon(code = "ZS10", discount = 10),
        Coupon(code = "ZS20", discount = 20),
        Coupon(code = "PRASAD50", discount = 50)
    )

    val defaultStaff = listOf(
        StaffMember(name = "Staff Member 1", user = "staff1", pass = "123456", role = "staff", status = "Active"),
        StaffMember(name = "Rider Amit", user = "rider1", pass = "123456", role = "rider", status = "Active")
    )

    // --- PRODUCTS ---
    suspend fun fetchProducts(): List<Product> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$baseUrl/products.json").get().build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) {
                    val body = res.body?.string()
                    if (!body.isNullOrEmpty() && body != "null") {
                        val list = mutableListOf<Product>()
                        if (body.trim().startsWith("[")) {
                            val arr = JSONArray(body)
                            for (i in 0 until arr.length()) {
                                if (!arr.isNull(i)) {
                                    val obj = arr.getJSONObject(i)
                                    list.add(parseProduct(obj))
                                }
                            }
                        } else {
                            val json = JSONObject(body)
                            val keys = json.keys()
                            while (keys.hasNext()) {
                                val key = keys.next()
                                val obj = json.getJSONObject(key)
                                list.add(parseProduct(obj))
                            }
                        }
                        if (list.isNotEmpty()) return@withContext list
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext defaultProducts
    }

    suspend fun saveProducts(products: List<Product>): Boolean = withContext(Dispatchers.IO) {
        try {
            val arr = JSONArray()
            products.forEach { p ->
                val obj = JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("category", p.category)
                    put("price", p.price)
                    put("stock", p.stock)
                    put("img", p.img)
                    put("desc", p.desc)
                }
                arr.put(obj)
            }
            val body = arr.toString().toRequestBody(jsonMediaType)
            val req = Request.Builder().url("$baseUrl/products.json").put(body).build()
            client.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun parseProduct(obj: JSONObject): Product {
        val imgUrl = obj.optString("img", "").ifEmpty {
            obj.optString("image", "").ifEmpty {
                obj.optString("imageUrl", "").ifEmpty {
                    obj.optString("photo", "").ifEmpty {
                        obj.optString("thumbnail", "").ifEmpty {
                            obj.optString("pic", "")
                        }
                    }
                }
            }
        }
        return Product(
            id = obj.optString("id", ""),
            name = obj.optString("name", ""),
            category = obj.optString("category", "General"),
            price = obj.optDouble("price", 0.0),
            stock = obj.optInt("stock", 0),
            img = imgUrl,
            desc = obj.optString("desc", "")
        )
    }

    // --- FLASH SALE ---
    suspend fun fetchFlashSaleConfig(): FlashSaleConfig = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$baseUrl/flashsaleconfig.json").get().build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) {
                    val body = res.body?.string()
                    if (!body.isNullOrEmpty() && body != "null") {
                        val obj = JSONObject(body)
                        return@withContext FlashSaleConfig(
                            title = obj.optString("title", "MEGA FLASH SALE - UP TO 80% OFF!"),
                            subtitle = obj.optString("subtitle", "Grab amazing discounts on top electronics, smartwatches & accessories at Prasad Kheda!")
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        FlashSaleConfig()
    }

    suspend fun saveFlashSaleConfig(config: FlashSaleConfig): Boolean = withContext(Dispatchers.IO) {
        try {
            val obj = JSONObject().apply {
                put("title", config.title)
                put("subtitle", config.subtitle)
            }
            val body = obj.toString().toRequestBody(jsonMediaType)
            val req = Request.Builder().url("$baseUrl/flashsaleconfig.json").put(body).build()
            client.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun fetchFlashSaleItems(): List<FlashSaleItem> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$baseUrl/flashsaleitems.json").get().build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) {
                    val body = res.body?.string()
                    if (!body.isNullOrEmpty() && body != "null") {
                        val list = mutableListOf<FlashSaleItem>()
                        if (body.trim().startsWith("[")) {
                            val arr = JSONArray(body)
                            for (i in 0 until arr.length()) {
                                if (!arr.isNull(i)) {
                                    val obj = arr.getJSONObject(i)
                                    list.add(parseFlashSaleItem(obj))
                                }
                            }
                        } else {
                            val json = JSONObject(body)
                            val keys = json.keys()
                            while (keys.hasNext()) {
                                val key = keys.next()
                                val obj = json.getJSONObject(key)
                                list.add(parseFlashSaleItem(obj))
                            }
                        }
                        if (list.isNotEmpty()) return@withContext list
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext defaultFlashSaleItems
    }

    suspend fun saveFlashSaleItems(items: List<FlashSaleItem>): Boolean = withContext(Dispatchers.IO) {
        try {
            val arr = JSONArray()
            items.forEach { item ->
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("desc", item.desc)
                    put("mrp", item.mrp)
                    put("salePrice", item.salePrice)
                    put("qty", item.qty)
                    put("img", item.img)
                }
                arr.put(obj)
            }
            val body = arr.toString().toRequestBody(jsonMediaType)
            val req = Request.Builder().url("$baseUrl/flashsaleitems.json").put(body).build()
            client.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun parseFlashSaleItem(obj: JSONObject): FlashSaleItem {
        return FlashSaleItem(
            id = obj.optString("id", ""),
            name = obj.optString("name", ""),
            desc = obj.optString("desc", ""),
            mrp = obj.optDouble("mrp", 0.0),
            salePrice = obj.optDouble("salePrice", 0.0),
            qty = obj.optInt("qty", 0),
            img = obj.optString("img", "")
        )
    }

    // --- ORDERS ---
    suspend fun fetchOrders(): List<Order> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$baseUrl/orders.json").get().build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) {
                    val body = res.body?.string()
                    if (!body.isNullOrEmpty() && body != "null") {
                        val list = mutableListOf<Order>()
                        if (body.trim().startsWith("[")) {
                            val arr = JSONArray(body)
                            for (i in 0 until arr.length()) {
                                if (!arr.isNull(i)) {
                                    val obj = arr.getJSONObject(i)
                                    list.add(parseOrder(obj))
                                }
                            }
                        } else {
                            val json = JSONObject(body)
                            val keys = json.keys()
                            while (keys.hasNext()) {
                                val key = keys.next()
                                val obj = json.getJSONObject(key)
                                list.add(parseOrder(obj))
                            }
                        }
                        return@withContext list.sortedByDescending { it.timestamp }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        emptyList()
    }

    suspend fun saveOrder(order: Order): Boolean = withContext(Dispatchers.IO) {
        try {
            val obj = orderToJson(order)
            val body = obj.toString().toRequestBody(jsonMediaType)
            val req = Request.Builder().url("$baseUrl/orders/${order.id}.json").put(body).build()
            client.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun orderToJson(order: Order): JSONObject {
        val custObj = JSONObject().apply {
            put("name", order.customer.name)
            put("phone", order.customer.phone)
            put("address", order.customer.address)
        }
        val itemsArr = JSONArray().apply {
            order.items.forEach { item ->
                put(JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("price", item.price)
                    put("qty", item.qty)
                    put("img", item.img)
                })
            }
        }
        return JSONObject().apply {
            put("id", order.id)
            put("customer", custObj)
            put("items", itemsArr)
            put("total", order.total)
            put("status", order.status)
            put("rider", order.rider)
            put("cashStatus", order.cashStatus)
            put("collectedAmount", order.collectedAmount)
            put("paymentMethod", order.paymentMethod)
            put("paymentStatus", order.paymentStatus)
            put("utrRef", order.utrRef)
            put("date", order.date)
            put("timestamp", order.timestamp)
        }
    }

    private fun parseOrder(obj: JSONObject): Order {
        val custJson = obj.optJSONObject("customer")
        val customer = if (custJson != null) {
            OrderCustomer(
                name = custJson.optString("name", ""),
                phone = custJson.optString("phone", ""),
                address = custJson.optString("address", "")
            )
        } else {
            OrderCustomer()
        }

        val itemsList = mutableListOf<OrderItem>()
        val itemsArr = obj.optJSONArray("items")
        if (itemsArr != null) {
            for (i in 0 until itemsArr.length()) {
                val itemObj = itemsArr.optJSONObject(i)
                if (itemObj != null) {
                    val itemImg = itemObj.optString("img", "").ifEmpty {
                        itemObj.optString("image", "").ifEmpty {
                            itemObj.optString("imageUrl", "")
                        }
                    }
                    itemsList.add(
                        OrderItem(
                            id = itemObj.optString("id", ""),
                            name = itemObj.optString("name", ""),
                            price = itemObj.optDouble("price", 0.0),
                            qty = itemObj.optInt("qty", 1),
                            img = itemImg
                        )
                    )
                }
            }
        }

        return Order(
            id = obj.optString("id", ""),
            customer = customer,
            items = itemsList,
            total = obj.optDouble("total", 0.0),
            status = obj.optString("status", "Pending"),
            rider = obj.optString("rider", "Unassigned"),
            cashStatus = obj.optString("cashStatus", "Pending"),
            collectedAmount = obj.optDouble("collectedAmount", 0.0),
            paymentMethod = obj.optString("paymentMethod", "Prepaid UPI"),
            paymentStatus = obj.optString("paymentStatus", "Payment Pending"),
            utrRef = obj.optString("utrRef", ""),
            date = obj.optString("date", ""),
            timestamp = obj.optLong("timestamp", System.currentTimeMillis())
        )
    }

    // --- TOKENS ---
    suspend fun fetchTokens(): List<ServiceToken> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$baseUrl/tokens.json").get().build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) {
                    val body = res.body?.string()
                    if (!body.isNullOrEmpty() && body != "null") {
                        val list = mutableListOf<ServiceToken>()
                        if (body.trim().startsWith("[")) {
                            val arr = JSONArray(body)
                            for (i in 0 until arr.length()) {
                                if (!arr.isNull(i)) {
                                    val obj = arr.getJSONObject(i)
                                    list.add(parseToken(obj))
                                }
                            }
                        } else {
                            val json = JSONObject(body)
                            val keys = json.keys()
                            while (keys.hasNext()) {
                                val key = keys.next()
                                val obj = json.getJSONObject(key)
                                list.add(parseToken(obj))
                            }
                        }
                        if (list.isNotEmpty()) return@withContext list
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        listOf(ServiceToken(tokenNo = "ZS-101", name = "Ramesh Kumar", phone = "9889445450", reason = "Aadhaar PVC / Correction", status = "Waiting", date = "Today"))
    }

    suspend fun saveToken(token: ServiceToken): Boolean = withContext(Dispatchers.IO) {
        try {
            val obj = JSONObject().apply {
                put("tokenNo", token.tokenNo)
                put("name", token.name)
                put("phone", token.phone)
                put("reason", token.reason)
                put("status", token.status)
                put("date", token.date)
            }
            val body = obj.toString().toRequestBody(jsonMediaType)
            val req = Request.Builder().url("$baseUrl/tokens/${token.tokenNo}.json").put(body).build()
            client.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteToken(tokenNo: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$baseUrl/tokens/$tokenNo.json").delete().build()
            client.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun clearAllTokens(): Boolean = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$baseUrl/tokens.json").delete().build()
            client.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun parseToken(obj: JSONObject): ServiceToken {
        return ServiceToken(
            tokenNo = obj.optString("tokenNo", ""),
            name = obj.optString("name", ""),
            phone = obj.optString("phone", ""),
            reason = obj.optString("reason", ""),
            status = obj.optString("status", "Waiting"),
            date = obj.optString("date", "")
        )
    }

    // --- ZS TRAVELS ---
    suspend fun fetchTravels(): List<TravelBooking> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$baseUrl/travels.json").get().build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) {
                    val body = res.body?.string()
                    if (!body.isNullOrEmpty() && body != "null") {
                        val list = mutableListOf<TravelBooking>()
                        if (body.trim().startsWith("[")) {
                            val arr = JSONArray(body)
                            for (i in 0 until arr.length()) {
                                if (!arr.isNull(i)) {
                                    val obj = arr.getJSONObject(i)
                                    list.add(parseTravel(obj))
                                }
                            }
                        } else {
                            val json = JSONObject(body)
                            val keys = json.keys()
                            while (keys.hasNext()) {
                                val key = keys.next()
                                val obj = json.getJSONObject(key)
                                list.add(parseTravel(obj))
                            }
                        }
                        if (list.isNotEmpty()) return@withContext list
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        listOf(TravelBooking(id = "ZSTRV-501", name = "Amit Singh", phone = "9838000000", route = "Prasad Kheda to Unnao", vehicle = "Tata Indica (UP35AB1234)", driver = "Raju Driver (9838111111)", status = "Confirmed", date = "Today"))
    }

    suspend fun saveTravel(booking: TravelBooking): Boolean = withContext(Dispatchers.IO) {
        try {
            val obj = JSONObject().apply {
                put("id", booking.id)
                put("name", booking.name)
                put("phone", booking.phone)
                put("route", booking.route)
                put("vehicle", booking.vehicle)
                put("driver", booking.driver)
                put("status", booking.status)
                put("date", booking.date)
            }
            val body = obj.toString().toRequestBody(jsonMediaType)
            val req = Request.Builder().url("$baseUrl/travels/${booking.id}.json").put(body).build()
            client.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteTravel(id: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$baseUrl/travels/$id.json").delete().build()
            client.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun parseTravel(obj: JSONObject): TravelBooking {
        return TravelBooking(
            id = obj.optString("id", ""),
            name = obj.optString("name", ""),
            phone = obj.optString("phone", ""),
            route = obj.optString("route", ""),
            vehicle = obj.optString("vehicle", "Not Assigned Yet"),
            driver = obj.optString("driver", "Not Assigned Yet"),
            status = obj.optString("status", "Pending"),
            date = obj.optString("date", "")
        )
    }

    // --- RATE CARD ---
    suspend fun fetchRateCard(): List<RateCardItem> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$baseUrl/ratecard.json").get().build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) {
                    val body = res.body?.string()
                    if (!body.isNullOrEmpty() && body != "null") {
                        val list = mutableListOf<RateCardItem>()
                        if (body.trim().startsWith("[")) {
                            val arr = JSONArray(body)
                            for (i in 0 until arr.length()) {
                                if (!arr.isNull(i)) {
                                    val obj = arr.getJSONObject(i)
                                    list.add(RateCardItem(obj.optString("name"), obj.optString("category"), obj.optString("fee")))
                                }
                            }
                        } else {
                            val json = JSONObject(body)
                            val keys = json.keys()
                            while (keys.hasNext()) {
                                val key = keys.next()
                                val obj = json.getJSONObject(key)
                                list.add(RateCardItem(obj.optString("name"), obj.optString("category"), obj.optString("fee")))
                            }
                        }
                        if (list.isNotEmpty()) return@withContext list
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext defaultRateCardItems
    }

    suspend fun saveRateCard(items: List<RateCardItem>): Boolean = withContext(Dispatchers.IO) {
        try {
            val arr = JSONArray()
            items.forEach { item ->
                arr.put(JSONObject().apply {
                    put("name", item.name)
                    put("category", item.category)
                    put("fee", item.fee)
                })
            }
            val body = arr.toString().toRequestBody(jsonMediaType)
            val req = Request.Builder().url("$baseUrl/ratecard.json").put(body).build()
            client.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // --- STAFF ---
    fun parseStaffMember(obj: JSONObject, fallbackKey: String = ""): StaffMember? {
        val rawUser = obj.optString("user").ifEmpty {
            obj.optString("username").ifEmpty {
                obj.optString("id").ifEmpty { fallbackKey }
            }
        }.trim()

        val rawPass = obj.optString("pass").ifEmpty {
            obj.optString("password").ifEmpty {
                obj.optString("pin")
            }
        }.trim()

        val rawName = obj.optString("name").ifEmpty {
            obj.optString("fullName").ifEmpty {
                obj.optString("staffName").ifEmpty {
                    if (rawUser.isNotEmpty()) rawUser else "Staff Member"
                }
            }
        }.trim()

        var rawRole = obj.optString("role", "staff").trim().lowercase()
        if (rawRole != "rider" && rawRole != "admin") {
            rawRole = "staff"
        }

        var rawStatus = obj.optString("status").trim()
        if (rawStatus.isEmpty()) {
            rawStatus = "Active"
        } else if (rawStatus.equals("active", ignoreCase = true)) {
            rawStatus = "Active"
        }

        if (rawUser.isEmpty() && rawPass.isEmpty()) return null

        return StaffMember(
            name = rawName,
            user = rawUser,
            pass = rawPass,
            role = rawRole,
            status = rawStatus
        )
    }

    suspend fun fetchStaff(): List<StaffMember> = withContext(Dispatchers.IO) {
        Log.d("ZsAuth", "Firebase connecting to: $baseUrl/staff.json")
        try {
            val req = Request.Builder().url("$baseUrl/staff.json").get().build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) {
                    val body = res.body?.string()
                    Log.d("ZsAuth", "Staff response received (length=${body?.length ?: 0})")
                    if (!body.isNullOrEmpty() && body != "null") {
                        val list = mutableListOf<StaffMember>()
                        val trimmed = body.trim()
                        if (trimmed.startsWith("[")) {
                            val arr = JSONArray(trimmed)
                            for (i in 0 until arr.length()) {
                                if (!arr.isNull(i)) {
                                    val item = arr.opt(i)
                                    if (item is JSONObject) {
                                        parseStaffMember(item)?.let { list.add(it) }
                                    }
                                }
                            }
                        } else if (trimmed.startsWith("{")) {
                            val json = JSONObject(trimmed)
                            val keys = json.keys()
                            while (keys.hasNext()) {
                                val key = keys.next()
                                val item = json.opt(key)
                                if (item is JSONObject) {
                                    parseStaffMember(item, fallbackKey = key)?.let { list.add(it) }
                                } else if (item is JSONArray) {
                                    for (j in 0 until item.length()) {
                                        val innerObj = item.optJSONObject(j)
                                        if (innerObj != null) {
                                            parseStaffMember(innerObj)?.let { list.add(it) }
                                        }
                                    }
                                }
                            }
                        }

                        Log.d("ZsAuth", "Staff data loaded successfully: count=${list.size}")
                        if (list.isNotEmpty()) {
                            cacheStaffLocally(list)
                            return@withContext list
                        }
                    }
                } else {
                    Log.w("ZsAuth", "Firebase /staff.json returned HTTP ${res.code}")
                }
            }
        } catch (e: Exception) {
            Log.e("ZsAuth", "Failed to fetch staff from Firebase: ${e.message}", e)
        }

        // Return cached staff from SharedPreferences if Firebase call fails or is empty
        val cached = getCachedStaff()
        if (cached.isNotEmpty()) {
            Log.d("ZsAuth", "Using cached staff records: count=${cached.size}")
            return@withContext cached
        }

        Log.d("ZsAuth", "Using default fallback staff records")
        return@withContext defaultStaff
    }

    private fun cacheStaffLocally(list: List<StaffMember>) {
        try {
            val arr = JSONArray()
            list.forEach { s ->
                arr.put(JSONObject().apply {
                    put("name", s.name)
                    put("user", s.user)
                    put("pass", s.pass)
                    put("role", s.role)
                    put("status", s.status)
                })
            }
            prefs.edit().putString("zs_cached_staff_json", arr.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getCachedStaff(): List<StaffMember> {
        val jsonStr = prefs.getString("zs_cached_staff_json", null) ?: return emptyList()
        val list = mutableListOf<StaffMember>()
        try {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i)
                if (obj != null) {
                    parseStaffMember(obj)?.let { list.add(it) }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    suspend fun saveStaff(staff: List<StaffMember>): Boolean = withContext(Dispatchers.IO) {
        try {
            cacheStaffLocally(staff)
            val arr = JSONArray()
            staff.forEach { s ->
                val obj = JSONObject().apply {
                    put("name", s.name)
                    put("user", s.user)
                    put("pass", s.pass)
                    put("role", s.role)
                    put("status", s.status)
                }
                arr.put(obj)
                
                // Dual-write: Also update individual user path /staff/{user}.json for compatibility with all website structures
                try {
                    val singleBody = obj.toString().toRequestBody(jsonMediaType)
                    val singleReq = Request.Builder().url("$baseUrl/staff/${s.user}.json").put(singleBody).build()
                    client.newCall(singleReq).execute().close()
                } catch (_: Exception) {}
            }
            val body = arr.toString().toRequestBody(jsonMediaType)
            val req = Request.Builder().url("$baseUrl/staff.json").put(body).build()
            client.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            Log.e("ZsAuth", "Failed to save staff: ${e.message}", e)
            false
        }
    }

    suspend fun deleteStaffFromFirebase(user: String): Boolean = withContext(Dispatchers.IO) {
        try {
            // Delete from individual user node if keyed by user
            val req = Request.Builder().url("$baseUrl/staff/$user.json").delete().build()
            client.newCall(req).execute().close()
            true
        } catch (e: Exception) {
            false
        }
    }

    // --- ADMIN CONFIG ---
    suspend fun fetchAdminConfig(): Pair<String, String> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$baseUrl/adminconfig.json").get().build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) {
                    val body = res.body?.string()
                    if (!body.isNullOrEmpty() && body != "null") {
                        val obj = JSONObject(body)
                        val u = obj.optString("user", "admin")
                        val p = obj.optString("pass", "123456")
                        return@withContext Pair(u, p)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        val savedU = prefs.getString("zs_admin_user", "admin") ?: "admin"
        val savedP = prefs.getString("zs_admin_pass", "123456") ?: "123456"
        Pair(savedU, savedP)
    }

    suspend fun saveAdminConfig(user: String, pass: String): Boolean = withContext(Dispatchers.IO) {
        try {
            prefs.edit().putString("zs_admin_user", user).putString("zs_admin_pass", pass).apply()
            val obj = JSONObject().apply {
                put("user", user)
                put("pass", pass)
            }
            val body = obj.toString().toRequestBody(jsonMediaType)
            val req = Request.Builder().url("$baseUrl/adminconfig.json").put(body).build()
            client.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // --- LIVE CHAT ---
    suspend fun fetchChatConversations(): Map<String, List<ChatMessage>> = withContext(Dispatchers.IO) {
        val result = mutableMapOf<String, List<ChatMessage>>()
        try {
            val req = Request.Builder().url("$baseUrl/chat_conversations.json").get().build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) {
                    val body = res.body?.string()
                    if (!body.isNullOrEmpty() && body != "null") {
                        val json = JSONObject(body)
                        val keys = json.keys()
                        while (keys.hasNext()) {
                            val custKey = keys.next()
                            val msgArr = json.optJSONArray(custKey)
                            if (msgArr != null) {
                                val list = mutableListOf<ChatMessage>()
                                for (i in 0 until msgArr.length()) {
                                    val mObj = msgArr.getJSONObject(i)
                                    list.add(
                                        ChatMessage(
                                            id = mObj.optString("id", "$i"),
                                            sender = mObj.optString("sender", "customer"),
                                            name = mObj.optString("name", "Customer"),
                                            text = mObj.optString("text", ""),
                                            timestamp = mObj.optLong("timestamp", System.currentTimeMillis()),
                                            customerKey = custKey
                                        )
                                    )
                                }
                                result[custKey] = list
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        if (result.isEmpty()) {
            result["Customer_Ramesh"] = listOf(
                ChatMessage(id = "1", sender = "customer", name = "Ramesh", text = "Hello, mujhe PAN card aur ticket book karwana hai.", customerKey = "Customer_Ramesh"),
                ChatMessage(id = "2", sender = "admin", name = "Staff", text = "Namaste Ramesh ji! ZS Computers Prasad Kheda me aapka swagat hai. Aap digital token generate kar sakte hain.", customerKey = "Customer_Ramesh")
            )
        }
        result
    }

    suspend fun saveChatConversations(chats: Map<String, List<ChatMessage>>): Boolean = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject()
            chats.forEach { (key, msgs) ->
                val arr = JSONArray()
                msgs.forEach { m ->
                    arr.put(JSONObject().apply {
                        put("id", m.id)
                        put("sender", m.sender)
                        put("name", m.name)
                        put("text", m.text)
                        put("timestamp", m.timestamp)
                        put("customerKey", m.customerKey)
                    })
                }
                json.put(key, arr)
            }
            val body = json.toString().toRequestBody(jsonMediaType)
            val req = Request.Builder().url("$baseUrl/chat_conversations.json").put(body).build()
            client.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // --- CUSTOMER LOCAL PROFILE ---
    fun getSavedCustomer(): CustomerAccount? {
        val name = prefs.getString("cust_name", null) ?: return null
        val phone = prefs.getString("cust_phone", "") ?: ""
        val address = prefs.getString("cust_address", "") ?: ""
        val pass = prefs.getString("cust_pass", "") ?: ""
        return CustomerAccount(name, phone, address, pass)
    }

    fun saveCustomer(cust: CustomerAccount) {
        prefs.edit()
            .putString("cust_name", cust.name)
            .putString("cust_phone", cust.phone)
            .putString("cust_address", cust.address)
            .putString("cust_pass", cust.pass)
            .apply()
    }

    fun clearCustomer() {
        prefs.edit()
            .remove("cust_name")
            .remove("cust_phone")
            .remove("cust_address")
            .remove("cust_pass")
            .apply()
    }

    // --- STAFF & ADMIN SECURE SESSION (No raw passwords stored) ---
    fun saveStaffSession(user: String, name: String, role: String) {
        prefs.edit()
            .putString("staff_session_user", user)
            .putString("staff_session_name", name)
            .putString("staff_session_role", role)
            .putLong("staff_session_timestamp", System.currentTimeMillis())
            .apply()
    }

    fun getSavedStaffSession(): StaffSession? {
        val user = prefs.getString("staff_session_user", null) ?: return null
        val name = prefs.getString("staff_session_name", "Staff Member") ?: "Staff Member"
        val role = prefs.getString("staff_session_role", "staff") ?: "staff"
        val timestamp = prefs.getLong("staff_session_timestamp", System.currentTimeMillis())
        return StaffSession(user = user, name = name, role = role, timestamp = timestamp)
    }

    fun clearStaffSession() {
        prefs.edit()
            .remove("staff_session_user")
            .remove("staff_session_name")
            .remove("staff_session_role")
            .remove("staff_session_timestamp")
            .apply()
    }
}

